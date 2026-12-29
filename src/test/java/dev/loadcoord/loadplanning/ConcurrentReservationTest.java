package dev.loadcoord.loadplanning;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import dev.loadcoord.TestcontainersConfiguration;
import dev.loadcoord.loadplanning.application.TripService;
import dev.loadcoord.loadplanning.application.port.out.TripRepository;
import dev.loadcoord.loadplanning.domain.LoadItem;
import dev.loadcoord.loadplanning.domain.PalletQuantities;
import dev.loadcoord.loadplanning.domain.SiteId;
import dev.loadcoord.loadplanning.domain.TripId;
import dev.loadcoord.loadplanning.domain.TripRuleException;
import dev.loadcoord.loadplanning.domain.Truck;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ConcurrentReservationTest {

    private static final SiteId A = SiteId.of("A");
    private static final SiteId B = SiteId.of("B");

    @Autowired
    TripService service;

    @Autowired
    TripRepository trips;

    @Autowired
    PlatformTransactionManager transactionManager;

    private static LoadItem item(String order, SiteId site, int uk) {
        return new LoadItem(order, site, PalletQuantities.of(uk, 0));
    }

    /** A trip with 10 of 11 rows taken: one row left. */
    private TripId tripWithOneFreeRow() {
        var id = service.release(Truck.standard("AB12 CDE"));
        service.reserve(id, List.of(item("X0", A, 20)));
        return id;
    }

    @Test
    void secondWriterWithAStaleTripGetsAConflict() {
        var id = tripWithOneFreeRow();

        var siteBTransaction = new TransactionTemplate(transactionManager);
        var siteATransaction = new TransactionTemplate(transactionManager);
        siteATransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        assertThatThrownBy(() -> siteBTransaction.executeWithoutResult(status -> {
            var seenBySiteB = trips.findById(id).orElseThrow();   // B reads: 1 free row

            siteATransaction.executeWithoutResult(inner -> {      // meanwhile A reserves and commits
                var seenBySiteA = trips.findById(id).orElseThrow();
                seenBySiteA.reserve(List.of(item("X1", A, 2)));
                trips.save(seenBySiteA);
            });

            seenBySiteB.reserve(List.of(item("X2", B, 2)));       // B's copy is stale: still sees 1 free row
            trips.save(seenBySiteB);
        })).isInstanceOf(OptimisticLockingFailureException.class);

        var trip = service.get(id);
        assertThat(trip.load().rowsUsed()).isEqualTo(11);
        assertThat(trip.load().items()).extracting(LoadItem::orderNumber).containsExactly("X0", "X1");
    }

    @Test
    void twoSitesRacingForTheLastRowNeverOverbook() throws Exception {
        var id = tripWithOneFreeRow();
        var start = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(2)) {
            Callable<Boolean> siteA = () -> tryToReserve(start, id, item("X1", A, 2));
            Callable<Boolean> siteB = () -> tryToReserve(start, id, item("X2", B, 2));
            var resultA = executor.submit(siteA);
            var resultB = executor.submit(siteB);

            start.countDown(); // both go at the same time

            assertThat(List.of(resultA.get(), resultB.get())).containsExactlyInAnyOrder(true, false);
        }

        var trip = service.get(id);
        assertThat(trip.load().rowsUsed()).isEqualTo(11);
        assertThat(trip.load().items()).hasSize(2);
    }

    private boolean tryToReserve(CountDownLatch start, TripId id, LoadItem item) throws InterruptedException {
        start.await();
        try {
            service.reserve(id, List.of(item));
            return true;
        } catch (OptimisticLockingFailureException | TripRuleException e) {
            return false;
        }
    }
}