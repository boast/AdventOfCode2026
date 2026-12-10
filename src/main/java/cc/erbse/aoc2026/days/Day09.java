package cc.erbse.aoc2026.days;

import cc.erbse.aoc2026.lib.Direction;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public class Day09 extends DayBase {

    private static final String SHAPES      = "|-F7LJ#";
    private static final long[] PRINT_TIMES = {2, 3, 5, 7, 11, 13};

    private static final int OBSTRUCTION    = shapes("#");
    private static final int DAMAGED        = shapes("|-F7LJ");
    private static final int CONNECTS_UP    = shapes("|LJ");
    private static final int CONNECTS_DOWN  = shapes("|F7");
    private static final int CONNECTS_LEFT  = shapes("-7J");
    private static final int CONNECTS_RIGHT = shapes("-FL");

    public Day09() {
        super("09");
    }

    static void main(final String[] ignoredArgs) {
        new Day09().execute();
    }

    @Override
    protected Object part1(final List<String> input) {
        final var board = Board.parse(input);
        board.deduce(board.traceTiles());
        return board.printTime();
    }

    @Override
    protected Object part2(final List<String> input) {
        final var board = Board.parse(input);
        board.deduce(board.traceTiles());
        return board.solve().orElseThrow().printTime();
    }

    private static int shapes(final String symbols) {
        var mask = 0;
        for (final var symbol : symbols.toCharArray()) {
            mask |= 1 << SHAPES.indexOf(symbol);
        }
        return mask;
    }

    private static int connecting(final Direction direction) {
        return switch (direction) {
            case UP -> CONNECTS_UP;
            case DOWN -> CONNECTS_DOWN;
            case LEFT -> CONNECTS_LEFT;
            case RIGHT -> CONNECTS_RIGHT;
        };
    }

    private static boolean connects(final int shapes, final Direction direction) {
        return (shapes & connecting(direction)) != 0;
    }

    private record Board(int width, int[] tiles) {

        static Board parse(final List<String> lines) {
            final var width  = lines.getFirst().length() + 2;
            final var border = "#".repeat(width);
            final var rows   = new ArrayList<String>();
            rows.add(border);
            lines.forEach(line -> rows.add("#" + line + "#"));
            rows.add(border);
            final var tiles = String.join("", rows).chars()
                    .map(tile -> tile == '.' ? DAMAGED : shapes(Character.toString(tile)))
                    .toArray();
            return new Board(width, tiles);
        }

        List<Integer> traceTiles() {
            return IntStream.range(0, tiles.length)
                    .filter(this::isTrace)
                    .boxed()
                    .toList();
        }

        boolean deduce(final Collection<Integer> changed) {
            final var pending = new ArrayDeque<>(changed);
            while (!pending.isEmpty()) {
                final int tile    = pending.poll();
                final var fitting = fittingShapes(tile);
                if (fitting == 0) {
                    return false;
                }
                if (fitting != tiles[tile]) {
                    tiles[tile] = fitting;
                    pending.addAll(neighbours(tile));
                }
            }
            return true;
        }

        Optional<Board> solve() {
            final var undecided = IntStream.range(0, tiles.length)
                    .filter(tile -> !isDecided(tile))
                    .findFirst();
            if (undecided.isEmpty()) {
                return Optional.of(this);
            }
            final var tile = undecided.getAsInt();
            for (final var shape : singleShapes(tiles[tile])) {
                final var guess = new Board(width, tiles.clone());
                guess.tiles[tile] = shape;
                if (guess.deduce(guess.neighbours(tile)) && !guess.hasSmallLoop()) {
                    final var solution = guess.solve();
                    if (solution.isPresent()) {
                        return solution;
                    }
                }
            }
            return Optional.empty();
        }

        long printTime() {
            return IntStream.range(0, tiles.length)
                    .filter(tile -> isTrace(tile) && isDecided(tile))
                    .mapToLong(tile -> PRINT_TIMES[Integer.numberOfTrailingZeros(tiles[tile])] * positionFactor(tile))
                    .sum();
        }

        private int fittingShapes(final int tile) {
            var fitting = 0;
            for (var shape = 1; shape <= tiles[tile]; shape <<= 1) {
                if ((tiles[tile] & shape) != 0 && fits(tile, shape)) {
                    fitting |= shape;
                }
            }
            return fitting;
        }

        private boolean fits(final int tile, final int shape) {
            for (final var direction : Direction.values()) {
                final var neighbour  = tiles[step(tile, direction)];
                final var linking    = neighbour & connecting(direction.opposite());
                final var notLinking = neighbour & ~linking;
                final var allowed    = connects(shape, direction) ? linking : notLinking;
                if (allowed == 0) {
                    return false;
                }
            }
            return true;
        }

        private static List<Integer> singleShapes(final int shapes) {
            final var single = new ArrayList<Integer>();
            for (var bit = 1; bit <= shapes; bit <<= 1) {
                if ((shapes & bit) != 0) {
                    single.add(bit);
                }
            }
            return single;
        }

        private boolean hasSmallLoop() {
            final var traceCount = IntStream.range(0, tiles.length).filter(this::isTrace).count();
            final var visited    = new boolean[tiles.length];
            for (var start = 0; start < tiles.length; start++) {
                if (isTrace(start) && isDecided(start) && !visited[start]) {
                    final var length = loopLength(start, visited);
                    if (length > 0 && length < traceCount) {
                        return true;
                    }
                }
            }
            return false;
        }

        private int loopLength(final int start, final boolean[] visited) {
            visited[start] = true;
            var direction = exit(start, null);
            var tile      = step(start, direction);
            var length    = 1;
            while (tile != start) {
                if (visited[tile] || !isDecided(tile)) {
                    return 0;
                }
                visited[tile] = true;
                direction = exit(tile, direction.opposite());
                tile = step(tile, direction);
                length++;
            }
            return length;
        }

        private Direction exit(final int tile, final Direction entry) {
            for (final var direction : Direction.values()) {
                if (direction != entry && connects(tiles[tile], direction)) {
                    return direction;
                }
            }
            throw new IllegalStateException();
        }

        private List<Integer> neighbours(final int tile) {
            final var neighbours = new ArrayList<Integer>();
            for (final var direction : Direction.values()) {
                final var neighbour = step(tile, direction);
                if (isTrace(neighbour)) {
                    neighbours.add(neighbour);
                }
            }
            return neighbours;
        }

        private boolean isTrace(final int tile) {
            return tiles[tile] != OBSTRUCTION;
        }

        private boolean isDecided(final int tile) {
            return Integer.bitCount(tiles[tile]) == 1;
        }

        private int step(final int tile, final Direction direction) {
            return tile + switch (direction) {
                case UP -> -width;
                case DOWN -> width;
                case LEFT -> -1;
                case RIGHT -> 1;
            };
        }

        private long positionFactor(final int tile) {
            final var x = tile % width - 1;
            final var y = tile / width - 1;
            return 1 + y + 1000L * x;
        }
    }
}
