package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GridTest {

    private static final List<String> INPUT = List.of(
            "#.",
            "S#",
            "##"
    );

    @Test
    void parse() {
        final var actual = Grid.parse(INPUT, '.');

        assertThat(actual).containsExactly(new Point(1, 0));
    }

    @Test
    void parseDefaultsToWalls() {
        final var actual = Grid.parse(INPUT);

        assertThat(actual).containsExactlyInAnyOrder(
                new Point(0, 0),
                new Point(1, 1),
                new Point(0, 2),
                new Point(1, 2)
        );
    }

    @Test
    void find() {
        assertThat(Grid.find(INPUT, 'S')).isEqualTo(new Point(0, 1));
    }

    @Test
    void findThrowsWhenSymbolIsNotUnique() {
        assertThatThrownBy(() -> Grid.find(INPUT, '#')).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void cells() {
        final var actual = Grid.cells(INPUT);

        assertThat(actual).hasSize(6)
                .containsEntry(new Point(0, 1), 'S')
                .containsEntry(new Point(1, 0), '.');
    }

    @Test
    void cellsWithMapper() {
        final var actual = Grid.cells(List.of("12", "34"), Character::getNumericValue);

        assertThat(actual).containsExactlyInAnyOrderEntriesOf(Map.of(
                new Point(0, 0), 1,
                new Point(1, 0), 2,
                new Point(0, 1), 3,
                new Point(1, 1), 4
        ));
    }

    @Test
    void bounds() {
        assertThat(Grid.bounds(INPUT)).isEqualTo(new BoundingBox(Point.ORIGIN, new Point(1, 2)));
    }

    @Test
    void transpose() {
        assertThat(Grid.transpose(List.of("abc", "def"))).containsExactly("ad", "be", "cf");
    }

    @Test
    void transposePadsShortLines() {
        assertThat(Grid.transpose(List.of("abc", "d"))).containsExactly("ad", "b ", "c ");
    }

    @Test
    void rotate() {
        final var lines = List.of("abc", "def");

        assertThat(Grid.rotateClockwise(lines)).containsExactly("da", "eb", "fc");
        assertThat(Grid.rotateCounterClockwise(lines)).containsExactly("cf", "be", "ad");
        assertThat(Grid.rotateCounterClockwise(Grid.rotateClockwise(lines))).isEqualTo(lines);
    }
}
