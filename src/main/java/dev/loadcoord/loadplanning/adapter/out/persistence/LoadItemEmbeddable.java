package dev.loadcoord.loadplanning.adapter.out.persistence;

import jakarta.persistence.Embeddable;

@Embeddable
public record LoadItemEmbeddable(
        String orderNumber,
        String siteId,
        int uk,
        int eur,
        int ukOnTop,
        int eurOnTop
) {
}
