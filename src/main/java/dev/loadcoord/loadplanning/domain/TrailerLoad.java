package dev.loadcoord.loadplanning.domain;


import java.time.Instant;
import java.util.*;

/**
 * What is on a trailer and how many rows it takes.
 *
 * <p>Rows are counted for the whole trailer: pallets from different sites can share a row
 * (e.g. the last row of site A completed with pallets from site B).
 * Immutable: adding items returns a new load.
 */
public final class TrailerLoad {

    public static final int DEFAULT_ROW_CAPACITY = 11;

    private final int rowCapacity;
    private final List<LoadItem> items;

    private TrailerLoad(int rowCapacity, List<LoadItem> items) {
        if (rowCapacity <= 0) {
            throw new IllegalArgumentException("Row capacity must be positive: " + rowCapacity);
        }
        this.rowCapacity = rowCapacity;
        this.items = List.copyOf(items);
    }

    public static TrailerLoad empty(int rowCapacity) {
        return new TrailerLoad(rowCapacity, List.of());
    }

    public static TrailerLoad empty(){
        return empty(DEFAULT_ROW_CAPACITY);
    }

    public TrailerLoad withAdded(Collection<LoadItem> newItems){
        var all = new ArrayList<>(items);
        all.addAll(newItems);
        return new TrailerLoad(rowCapacity, all);
    }

    public TrailerLoad withAdded(LoadItem... newItems) {
        return withAdded(List.of(newItems));
    }

    /** Would these items fit without going over capacity? */
    public boolean fits(Collection<LoadItem> newItems) {
        return !withAdded(newItems).isOverCapacity();
    }

    public SortedMap<SiteId, FloorPostions> rowsBySite() {
        var bySite = new TreeMap<SiteId, FloorPostions>();
        for (LoadItem item: items){
            bySite.merge(item.site(),
                    item.quantities().floorPostions(),
                    FloorPostions::plus);
        }

        return bySite;
    }

    public FloorPostions totalFloorPositions(){
        return items.stream()
                .map(item -> item.quantities().floorPostions())
                .reduce(FloorPostions.EMPTY, FloorPostions::plus);
    }

    public int rowsUsed() {
        return totalFloorPositions().rows();
    }

    public int freeRows(){
        return rowCapacity - rowsUsed();
    }

    public boolean isOverCapacity(){
        return freeRows() < 0;
    }

    public int rowCapacity(){
        return rowCapacity;
    }

    public List<LoadItem> items(){
        return items;
    }
}
