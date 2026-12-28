package dev.loadcoord.loadplanning.domain;

import java.util.Objects;
import java.util.UUID;

public record TripId (UUID value) {

    public TripId {
        Objects.requireNonNull(value, "trip id is required");
    }

    public static TripId newId() {
        return new TripId(UUID.randomUUID());
    }
}
