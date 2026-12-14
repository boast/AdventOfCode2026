package cc.erbse.aoc2026.days;

import cc.erbse.aoc2026.lib.Direction;
import cc.erbse.aoc2026.lib.Parse;
import cc.erbse.aoc2026.lib.Point;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

import static cc.erbse.aoc2026.lib.Direction.LEFT;
import static cc.erbse.aoc2026.lib.Direction.RIGHT;

/**
 * The expanded map is far too large to search, but it consists of few room types. Per room type it is enough to know
 * the fewest steps from any doorway on one side to any doorway on another side ("crossings", {@code [from][to]} by
 * {@link Direction#ordinal()}). A room is a grid of smaller parts with known crossings: crossing a part costs its
 * crossing steps, stepping through a doorway into the neighbouring part costs 1. That holds for tiles as well, with
 * floor crossed in 0 steps and walls not at all.
 */
public class Day12 extends DayBase {

    private static final int         EXPANSIONS  = 8;
    private static final long        UNREACHABLE = Long.MAX_VALUE / 2;
    private static final Direction[] SIDES       = Direction.values();

    static void main(final String[] ignoredArgs) {
        new Day12().execute();
    }

    @Override
    protected Object part1(final List<String> input) {
        final var rooms = parseRooms(input);
        var crossings = deploy(rooms, Room::tile, Map.of('.', new long[4][4], '#', unreachable()));
        // The initial map already is one recursive deployment of room T, hence one round more than expansions.
        for (var round = 0; round <= EXPANSIONS; round++) {
            crossings = deploy(rooms, Room::template, crossings);
        }
        return crossings.get('T')[LEFT.ordinal()][RIGHT.ordinal()];
    }

    @Override
    protected Object part2(final List<String> input) {
        return "Merry Christmas!";
    }

    private record Room(char name, List<String> template, List<String> tile) {
    }

    private record Door(Point part, Direction side) {
    }

    private static List<Room> parseRooms(final List<String> input) {
        final var blocks = Parse.blocks(input);
        return IntStream.iterate(0, i -> i < blocks.size(), i -> i + 3)
                .mapToObj(i -> new Room(blocks.get(i).getFirst().charAt(6), blocks.get(i + 1), blocks.get(i + 2)))
                .toList();
    }

    private static Map<Character, long[][]> deploy(
            final List<Room> rooms,
            final Function<Room, List<String>> layout,
            final Map<Character, long[][]> parts
    ) {
        return rooms.stream().collect(Collectors.toMap(Room::name, room -> crossings(layout.apply(room), parts)));
    }

    private static long[][] crossings(final List<String> layout, final Map<Character, long[][]> parts) {
        final var size = layout.size();
        final var crossings = new long[4][4];
        for (final var from : SIDES) {
            // Fewest steps to stand in each doorway. Start just outside, stepping in costs the 1 back.
            final var steps = new HashMap<Door, Long>();
            final var queue = new ArrayDeque<Door>();
            border(size, from).forEach(part -> {
                final var outside = new Door(part.add(from), from.opposite());
                steps.put(outside, -1L);
                queue.add(outside);
            });
            while (!queue.isEmpty()) {
                final var door = queue.poll();
                final var part = door.part().add(door.side());
                if (!inside(size, part)) {
                    continue;
                }
                final var crossing = parts.get(layout.get((int) part.y()).charAt((int) part.x()));
                for (final var exit : SIDES) {
                    final var cost = crossing[door.side().opposite().ordinal()][exit.ordinal()];
                    final var next = new Door(part, exit);
                    final var total = steps.get(door) + 1 + cost;
                    if (cost != UNREACHABLE && total < steps.getOrDefault(next, UNREACHABLE)) {
                        steps.put(next, total);
                        queue.add(next);
                    }
                }
            }
            for (final var to : SIDES) {
                crossings[from.ordinal()][to.ordinal()] = border(size, to)
                        .mapToLong(part -> steps.getOrDefault(new Door(part, to), UNREACHABLE))
                        .min()
                        .orElseThrow();
            }
        }
        return crossings;
    }

    private static long[][] unreachable() {
        final var crossings = new long[4][4];
        Arrays.stream(crossings).forEach(row -> Arrays.fill(row, UNREACHABLE));
        return crossings;
    }

    private static Stream<Point> border(final int size, final Direction side) {
        return LongStream.range(0, size)
                .boxed()
                .flatMap(y -> LongStream.range(0, size).mapToObj(x -> new Point(x, y)))
                .filter(part -> !inside(size, part.add(side)));
    }

    private static boolean inside(final int size, final Point part) {
        return 0 <= part.x() && part.x() < size && 0 <= part.y() && part.y() < size;
    }
}
