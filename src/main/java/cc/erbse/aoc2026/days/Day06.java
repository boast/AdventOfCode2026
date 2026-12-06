package cc.erbse.aoc2026.days;

import cc.erbse.aoc2026.lib.Point;

import java.util.*;

import static cc.erbse.aoc2026.lib.Algorithms.distances;
import static java.util.stream.Collectors.toMap;

public class Day06 extends DayBase {

    private static final int TARGET_LIGHT = 2026;

    private static final List<Anchor> ANCHORS = List.of(
            new Anchor(1, new Point(47, 30)),
            new Anchor(2, new Point(29, 59)),
            new Anchor(3, new Point(56, 35))
    );

    public Day06() {
        super("06");
    }

    static void main(final String[] ignoredArgs) {
        new Day06().execute();
    }

    @Override
    protected Object part1(final List<String> input) {
        final var network = parseNetwork(input);
        final var distancesFromCorners = network.corners()
                .stream()
                .map(network::distancesFrom)
                .toList();

        return network.lights()
                .stream()
                .filter(light -> isEquidistant(light, distancesFromCorners))
                .findFirst()
                .orElseThrow();
    }

    @Override
    protected Object part2(final List<String> input) {
        final var network = parseNetwork(input);
        final var allPossibleLayouts = layouts(network);
        final var correctLayout = allPossibleLayouts.stream()
                .map(Day06::shiftOntoFirstAnchor)
                .filter(Day06::fitsAllAnchors)
                .findFirst()
                .orElseThrow();
        final var position = correctLayout.get(TARGET_LIGHT);

        return position.x() + "," + position.y();
    }

    private record Anchor(int light, Point position) {
    }

    private record Network(Map<Integer, Set<Integer>> neighboursByLight) {
        Set<Integer> lights() {
            return neighboursByLight.keySet();
        }

        List<Integer> corners() {
            return lights().stream()
                    .filter(light -> neighboursByLight.get(light).size() == 2)
                    .toList();
        }

        Map<Integer, Integer> distancesFrom(final int start) {
            return distances(start, neighboursByLight::get);
        }
    }

    private static boolean isEquidistant(final int light, final List<Map<Integer, Integer>> distancesFromCorners) {
        return distancesFromCorners.stream()
                .map(distances -> distances.get(light))
                .distinct()
                .count() == 1;
    }

    private static List<Map<Integer, Point>> layouts(final Network network) {
        final var distancesFromCorner = network.corners()
                .stream()
                .collect(toMap(corner -> corner, network::distancesFrom));
        final var edgeLength = distancesFromCorner.values()
                .stream()
                .flatMap(distances -> distancesFromCorner.keySet()
                        .stream()
                        .map(distances::get))
                .filter(distance -> distance > 0)
                .min(Integer::compare)
                .orElseThrow();

        final var layouts = new ArrayList<Map<Integer, Point>>();
        for (final var origin : distancesFromCorner.keySet()) {
            for (final var xAxisEnd : distancesFromCorner.keySet()) {
                if (distancesFromCorner.get(origin).get(xAxisEnd) == edgeLength) {
                    layouts.add(layout(distancesFromCorner.get(origin), distancesFromCorner.get(xAxisEnd), edgeLength));
                }
            }
        }
        return layouts;
    }

    private static Map<Integer, Point> layout(
            final Map<Integer, Integer> fromOrigin,
            final Map<Integer, Integer> fromXAxisEnd,
            final int edgeLength
    ) {
        return fromOrigin.keySet()
                .stream()
                .collect(toMap(light -> light,
                        light -> position(fromOrigin.get(light), fromXAxisEnd.get(light), edgeLength)));
    }

    private static Point position(final int stepsFromOrigin, final int stepsFromXAxisEnd, final int edgeLength) {
        final var x = (stepsFromOrigin - stepsFromXAxisEnd + edgeLength) / 2;
        final var y = (stepsFromOrigin + stepsFromXAxisEnd - edgeLength) / 2;
        return new Point(x, y);
    }

    private static Map<Integer, Point> shiftOntoFirstAnchor(final Map<Integer, Point> layout) {
        final var anchor = ANCHORS.getFirst();
        final var shift = anchor.position().sub(layout.get(anchor.light()));
        return layout.entrySet()
                .stream()
                .collect(toMap(Map.Entry::getKey, entry -> entry.getValue().add(shift)));
    }

    private static boolean fitsAllAnchors(final Map<Integer, Point> layout) {
        return ANCHORS.stream()
                .allMatch(anchor -> layout.get(anchor.light()).equals(anchor.position()));
    }

    private static Network parseNetwork(final List<String> input) {
        final var neighboursByLight = new HashMap<Integer, Set<Integer>>();
        for (final var line : input) {
            final var parts = line.split("-");
            final var light = Integer.parseInt(parts[0]);
            for (final var other : parts[1].split(",")) {
                connect(neighboursByLight, light, Integer.parseInt(other));
            }
        }
        return new Network(neighboursByLight);
    }

    private static void connect(final Map<Integer, Set<Integer>> neighboursByLight, final int a, final int b) {
        neighboursByLight.computeIfAbsent(a, _ -> new HashSet<>()).add(b);
        neighboursByLight.computeIfAbsent(b, _ -> new HashSet<>()).add(a);
    }
}
