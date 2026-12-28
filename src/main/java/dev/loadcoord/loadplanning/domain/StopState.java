package dev.loadcoord.loadplanning.domain;

import java.time.Instant;

public record StopState(SiteId site,
                        StopStatus status,
                        Instant arrivedAt,
                        Instant loadingStartedAt,
                        Instant departedAt) {
}
