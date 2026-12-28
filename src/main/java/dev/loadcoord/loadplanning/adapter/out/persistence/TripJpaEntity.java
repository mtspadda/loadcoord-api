package dev.loadcoord.loadplanning.adapter.out.persistence;

import dev.loadcoord.loadplanning.domain.TripStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "trip")
public class TripJpaEntity {

    @Id
    UUID id;

    String truckPlate;
    boolean truckRushOnly;
    int rowCapacity;

    @Enumerated(EnumType.STRING)
    TripStatus status;

    Instant releasedAt;
    Instant deliveredAt;

    /** Optimistic locking: null while the trip was never saved. */
    @Version
    Long version;

    @ElementCollection
    @CollectionTable(name = "trip_stop", joinColumns = @JoinColumn(name = "trip_id"))
    @OrderColumn(name = "sequence")
    List<StopEmbeddable> stops = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "trip_load_item", joinColumns = @JoinColumn(name = "trip_id"))
    List<LoadItemEmbeddable> items = new ArrayList<>();

    protected TripJpaEntity(){
        //for jpa
    }

    static TripJpaEntity withId(UUID id){
        var entity = new TripJpaEntity();
        entity.id = id;
        return entity;
    }
}
