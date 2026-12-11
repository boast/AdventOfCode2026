package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class VectorTest {

    private final Vector vector = new Vector(Point.ORIGIN, Direction.RIGHT);

    @Test
    void move() {
        assertThat(vector.move()).isEqualTo(new Vector(new Point(1, 0), Direction.RIGHT));
        assertThat(vector.move(3)).isEqualTo(new Vector(new Point(3, 0), Direction.RIGHT));
    }

    @Test
    void turnsKeepPosition() {
        assertThat(vector.turnRight90()).isEqualTo(new Vector(Point.ORIGIN, Direction.DOWN));
        assertThat(vector.turnLeft90()).isEqualTo(new Vector(Point.ORIGIN, Direction.UP));
        assertThat(vector.opposite()).isEqualTo(new Vector(Point.ORIGIN, Direction.LEFT));
    }
}
