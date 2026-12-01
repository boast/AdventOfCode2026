package cc.erbse.aoc2026.lib;

import lombok.Getter;

@Getter
public enum Direction implements Pointable {
    UP('^'),
    RIGHT('>'),
    DOWN('v'),
    LEFT('<'),
    ;
    
    private final char symbol;
    
    Direction(final char symbol) {
        this.symbol = symbol;
    }
    
    public Direction opposite() {
        return switch (this) {
            case UP -> DOWN;
            case RIGHT -> LEFT;
            case DOWN -> UP;
            case LEFT -> RIGHT;
        };
    }
    
    public Direction turnRight90() {
        return switch (this) {
            case UP -> RIGHT;
            case RIGHT -> DOWN;
            case DOWN -> LEFT;
            case LEFT -> UP;
        };
    }
    
    public Direction turnLeft90() {
        return switch (this) {
            case UP -> LEFT;
            case RIGHT -> UP;
            case DOWN -> RIGHT;
            case LEFT -> DOWN;
        };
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
