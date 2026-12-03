package cc.erbse.aoc2026.lib;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Grid {
    private Grid() {
    }

    public static Set<Point> parse(final List<String> lines, final char symbol) {
        return IntStream.range(0, lines.size())
                .boxed()
                .flatMap(y -> IntStream.range(0, lines.get(y).length())
                        .filter(x -> lines.get(y).charAt(x) == symbol)
                        .mapToObj(x -> new Point(x, y)))
                .collect(Collectors.toUnmodifiableSet());
    }
}
