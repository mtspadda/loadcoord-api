package dev.loadcoord.loadplanning.application.port.out;

import dev.loadcoord.loadplanning.domain.Trip;
import dev.loadcoord.loadplanning.domain.TripId;

import java.util.Optional;

public interface TripRepository {

    void save(Trip trip);

    Optional<Trip> findById(TripId id);

}
