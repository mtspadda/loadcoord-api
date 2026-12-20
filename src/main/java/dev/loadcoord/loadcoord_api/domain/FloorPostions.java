package dev.loadcoord.loadcoord_api.domain;

public record FloorPostions(int uk, int eur) {

    public static final FloorPostions EMPTY = new FloorPostions(0, 0);

    private static final int UK_PER_ROW = 2;
    private static final int EUR_PER_ROW = 3;

    public FloorPostions {
        if (uk < 0 || eur < 0){
            throw new IllegalArgumentException(
                    "Floor positions cannot be negative uk = %d, eur= %d".formatted(uk, eur)
            );
        }
    }

    public FloorPostions plus(FloorPostions other){
        return new FloorPostions(uk + other.uk, eur + other.eur);
    }

    /**
     * Rows used on the trailer. A row fits 2 UK, 3 EUR or 1 UK + 1 EUR (mixed row).
     */
    public int rows() {
        int fullRows = uk / UK_PER_ROW + eur / EUR_PER_ROW;
        int ukLeft = uk % UK_PER_ROW;    // 0 or 1
        int eurLeft = eur % EUR_PER_ROW; // 0, 1 or 2
        return fullRows + leftoverRows(ukLeft, eurLeft);
    }

    private static int leftoverRows(int ukLeft, int eurLeft) {
        if (ukLeft == 0 && eurLeft == 0) {
            return 0;
        }
        if (ukLeft == 1 && eurLeft == 2) {
            return 2; // one mixed row (1 UK + 1 EUR) plus 1 EUR alone
        }
        return 1;     // any other leftover fits in a single row
    }
}
