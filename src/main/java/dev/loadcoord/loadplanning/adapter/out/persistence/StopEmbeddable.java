package dev.loadcoord.loadplanning.adapter.out.persistence;

import dev.loadcoord.loadplanning.domain.StopStatus;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.Instant;

@Embeddable
public record StopEmbeddable(
        String siteId,
        @Enumerated(EnumType.STRING)StopStatus status,
        Instant arrivedAt,
        Instant loadingStartedAt,
        Instant departedAt
        ) {
}
