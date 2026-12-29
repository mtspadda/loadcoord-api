package dev.loadcoord.loadplanning.application;

import dev.loadcoord.loadplanning.application.port.out.TripRepository;
import dev.loadcoord.loadplanning.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;

@Service
public class TripService {

    private final TripRepository tripRepository;
    private final Clock clock;

    public TripService(TripRepository tripRepository, Clock clock){
        this.tripRepository = tripRepository;
        this.clock = clock;
    }

    @Transactional
    public TripId release(Truck truck){
        var trip = Trip.release(truck, clock.instant());
        tripRepository.save(trip);
        return trip.id();
    }

    @Transactional
    public void reserve(TripId id, List<LoadItem> items) {
        var trip = load(id);
        trip.reserve(items);
        tripRepository.save(trip);
    }

    @Transactional
    public void deliver(TripId id) {
        var trip = load(id);
        trip.deliver(clock.instant());
        tripRepository.save(trip);
    }


    @Transactional
    public void arrive(TripId id, SiteId site){
        var trip = load(id);
        trip.arriveAt(site, clock.instant());
        tripRepository.save(trip);
    }

    @Transactional
    public void startLoading(TripId id, SiteId site){
        var trip = load(id);
        trip.startLoadingAt(site, clock.instant());
        tripRepository.save(trip);
    }

    @Transactional
    public void depart(TripId id, SiteId site){
        var trip = load(id);
        trip.departFrom(site, clock.instant());
        tripRepository.save(trip);
    }

    @Transactional
    public Trip get(TripId id){
        return load(id);
    }

    private Trip load(TripId id) {
        return tripRepository.findById(id).orElseThrow(() -> new TripNotFoundException(id));
    }
}
