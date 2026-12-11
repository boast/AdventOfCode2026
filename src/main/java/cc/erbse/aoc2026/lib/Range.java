package cc.erbse.aoc2026.lib;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.LongStream;

/**
 * Inclusive integer range {@code [min, max]}.
 * <p>
 * Use when: the puzzle talks about ID ranges, seed ranges or intervals. Working on whole ranges instead of single
 * values keeps huge inputs fast.
 *
 * @param min first value (inclusive)
 * @param max last value (inclusive), not smaller than {@code min}
 */
public record Range(long min, long max) {

    /**
     * Creates the range {@code [min, max]}.
     *
     * @throws IllegalArgumentException if {@code min > max}
     */
    public Range {
        if (min > max) {
            throw new IllegalArgumentException("min must be less than or equal to max");
        }
    }

    /**
     * Parses {@code "min-max"}, negative numbers are allowed ({@code "-5--3"}).
     * <pre>{@code
     * Range.parse("11-22");   // [11, 22]
     * }</pre>
     *
     * @param text range in the form {@code min-max}
     * @return the range
     */
    public static Range parse(final String text) {
        final var separator = text.indexOf('-', 1);
        return new Range(Long.parseLong(text.substring(0, separator)), Long.parseLong(text.substring(separator + 1)));
    }

    /**
     * Merges overlapping and adjacent ranges, so no value is covered twice. Sorts by start, then extends the last
     * merged range as long as the next one touches it.
     * <p>
     * Use when: "how many IDs are fresh?" across overlapping ranges, or before any per-range counting.
     * <p>
     * Why it works: after sorting, every later range starts at or after the current one. So if the next range does not
     * touch the last merged range, no later range can touch it either, and the merged range is final.
     * <pre>{@code
     * Range.mergeAll(List.of(new Range(3, 5), new Range(4, 8), new Range(9, 9)));   // [[3, 9]]
     * Range.mergeAll(ranges).stream().mapToLong(Range::size).sum();
     * }</pre>
     *
     * @param ranges ranges in any order
     * @return disjoint, non-adjacent ranges sorted by {@code min}
     */
    public static List<Range> mergeAll(final Collection<Range> ranges) {
        final var sorted = ranges.stream()
                .sorted(Comparator.comparingLong(Range::min))
                .toList();
        final var merged = new ArrayList<Range>();
        for (final var range : sorted) {
            if (!merged.isEmpty() && merged.getLast().touches(range)) {
                merged.add(merged.removeLast().merge(range));
            } else {
                merged.add(range);
            }
        }
        return List.copyOf(merged);
    }

    /**
     * Smallest range covering both, including any gap between them.
     *
     * @param other other range
     * @return the covering range
     */
    public Range merge(final Range other) {
        return new Range(Math.min(min, other.min), Math.max(max, other.max));
    }

    /**
     * Values contained in both ranges.
     * <p>
     * Use when: mapping ranges through rules that each apply to a sub range ("seed to soil").
     * <pre>{@code
     * new Range(1, 5).intersect(new Range(4, 9));   // Optional[[4, 5]]
     * }</pre>
     *
     * @param other other range
     * @return the common part, empty if they do not overlap
     */
    public Optional<Range> intersect(final Range other) {
        final var from = Math.max(min, other.min);
        final var to   = Math.min(max, other.max);
        return from <= to ? Optional.of(new Range(from, to)) : Optional.empty();
    }

    /**
     * Whether both ranges share at least one value.
     *
     * @param other other range
     * @return {@code true} if they overlap
     */
    public boolean overlaps(final Range other) {
        return min <= other.max && other.min <= max;
    }

    /**
     * Whether both ranges overlap or are directly adjacent ({@code [1, 5]} and {@code [6, 9]}), i.e. can be merged
     * without adding new values.
     * <p>
     * Why it works: between integers {@code 5} and {@code 6} there is no value, so extending each end by one turns
     * "adjacent" into "overlapping".
     *
     * @param other other range
     * @return {@code true} if they overlap or are adjacent
     */
    public boolean touches(final Range other) {
        return min <= other.max + 1 && other.min <= max + 1;
    }

    /**
     * Whether the value lies within the range.
     *
     * @param value value to check
     * @return {@code true} if {@code min <= value <= max}
     */
    public boolean contains(final long value) {
        return value >= min && value <= max;
    }

    /**
     * Whether the other range lies completely within this one.
     *
     * @param other other range
     * @return {@code true} if every value of {@code other} is contained
     */
    public boolean contains(final Range other) {
        return min <= other.min && other.max <= max;
    }

    /**
     * Number of values, both ends included.
     *
     * @return {@code max - min + 1}
     */
    public long size() {
        return Math.addExact(Math.subtractExact(max, min), 1);
    }

    /**
     * Every value of the range, for small ranges only.
     *
     * @return values from {@code min} to {@code max}
     */
    public LongStream stream() {
        return LongStream.rangeClosed(min, max);
    }
}
