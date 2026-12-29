package dev.loadcoord.loadplanning.application;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import dev.loadcoord.loadplanning.application.port.out.TripRepository;
import dev.loadcoord.loadplanning.domain.Trip;
import dev.loadcoord.loadplanning.domain.TripId;

class InMemoryTripRepository implements TripRepository {

    private final Map<TripId, Trip> trips = new HashMap<>();
    int saveCount;

    @Override
    public void save(Trip trip) {
        trips.put(trip.id(), trip);
        saveCount++;
    }

    @Override
    public Optional<Trip> findById(TripId id) {
        return Optional.ofNullable(trips.get(id));
    }
}