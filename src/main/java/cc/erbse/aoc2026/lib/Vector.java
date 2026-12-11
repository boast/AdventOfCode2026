package cc.erbse.aoc2026.lib;

/**
 * A position together with a facing, e.g. a guard, a beam or a reindeer.
 * <p>
 * Use when: the state of a walker is position plus direction. As a record it works directly as node in
 * {@link Graphs} or as key in a visited set (loop detection).
 * <pre>{@code
 * var seen  = new HashSet<Vector>();
 * var guard = new Vector(start, Direction.UP);
 * while (seen.add(guard)) {
 *     guard = walls.contains(guard.move().point()) ? guard.turnRight90() : guard.move();
 * }
 * }</pre>
 *
 * @param point     current position
 * @param direction current facing
 */
public record Vector(Point point, Direction direction) {

    /**
     * One step forward.
     *
     * @return the vector moved by one step in its direction
     */
    public Vector move() {
        return move(1);
    }

    /**
     * Several steps forward.
     *
     * @param magnitude number of steps, negative moves backwards
     * @return the moved vector, facing unchanged
     */
    public Vector move(final long magnitude) {
        return new Vector(point.add(direction, magnitude), direction);
    }

    /**
     * Turns clockwise on the spot.
     *
     * @return the vector facing 90 degrees clockwise
     */
    public Vector turnRight90() {
        return new Vector(point, direction.turnRight90());
    }

    /**
     * Turns counterclockwise on the spot.
     *
     * @return the vector facing 90 degrees counterclockwise
     */
    public Vector turnLeft90() {
        return new Vector(point, direction.turnLeft90());
    }

    /**
     * Turns around on the spot.
     *
     * @return the vector facing the opposite direction
     */
    public Vector opposite() {
        return new Vector(point, direction.opposite());
    }
}
