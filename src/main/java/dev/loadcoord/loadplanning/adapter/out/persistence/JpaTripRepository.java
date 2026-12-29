package dev.loadcoord.loadplanning.adapter.out.persistence;

import dev.loadcoord.loadplanning.application.port.out.TripRepository;
import dev.loadcoord.loadplanning.domain.Trip;
import dev.loadcoord.loadplanning.domain.TripId;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
class JpaTripRepository implements TripRepository {

    private final TripJpaRepository jpa;

    JpaTripRepository(TripJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    @Transactional
    public void save(Trip trip) {
        var entity = jpa.findById(trip.id().value())
                .orElseGet(() -> TripJpaEntity.withId(trip.id().value()));
        TripPersistenceMapper.copyToEntity(trip, entity);
        jpa.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Trip> findById(TripId id) {
        return jpa.findById(id.value()).map(TripPersistenceMapper::toDomain);
    }

}
