package cc.erbse.aoc2026.lib;

/**
 * The six directions along the axes, named after the axis and sign they move along (as for cube map faces), so no
 * assumption about which axis points "up" is baked in.
 * <p>
 * Use when: moving cubes or bricks in 3D, e.g. letting a brick fall with {@link #NEGATIVE_Z}, or checking all six
 * faces of a cube.
 * <pre>{@code
 * var below = brick.add(Direction3D.NEGATIVE_Z);
 * for (var direction : Direction3D.values()) { exposed += cubes.contains(cube.add(direction)) ? 0 : 1; }
 * }</pre>
 */
public enum Direction3D implements Pointable3D {
    POSITIVE_X,
    NEGATIVE_X,
    POSITIVE_Y,
    NEGATIVE_Y,
    POSITIVE_Z,
    NEGATIVE_Z,
    ;

    /**
     * The reverse direction on the same axis.
     *
     * @return direction turned by 180 degrees
     */
    public Direction3D opposite() {
        return switch (this) {
            case POSITIVE_X -> NEGATIVE_X;
            case NEGATIVE_X -> POSITIVE_X;
            case POSITIVE_Y -> NEGATIVE_Y;
            case NEGATIVE_Y -> POSITIVE_Y;
            case POSITIVE_Z -> NEGATIVE_Z;
            case NEGATIVE_Z -> POSITIVE_Z;
        };
    }

    @Override
    public Point3D toPoint3D() {
        return switch (this) {
            case POSITIVE_X -> new Point3D(1, 0, 0);
            case NEGATIVE_X -> new Point3D(-1, 0, 0);
            case POSITIVE_Y -> new Point3D(0, 1, 0);
            case NEGATIVE_Y -> new Point3D(0, -1, 0);
            case POSITIVE_Z -> new Point3D(0, 0, 1);
            case NEGATIVE_Z -> new Point3D(0, 0, -1);
        };
    }
}
