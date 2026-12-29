package dev.loadcoord.loadplanning.adapter.in.web;

import dev.loadcoord.loadplanning.domain.StopStatus;
import dev.loadcoord.loadplanning.domain.Trip;
import dev.loadcoord.loadplanning.domain.TripStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TripResponse(
        UUID id,
        String truckPlate,
        boolean rushOnly,
        int rowCapacity,
        TripStatus status,
        Instant releasedAt,
        Instant deliveredAt,
        int rowsUsed,
        int freeRows,
        List<StopResponse> stops,
        List<ItemResponse> items
) {

    record StopResponse(String siteId, StopStatus status,
                       Instant arrivedAt, Instant loadingStartedAt, Instant departedAt){
    }

    record ItemResponse(String orderNumber, String siteId,
                            int uk, int eur, int ukOnTop, int eurOnTop){

    }

    static TripResponse from(Trip trip){
        var load = trip.load();
        return new TripResponse(
                trip.id().value(),
                trip.truck().plate(),
                trip.truck().rushOnly(),
                trip.truck().rowCapacity(),
                trip.status(),
                trip.releasedAt(),
                trip.deliveredAt().orElse(null),
                load.rowsUsed(),
                load.freeRows(),
                trip.stops().stream()
                        .map(s -> new StopResponse(s.site().value(), s.status(),
                                s.arrivedAt().orElse(null),
                                s.loadingStartedAt().orElse(null),
                                s.departedAt().orElse(null)))
                        .toList(),
                load.items().stream()
                        .map((i-> new ItemResponse(i.orderNumber(), i.site().value(),
                                i.quantities().uk(), i.quantities().eur(), i.quantities().ukStacked(),
                                i.quantities().eurStacked())))
                        .toList()
        );
    }
}
