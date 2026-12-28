package dev.loadcoord.domain;

import dev.loadcoord.loadplanning.domain.FloorPostions;
import dev.loadcoord.loadplanning.domain.PalletQuantities;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PalletQuantitiesTest {

    @Test
    void stackedPalletsDoNotTakeFloorSpace(){
        var quantities = new PalletQuantities(6, 10, 2, 2);

        assertThat(quantities.floorPostions()).isEqualTo(new FloorPostions(4, 8));
        assertThat(quantities.totalPallets()).isEqualTo(16);
    }

    @Test
    void atMostHalfCanBeStacked(){
        assertThatThrownBy(()-> new PalletQuantities(3, 0, 2 ,0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("UK");

        assertThatThrownBy(()-> new PalletQuantities(0, 5, 0 ,3))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("EUR");

    }

    @Test
    void rejectNegativeQuantities(){
        assertThatThrownBy(() -> PalletQuantities.of(-1, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
