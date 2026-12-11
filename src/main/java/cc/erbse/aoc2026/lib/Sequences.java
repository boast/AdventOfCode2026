package cc.erbse.aoc2026.lib;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.function.LongPredicate;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * Algorithms that walk a sequence of values instead of a graph: a monotonic sequence of candidates
 * ({@code binarySearch}) or a sequence of states {@code x, f(x), f(f(x)), ...} ({@code iterateWithCycleDetection}).
 */
public class Sequences {
    private Sequences() {
    }

    /**
     * Finds the smallest value in {@code [min, max]} for which the predicate holds. The predicate must be monotonic:
     * {@code false} for all values below the answer and {@code true} from the answer on.
     * <p>
     * Use when: "after how many falling bytes is the exit blocked?" or "what is the smallest start value that works?"
     * and checking one candidate is expensive.
     * <p>
     * Why it works: the answer always stays within {@code [min, max]}. If {@code mid} holds, the answer is
     * {@code mid} or smaller; if not, it is larger than {@code mid}. Each round halves the range, so even
     * {@code 2^63} candidates need only 63 checks.
     * <pre>{@code
     * binarySearch(0, bytes.size(), n -> !isReachable(bytes.subList(0, n)));
     * }</pre>
     *
     * @param min       lowest candidate (inclusive)
     * @param max       highest candidate (inclusive), returned if the predicate never holds before it
     * @param predicate monotonic test, {@code false ... false true ... true}
     * @return the first value for which the predicate holds
     */
    public static long binarySearch(long min, long max, final LongPredicate predicate) {
        while (min < max) {
            final var mid = min + (max - min) / 2;
            if (predicate.test(mid)) {
                max = mid;
            } else {
                min = mid + 1;
            }
        }
        return min;
    }

    /**
     * {@link #binarySearch(long, long, LongPredicate)} for search spaces beyond {@code long}.
     *
     * @param min       lowest candidate (inclusive)
     * @param max       highest candidate (inclusive)
     * @param predicate monotonic test, {@code false ... false true ... true}
     * @return the first value for which the predicate holds
     */
    public static BigInteger binarySearch(BigInteger min, BigInteger max, final Predicate<BigInteger> predicate) {
        while (min.compareTo(max) < 0) {
            final var mid = min.add(max)
                    .shiftRight(1);
            if (predicate.test(mid)) {
                max = mid;
            } else {
                min = mid.add(BigInteger.ONE);
            }
        }
        return min;
    }

    /**
     * Applies {@code step} {@code iterations} times. As soon as a state repeats, the remaining full cycles are skipped
     * and only the leftover steps are simulated.
     * <p>
     * Use when: "what does the platform look like after 1 000 000 000 spin cycles?" and the simulation eventually
     * loops. The state must be immutable with value equality (record, {@code Set.copyOf(...)}, {@code List<String>}).
     * <p>
     * Why it works: {@code step} only depends on the current state. Once a state shows up a second time, everything
     * after it repeats exactly as after its first appearance, with period {@code iteration - firstSeen}. Whole periods
     * change nothing, so only {@code remaining % period} steps are left to simulate.
     * <pre>{@code
     * var platform = iterateWithCycleDetection(Grid.parse(input, 'O'), this::spinCycle, 1_000_000_000L);
     * }</pre>
     *
     * @param start      state before the first step
     * @param step       pure function from one state to the next
     * @param iterations number of steps to apply, {@code 0} returns {@code start}
     * @param <T>        state type
     * @return the state after all iterations
     */
    public static <T> T iterateWithCycleDetection(final T start, final UnaryOperator<T> step, final long iterations) {
        final var firstSeenAt = new HashMap<T, Long>();
        var       state       = start;
        var       iteration   = 0L;
        while (iteration < iterations) {
            final var previous = firstSeenAt.putIfAbsent(state, iteration);
            if (previous != null) {
                final var cycleLength = iteration - previous;
                final var remaining   = (iterations - iteration) % cycleLength;
                return iterate(state, step, remaining);
            }
            state = step.apply(state);
            iteration++;
        }
        return state;
    }

    private static <T> T iterate(final T start, final UnaryOperator<T> step, final long iterations) {
        var state = start;
        for (var i = 0L; i < iterations; i++) {
            state = step.apply(state);
        }
        return state;
    }
}
