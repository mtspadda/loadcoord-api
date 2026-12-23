package dev.loadcoord.loadcoord_api.domain;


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
    void reservationOverCapacityIsRejectedAndNothingChanges(){
        var trip = newTrip();

        trip.reserve(List.of(item("X1", UNIT_1, 20, 0))); // 10 ROWS

        assertThatThrownBy(()-> trip.reserve(List.of(item("X2", UNIT_2, 2, 0))))
                .isInstanceOf(TripRuleException.class)
                .hasMessageContaining("Not enough space");

        assertThat(trip.load().rowsUsed()).isEqualTo(10);
        assertThat(trip.stops()).extracting(Stop::site).contains(UNIT_1);
    }

}
