package dev.loadcoord.loadplanning.adapter.in.web;

import dev.loadcoord.loadplanning.domain.LoadItem;
import dev.loadcoord.loadplanning.domain.PalletQuantities;
import dev.loadcoord.loadplanning.domain.SiteId;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

record ReserveRequest(@NotEmpty List<@Valid Item> items) {

    record Item(
            @NotBlank String orderNumber,
            @NotBlank String siteId,
            @PositiveOrZero int uk,
            @PositiveOrZero int eur,
            @PositiveOrZero int ukOnTop,
            @PositiveOrZero int eurOnTop
    ) {
        LoadItem toLoadItem(){
            return new LoadItem(orderNumber,
                    SiteId.of(siteId),
                    new PalletQuantities(uk, eur, ukOnTop, eurOnTop));
        }
    }

    List<LoadItem> toLoadItems(){
         return items.stream().map(Item::toLoadItem).toList();
    }


}
