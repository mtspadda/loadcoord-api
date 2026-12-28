package dev.loadcoord.loadplanning.domain;


import java.time.Instant;
import java.util.*;

/**
 * A trip goes from the moment the customer releases a truck until delivery at the customer.
 * Aggregate root: all changes to stops and load go through it.
 */
//TODO: FINALIZAR ESSA CLASSE E TESTES PRA TODO O RESTO
public final class Trip {

    private final TripId id;
    private final Truck truck;
    private final Instant releasedAt;
    private final List<Stop> stops = new ArrayList<>();
    private TripStatus status = TripStatus.RELEASED;
    private TrailerLoad load;
    private Instant deliveredAt;

    private Trip(TripId id, Truck truck, Instant releasedAt){
        this.id = Objects.requireNonNull(id);
        this.truck = Objects.requireNonNull(truck);
        this.releasedAt = Objects.requireNonNull(releasedAt);
        this.load = TrailerLoad.empty(truck.rowCapacity());
    }

    public static Trip release(Truck truck, Instant at){
        return new Trip(TripId.newId(), truck, at);
    }

    public void arriveAt(SiteId site, Instant at) {
        requireNotDelivered();
        requiredStopAt(site).arrive(at);
        status = TripStatus.IN_PROGRESS;
    }

    public void startLoadingAt(SiteId site, Instant at) {
        requireNotDelivered();
        requiredStopAt(site).startLoading(at);
    }

    public void departFrom(SiteId site, Instant at) {
        requireNotDelivered();
        requiredStopAt(site).depart(at);
    }


    public void deliver(Instant at){
        if (status != TripStatus.IN_PROGRESS){
            throw new TripRuleException("Only a trip in progress can be delivered");
        }

        if (!stops.stream().allMatch(Stop::hasDeparted)){
            throw new TripRuleException("Truck has not left all stops yet");
        }

        status = TripStatus.DELIVERED;
        deliveredAt = at;
    }

    public Optional<Stop> stopAt(SiteId site){
        return stops.stream().filter(s -> s.site().equals(site)).findFirst();
    }

    private Stop requiredStopAt(SiteId site){
        return stopAt(site).orElseThrow(() -> new TripRuleException("Trip has no stop"));
    }

    private void requireNotDelivered() {
        if (status == TripStatus.DELIVERED){
            throw new TripRuleException("Trip was already delivered");
        }
    }

    public void reserve(Collection<LoadItem> items){
        requireNotDelivered();
        for(LoadItem item: items){
            stopAt(item.site()).filter(Stop::hasDeparted).ifPresent( s -> {
                        throw new TripRuleException("Truck already left site "+ item.site());
                    }
            );
        }
        TrailerLoad newLoad = load.withAdded(items);
        if (newLoad.isOverCapacity()) {
            throw new TripRuleException("Not enough space: needs %d row, truck has %d rows"
                    .formatted(newLoad.rowsUsed(), truck.rowCapacity()));
        }
        load = newLoad;
        items.forEach(item -> {
            if (stopAt(item.site()).isEmpty()) {
                stops.add(new Stop(item.site()));
            }
        });
    }

    /**
     * Rebuilds a trip that already exists (e.g. loaded from the database).
     * Does not apply business rules: only for persistence adapters.
     */
    public static Trip restore(TripId id, Truck truck, Instant releasedAt, TripStatus status,
                               Instant deliveredAt, List<StopState> stops, List<LoadItem> items) {
        var trip = new Trip(id, truck, releasedAt);
        trip.status = status;
        trip.deliveredAt = deliveredAt;
        trip.load = TrailerLoad.empty(truck.rowCapacity()).withAdded(items);
        stops.forEach(state -> trip.stops.add(Stop.restore(state)));   // ← this line
        return trip;
    }

    public TripId id() { return id; }
    public Truck truck() { return truck; }
    public TripStatus status() { return status; }
    public TrailerLoad load() { return load; }
    public List<Stop> stops() { return Collections.unmodifiableList(stops); }
    public Instant releasedAt() { return releasedAt; }
    public Optional<Instant> deliveredAt() { return Optional.ofNullable(deliveredAt); }

    @Override
    public boolean equals(Object o) {
        return o instanceof Trip other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
