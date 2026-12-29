package dev.loadcoord.loadplanning.adapter.in.web;

import dev.loadcoord.loadplanning.domain.TrailerLoad;
import dev.loadcoord.loadplanning.domain.Truck;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

record ReleaseTripRequest(
        @NotBlank String truckPlate,
        Boolean rushOnly,                 // optional, default false
        @Positive Integer rowCapacity) {  // optional, default 11

    Truck toTruck() {
        int capacity = rowCapacity == null ? TrailerLoad.DEFAULT_ROW_CAPACITY : rowCapacity;
        return new Truck(truckPlate, Boolean.TRUE.equals(rushOnly), capacity);
    }
}