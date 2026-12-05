package cc.erbse.aoc2026.days;

import java.util.List;

import static java.util.stream.IntStream.iterate;
import static java.util.stream.IntStream.range;

public class Day04 extends DayBase {

    private static final char UNKNOWN = '?';

    public Day04() {
        super("04");
    }

    static void main(final String[] ignoredArgs) {
        new Day04().execute();
    }

    @Override
    protected Object part1(final List<String> input) {
        return input.stream()
                .mapToInt(Day04::shortestPeriod)
                .sum();
    }

    @Override
    protected Object part2(final List<String> input) {
        return shortestPeriod(String.join("", input));
    }

    private static int shortestPeriod(final String barcode) {
        var period = 1;
        while (!isPeriod(barcode, period)) {
            period++;
        }
        return period;
    }

    private static boolean isPeriod(final String barcode, final int period) {
        if (period >= barcode.length()) {
            return true;
        }
        return range(0, period).allMatch(periodIndex ->
                iterate(periodIndex, index -> index < barcode.length(), index -> index + period)
                        .map(barcode::charAt)
                        .filter(c -> c != UNKNOWN)
                        .distinct()
                        .limit(2)
                        .count() < 2);
    }
}
