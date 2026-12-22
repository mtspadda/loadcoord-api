package dev.loadcoord.loadcoord_api.domain;

import java.util.Objects;

public record Truck(String plate, boolean rushOnly, int rowCapacity) {

    public Truck{
        Objects.requireNonNull(plate, "plate is required");
        if (rowCapacity <= 0 ){
            throw new IllegalArgumentException("Row capacity must be positive");
        }
    }

    public static Truck standard(String plate){
        return new Truck(plate, false, TrailerLoad.DEFAULT_ROW_CAPACITY);
    }

}
