package cc.erbse.aoc2026.days;

import cc.erbse.aoc2026.lib.Grid;
import cc.erbse.aoc2026.lib.Offset;
import cc.erbse.aoc2026.lib.Point;

import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public class Day03 extends DayBase {

    public Day03() {
        super("03");
    }

    static void main(final String[] ignoredArgs) {
        new Day03().execute();
    }

    @Override
    protected Object part1(final List<String> input) {
        final var map = Grid.parse(input, '#');
        return countSquares(map, Offset::isAxisAligned);
    }

    @Override
    protected Object part2(final List<String> input) {
        final var map = Grid.parse(input, '#');
        return countSquares(map, _ -> true);
    }

    // Every ordered pair (p, q) is a candidate edge; the square is built on the side the edge is turned towards.
    // Each square is therefore found once per edge, i.e. 4 times.
    private static long countSquares(final Set<Point> map, final Predicate<Offset> edgeFilter) {
        return map.stream()
                .mapToLong(p -> map.stream()
                        .filter(q -> !q.equals(p))
                        .map(p::offsetTo)
                        .filter(edgeFilter)
                        .filter(edge -> {
                            final var side = edge.perpendicular();
                            return map.contains(p.add(side)) && map.contains(p.add(edge).add(side));
                        })
                        .count())
                .sum() / 4;
    }
}
