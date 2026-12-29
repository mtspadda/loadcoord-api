package dev.loadcoord.loadplanning.adapter.in.web;

import dev.loadcoord.loadplanning.application.TripService;
import dev.loadcoord.loadplanning.domain.SiteId;
import dev.loadcoord.loadplanning.domain.TripId;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;


@RestController
@RequestMapping("/api/trips")
public class TripController {

    private final TripService service;

    TripController(TripService service){
        this.service = service;
    }

    @PostMapping
    ResponseEntity<TripResponse> release(@Valid @RequestBody ReleaseTripRequest request){
        var id = service.release(request.toTruck());
        return ResponseEntity.created(URI.create("/api/trips" + id.value()))
                .body(current(id));
    }

    @GetMapping("/{tripId}")
    TripResponse get(@PathVariable("tripId") UUID tripId) {
        return current(new TripId(tripId));
    }

    @PostMapping("/{tripId}/reservations")
    TripResponse reserve(@PathVariable("tripId") UUID tripId, @Valid @RequestBody ReserveRequest request) {
        var id = new TripId(tripId);
        service.reserve(id, request.toLoadItems());
        return current(id);
    }

    @PostMapping("/{tripId}/stops/{siteId}/arrival")
    TripResponse arrive(@PathVariable("tripId") UUID tripId, @PathVariable("siteId") String siteId)  {
        var id = new TripId(tripId);
        service.arrive(id, SiteId.of(siteId));
        return current(id);
    }

    @PostMapping("/{tripId}/stops/{siteId}/loading")
    TripResponse startLoading(@PathVariable("tripId") UUID tripId, @PathVariable("siteId") String siteId)  {
        var id = new TripId(tripId);
        service.startLoading(id, SiteId.of(siteId));
        return current(id);
    }

    @PostMapping("/{tripId}/stops/{siteId}/departure")
    TripResponse depart(@PathVariable("tripId") UUID tripId, @PathVariable("siteId") String siteId) {
        var id = new TripId(tripId);
        service.depart(id, SiteId.of(siteId));
        return current(id);
    }

    @PostMapping("/{tripId}/delivery")
    TripResponse deliver(@PathVariable("tripId") UUID tripId) {
        var id = new TripId(tripId);
        service.deliver(id);
        return current(id);
    }

    private TripResponse current(TripId id) {
        return TripResponse.from(service.get(id));
    }
}
