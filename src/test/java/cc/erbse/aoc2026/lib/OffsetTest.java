package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OffsetTest {

    @Test
    void perpendicular() {
        final var offset = new Offset(2, 1);

        assertThat(offset.perpendicular()).isEqualTo(new Offset(-1, 2));
        assertThat(offset.perpendicular().perpendicular()).isEqualTo(new Offset(-2, -1));
    }

    @Test
    void isAxisAligned() {
        assertThat(new Offset(3, 0).isAxisAligned()).isTrue();
        assertThat(new Offset(0, -2).isAxisAligned()).isTrue();
        assertThat(new Offset(2, 1).isAxisAligned()).isFalse();
    }

    @Test
    void parse() {
        assertThat(Offset.parse("-2,3")).isEqualTo(new Offset(-2, 3));
    }

    @Test
    void offsetTo() {
        assertThat(new Point(1, 2).offsetTo(new Point(4, 0))).isEqualTo(new Offset(3, -2));
    }
}
