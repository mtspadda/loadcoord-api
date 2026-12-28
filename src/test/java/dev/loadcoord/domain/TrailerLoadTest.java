package dev.loadcoord.domain;

import dev.loadcoord.loadplanning.domain.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

public class TrailerLoadTest {

    private static final SiteId UNIT_1 = SiteId.of("UNIT_1");
    private static final SiteId UNIT_2 = SiteId.of("UNIT_2");

    private static LoadItem item(String order, SiteId siteId, int uk, int eur){
        return new LoadItem(order, siteId, PalletQuantities.of(uk, eur));
    }

    @Test
    void emptyLoadUsesNoRows(){
        var load = TrailerLoad.empty();

        assertThat(load.rowsUsed()).isZero();
        assertThat(load.freeRows()).isEqualTo(TrailerLoad.DEFAULT_ROW_CAPACITY);
        assertThat(load.totalFloorPositions()).isEqualTo(FloorPostions.EMPTY);
    }

    @Test
    void itemsFromTheSameSiteShareRows(){
        var load = TrailerLoad.empty().withAdded(item("X1", UNIT_1, 1, 0), item("X3", UNIT_1, 1, 0));

        assertThat(load.rowsUsed()).isEqualTo(1);

    }

    @Test
    void trailerAcceptsMixedRows(){
        var load = TrailerLoad.empty().withAdded(item("X1", UNIT_1, 1, 0), item("X3", UNIT_1, 0, 1));

        assertThat(load.rowsUsed()).isEqualTo(1);
    }

    @Test
    void lastRowOfOneSiteIsCompletedByTheNext(){
        // UNIT_1 UNIT_1
        // UNIT_1 UNIT_2
        var load = TrailerLoad.empty().withAdded(
                item("X1", UNIT_1, 3, 0),
                item("X2", UNIT_2, 1, 0));

        assertThat(load.rowsBySite()).containsExactly(
                entry(UNIT_1, new FloorPostions(3, 0)),
                entry(UNIT_2, new FloorPostions(1, 0))
        );
        assertThat(load.totalFloorPositions()).isEqualTo(new FloorPostions(4, 0));
        assertThat(load.rowsUsed()).isEqualTo(2);
    }

    @Test
    void stackedPalletsDoNotTakeExtraFloorSpace() {
        var load = TrailerLoad.empty().withAdded(
                new LoadItem("X1", UNIT_1, new PalletQuantities(0, 10, 0, 2))
        );

        assertThat(load.totalFloorPositions()).isEqualTo(new FloorPostions(0, 8));
        assertThat(load.rowsUsed()).isEqualTo(3);
    }

    @Test
    void stackedPalletsDoNotTakeExtraFloorSpaceUKPallets() {
        var load = TrailerLoad.empty().withAdded(
                new LoadItem("X1", UNIT_1, new PalletQuantities(6, 0, 2, 0))
        );

        assertThat(load.totalFloorPositions()).isEqualTo(new FloorPostions(4, 0));
        assertThat(load.rowsUsed()).isEqualTo(2);
    }

    @Test
    void exampleTruckIsExactlyFullWhenSitesShareRows() {
        // floor: 14 UK + 12 EUR = 7 + 4 rows
        var load = TrailerLoad.empty().withAdded(
                item("4500123", UNIT_1, 8, 0),
                item("4500123", UNIT_2, 0, 4),
                new LoadItem("4500124", UNIT_1, new PalletQuantities(0, 10, 0, 2)),
                item("4500127", UNIT_1, 6, 0));

        assertThat(load.totalFloorPositions()).isEqualTo(new FloorPostions(14, 12));
        assertThat(load.rowsUsed()).isEqualTo(11);
        assertThat(load.freeRows()).isZero();
        assertThat(load.isOverCapacity()).isFalse();
    }

    @Test
    void goingOverCapacityGivesNegativeFreeRows() {
        var load = TrailerLoad.empty().withAdded(item("X1", UNIT_1, 22, 0), item("X2", UNIT_2, 1, 0));

        assertThat(load.rowsUsed()).isEqualTo(12);
        assertThat(load.freeRows()).isEqualTo(-1);
        assertThat(load.isOverCapacity()).isTrue();
    }

    @Test
    void fullTrailerIsNotOverCapacity() {
        var load = TrailerLoad.empty().withAdded(item("X1", UNIT_1, 22, 0));

        assertThat(load.freeRows()).isZero();
        assertThat(load.isOverCapacity()).isFalse();
    }

    @Test
    void checksWhetherNewItemsFit() {
        var load = TrailerLoad.empty().withAdded(item("X1", UNIT_1, 20, 0)); // 10 rows

        assertThat(load.fits(List.of(item("X2", UNIT_2, 2, 0)))).isTrue();  // 22 UK = 11 rows
        assertThat(load.fits(List.of(item("X2", UNIT_2, 2, 1)))).isFalse(); // 22 UK + 1 EUR = 12 rows
    }

    @Test
    void addingItemsDoesNotChangeTheOriginalLoad() {
        var empty = TrailerLoad.empty();
        var loaded = empty.withAdded(item("X1", UNIT_1, 2, 0));

        assertThat(empty.rowsUsed()).isZero();
        assertThat(loaded.rowsUsed()).isEqualTo(1);
    }

}
