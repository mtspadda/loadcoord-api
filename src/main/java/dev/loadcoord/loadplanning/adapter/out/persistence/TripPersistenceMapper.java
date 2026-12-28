package dev.loadcoord.loadplanning.adapter.out.persistence;

import dev.loadcoord.loadplanning.domain.*;

final class TripPersistenceMapper {

    private TripPersistenceMapper(){

    }

    static Trip toDomain(TripJpaEntity entity){
        var truck = new Truck(entity.truckPlate, entity.truckRushOnly, entity.rowCapacity);
        var stops = entity.stops.stream()
                .map(s -> new StopState(SiteId.of(s.siteId()), s.status(),
                        s.arrivedAt(), s.loadingStartedAt(), s.departedAt()))
                .toList();
        var items = entity.items.stream()
                .map(i -> new LoadItem(i.orderNumber(), SiteId.of(i.siteId()),
                        new PalletQuantities(i.uk(), i.eur(), i.ukOnTop(), i.eurOnTop())))
                .toList();
        return Trip.restore(new TripId(entity.id), truck, entity.releasedAt, entity.status,
                entity.deliveredAt, stops, items);
    }

    /** Copies the trip state onto the entity (new or already loaded). */
    static void copyToEntity(Trip trip, TripJpaEntity entity) {
        entity.truckPlate = trip.truck().plate();
        entity.truckRushOnly = trip.truck().rushOnly();
        entity.rowCapacity = trip.truck().rowCapacity();
        entity.status = trip.status();
        entity.releasedAt = trip.releasedAt();
        entity.deliveredAt = trip.deliveredAt().orElse(null);

        entity.stops.clear();
        trip.stops().forEach(stop -> entity.stops.add(toEmbeddable(stop)));

        entity.items.clear();
        trip.load().items().forEach(item -> entity.items.add(toEmbeddable(item)));
    }

    private static StopEmbeddable toEmbeddable(Stop stop) {
        return new StopEmbeddable(
                stop.site().value(),
                stop.status(),
                stop.arrivedAt().orElse(null),
                stop.loadingStartedAt().orElse(null),
                stop.departedAt().orElse(null));
    }

    private static LoadItemEmbeddable toEmbeddable(LoadItem item) {
        var q = item.quantities();
        return new LoadItemEmbeddable(item.orderNumber(), item.site().value(),
                q.uk(), q.eur(), q.ukStacked(), q.eurStacked());
    }
}
