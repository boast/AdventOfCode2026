package cc.erbse.aoc2026.days;

import cc.erbse.aoc2026.lib.Algorithms;
import cc.erbse.aoc2026.lib.Direction;
import cc.erbse.aoc2026.lib.Grid;
import cc.erbse.aoc2026.lib.Point;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day10 extends DayBase {

    public Day10() {
        super("10");
    }

    static void main(final String[] ignoredArgs) {
        new Day10().execute();
    }

    @Override
    protected Object part1(final List<String> input) {
        return regions(input)
                .mapToLong(Region::fewestInstructions)
                .reduce(1, Math::multiplyExact);
    }

    @Override
    protected Object part2(final List<String> input) {
        return regions(input)
                .mapToLong(Region::fewestBroadcasts)
                .reduce(1, Math::multiplyExact);
    }

    private static Stream<Region> regions(final List<String> input) {
        return Arrays.stream(String.join("\n", input).split("\n\n"))
                .map(block -> Region.parse(block.lines().toList()));
    }

    private record Region(Set<Point> walls, List<Point> robots, Set<Point> shelters) {

        static Region parse(final List<String> lines) {
            return new Region(
                    Grid.parse(lines, '#'),
                    List.copyOf(Grid.parse(lines, '@')),
                    Grid.parse(lines, 'S')
            );
        }

        long fewestInstructions() {
            final var shelterDistance = shelterDistances();
            return robots.stream().mapToLong(shelterDistance::get).sum();
        }

        long fewestBroadcasts() {
            final var shelterDistance = shelterDistances();
            return Algorithms.aStar(
                    robots,
                    this::broadcasts,
                    shelters::containsAll,
                    positions -> positions.stream().mapToInt(shelterDistance::get).max().orElseThrow()
            ).orElseThrow();
        }

        private List<List<Point>> broadcasts(final List<Point> positions) {
            return Arrays.stream(Direction.values())
                    .map(direction -> positions.stream().map(robot -> move(robot, direction)).toList())
                    .toList();
        }

        private Point move(final Point robot, final Direction direction) {
            final var target = robot.add(direction);
            return walls.contains(target) ? robot : target;
        }

        private Map<Point, Integer> shelterDistances() {
            return shelters.stream()
                    .flatMap(shelter -> Algorithms.distances(shelter, this::openNeighbours).entrySet().stream())
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, Math::min));
        }

        private List<Point> openNeighbours(final Point point) {
            return point.getAdjacent().stream()
                    .filter(neighbour -> !walls.contains(neighbour))
                    .toList();
        }
    }
}
