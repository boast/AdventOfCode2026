package cc.erbse.aoc2026.lib;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Turns character grids (puzzle input lines) into points. {@code x} is the column, {@code y} the line, both start at
 * {@code 0} in the top left corner, so {@link Point#DOWN} increases {@code y}.
 */
public class Grid {

    public static final char WALL = '#';

    private Grid() {
    }

    /**
     * All positions of {@link #WALL} ({@code '#'}).
     * <pre>{@code
     * var walls = Grid.parse(input);
     * }</pre>
     *
     * @param lines grid lines
     * @return positions of all walls
     */
    public static Set<Point> parse(final List<String> lines) {
        return parse(lines, WALL);
    }

    /**
     * All positions of one symbol.
     * <p>
     * Use when: the grid is sparse or only some symbols matter, e.g. walls, rolls of paper, antennas of one frequency.
     * <pre>{@code
     * var rocks = Grid.parse(input, 'O');
     * }</pre>
     *
     * @param lines  grid lines
     * @param symbol character to look for
     * @return positions of all occurrences
     */
    public static Set<Point> parse(final List<String> lines, final char symbol) {
        return cellStream(lines)
                .filter(cell -> cell.getValue() == symbol)
                .map(Map.Entry::getKey)
                .collect(Collectors.toUnmodifiableSet());
    }

    /**
     * Position of a symbol that occurs exactly once.
     * <pre>{@code
     * var start = Grid.find(input, 'S');
     * }</pre>
     *
     * @param lines  grid lines
     * @param symbol unique character
     * @return its position
     * @throws java.util.NoSuchElementException if the symbol is missing or occurs several times
     */
    public static Point find(final List<String> lines, final char symbol) {
        return CollectionUtils.single(parse(lines, symbol));
    }

    /**
     * Every cell with its character.
     * <p>
     * Use when: many different symbols matter, or {@code cells.containsKey(p)} should act as bounds check.
     * <pre>{@code
     * var cells = Grid.cells(input);
     * cells.getOrDefault(p.add(UP), '.');
     * }</pre>
     *
     * @param lines grid lines
     * @return character per position
     */
    public static Map<Point, Character> cells(final List<String> lines) {
        return cells(lines, Function.identity());
    }

    /**
     * Every cell, converted by {@code mapper}.
     * <pre>{@code
     * var heights = Grid.cells(input, Character::getNumericValue);
     * var tiles   = Grid.cells(input, Tile::of);
     * }</pre>
     *
     * @param lines  grid lines
     * @param mapper converts a character to the wanted cell value
     * @param <T>    cell value type
     * @return converted value per position
     */
    public static <T> Map<Point, T> cells(final List<String> lines, final Function<Character, T> mapper) {
        return cellStream(lines)
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, cell -> mapper.apply(cell.getValue())));
    }

    /**
     * Rectangle covering the whole grid, from {@link Point#ORIGIN} to the last column of the longest line.
     * <p>
     * Use when: points are stored sparse ({@link #parse}) and moves must not leave the grid.
     * <pre>{@code
     * var bounds = Grid.bounds(input);
     * while (bounds.contains(guard)) { ... }
     * }</pre>
     *
     * @param lines grid lines
     * @return bounds of the grid
     */
    public static BoundingBox bounds(final List<String> lines) {
        final var width = CollectionUtils.maxOf(lines, String::length);
        return new BoundingBox(Point.ORIGIN, new Point(width - 1, lines.size() - 1));
    }

    /**
     * Swaps rows and columns: column {@code x} becomes line {@code x}. Short lines are padded with spaces.
     * <p>
     * Use when: logic written for rows should run on columns (mirror lines, column-wise number blocks).
     * <pre>{@code
     * Grid.transpose(List.of("abc", "def"));   // ["ad", "be", "cf"]
     * }</pre>
     *
     * @param lines grid lines
     * @return transposed lines
     */
    public static List<String> transpose(final List<String> lines) {
        final var width = CollectionUtils.maxOf(lines, String::length);
        return IntStream.range(0, width)
                .mapToObj(x -> lines.stream()
                        .map(line -> x < line.length() ? line.charAt(x) : ' ')
                        .map(String::valueOf)
                        .collect(Collectors.joining()))
                .toList();
    }

    /**
     * Rotates the grid by 90 degrees clockwise.
     * <p>
     * Use when: one "tilt left" implementation should also tilt up, right and down.
     * <p>
     * Why it works: after a clockwise turn the first column, read bottom to top, becomes the first line. Reversing the
     * lines puts the bottom line on top, and transposing then reads each column from top (formerly bottom) down.
     * <pre>{@code
     * Grid.rotateClockwise(List.of("abc", "def"));   // ["da", "eb", "fc"]
     * }</pre>
     *
     * @param lines grid lines
     * @return rotated lines
     */
    public static List<String> rotateClockwise(final List<String> lines) {
        return transpose(lines.reversed());
    }

    /**
     * Rotates the grid by 90 degrees counterclockwise, undoes {@link #rotateClockwise(List)}.
     * <pre>{@code
     * Grid.rotateCounterClockwise(List.of("abc", "def"));   // ["cf", "be", "ad"]
     * }</pre>
     *
     * @param lines grid lines
     * @return rotated lines
     */
    public static List<String> rotateCounterClockwise(final List<String> lines) {
        return transpose(lines).reversed();
    }

    private static Stream<Map.Entry<Point, Character>> cellStream(final List<String> lines) {
        return IntStream.range(0, lines.size())
                .boxed()
                .flatMap(y -> IntStream.range(0, lines.get(y).length())
                        .mapToObj(x -> Map.entry(new Point(x, y), lines.get(y).charAt(x))));
    }
}
