package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PolygonTest {

    @Test
    void square() {
        final var polygon = new Polygon(List.of(
                new Point(0, 0),
                new Point(2, 0),
                new Point(2, 2),
                new Point(0, 2)
        ));

        assertThat(polygon.area()).isEqualTo(4.0);
        assertThat(polygon.boundaryPoints()).isEqualTo(8);
        assertThat(polygon.interiorPoints()).isEqualTo(1);
        assertThat(polygon.latticePoints()).isEqualTo(9);
    }

    @Test
    void triangleInEitherWindingOrder() {
        final var vertices = List.of(new Point(0, 0), new Point(4, 0), new Point(0, 3));
        final var clockwise        = new Polygon(vertices);
        final var counterClockwise = new Polygon(vertices.reversed());

        assertThat(clockwise.area()).isEqualTo(6.0);
        assertThat(counterClockwise.area()).isEqualTo(6.0);
        assertThat(clockwise.boundaryPoints()).isEqualTo(8);
        assertThat(clockwise.interiorPoints()).isEqualTo(3);
    }

    @Test
    void digPlanFromInstructions() {
        final var plan = List.of(
                "R 6", "D 5", "L 2", "D 2", "R 2", "D 2", "L 5", "U 2", "L 1", "U 2", "R 2", "U 3", "L 2", "U 2"
        );
        var position = Point.ORIGIN;
        final var vertices = new ArrayList<Point>();
        for (final var instruction : plan) {
            vertices.add(position);
            position = position.add(Direction.of(instruction.charAt(0)), Long.parseLong(instruction.substring(2)));
        }

        assertThat(new Polygon(vertices).latticePoints()).isEqualTo(62);
    }
}
