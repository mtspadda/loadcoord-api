package dev.loadcoord.loadplanning.adapter.in.web;

import dev.loadcoord.loadplanning.domain.TrailerLoad;
import dev.loadcoord.loadplanning.domain.Truck;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

record ReleaseTripRequest(
        @NotBlank String truckPlate,
        boolean rushOnly,
        @Positive Integer rowCapacity
) {

    Truck toTruck() {
        int capacity = rowCapacity == null ? TrailerLoad.DEFAULT_ROW_CAPACITY : rowCapacity;
        return new Truck(truckPlate, rushOnly, capacity);
    }

}
