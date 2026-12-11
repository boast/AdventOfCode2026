package cc.erbse.aoc2026.lib;

import java.util.Arrays;
import java.util.List;

import static java.lang.Math.*;

/**
 * Immutable 3D integer point. All arithmetic throws {@link ArithmeticException} on overflow.
 *
 * @param x first coordinate
 * @param y second coordinate
 * @param z third coordinate
 */
public record Point3D(long x, long y, long z) implements Pointable3D {

    public static final Point3D ORIGIN = new Point3D(0, 0, 0);

    /**
     * Parses {@code "x,y,z"}, spaces around the numbers are ignored.
     * <pre>{@code
     * input.stream().map(Point3D::parse).toList();
     * }</pre>
     *
     * @param text coordinates separated by commas
     * @return the point
     */
    public static Point3D parse(final String text) {
        final var parts = text.split(",");
        return new Point3D(
                Long.parseLong(parts[0].trim()),
                Long.parseLong(parts[1].trim()),
                Long.parseLong(parts[2].trim())
        );
    }

    @Override
    public Point3D toPoint3D() {
        return this;
    }

    /**
     * Moves by one step of the given direction, or adds another point component-wise.
     * <pre>{@code
     * brick.add(Direction3D.NEGATIVE_Z);
     * }</pre>
     *
     * @param pointable step or point to add
     * @return {@code this + other}
     */
    public Point3D add(final Pointable3D pointable) {
        final var other = pointable.toPoint3D();
        return new Point3D(addExact(x, other.x), addExact(y, other.y), addExact(z, other.z));
    }

    /**
     * Moves {@code magnitude} steps at once.
     * <pre>{@code
     * hailstone.add(velocity, nanoseconds);
     * }</pre>
     *
     * @param pointable step to add
     * @param magnitude number of steps, negative moves backwards
     * @return the moved point
     */
    public Point3D add(final Pointable3D pointable, final long magnitude) {
        return add(pointable.toPoint3D().mul(magnitude));
    }

    /**
     * Component-wise subtraction.
     *
     * @param pointable point to subtract
     * @return {@code this - other}
     */
    public Point3D sub(final Pointable3D pointable) {
        final var other = pointable.toPoint3D();
        return new Point3D(subtractExact(x, other.x), subtractExact(y, other.y), subtractExact(z, other.z));
    }

    /**
     * Scales all coordinates.
     *
     * @param factor scale factor
     * @return the scaled point
     */
    public Point3D mul(final long factor) {
        return new Point3D(multiplyExact(x, factor), multiplyExact(y, factor), multiplyExact(z, factor));
    }

    /**
     * The six neighbors sharing a face with this cube.
     * <p>
     * Use when: counting exposed cube faces or flood filling the air around a droplet.
     * <pre>{@code
     * cubes.stream().flatMap(c -> c.neighbors().stream()).filter(n -> !cubes.contains(n)).count();
     * }</pre>
     *
     * @return the six face neighbors
     */
    public List<Point3D> neighbors() {
        return Arrays.stream(Direction3D.values())
                .map(this::add)
                .toList();
    }

    /**
     * Steps needed when moving along the axes only, {@code |dx| + |dy| + |dz|}.
     *
     * @param otherPointable other point
     * @return the manhattan distance
     */
    public long manhattanDistance(final Pointable3D otherPointable) {
        final var other = otherPointable.toPoint3D();
        final var delta = other.sub(this);
        return addExact(addExact(abs(delta.x), abs(delta.y)), abs(delta.z));
    }

    /**
     * Squared straight line distance, exact and without floating point.
     * <p>
     * Use when: sorting or comparing by distance, the order is the same as for {@link #distanceTo(Pointable3D)}.
     * <p>
     * Why it works: the square root only grows when its input grows, so comparing squared distances gives the same
     * order as comparing real distances, without the rounding of {@code double} that can make close distances tie.
     * <pre>{@code
     * pairs(boxes).sorted(comparingLong(p -> p.first().squaredDistanceTo(p.second())));
     * }</pre>
     *
     * @param otherPointable other point
     * @return {@code dx² + dy² + dz²}
     */
    public long squaredDistanceTo(final Pointable3D otherPointable) {
        final var other = otherPointable.toPoint3D();
        final var delta = other.sub(this);
        return addExact(addExact(multiplyExact(delta.x, delta.x), multiplyExact(delta.y, delta.y)),
                multiplyExact(delta.z, delta.z));
    }

    /**
     * Straight line (euclidean) distance.
     *
     * @param otherPointable other point
     * @return the distance
     */
    public double distanceTo(final Pointable3D otherPointable) {
        final var other = otherPointable.toPoint3D();
        final var dx = (double) other.x - x;
        final var dy = (double) other.y - y;
        final var dz = (double) other.z - z;
        return sqrt(dx * dx + dy * dy + dz * dz);
    }
}
