package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CollectionUtilsTest {

    @Test
    void singleReturnsOnlyMatch() {
        assertThat(CollectionUtils.single(List.of(1, 2, 3), value -> value == 2)).isEqualTo(2);
    }

    @Test
    void singleReturnsOnlyItem() {
        assertThat(CollectionUtils.single(List.of(7))).isEqualTo(7);
    }

    @Test
    void singleThrowsWithMultipleItems() {
        assertThatThrownBy(() -> CollectionUtils.single(List.of(1, 2)))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void singleThrowsWithoutMatch() {
        assertThatThrownBy(() -> CollectionUtils.single(List.of(1, 2, 3), value -> value > 3))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void singleThrowsWithMultipleMatches() {
        assertThatThrownBy(() -> CollectionUtils.single(List.of(1, 2, 3), value -> value > 1))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void maxOfAndMinOf() {
        final var words = List.of("a", "abc", "ab");

        assertThat(CollectionUtils.maxOf(words, String::length)).isEqualTo(3);
        assertThat(CollectionUtils.minOf(words, String::length)).isEqualTo(1);
    }

    @Test
    void pairsAreUnorderedAndWithoutRepetition() {
        final var actual = CollectionUtils.pairs(List.of(1, 2, 3));

        assertThat(actual).containsExactly(new Pair<>(1, 2), new Pair<>(1, 3), new Pair<>(2, 3));
    }

    @Test
    void pairsOfSingleItemIsEmpty() {
        assertThat(CollectionUtils.pairs(List.of(1))).isEmpty();
    }
}
