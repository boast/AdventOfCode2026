package cc.erbse.aoc2026.lib;

public record Offset(long dx, long dy) implements Pointable {

    public Offset perpendicular() {
        return new Offset(-dy, dx);
    }

    public boolean isAxisAligned() {
        return dx == 0 || dy == 0;
    }

    @Override
    public Point toPoint() {
        return new Point(dx, dy);
    }
}
