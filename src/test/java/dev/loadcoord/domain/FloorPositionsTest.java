package dev.loadcoord.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.loadcoord.loadplanning.domain.FloorPostions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;


class FloorPositionsTest {

    @Nested
    class Rows {

        @ParameterizedTest(name = "{0} UK + {1} EUR = {2} rows ({3})")
        @CsvSource({
                "0,  0,  0,  empty",
                "22, 0,  11, trailer full of UK",
                "0,  33, 11, trailer full of EUR",
                "1,  0,  1,  UK leftover",
                "0,  1,  1,  EUR leftover",
                "0,  2,  1,  two EUR leftover",
                "1,  1,  1,  mixed row",
                "1,  2,  2,  mixed row plus one EUR",
                "2,  2,  2,  full UK row plus EUR leftover",
                "9,  4,  6,  4 UK rows + 1 EUR row + mixed row"
        })
        void calculatesRows(int uk, int eur, int expectedRows, String description) {
            assertThat(new FloorPostions(uk, eur).rows()).isEqualTo(expectedRows);
        }

        @Test
        void emptyUsesNoRows() {
            assertThat(FloorPostions.EMPTY.rows()).isZero();
        }
    }

    @Nested
    class Validation {

        @Test
        void rejectsNegativeUk() {
            assertThatThrownBy(() -> new FloorPostions(-1, 0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Floor positions cannot be negative uk = -1, eur= 0");
        }

        @Test
        void rejectsNegativeEur() {
            assertThatThrownBy(() -> new FloorPostions(0, -1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Floor positions cannot be negative uk = 0, eur= -1");
        }
    }

    @Nested
    class Plus {

        @Test
        void addsBothTypes() {
            var result = new FloorPostions(3, 2).plus(new FloorPostions(1, 4));

            assertThat(result).isEqualTo(new FloorPostions(4, 6));
        }

        @Test
        void rowsOfTheSumCanBeFewerThanTheSumOfRows() {
            var a = new FloorPostions(1, 0); // 1 row
            var b = new FloorPostions(1, 0); // 1 row

            assertThat(a.plus(b).rows()).isEqualTo(1); // 2 UK share one row
        }
    }
}