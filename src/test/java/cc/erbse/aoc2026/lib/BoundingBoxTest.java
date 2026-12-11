package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BoundingBoxTest {

    private final BoundingBox box = BoundingBox.of(List.of(new Point(3, -1), new Point(1, 2), Direction.RIGHT));

    @Test
    void ofSpansAllPoints() {
        assertThat(box).isEqualTo(new BoundingBox(new Point(1, -1), new Point(3, 2)));
        assertThat(box.width()).isEqualTo(3);
        assertThat(box.height()).isEqualTo(4);
    }

    @Test
    void containsIsInclusive() {
        assertThat(box.contains(new Point(1, -1))).isTrue();
        assertThat(box.contains(new Point(3, 2))).isTrue();
        assertThat(box.contains(new Point(0, 0))).isFalse();
        assertThat(box.contains(new Point(2, 3))).isFalse();
    }

    @Test
    void pointsAreRowMajor() {
        final var small = new BoundingBox(Point.ORIGIN, new Point(1, 1));

        assertThat(small.points()).containsExactly(
                new Point(0, 0),
                new Point(1, 0),
                new Point(0, 1),
                new Point(1, 1)
        );
    }
}
