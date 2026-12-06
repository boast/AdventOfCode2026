package cc.erbse.aoc2026.days;

import cc.erbse.aoc2026.lib.Direction;
import cc.erbse.aoc2026.lib.Point;

import java.util.*;
import java.util.function.IntFunction;
import java.util.stream.Stream;

import static cc.erbse.aoc2026.lib.Functions.maxOf;
import static java.util.stream.Collectors.toMap;

public class Day06 extends DayBase {

    private static final int CORNER_LIGHT_CONNECTIONS = 2;
    private static final int INNER_LIGHT_CONNECTIONS  = 4;
    private static final int TARGET_LIGHT             = 2026;

    private static final List<Anchor> ANCHORS = List.of(
            new Anchor(1, new Point(47, 30)),
            new Anchor(2, new Point(29, 59)),
            new Anchor(3, new Point(56, 35))
    );

    private static final List<Orientation> ORIENTATIONS = Arrays.stream(Direction.values())
            .flatMap(xAxis -> Stream.of(
                    new Orientation(xAxis, xAxis.turnRight90()),
                    new Orientation(xAxis, xAxis.turnLeft90())
            ))
            .toList();

    public Day06() {
        super("06");
    }

    static void main(final String[] ignoredArgs) {
        new Day06().execute();
    }

    @Override
    protected Object part1(final List<String> input) {
        final var grid = layOutGrid(parseConnections(input));
        return grid.middle();
    }

    @Override
    protected Object part2(final List<String> input) {
        final var grid = layOutGrid(parseConnections(input));
        final var position = locate(grid);
        return position.x() + "," + position.y();
    }

    private record Anchor(int light, Point position) {
    }

    private record Orientation(Direction xAxis, Direction yAxis) {
        Point apply(final Point p) {
            return Point.ORIGIN.add(xAxis, p.x()).add(yAxis, p.y());
        }
    }

    private record Connections(Map<Integer, Set<Integer>> neighboursByLight) {
        Set<Integer> neighbours(final int light) {
            return neighboursByLight.get(light);
        }

        int anyNeighbour(final int light) {
            return neighbours(light).iterator().next();
        }

        int anyCorner() {
            return neighboursByLight.keySet()
                    .stream()
                    .filter(this::isCorner)
                    .findFirst()
                    .orElseThrow();
        }

        boolean isCorner(final int light) {
            return neighbours(light).size() == CORNER_LIGHT_CONNECTIONS;
        }

        boolean isOnBorder(final int light) {
            return neighbours(light).size() < INNER_LIGHT_CONNECTIONS;
        }
    }

    private record LightGrid(Map<Point, Integer> lights) {
        int middle() {
            final var center = maxOf(lights.keySet(), Point::x) / 2;
            return lights.get(new Point(center, center));
        }

        Map<Integer, Point> positions() {
            return lights.entrySet()
                    .stream()
                    .collect(toMap(Map.Entry::getValue, Map.Entry::getKey));
        }
    }

    private static Point locate(final LightGrid grid) {
        final var positions = grid.positions();
        final var correctPlacement = ORIENTATIONS.stream()
                .map(orientation -> placement(positions, orientation))
                .filter(placement -> ANCHORS.stream()
                        .allMatch(anchor -> isAt(placement, anchor)))
                .findFirst()
                .orElseThrow();

        return correctPlacement.apply(TARGET_LIGHT);
    }

    private static IntFunction<Point> placement(final Map<Integer, Point> positions, final Orientation orientation) {
        final var reference = ANCHORS.getFirst();
        final var orientedReference = orientation.apply(positions.get(reference.light()));
        final var shift = reference.position().sub(orientedReference);
        return light -> orientation.apply(positions.get(light)).add(shift);
    }

    private static boolean isAt(final IntFunction<Point> placement, final Anchor anchor) {
        return placement.apply(anchor.light()).equals(anchor.position());
    }

    private static LightGrid layOutGrid(final Connections connections) {
        final var lights = new HashMap<Point, Integer>();
        final var firstRow = firstRow(connections);
        final var side = firstRow.size();
        for (var x = 0; x < side; x++) {
            lights.put(new Point(x, 0), firstRow.get(x));
        }
        for (var y = 1; y < side; y++) {
            for (var x = 0; x < side; x++) {
                final var above = lights.get(new Point(x, y - 1));
                lights.put(new Point(x, y), unplacedNeighbour(connections.neighbours(above), lights.values()));
            }
        }
        return new LightGrid(lights);
    }

    private static List<Integer> firstRow(final Connections connections) {
        final var corner = connections.anyCorner();
        final var row = new ArrayList<>(List.of(corner, connections.anyNeighbour(corner)));
        while (!connections.isCorner(row.getLast())) {
            final var previous = row.get(row.size() - 2);
            row.add(nextOnBorder(connections, row.getLast(), previous));
        }
        return row;
    }

    private static int nextOnBorder(final Connections connections, final int current, final int previous) {
        return connections.neighbours(current)
                .stream()
                .filter(light -> light != previous)
                .filter(connections::isOnBorder)
                .findFirst()
                .orElseThrow();
    }

    private static int unplacedNeighbour(final Set<Integer> neighbours, final Collection<Integer> placed) {
        final var unplaced = neighbours.stream()
                .filter(light -> !placed.contains(light))
                .toList();
        if (unplaced.size() != 1) {
            throw new IllegalStateException("expected exactly one unplaced neighbour, got " + unplaced);
        }
        return unplaced.getFirst();
    }

    private static Connections parseConnections(final List<String> input) {
        final var neighboursByLight = new HashMap<Integer, Set<Integer>>();
        for (final var line : input) {
            final var parts = line.split("-");
            final var light = Integer.parseInt(parts[0]);
            for (final var other : parts[1].split(",")) {
                connect(neighboursByLight, light, Integer.parseInt(other));
            }
        }
        return new Connections(neighboursByLight);
    }

    private static void connect(final Map<Integer, Set<Integer>> neighboursByLight, final int a, final int b) {
        neighboursByLight.computeIfAbsent(a, _ -> new HashSet<>()).add(b);
        neighboursByLight.computeIfAbsent(b, _ -> new HashSet<>()).add(a);
    }
}
