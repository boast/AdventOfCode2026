package cc.erbse.aoc2026.lib;

/**
 * Anything that can be used as a 3D point or step, so {@code point.add(Direction3D.POSITIVE_Z)} and
 * {@code point.add(velocity)} work alike.
 */
public interface Pointable3D {

    /**
     * This value as 3D point.
     *
     * @return the coordinates or step components
     */
    Point3D toPoint3D();
}
