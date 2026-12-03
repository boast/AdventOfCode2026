package cc.erbse.aoc2026.lib;

import java.util.List;
import java.util.stream.Stream;

import static java.lang.Math.*;

public record Point(long x, long y) implements Pointable {
    
    public static Point ORIGIN     = new Point(0, 0);
    public static Point UP         = new Point(0, -1);
    public static Point DOWN       = new Point(0, 1);
    public static Point LEFT       = new Point(-1, 0);
    public static Point RIGHT      = new Point(1, 0);
    public static Point UP_LEFT    = new Point(-1, -1);
    public static Point UP_RIGHT   = new Point(1, -1);
    public static Point DOWN_LEFT  = new Point(-1, 1);
    public static Point DOWN_RIGHT = new Point(1, 1);
    
    @Override
    public Point toPoint() {
        return this;
    }
    
    public Point add(final Pointable pointable) {
        final var other = pointable.toPoint();
        return new Point(addExact(x, other.x), addExact(y, other.y));
    }
    
    public Point add(final Pointable pointable, final long magnitude) {
        final var other = pointable.toPoint();
        return new Point(
                addExact(x, multiplyExact(other.x, magnitude)),
                         addExact(y, multiplyExact(other.y, magnitude))
        );
    }
    
    public Point sub(final Pointable pointable) {
        final var other = pointable.toPoint();
        return new Point(subtractExact(x, other.x), subtractExact(y, other.y));
    }

    public Offset offsetTo(final Point other) {
        return new Offset(subtractExact(other.x, x), subtractExact(other.y, y));
    }

    public Point mul(final long factor) {
        return new Point(multiplyExact(x, factor), multiplyExact(y, factor));
    }
    
    public Point mod(final Pointable pointable) {
        final var other = pointable.toPoint();
        return new Point(x % other.x, y % other.y);
    }
    
    public Point negate() {
        return mul(-1);
    }
    
    public Point moveX(final long dx) {
        return new Point(addExact(x, dx), y);
    }
    
    public Point moveY(final long dy) {
        return new Point(x, addExact(y, dy));
    }
    
    public List<Point> getAdjacent() {
        return List.of(add(UP), add(DOWN), add(LEFT), add(RIGHT));
    }
    
    public List<Point> getAdjacentWithDiagonals() {
        return List.of(
                add(UP),
                add(UP_RIGHT),
                add(RIGHT),
                add(DOWN_RIGHT),
                add(DOWN),
                add(DOWN_LEFT),
                add(LEFT),
                add(UP_LEFT)
        );
    }
    
    public long manhattanDistance(final Pointable otherPointable) {
        final var other = otherPointable.toPoint();
        return abs(subtractExact(x, other.x)) + abs(subtractExact(y, other.y));
    }
    
    public long area(final Pointable otherPointable) {
        final var other  = otherPointable.toPoint();
        final var width  = abs(subtractExact(x, other.x)) + 1;
        final var height = abs(subtractExact(y, other.y)) + 1;
        return multiplyExact(width, height);
    }
    
    public Stream<Point> lineTo(final Pointable otherPointable) {
        final var other = otherPointable.toPoint();
        final var dx    = (long) signum(other.x() - x);
        final var dy    = (long) signum(other.y() - y);
        final var dp    = new Point(dx, dy);
        
        return Stream.concat(Stream.iterate(this, p -> !p.equals(other), p -> p.add(dp)), Stream.of(other));
    }
    
    public Stream<Point> rectangle(final Pointable otherPointable) {
        final var other = otherPointable.toPoint();
        final var minX  = min(x, other.x);
        final var maxX  = max(x, other.x);
        final var minY  = min(y, other.y);
        final var maxY  = max(y, other.y);
        
        return Stream.of(new Point(minX, minY), new Point(minX, maxY), new Point(maxX, minY), new Point(maxX, maxY));
    }
    
    public long crossProduct(final Pointable otherPointable) {
        final var other = otherPointable.toPoint();
        return subtractExact(multiplyExact(x, other.y), multiplyExact(y, other.x));
    }
}
