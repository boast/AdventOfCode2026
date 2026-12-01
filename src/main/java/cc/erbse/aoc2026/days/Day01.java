package cc.erbse.aoc2026.days;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static java.util.Comparator.reverseOrder;
import static java.util.Map.Entry.comparingByValue;
import static java.util.function.Function.identity;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;

public class Day01 extends DayBase {

    public Day01() {
        super("01");
    }

    static void main(final String[] ignoredArgs) {
        new Day01().execute();
    }

    @Override
    protected Object part1(final List<String> input) {
        return getProductOfTop3ByCountOrderedBy(input, comparingByValue(reverseOrder()));
    }

    @Override
    protected Object part2(final List<String> input) {
        return getProductOfTop3ByCountOrderedBy(input, comparingByValue());
    }

    private static long getProductOfTop3ByCountOrderedBy(
            final List<String> input,
            final Comparator<Map.Entry<Integer, Long>> comparator
    ) {
        return input.stream()
                .map(Integer::parseInt)
                .collect(groupingBy(identity(), counting()))
                .entrySet()
                .stream()
                .sorted(comparator)
                .limit(3)
                .mapToLong(Map.Entry::getKey)
                .reduce(1L, Math::multiplyExact);
    }
}
