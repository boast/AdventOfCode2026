package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FunctionsTest {

    @Test
    void singleReturnsOnlyMatch() {
        assertThat(Functions.single(List.of(1, 2, 3), value -> value == 2)).isEqualTo(2);
    }

    @Test
    void singleReturnsOnlyItem() {
        assertThat(Functions.single(List.of(7))).isEqualTo(7);
    }

    @Test
    void singleThrowsWithMultipleItems() {
        assertThatThrownBy(() -> Functions.single(List.of(1, 2)))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void singleThrowsWithoutMatch() {
        assertThatThrownBy(() -> Functions.single(List.of(1, 2, 3), value -> value > 3))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void singleThrowsWithMultipleMatches() {
        assertThatThrownBy(() -> Functions.single(List.of(1, 2, 3), value -> value > 1))
                .isInstanceOf(NoSuchElementException.class);
    }
}
