package cc.erbse.aoc2026.lib;

import lombok.Getter;

/**
 * The four orthogonal directions in screen coordinates ({@link #UP} decreases {@code y}), ordered clockwise.
 * Can be added to a {@link Point} directly.
 */
@Getter
public enum Direction implements Pointable {
    UP('^', 'U'),
    RIGHT('>', 'R'),
    DOWN('v', 'D'),
    LEFT('<', 'L'),
    ;

    private final char symbol;
    private final char letter;

    Direction(final char symbol, final char letter) {
        this.symbol = symbol;
        this.letter = letter;
    }

    /**
     * Direction for an arrow ({@code ^ > v <}) or a letter ({@code U R D L}).
     * <pre>{@code
     * moves.chars().mapToObj(c -> Direction.of((char) c));
     * Direction.of(line.charAt(0));   // "R 6" -> RIGHT
     * }</pre>
     *
     * @param symbolOrLetter arrow or letter
     * @return the direction
     * @throws IllegalArgumentException for any other character
     */
    public static Direction of(final char symbolOrLetter) {
        for (final var direction : values()) {
            if (direction.symbol == symbolOrLetter || direction.letter == symbolOrLetter) {
                return direction;
            }
        }
        throw new IllegalArgumentException("Unknown direction: " + symbolOrLetter);
    }

    /**
     * The reverse direction.
     *
     * @return direction turned by 180 degrees
     */
    public Direction opposite() {
        return switch (this) {
            case UP -> DOWN;
            case RIGHT -> LEFT;
            case DOWN -> UP;
            case LEFT -> RIGHT;
        };
    }

    /**
     * Turns clockwise.
     * <pre>{@code
     * if (walls.contains(next)) { facing = facing.turnRight90(); }
     * }</pre>
     *
     * @return direction turned by 90 degrees clockwise
     */
    public Direction turnRight90() {
        return switch (this) {
            case UP -> RIGHT;
            case RIGHT -> DOWN;
            case DOWN -> LEFT;
            case LEFT -> UP;
        };
    }

    /**
     * Turns counterclockwise.
     *
     * @return direction turned by 90 degrees counterclockwise
     */
    public Direction turnLeft90() {
        return switch (this) {
            case UP -> LEFT;
            case RIGHT -> UP;
            case DOWN -> RIGHT;
            case LEFT -> DOWN;
        };
    }

    /**
     * Whether the direction moves along a row.
     * <p>
     * Use when: splitters or mirrors act differently on horizontal and vertical beams.
     *
     * @return {@code true} for {@link #LEFT} and {@link #RIGHT}
     */
    public boolean isHorizontal() {
        return this == LEFT || this == RIGHT;
    }

    /**
     * Whether the direction moves along a column.
     *
     * @return {@code true} for {@link #UP} and {@link #DOWN}
     */
    public boolean isVertical() {
        return !isHorizontal();
    }

    @Override
    public Point toPoint() {
        return switch (this) {
            case UP -> Point.UP;
            case RIGHT -> Point.RIGHT;
            case DOWN -> Point.DOWN;
            case LEFT -> Point.LEFT;
        };
    }
}
