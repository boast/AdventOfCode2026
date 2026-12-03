package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GridTest {

    @Test
    void parse() {
        final var input = List.of(
                "#.",
                ".#",
                "##"
        );

        final var actual = Grid.parse(input, '#');

        assertThat(actual).containsExactlyInAnyOrder(
                new Point(0, 0),
                new Point(1, 1),
                new Point(0, 2),
                new Point(1, 2)
        );
    }
}
