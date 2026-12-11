package cc.erbse.aoc2026.days;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static cc.erbse.aoc2026.lib.Functions.single;
import static java.math.BigInteger.ONE;
import static java.math.BigInteger.ZERO;

public class Day11 extends DayBase {

    private static final BigInteger ITEM = BigInteger.valueOf(2026);

    public Day11() {
        super("11");
    }

    static void main(final String[] ignoredArgs) {
        new Day11().execute();
    }

    @Override
    protected Object part1(final List<String> input) {
        final var operations = parseOperations(input);

        final var interval = new Interval(ITEM, ITEM);
        final var spans = run(operations, interval).spans();

        return single(spans).interval().from();
    }

    @Override
    protected Object part2(final List<String> input) {
        final var operations = parseOperations(input);

        // Every operation moves acc by at most |value| -> adding all absolute values of all operations give a limit.
        final var maxReach = operations.stream()
                .map(operation -> operation.value().abs())
                .reduce(ITEM.abs(), BigInteger::add);
        final var interval = new Interval(maxReach.negate(), maxReach);
        final var spans = run(operations, interval).spans();

        return single(spans, span -> span.interval().contains(ITEM)).count();
    }

    private static List<Operation> parseOperations(final List<String> input) {
        return input.stream()
                .map(Operation::parse)
                .toList();
    }

    private static Histogram run(final List<Operation> operations, final Interval locations) {
        var histogram = new Histogram(List.of(new Span(locations, ONE)));
        for (final var operation : operations) {
            histogram = histogram.after(operation);
        }
        return histogram;
    }

    private record Operation(BigInteger value, boolean subtractsAcc, Condition condition) {

        private static final Pattern PATTERN = Pattern.compile(
                "acc = (?:acc \\+ (?<add>-?\\d+)|(?<sub>-?\\d+) - acc)(?: if acc (?<comparator>[<>]) (?<limit>-?\\d+))?"
        );

        static Operation parse(final String line) {
            final var matcher = PATTERN.matcher(line);
            if (!matcher.matches()) {
                throw new IllegalArgumentException("Unparseable operation: " + line);
            }
            final var condition = Condition.of(matcher.group("comparator"), matcher.group("limit"));
            final var subtractsAcc = matcher.group("sub") != null;
            final var value = new BigInteger(subtractsAcc ? matcher.group("sub") : matcher.group("add"));
            return new Operation(value, subtractsAcc, condition);
        }

        Stream<Span> apply(final Span span) {
            final var split = condition.split(span.interval());
            final var moved = split.holding().map(this::move);
            return Stream.concat(split.failing().stream(), moved.stream())
                    .map(interval -> new Span(interval, span.count()));
        }

        // Both forms map an interval onto an interval of the same size, so whole intervals move at once.
        private Interval move(final Interval interval) {
            final var orientedInterval = subtractsAcc ? interval.negated() : interval;
            return orientedInterval.shiftedBy(value);
        }
    }

    @FunctionalInterface
    private interface Condition {

        Split split(Interval interval);

        static Condition of(final String comparator, final String limit) {
            if (comparator == null) {
                return interval -> new Split(Optional.of(interval), Optional.empty());
            }
            final var threshold = new BigInteger(limit);
            return comparator.equals("<")
                    ? interval -> new Split(interval.atMost(threshold.subtract(ONE)), interval.atLeast(threshold))
                    : interval -> new Split(interval.atLeast(threshold.add(ONE)), interval.atMost(threshold));
        }
    }

    private record Split(Optional<Interval> holding, Optional<Interval> failing) {
    }

    // How many starting locations currently sit at each acc value, as disjoint intervals of equal count.
    private record Histogram(List<Span> spans) {

        Histogram after(final Operation operation) {
            return normalized(spans.stream()
                    .flatMap(operation::apply)
                    .toList());
        }

        private static Histogram normalized(final List<Span> overlapping) {
            final var deltas = new TreeMap<BigInteger, BigInteger>();
            for (final var span : overlapping) {
                deltas.merge(span.interval().from(), span.count(), BigInteger::add);
                deltas.merge(span.interval().to().add(ONE), span.count().negate(), BigInteger::add);
            }
            final var spans = new ArrayList<Span>();
            var count = ZERO;
            BigInteger start = null;
            for (final var delta : deltas.entrySet()) {
                if (start != null && count.signum() > 0) {
                    spans.add(new Span(new Interval(start, delta.getKey().subtract(ONE)), count));
                }
                count = count.add(delta.getValue());
                start = delta.getKey();
            }
            return new Histogram(spans);
        }
    }

    private record Span(Interval interval, BigInteger count) {
    }

    private record Interval(BigInteger from, BigInteger to) {

        static Optional<Interval> of(final BigInteger from, final BigInteger to) {
            return from.compareTo(to) <= 0 ? Optional.of(new Interval(from, to)) : Optional.empty();
        }

        Optional<Interval> atMost(final BigInteger limit) {
            return of(from, to.min(limit));
        }

        Optional<Interval> atLeast(final BigInteger limit) {
            return of(from.max(limit), to);
        }

        Interval shiftedBy(final BigInteger offset) {
            return new Interval(from.add(offset), to.add(offset));
        }

        Interval negated() {
            return new Interval(to.negate(), from.negate());
        }

        boolean contains(final BigInteger value) {
            return from.compareTo(value) <= 0 && value.compareTo(to) <= 0;
        }
    }
}
