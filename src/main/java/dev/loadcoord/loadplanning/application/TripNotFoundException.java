package dev.loadcoord.loadplanning.application;

import dev.loadcoord.loadplanning.domain.TripId;

public class TripNotFoundException extends RuntimeException{

    public TripNotFoundException(TripId id){
        super ("Trip not found:" + id.value());
    }
}
