package cc.erbse.aoc2026.lib;

/**
 * Difference between two points, i.e. a step or an edge, as opposed to a position.
 * <pre>{@code
 * var edge = p.offsetTo(q);
 * var side = edge.perpendicular();
 * squares.contains(p.add(side)) && squares.contains(q.add(side));
 * }</pre>
 *
 * @param dx change in columns
 * @param dy change in rows
 */
public record Offset(long dx, long dy) implements Pointable {

    /**
     * Parses {@code "dx,dy"}.
     *
     * @param text offset components separated by a comma
     * @return the offset
     */
    public static Offset parse(final String text) {
        final var point = Point.parse(text);
        return new Offset(point.x(), point.y());
    }

    /**
     * Same length, turned by 90 degrees (clockwise on screen).
     * <p>
     * Why it works: rotating by 90 degrees maps {@code (x, y)} to {@code (-y, x)} (rotation matrix with
     * {@code cos = 0, sin = 1}). Because {@code y} points down on screen, this turn appears clockwise:
     * {@code RIGHT (1, 0)} becomes {@code DOWN (0, 1)}.
     *
     * @return {@code (-dy, dx)}
     */
    public Offset perpendicular() {
        return new Offset(-dy, dx);
    }

    /**
     * Whether the offset is purely horizontal or vertical.
     *
     * @return {@code true} if {@code dx} or {@code dy} is {@code 0}
     */
    public boolean isAxisAligned() {
        return dx == 0 || dy == 0;
    }

    @Override
    public Point toPoint() {
        return new Point(dx, dy);
    }
}
