package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.function.LongPredicate;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SequencesTest {

    @Test
    void binarySearch(@Mock final LongPredicate predicate) {
        when(predicate.test(5L)).thenReturn(false);
        when(predicate.test(8L)).thenReturn(true);
        when(predicate.test(7L)).thenReturn(true);
        final var actual = Sequences.binarySearch(0, 10, predicate);

        assertThat(actual).isEqualTo(7);
    }

    @ParameterizedTest
    @CsvSource({"-10,-1,-7", "-10,10,-7", "-10,10,3", "-5,-5,-5"})
    void binarySearchWithNegativeBounds(final long min, final long max, final long answer) {
        final var actual = Sequences.binarySearch(min, max, value -> value >= answer);

        assertThat(actual).isEqualTo(answer);
    }

    @Test
    void binarySearch(@Mock final Predicate<BigInteger> predicate) {
        when(predicate.test(BigInteger.valueOf(5L))).thenReturn(false);
        when(predicate.test(BigInteger.valueOf(8L))).thenReturn(true);
        when(predicate.test(BigInteger.valueOf(7L))).thenReturn(true);
        final var actual = Sequences.binarySearch(BigInteger.ZERO, BigInteger.TEN, predicate);

        assertThat(actual).isEqualTo(BigInteger.valueOf(7L));
    }

    @ParameterizedTest
    @CsvSource({"0,0", "5,5", "7,7", "8,5", "9,6", "10,7", "11,5", "1000000000,7"})
    void iterateWithCycleDetectionSkipsRepeatingStates(final long iterations, final int expected) {
        final var steps = new ArrayList<Integer>();

        final var actual = Sequences.iterateWithCycleDetection(0, state -> {
            steps.add(state);
            return state < 7 ? state + 1 : 5;
        }, iterations);

        assertThat(actual).isEqualTo(expected);
        assertThat(steps).hasSizeLessThan(20);
    }
}
