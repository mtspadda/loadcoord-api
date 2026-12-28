package dev.loadcoord.domain;


import dev.loadcoord.loadplanning.domain.*;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TripTest {

    private static final SiteId UNIT_1 = SiteId.of("UNIT_1");
    private static final SiteId UNIT_2 = SiteId.of("UNIT_2");
    private static final Instant T0 = Instant.parse("2026-12-22T08:00:00Z");

    private static LoadItem item(String order, SiteId siteId, int uk, int eur){
        return new LoadItem(order, siteId, PalletQuantities.of(uk, eur));
    }

    private static Trip newTrip(){
        return Trip.release(Truck.standard("AB12 CDE"), T0);
    }

    @Test
    void releaseTripIsEmpty(){
        var trip = newTrip();

        assertThat(trip.status()).isEqualTo(TripStatus.RELEASED);
        assertThat(trip.stops()).isEmpty();
        assertThat(trip.load().rowsUsed()).isZero();
    }

    @Test
    void reservingCreatesStopsInOrderOfFirstReservation(){
        var trip = newTrip();

        trip.reserve(List.of(item("X1", UNIT_2, 2, 0)));
        trip.reserve(List.of(item("X1", UNIT_1, 2, 0), item("X2", UNIT_2, 0, 3)));

        assertThat(trip.stops()).extracting(Stop::site).containsExactly(UNIT_2, UNIT_1);
        assertThat(trip.load().rowsUsed()).isEqualTo(3);
    }

    @Test
    void cannotReserveAtASiteTheTruckAlreadyLeft() {
        var trip = newTrip();
        trip.reserve(List.of(item("X1", UNIT_1, 2, 0)));
        trip.arriveAt(UNIT_1, T0.plusSeconds(600));
        trip.departFrom(UNIT_1, T0.plusSeconds(1200));

        assertThatThrownBy(() -> trip.reserve(List.of(item("X2", UNIT_1, 2, 0))))
                .isInstanceOf(TripRuleException.class)
                .hasMessageContaining("already left site UNIT_1");
    }

    @Test
    void arrivingStartsTheTripAndRecordsTimes() {
        var trip = newTrip();
        trip.reserve(List.of(item("X1", UNIT_1, 2, 0)));

        trip.arriveAt(UNIT_1, T0.plusSeconds(600));
        trip.startLoadingAt(UNIT_1, T0.plusSeconds(900));
        trip.departFrom(UNIT_1, T0.plusSeconds(1800));

        var stop = trip.stops().getFirst();
        assertThat(trip.status()).isEqualTo(TripStatus.IN_PROGRESS);
        assertThat(stop.status()).isEqualTo(StopStatus.DEPARTED);
        assertThat(stop.arrivedAt()).contains(T0.plusSeconds(600));
        assertThat(stop.loadingStartedAt()).contains(T0.plusSeconds(900));
        assertThat(stop.departedAt()).contains(T0.plusSeconds(1800));
    }

    @Test
    void truckCanLeaveWithoutLoadingWhenTheSiteIsNotReady() {
        var trip = newTrip();
        trip.reserve(List.of(item("X1", UNIT_1, 2, 0)));
        trip.arriveAt(UNIT_1, T0);

        trip.departFrom(UNIT_1, T0.plusSeconds(3600));

        assertThat(trip.stops().getFirst().loadingStartedAt()).isEmpty();
        assertThat(trip.stops().getFirst().status()).isEqualTo(StopStatus.DEPARTED);
    }

    @Test
    void cannotArriveAtASiteWithoutStop() {
        var trip = newTrip();

        assertThatThrownBy(() -> trip.arriveAt(UNIT_1, T0))
                .isInstanceOf(TripRuleException.class)
                .hasMessageContaining("Trip has no stop");
    }

    @Test
    void deliveryNeedsAllStopsDeparted() {
        var trip = newTrip();
        trip.reserve(List.of(item("X1", UNIT_1, 2, 0), item("X1", UNIT_2, 2, 0)));
        trip.arriveAt(UNIT_1, T0);
        trip.departFrom(UNIT_1, T0.plusSeconds(600));

        assertThatThrownBy(() -> trip.deliver(T0.plusSeconds(1200)))
                .isInstanceOf(TripRuleException.class)
                .hasMessageContaining("not left all stops");
    }

    @Test
    void deliveredTripCannotChange() {
        var trip = newTrip();
        trip.reserve(List.of(item("X1", UNIT_1, 2, 0)));
        trip.arriveAt(UNIT_1, T0);
        trip.departFrom(UNIT_1, T0.plusSeconds(600));

        trip.deliver(T0.plusSeconds(1800));

        assertThat(trip.status()).isEqualTo(TripStatus.DELIVERED);
        assertThat(trip.deliveredAt()).contains(T0.plusSeconds(1800));
        assertThatThrownBy(() -> trip.reserve(List.of(item("X2", UNIT_1, 2, 0))))
                .isInstanceOf(TripRuleException.class)
                .hasMessageContaining("already delivered");
    }

    @Test
    void restoreRebuildsStopsAndLoad() {
        var stops = List.of(
                new StopState(UNIT_1, StopStatus.DEPARTED, T0, T0.plusSeconds(60), T0.plusSeconds(600)),
                new StopState(UNIT_2, StopStatus.PLANNED, null, null, null));
        var items = List.of(item("X1", UNIT_1, 2, 0), item("X1", UNIT_2, 0, 3));

        var trip = Trip.restore(TripId.newId(), Truck.standard("AB12 CDE"), T0,
                TripStatus.IN_PROGRESS, null, stops, items);

        assertThat(trip.stops()).extracting(Stop::site).containsExactly(UNIT_1, UNIT_2);
        assertThat(trip.stops().getFirst().departedAt()).contains(T0.plusSeconds(600));
        assertThat(trip.load().rowsUsed()).isEqualTo(2);
    }
}