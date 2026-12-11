package cc.erbse.aoc2026.lib;

/**
 * Anything that can be used as a 2D point or step, so {@code point.add(Direction.UP)} and
 * {@code point.add(offset)} work alike.
 */
public interface Pointable {

    /**
     * This value as point.
     *
     * @return the coordinates or step components
     */
    Point toPoint();
}
