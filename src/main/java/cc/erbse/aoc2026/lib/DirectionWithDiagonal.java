package cc.erbse.aoc2026.lib;

/**
 * The eight compass directions in screen coordinates, ordered clockwise starting with {@link #UP}.
 * <p>
 * Use when: diagonals count, e.g. searching a word in every direction of a letter grid.
 * <pre>{@code
 * for (var direction : DirectionWithDiagonal.values()) { matches(start, direction, "XMAS"); }
 * }</pre>
 */
@SuppressWarnings("DuplicatedCode")
public enum DirectionWithDiagonal implements Pointable {
    UP,
    UP_RIGHT,
    RIGHT,
    DOWN_RIGHT,
    DOWN,
    DOWN_LEFT,
    LEFT,
    UP_LEFT,
    ;

    /**
     * The reverse direction.
     *
     * @return direction turned by 180 degrees
     */
    public DirectionWithDiagonal opposite() {
        return switch (this) {
            case UP -> DOWN;
            case UP_RIGHT -> DOWN_LEFT;
            case RIGHT -> LEFT;
            case DOWN_RIGHT -> UP_LEFT;
            case DOWN -> UP;
            case DOWN_LEFT -> UP_RIGHT;
            case LEFT -> RIGHT;
            case UP_LEFT -> DOWN_RIGHT;
        };
    }

    /**
     * Turns clockwise by one eighth.
     *
     * @return direction turned by 45 degrees clockwise
     */
    public DirectionWithDiagonal turnRight45() {
        return switch (this) {
            case UP -> UP_RIGHT;
            case UP_RIGHT -> RIGHT;
            case RIGHT -> DOWN_RIGHT;
            case DOWN_RIGHT -> DOWN;
            case DOWN -> DOWN_LEFT;
            case DOWN_LEFT -> LEFT;
            case LEFT -> UP_LEFT;
            case UP_LEFT -> UP;
        };
    }

    /**
     * Turns counterclockwise by one eighth.
     *
     * @return direction turned by 45 degrees counterclockwise
     */
    public DirectionWithDiagonal turnLeft45() {
        return switch (this) {
            case UP -> UP_LEFT;
            case UP_LEFT -> LEFT;
            case LEFT -> DOWN_LEFT;
            case DOWN_LEFT -> DOWN;
            case DOWN -> DOWN_RIGHT;
            case DOWN_RIGHT -> RIGHT;
            case RIGHT -> UP_RIGHT;
            case UP_RIGHT -> UP;
        };
    }

    /**
     * Turns clockwise by a quarter.
     *
     * @return direction turned by 90 degrees clockwise
     */
    public DirectionWithDiagonal turnRight90() {
        return turnRight45().turnRight45();
    }

    /**
     * Turns counterclockwise by a quarter.
     *
     * @return direction turned by 90 degrees counterclockwise
     */
    public DirectionWithDiagonal turnLeft90() {
        return turnLeft45().turnLeft45();
    }

    @Override
    public Point toPoint() {
        return switch (this) {
            case UP -> Point.UP;
            case UP_RIGHT -> Point.UP_RIGHT;
            case RIGHT -> Point.RIGHT;
            case DOWN_RIGHT -> Point.DOWN_RIGHT;
            case DOWN -> Point.DOWN;
            case DOWN_LEFT -> Point.DOWN_LEFT;
            case LEFT -> Point.LEFT;
            case UP_LEFT -> Point.UP_LEFT;
        };
    }
}
