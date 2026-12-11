package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ParseTest {

    @Test
    void longsFindsAllSignedNumbers() {
        assertThat(Parse.longs("p=12,-3 v=-7,99999999999")).containsExactly(12L, -3L, -7L, 99999999999L);
    }

    @Test
    void ints() {
        assertThat(Parse.ints("Button A: X+94, Y-34")).containsExactly(94, -34);
        assertThat(Parse.ints("no numbers")).isEmpty();
    }

    @Test
    void digits() {
        assertThat(Parse.digits("9a0 7")).containsExactly(9, 0, 7);
    }

    @Test
    void blocksSplitsOnBlankLines() {
        final var lines = List.of("a", "b", "", "c", "", "", "d", "");

        final var actual = Parse.blocks(lines);

        assertThat(actual).containsExactly(List.of("a", "b"), List.of("c"), List.of("d"));
    }
}
