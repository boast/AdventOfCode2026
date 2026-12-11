package cc.erbse.aoc2026.lib;

import java.util.Collection;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/**
 * Axis aligned rectangle, both corners included.
 *
 * @param min top left corner (smallest x and y)
 * @param max bottom right corner (largest x and y)
 */
public record BoundingBox(Point min, Point max) {

    /**
     * Smallest box containing all points.
     * <p>
     * Use when: printing or iterating a sparse set of points, or checking whether something left the known area.
     * <pre>{@code
     * var box = BoundingBox.of(elves);
     * box.width() * box.height() - elves.size();   // empty ground tiles
     * }</pre>
     *
     * @param pointables non-empty points
     * @return the bounding box
     * @throws java.util.NoSuchElementException if {@code pointables} is empty
     */
    public static BoundingBox of(final Collection<? extends Pointable> pointables) {
        final var points = pointables.stream()
                .map(Pointable::toPoint)
                .toList();
        return new BoundingBox(
                new Point(CollectionUtils.minOf(points, Point::x), CollectionUtils.minOf(points, Point::y)),
                new Point(CollectionUtils.maxOf(points, Point::x), CollectionUtils.maxOf(points, Point::y))
        );
    }

    /**
     * Whether the point lies inside the box or on its border.
     * <pre>{@code
     * while (bounds.contains(guard.point())) { guard = guard.move(); }
     * }</pre>
     *
     * @param pointable point to check
     * @return {@code true} if it is inside
     */
    public boolean contains(final Pointable pointable) {
        final var point = pointable.toPoint();
        return point.x() >= min.x() && point.x() <= max.x() && point.y() >= min.y() && point.y() <= max.y();
    }

    /**
     * Number of columns.
     *
     * @return {@code max.x - min.x + 1}
     */
    public long width() {
        return max.x() - min.x() + 1;
    }

    /**
     * Number of rows.
     *
     * @return {@code max.y - min.y + 1}
     */
    public long height() {
        return max.y() - min.y() + 1;
    }

    /**
     * Every point of the box, row by row from top left to bottom right.
     *
     * @return all points of the box
     */
    public Stream<Point> points() {
        return LongStream.rangeClosed(min.y(), max.y())
                .boxed()
                .flatMap(y -> LongStream.rangeClosed(min.x(), max.x())
                        .mapToObj(x -> new Point(x, y)));
    }
}
