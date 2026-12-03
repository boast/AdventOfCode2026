package cc.erbse.aoc2026.days;

import java.util.List;

public class Day02 extends DayBase {

    private static final String COLORS         = "roygbv";
    private static final String MAX_WRAP_ORDER = COLORS.charAt(0) +
            new StringBuilder(COLORS.substring(1)).reverse().toString();

    public Day02() {
        super("02");
    }

    static void main(final String[] ignoredArgs) {
        new Day02().execute();
    }

    @Override
    protected Object part1(final List<String> input) {
        return totalDistance(input.getFirst());
    }

    @Override
    protected Object part2(final List<String> input) {
        final var rearranged = input.getFirst()
                .chars()
                .map(MAX_WRAP_ORDER::indexOf)
                .sorted()
                .map(MAX_WRAP_ORDER::charAt)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString();

        return totalDistance(rearranged);
    }

    private static int totalDistance(final String targets) {
        var position = 0;
        var distance = 0;

        for (final var target : targets.toCharArray()) {
            final var next = COLORS.indexOf(target);
            distance += Math.floorMod(next - position - 1, COLORS.length()) + 1;
            position = next;
        }

        return distance;
    }
}
