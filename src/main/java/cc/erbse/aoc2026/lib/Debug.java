package cc.erbse.aoc2026.lib;

import java.util.Set;

/**
 * Console output helpers for looking at intermediate states while solving.
 */
public class Debug {
    private Debug() {
    }

    /**
     * Prints the points as {@code '#'} on {@code '.'}, cropped to their bounding box.
     * <pre>{@code
     * Debug.printMap(robots);   // spot the christmas tree
     * }</pre>
     *
     * @param points points to draw
     */
    public static void printMap(final Set<Point> points) {
        printMap(points, Grid.WALL);
    }

    /**
     * Prints the points with a custom symbol on {@code '.'}.
     *
     * @param points points to draw
     * @param onChar symbol for a point
     */
    public static void printMap(final Set<Point> points, final char onChar) {
        printMap(points, Set.of(), onChar);
    }

    /**
     * Prints the points and highlights markers with {@code 'x'}.
     * <pre>{@code
     * Debug.printMap(walls, visited, '#');   // where did the guard walk?
     * }</pre>
     *
     * @param points  points to draw, they define the visible area
     * @param markers points to highlight, drawn over {@code points}
     * @param onChar  symbol for a point
     */
    public static void printMap(final Set<Point> points, final Set<Point> markers, final char onChar) {
        printMap(points, markers, onChar, '.', 'x');
    }

    /**
     * Prints the points with all symbols chosen freely. An empty set prints an empty line.
     *
     * @param points     points to draw, they define the visible area
     * @param markers    points to highlight, drawn over {@code points}
     * @param onChar     symbol for a point
     * @param offChar    symbol for an empty cell
     * @param markerChar symbol for a marker
     */
    public static void printMap(
            final Set<Point> points,
            final Set<Point> markers,
            final char onChar,
            final char offChar,
            final char markerChar
    ) {
        if (points.isEmpty()) {
            System.out.println();
            return;
        }
        final var box = BoundingBox.of(points);

        final var sb = new StringBuilder();
        for (var y = box.min().y(); y <= box.max().y(); y++) {
            for (var x = box.min().x(); x <= box.max().x(); x++) {
                final var p = new Point(x, y);
                if (markers.contains(p)) {
                    sb.append(markerChar);
                } else if (points.contains(p)) {
                    sb.append(onChar);
                } else {
                    sb.append(offChar);
                }
            }
            sb.append('\n');
        }

        System.out.println(sb);
    }
}
