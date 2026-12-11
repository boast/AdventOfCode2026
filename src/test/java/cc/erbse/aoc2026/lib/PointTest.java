package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PointTest {

    @ParameterizedTest
    @ValueSource(strings = {"3,-4", " 3, -4 ", "3 ,-4"})
    void parse(final String text) {
        assertThat(Point.parse(text)).isEqualTo(new Point(3, -4));
    }

    @Test
    void addAndSub() {
        final var point = new Point(1, 2);

        assertThat(point.add(Direction.RIGHT)).isEqualTo(new Point(2, 2));
        assertThat(point.add(Direction.UP, 3)).isEqualTo(new Point(1, -1));
        assertThat(point.sub(new Point(4, 4))).isEqualTo(new Point(-3, -2));
    }

    @Test
    void addThrowsOnOverflow() {
        assertThatThrownBy(() -> new Point(Long.MAX_VALUE, 0).add(Point.RIGHT)).isInstanceOf(ArithmeticException.class);
    }

    @Test
    void modWrapsNegativeCoordinatesIntoRange() {
        assertThat(new Point(-1, 7).mod(new Point(5, 5))).isEqualTo(new Point(4, 2));
    }

    @Test
    void neighbors() {
        assertThat(Point.ORIGIN.neighbors()).containsExactly(Point.UP, Point.RIGHT, Point.DOWN, Point.LEFT);
    }

    @Test
    void neighborsWithDiagonals() {
        assertThat(new Point(1, 1).neighborsWithDiagonals()).containsExactlyInAnyOrder(
                new Point(0, 0),
                new Point(1, 0),
                new Point(2, 0),
                new Point(0, 1),
                new Point(2, 1),
                new Point(0, 2),
                new Point(1, 2),
                new Point(2, 2)
        );
    }

    @Test
    void distances() {
        final var from = new Point(1, 1);
        final var to   = new Point(4, -1);

        assertThat(from.manhattanDistance(to)).isEqualTo(5);
        assertThat(from.chebyshevDistance(to)).isEqualTo(3);
    }

    @Test
    void areaIsInclusiveOfBothCorners() {
        assertThat(new Point(1, 1).area(new Point(3, 0))).isEqualTo(6);
    }

    @Test
    void lineToIncludesBothEnds() {
        assertThat(new Point(0, 0).lineTo(new Point(3, 3))).containsExactly(
                new Point(0, 0),
                new Point(1, 1),
                new Point(2, 2),
                new Point(3, 3)
        );
        assertThat(new Point(2, 5).lineTo(new Point(2, 5))).containsExactly(new Point(2, 5));
    }

    @Test
    void rectangleCorners() {
        assertThat(new Point(3, 0).rectangleCorners(new Point(1, 2))).containsExactlyInAnyOrder(
                new Point(1, 0),
                new Point(1, 2),
                new Point(3, 0),
                new Point(3, 2)
        );
    }

    @Test
    void crossProduct() {
        assertThat(new Point(2, 3).crossProduct(new Point(4, 5))).isEqualTo(-2);
    }
}
