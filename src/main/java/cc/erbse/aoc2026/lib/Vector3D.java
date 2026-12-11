package cc.erbse.aoc2026.lib;

/**
 * A 3D position together with a direction, the 3D counterpart of {@link Vector}.
 * <p>
 * Use when: the state of something moving in 3D is position plus direction, e.g. a falling brick or a beam in a
 * cube. As a record it works directly as node in {@link Graphs} or as key in a visited set.
 * <pre>{@code
 * var brick = new Vector3D(start, Direction3D.NEGATIVE_Z);
 * while (isFree(brick.move().point())) { brick = brick.move(); }
 * }</pre>
 *
 * @param point     current position
 * @param direction current direction
 */
public record Vector3D(Point3D point, Direction3D direction) {

    /**
     * One step forward.
     *
     * @return the vector moved by one step in its direction
     */
    public Vector3D move() {
        return move(1);
    }

    /**
     * Several steps forward.
     *
     * @param magnitude number of steps, negative moves backwards
     * @return the moved vector, direction unchanged
     */
    public Vector3D move(final long magnitude) {
        return new Vector3D(point.add(direction, magnitude), direction);
    }

    /**
     * Turns around on the spot.
     *
     * @return the vector facing the opposite direction
     */
    public Vector3D opposite() {
        return new Vector3D(point, direction.opposite());
    }
}
