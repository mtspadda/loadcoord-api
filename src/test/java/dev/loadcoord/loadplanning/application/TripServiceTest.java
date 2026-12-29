package dev.loadcoord.loadplanning.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.loadcoord.loadplanning.domain.LoadItem;
import dev.loadcoord.loadplanning.domain.PalletQuantities;
import dev.loadcoord.loadplanning.domain.SiteId;
import dev.loadcoord.loadplanning.domain.StopStatus;
import dev.loadcoord.loadplanning.domain.TripId;
import dev.loadcoord.loadplanning.domain.TripRuleException;
import dev.loadcoord.loadplanning.domain.TripStatus;
import dev.loadcoord.loadplanning.domain.Truck;

class TripServiceTest {

    private static final SiteId A = SiteId.of("A");
    private static final Instant NOW = Instant.parse("2026-12-23T08:00:00Z");

    private InMemoryTripRepository repository;
    private TripService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTripRepository();
        service = new TripService(repository, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void releaseCreatesAndSavesATripAtTheCurrentTime() {
        var id = service.release(Truck.standard("AB12 CDE"));

        var trip = service.get(id);
        assertThat(trip.status()).isEqualTo(TripStatus.RELEASED);
        assertThat(trip.releasedAt()).isEqualTo(NOW);
        assertThat(repository.saveCount).isEqualTo(1);
    }

    @Test
    void reserveAndArriveAreSaved() {
        var id = service.release(Truck.standard("AB12 CDE"));

        service.reserve(id, List.of(new LoadItem("X1", A, PalletQuantities.of(2, 0))));
        service.arrive(id, A);

        var trip = service.get(id);
        assertThat(trip.load().rowsUsed()).isEqualTo(1);
        assertThat(trip.stops().getFirst().status()).isEqualTo(StopStatus.ARRIVED);
        assertThat(trip.stops().getFirst().arrivedAt()).contains(NOW);
        assertThat(repository.saveCount).isEqualTo(3);
    }

    @Test
    void unknownTripIsReported() {
        assertThatThrownBy(() -> service.arrive(TripId.newId(), A))
                .isInstanceOf(TripNotFoundException.class);
    }

    @Test
    void ruleViolationIsNotSaved() {
        var id = service.release(Truck.standard("AB12 CDE"));

        assertThatThrownBy(() -> service.arrive(id, A)) // no stop at A yet
                .isInstanceOf(TripRuleException.class);
        assertThat(repository.saveCount).isEqualTo(1); // only the release
    }
}