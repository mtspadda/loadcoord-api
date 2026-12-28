package dev.loadcoord.loadplanning.domain;

import java.time.Instant;

public record StopState(SiteId site,
                        StopStatus status,
                        Instant arriveAt,
                        Instant loadingStartedAt,
                        Instant departedAt) {
}
