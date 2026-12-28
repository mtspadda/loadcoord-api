package dev.loadcoord.loadplanning.domain;

import java.time.Instant;
import java.util.Arrays;
import java.util.Optional;

public final class Stop {

    private final SiteId site;
    private StopStatus status = StopStatus.PLANNED;
    private Instant arrivedAt;
    private Instant loadingStartedAt;
    private Instant departedAt;

    Stop(SiteId site){
        this.site = site;
    }

    void arrive(Instant at){

        status = StopStatus.ARRIVED;
        arrivedAt = at;
    }


    /** Can depart without loading because the site was not ready to load
     *  TODO: Should generate a log for that situation.
     **/
    void depart(Instant at){
        status = StopStatus.DEPARTED;
        departedAt = at;
    }

    boolean hasDeparted(){
        return status == StopStatus.DEPARTED;
    }

     private void requireStatus(StopStatus... allowed){
        if (Arrays.stream(allowed)
                .noneMatch( s -> s == status)){
            throw new TripRuleException("Stop at site %s is %s, expected one of %s"
                    .formatted(site, status, Arrays.toString(allowed)));
        }
     }

    void startLoading(Instant at) {
        requireStatus(StopStatus.ARRIVED);
        status = StopStatus.LOADING;
        loadingStartedAt = at;
    }

    static Stop restore(StopState state) {
        var stop = new Stop(state.site());
        stop.status = state.status();
        stop.arrivedAt = state.arrivedAt();
        stop.loadingStartedAt = state.loadingStartedAt();
        stop.departedAt = state.departedAt();
        return stop;
    }

    public SiteId site() { return site; }
    public StopStatus status() { return status; }
    public Optional<Instant> arrivedAt() { return Optional.ofNullable(arrivedAt); }
    public Optional<Instant> loadingStartedAt() { return Optional.ofNullable(loadingStartedAt); }
    public Optional<Instant> departedAt() { return Optional.ofNullable(departedAt); }

}
