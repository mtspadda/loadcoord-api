package dev.loadcoord.loadcoord_api.domain;
import java.util.Objects;

public record LoadItem(String orderNumber, SiteId site, PalletQuantities quantities) {

    public LoadItem {
        Objects.requireNonNull(orderNumber, "order number is required");
        Objects.requireNonNull(site, "site is required");
        Objects.requireNonNull(quantities, "quantities are required");
    }
}