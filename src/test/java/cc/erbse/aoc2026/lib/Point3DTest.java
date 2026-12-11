package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Point3DTest {

    @Test
    void parse() {
        assertThat(Point3D.parse("1, -2,3")).isEqualTo(new Point3D(1, -2, 3));
    }

    @Test
    void arithmetic() {
        final var point = new Point3D(1, 2, 3);

        assertThat(point.add(new Point3D(1, 1, 1))).isEqualTo(new Point3D(2, 3, 4));
        assertThat(point.sub(new Point3D(1, 1, 1))).isEqualTo(new Point3D(0, 1, 2));
        assertThat(point.mul(-2)).isEqualTo(new Point3D(-2, -4, -6));
        assertThat(point.add(Direction3D.POSITIVE_Y, 3)).isEqualTo(new Point3D(1, 5, 3));
    }

    @Test
    void neighborsAreTheSixFaces() {
        final var actual = Point3D.ORIGIN.neighbors();

        assertThat(actual).hasSize(6)
                .allMatch(neighbor -> neighbor.manhattanDistance(Point3D.ORIGIN) == 1);
    }

    @Test
    void distances() {
        final var from = new Point3D(1, 2, 3);
        final var to   = new Point3D(3, 5, 9);

        assertThat(from.manhattanDistance(to)).isEqualTo(11);
        assertThat(from.squaredDistanceTo(to)).isEqualTo(49);
        assertThat(from.distanceTo(to)).isEqualTo(7.0);
    }
}
