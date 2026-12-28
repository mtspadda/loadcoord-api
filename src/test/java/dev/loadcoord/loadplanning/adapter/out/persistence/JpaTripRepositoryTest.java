package dev.loadcoord.loadplanning.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import dev.loadcoord.TestcontainersConfiguration;
import dev.loadcoord.loadplanning.domain.LoadItem;
import dev.loadcoord.loadplanning.domain.PalletQuantities;
import dev.loadcoord.loadplanning.domain.SiteId;
import dev.loadcoord.loadplanning.domain.Stop;
import dev.loadcoord.loadplanning.domain.StopStatus;
import dev.loadcoord.loadplanning.domain.Trip;
import dev.loadcoord.loadplanning.domain.TripId;
import dev.loadcoord.loadplanning.domain.TripStatus;
import dev.loadcoord.loadplanning.domain.Truck;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({TestcontainersConfiguration.class, JpaTripRepository.class})
class JpaTripRepositoryTest {

    private static final SiteId A = SiteId.of("A");
    private static final SiteId B = SiteId.of("B");
    private static final Instant T0 = Instant.parse("2026-12-23T08:00:00Z");

    @Autowired
    JpaTripRepository repository;

    @Autowired
    TestEntityManager entityManager;

    private Trip saveAndReload(Trip trip) {
        repository.save(trip);
        entityManager.flush();   // writes the SQL to the database
        entityManager.clear();   // forgets cached entities, so the next read is a real SELECT
        return repository.findById(trip.id()).orElseThrow();
    }

    @Test
    void savesAndLoadsATrip() {
        var trip = Trip.release(Truck.standard("AB12 CDE"), T0);
        trip.reserve(List.of(
                new LoadItem("X1", A, new PalletQuantities(8, 0, 2, 0)),
                new LoadItem("X1", B, PalletQuantities.of(0, 4))));
        trip.arriveAt(A, T0.plusSeconds(600));
        trip.startLoadingAt(A, T0.plusSeconds(900));

        repository.save(trip);
        assertThat(trip.stops()).as("domain before save").hasSize(2);

        var loaded = saveAndReload(trip);

        assertThat(loaded.status()).isEqualTo(TripStatus.IN_PROGRESS);
        assertThat(loaded.truck()).isEqualTo(trip.truck());
        assertThat(loaded.releasedAt()).isEqualTo(T0);
        assertThat(loaded.load().items()).containsExactlyElementsOf(trip.load().items());
        assertThat(loaded.load().rowsUsed()).isEqualTo(trip.load().rowsUsed());
        assertThat(loaded.stops()).extracting(Stop::site).containsExactly(A, B);
        assertThat(loaded.stops()).extracting(Stop::status)
                .containsExactly(StopStatus.LOADING, StopStatus.PLANNED);
        assertThat(loaded.stops().getFirst().arrivedAt()).contains(T0.plusSeconds(600));
    }

    @Test
    void savingAgainUpdatesTheTrip() {
        var trip = Trip.release(Truck.standard("AB12 CDE"), T0);
        trip.reserve(List.of(new LoadItem("X1", A, PalletQuantities.of(2, 0))));
        repository.save(trip);

        trip.reserve(List.of(new LoadItem("X2", B, PalletQuantities.of(0, 3))));
        trip.arriveAt(A, T0.plusSeconds(600));
        repository.save(trip);

        var loaded = saveAndReload(trip);
        assertThat(loaded.load().items()).hasSize(2);
        assertThat(loaded.stops()).extracting(Stop::site).containsExactly(A, B);
        assertThat(loaded.stops().getFirst().status()).isEqualTo(StopStatus.ARRIVED);
    }

    @Test
    void returnsEmptyForUnknownTrip() {
        assertThat(repository.findById(TripId.newId())).isEmpty();
    }
}