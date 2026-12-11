package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RangeTest {

    @ParameterizedTest
    @CsvSource(delimiter = ';', value = {"3-5;3;5", "-5-3;-5;3", "-5--3;-5;-3"})
    void parse(final String text, final long min, final long max) {
        assertThat(Range.parse(text)).isEqualTo(new Range(min, max));
    }

    @Test
    void rejectsMinGreaterThanMax() {
        assertThatThrownBy(() -> new Range(2, 1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void mergeAllJoinsOverlappingAndAdjacentRanges() {
        final var ranges = List.of(
                new Range(10, 14),
                new Range(3, 5),
                new Range(16, 20),
                new Range(12, 18),
                new Range(6, 7),
                new Range(30, 30)
        );

        final var actual = Range.mergeAll(ranges);

        assertThat(actual).containsExactly(new Range(3, 7), new Range(10, 20), new Range(30, 30));
    }

    @Test
    void intersect() {
        assertThat(new Range(1, 5).intersect(new Range(4, 9))).hasValue(new Range(4, 5));
        assertThat(new Range(1, 5).intersect(new Range(6, 9))).isEmpty();
    }

    @Test
    void overlapsAndTouches() {
        assertThat(new Range(1, 5).overlaps(new Range(5, 9))).isTrue();
        assertThat(new Range(1, 5).overlaps(new Range(6, 9))).isFalse();
        assertThat(new Range(1, 5).touches(new Range(6, 9))).isTrue();
        assertThat(new Range(1, 5).touches(new Range(7, 9))).isFalse();
    }

    @Test
    void contains() {
        final var range = new Range(1, 5);

        assertThat(range.contains(1)).isTrue();
        assertThat(range.contains(5)).isTrue();
        assertThat(range.contains(6)).isFalse();
        assertThat(range.contains(new Range(2, 5))).isTrue();
        assertThat(range.contains(new Range(0, 5))).isFalse();
    }

    @Test
    void sizeAndStreamAreInclusive() {
        final var range = new Range(-1, 2);

        assertThat(range.size()).isEqualTo(4);
        assertThat(range.stream()).containsExactly(-1L, 0L, 1L, 2L);
    }
}
