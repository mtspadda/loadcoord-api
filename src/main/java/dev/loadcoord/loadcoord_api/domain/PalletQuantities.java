package dev.loadcoord.loadcoord_api.domain;

public record PalletQuantities(int uk, int eur, int ukStacked, int eurStacked) {

    public PalletQuantities {
        if (uk < 0 || eur < 0 || ukStacked < 0 || eurStacked < 0) {
            throw new IllegalArgumentException("Pallet quantities cannot be negative");
        }

        if (ukStacked > uk / 2) {
            throw new IllegalArgumentException(
                    "at most half of the UK pallets can be stacked"
            );
        }

        if (eurStacked > uk / 2) {
            throw new IllegalArgumentException(
                    "at most half of the EUR pallets can be stacked"
            );
        }
    }

        public static PalletQuantities of(int uk, int eur){
            return new PalletQuantities(uk, eur, 0, 0);
        }

        public FloorPostions floorPostions(){
            return new FloorPostions(uk - ukStacked, eur - eurStacked);
        }

        public int totalPallets(){
            return uk + eur;
        }
    }

