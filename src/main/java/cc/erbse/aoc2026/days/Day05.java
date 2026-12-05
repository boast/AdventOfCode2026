package cc.erbse.aoc2026.days;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.function.LongUnaryOperator;
import java.util.function.ToLongFunction;

import static cc.erbse.aoc2026.lib.Algorithms.TraversalOrder.BFS;
import static cc.erbse.aoc2026.lib.Algorithms.traverse;

public class Day05 extends DayBase {

    private static final int  MAX_PRESSES       = 3;
    private static final long MAX_DISPLAY_VALUE = 9999;

    public Day05() {
        super("05");
    }

    static void main(final String[] ignoredArgs) {
        new Day05().execute();
    }

    @Override
    protected Object part1(final List<String> input) {
        final var buttons = parseButtons(input.getFirst());
        return sumOfReachableValues(new Screen(0, 0), screen -> pressEachButton(screen, buttons), Screen::value);
    }

    @Override
    protected Object part2(final List<String> input) {
        final var buttons = parseButtons(input.getFirst());
        return sumOfReachableValues(0L, value -> pressEachButtonWithinDisplay(value, buttons), Long::longValue);
    }

    private record Screen(long value, int presses) {
    }

    private static <T> long sumOfReachableValues(
            final T start,
            final Function<T, Collection<T>> nextStates,
            final ToLongFunction<T> toValue
    ) {
        return traverse(start, nextStates, BFS)
                .stream()
                .mapToLong(toValue)
                .distinct()
                .sum();
    }

    private static Collection<Screen> pressEachButton(final Screen screen, final List<LongUnaryOperator> buttons) {
        if (screen.presses() == MAX_PRESSES) {
            return List.of();
        }
        return buttons.stream()
                .map(button -> new Screen(button.applyAsLong(screen.value()), screen.presses() + 1))
                .toList();
    }

    private static Collection<Long> pressEachButtonWithinDisplay(
            final long value,
            final List<LongUnaryOperator> buttons
    ) {
        return buttons.stream()
                .map(button -> button.applyAsLong(value))
                .filter(pressed -> pressed <= MAX_DISPLAY_VALUE)
                .toList();
    }

    private static List<LongUnaryOperator> parseButtons(final String line) {
        return Arrays.stream(line.split(" "))
                .map(Day05::stripBrackets)
                .map(Day05::parseButton)
                .toList();
    }

    private static String stripBrackets(final String token) {
        return token.substring(1, token.length() - 1);
    }

    private static LongUnaryOperator parseButton(final String label) {
        return switch (label) {
            case "oct" -> value -> Long.parseLong(Long.toOctalString(value));
            case "bksp" -> value -> value / 10;
            case String _ when label.startsWith("*") -> {
                final var factor = Long.parseLong(label.substring(1));
                yield value -> value * factor;
            }
            case String _ when label.startsWith("/") -> {
                final var divisor = Long.parseLong(label.substring(1));
                yield value -> value / divisor;
            }
            case String _ when label.contains("->") -> {
                final var parts = label.split("->");
                final var from = parts[0];
                final var to = parts[1];
                yield value -> Long.parseLong(String.valueOf(value).replace(from, to));
            }
            case String _ -> {
                final var appended = Long.parseLong(label);
                yield value -> value == 0 ? appended : Long.parseLong(value + label);
            }
        };
    }
}
