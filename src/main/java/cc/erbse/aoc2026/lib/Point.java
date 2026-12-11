package cc.erbse.aoc2026.lib;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static java.lang.Math.*;

/**
 * Immutable 2D integer point in screen coordinates: {@code x} grows to the right, {@code y} grows downwards (as
 * lines in the input do). All arithmetic throws {@link ArithmeticException} on overflow instead of wrapping.
 * Accepts every {@link Pointable} ({@link Direction}, {@link Offset}, ...) where a point is expected.
 *
 * @param x column
 * @param y row
 */
public record Point(long x, long y) implements Pointable {

    public static final Point ORIGIN     = new Point(0, 0);
    public static final Point UP         = new Point(0, -1);
    public static final Point DOWN       = new Point(0, 1);
    public static final Point LEFT       = new Point(-1, 0);
    public static final Point RIGHT      = new Point(1, 0);
    public static final Point UP_LEFT    = new Point(-1, -1);
    public static final Point UP_RIGHT   = new Point(1, -1);
    public static final Point DOWN_LEFT  = new Point(-1, 1);
    public static final Point DOWN_RIGHT = new Point(1, 1);

    /**
     * Parses {@code "x,y"}, spaces around the numbers are ignored.
     * <pre>{@code
     * Point.parse("7, -3");   // Point[x=7, y=-3]
     * }</pre>
     *
     * @param text coordinates separated by a comma
     * @return the point
     */
    public static Point parse(final String text) {
        final var parts = text.split(",");
        return new Point(Long.parseLong(parts[0].trim()), Long.parseLong(parts[1].trim()));
    }

    @Override
    public Point toPoint() {
        return this;
    }

    /**
     * Moves by one step of the given direction or offset.
     * <pre>{@code
     * position.add(Direction.UP);
     * }</pre>
     *
     * @param pointable step to add
     * @return the moved point
     */
    public Point add(final Pointable pointable) {
        final var other = pointable.toPoint();
        return new Point(addExact(x, other.x), addExact(y, other.y));
    }

    /**
     * Moves {@code magnitude} steps at once.
     * <pre>{@code
     * position.add(Direction.of('R'), 6);
     * }</pre>
     *
     * @param pointable step to add
     * @param magnitude number of steps, negative moves backwards
     * @return the moved point
     */
    public Point add(final Pointable pointable, final long magnitude) {
        final var other = pointable.toPoint();
        return add(other.mul(magnitude));
    }

    /**
     * Component-wise subtraction.
     *
     * @param pointable point to subtract
     * @return {@code this - other}
     */
    public Point sub(final Pointable pointable) {
        final var other = pointable.toPoint();
        return new Point(subtractExact(x, other.x), subtractExact(y, other.y));
    }

    /**
     * Step needed to get from this point to {@code other}.
     * <pre>{@code
     * var edge = p.offsetTo(q);
     * p.add(edge.perpendicular());
     * }</pre>
     *
     * @param other target point
     * @return {@code other - this} as offset
     */
    public Offset offsetTo(final Point other) {
        return new Offset(subtractExact(other.x, x), subtractExact(other.y, y));
    }

    /**
     * Scales both coordinates.
     *
     * @param factor scale factor
     * @return the scaled point
     */
    public Point mul(final long factor) {
        return new Point(multiplyExact(x, factor), multiplyExact(y, factor));
    }

    /**
     * Wraps the point into {@code [0, width) x [0, height)}, also for negative coordinates.
     * <p>
     * Use when: robots teleport to the other side of a fixed size area.
     * <p>
     * Why {@code floorMod} and not {@code %}: Java's {@code %} keeps the sign of the dividend, so {@code -1 % 5} is
     * {@code -1}, outside the grid. {@code floorMod(-1, 5)} is {@code 4}, the cell you actually wrap to.
     * <pre>{@code
     * position.add(velocity, 100).mod(new Point(101, 103));
     * }</pre>
     *
     * @param pointable size of the area as {@code (width, height)}
     * @return the wrapped point
     */
    public Point mod(final Pointable pointable) {
        final var other = pointable.toPoint();
        return new Point(floorMod(x, other.x), floorMod(y, other.y));
    }

    /**
     * Mirrors the point at the origin.
     *
     * @return {@code (-x, -y)}
     */
    public Point negate() {
        return mul(-1);
    }

    /**
     * Moves horizontally.
     *
     * @param dx columns to move, negative moves left
     * @return the moved point
     */
    public Point moveX(final long dx) {
        return new Point(addExact(x, dx), y);
    }

    /**
     * Moves vertically.
     *
     * @param dy rows to move, negative moves up
     * @return the moved point
     */
    public Point moveY(final long dy) {
        return new Point(x, addExact(y, dy));
    }

    /**
     * The four orthogonal neighbors in the order up, right, down, left.
     * <pre>{@code
     * p.neighbors().stream().filter(n -> !walls.contains(n)).toList();
     * }</pre>
     *
     * @return the four neighbors
     */
    public List<Point> neighbors() {
        return Arrays.stream(Direction.values())
                .map(this::add)
                .toList();
    }

    /**
     * The eight neighbors including diagonals, clockwise starting with up.
     * <pre>{@code
     * p.neighborsWithDiagonals().stream().filter(rolls::contains).count() < 4;
     * }</pre>
     *
     * @return the eight neighbors
     */
    public List<Point> neighborsWithDiagonals() {
        return Arrays.stream(DirectionWithDiagonal.values())
                .map(this::add)
                .toList();
    }

    /**
     * Steps needed when moving only orthogonally, {@code |dx| + |dy|}.
     *
     * @param otherPointable other point
     * @return the manhattan distance
     */
    public long manhattanDistance(final Pointable otherPointable) {
        final var other = otherPointable.toPoint();
        return addExact(abs(subtractExact(x, other.x)), abs(subtractExact(y, other.y)));
    }

    /**
     * Steps needed when diagonal moves are allowed (king moves), {@code max(|dx|, |dy|)}.
     *
     * @param otherPointable other point
     * @return the chebyshev distance
     */
    public long chebyshevDistance(final Pointable otherPointable) {
        final var other = otherPointable.toPoint();
        return max(abs(subtractExact(x, other.x)), abs(subtractExact(y, other.y)));
    }

    /**
     * Number of cells in the rectangle spanned by both points as opposite corners, borders included.
     * <pre>{@code
     * new Point(2, 5).area(new Point(11, 1));   // 10 * 5 = 50
     * }</pre>
     *
     * @param otherPointable opposite corner
     * @return cell count of the rectangle
     */
    public long area(final Pointable otherPointable) {
        final var other  = otherPointable.toPoint();
        final var width  = abs(subtractExact(x, other.x)) + 1;
        final var height = abs(subtractExact(y, other.y)) + 1;
        return multiplyExact(width, height);
    }

    /**
     * Every cell on the straight line to {@code other}, both ends included. Only horizontal, vertical and exact 45
     * degree diagonal lines are supported.
     * <pre>{@code
     * corner.lineTo(nextCorner).forEach(walls::add);
     * }</pre>
     *
     * @param otherPointable end of the line
     * @return cells from this point to {@code other}
     */
    public Stream<Point> lineTo(final Pointable otherPointable) {
        final var other = otherPointable.toPoint();
        final var step  = new Point(Long.signum(other.x - x), Long.signum(other.y - y));
        return Stream.concat(Stream.iterate(this, p -> !p.equals(other), p -> p.add(step)), Stream.of(other));
    }

    /**
     * The four corners of the rectangle spanned by both points.
     *
     * @param otherPointable opposite corner
     * @return corners (min x, min y), (min x, max y), (max x, min y), (max x, max y)
     */
    public Stream<Point> rectangleCorners(final Pointable otherPointable) {
        final var other = otherPointable.toPoint();
        final var minX  = min(x, other.x);
        final var maxX  = max(x, other.x);
        final var minY  = min(y, other.y);
        final var maxY  = max(y, other.y);
        return Stream.of(new Point(minX, minY), new Point(minX, maxY), new Point(maxX, minY), new Point(maxX, maxY));
    }

    /**
     * 2D cross product {@code x1 * y2 - y1 * x2}, both points seen as vectors from the origin. The sign tells on
     * which side {@code other} lies (zero: same line), the absolute value is twice the triangle area.
     * <p>
     * Use when: segment intersection tests or polygon areas ({@link Polygon}).
     * <p>
     * Why it works: {@code |a| * |b| * sin(angle)} equals {@code x1 * y2 - y1 * x2}, which is the area of the
     * parallelogram spanned by both vectors. {@code sin} is positive for one turning direction and negative for the
     * other, which gives the side; on a common line the angle is {@code 0} and so is the product.
     *
     * @param otherPointable second vector
     * @return the cross product
     */
    public long crossProduct(final Pointable otherPointable) {
        final var other = otherPointable.toPoint();
        return subtractExact(multiplyExact(x, other.y), multiplyExact(y, other.x));
    }
}
