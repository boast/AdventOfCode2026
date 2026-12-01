package cc.erbse.aoc2026.lib;

public record Point3D(long x, long y, long z) {
    
    public static Point3D ORIGIN = new Point3D(0, 0, 0);
    
    public Point3D add(final Point3D other) {
        return new Point3D(Math.addExact(x, other.x), Math.addExact(y, other.y), Math.addExact(z, other.z));
    }
    
    public Point3D sub(final Point3D other) {
        return new Point3D(
                Math.subtractExact(x, other.x),
                           Math.subtractExact(y, other.y),
                           Math.subtractExact(z, other.z)
        );
    }
    
    public Point3D mul(final long factor) {
        return new Point3D(Math.multiplyExact(x, factor), Math.multiplyExact(y, factor), Math.multiplyExact(z, factor));
    }
    
    public double distanceTo(final Point3D other) {
        final var dx = (double) other.x - x;
        final var dy = (double) other.y - y;
        final var dz = (double) other.z - z;
        
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}
