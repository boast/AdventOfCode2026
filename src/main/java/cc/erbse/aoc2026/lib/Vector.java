package cc.erbse.aoc2026.lib;

public record Vector(Point point, Direction direction) {
    
    public Vector apply() {
        return new Vector(point.add(direction), direction);
    }
    
    public Vector apply(final long magnitude) {
        return new Vector(point.add(direction, magnitude), direction);
    }
    
}
