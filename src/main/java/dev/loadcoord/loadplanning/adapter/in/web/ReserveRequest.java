package dev.loadcoord.loadplanning.adapter.in.web;

import dev.loadcoord.loadplanning.domain.LoadItem;
import dev.loadcoord.loadplanning.domain.PalletQuantities;
import dev.loadcoord.loadplanning.domain.SiteId;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

record ReserveRequest(@NotEmpty List<@Valid Item> items) {

    record Item(
            @NotBlank String orderNumber,
            @NotBlank String siteId,
            @NotNull @PositiveOrZero Integer uk,     // required
            @NotNull @PositiveOrZero Integer eur,    // required
            @PositiveOrZero Integer ukOnTop,         // optional, default 0
            @PositiveOrZero Integer eurOnTop) {      // optional, default 0

        LoadItem toLoadItem() {
            return new LoadItem(orderNumber, SiteId.of(siteId),
                    new PalletQuantities(uk, eur, orZero(ukOnTop), orZero(eurOnTop)));
        }

        private static int orZero(Integer value) {
            return value == null ? 0 : value;
        }
    }

    List<LoadItem> toLoadItems(){
         return items.stream().map(Item::toLoadItem).toList();
    }


}
