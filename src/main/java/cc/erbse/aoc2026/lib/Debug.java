package cc.erbse.aoc2026.lib;

import java.util.Set;

public class Debug {
    private Debug() {
    }
    
    public static void printMap(final Set<Point> points, final char onChar) {
        printMap(points, Set.of(), onChar, '.', 'x');
    }
    
    public static void printMap(final Set<Point> points, final Set<Point> markers, final char onChar) {
        printMap(points, markers, onChar, '.', 'x');
    }
    
    public static void printMap(
            final Set<Point> points,
            final Set<Point> markers,
            final char onChar,
            final char offChar,
            final char markerChar
    ) {
        final var minX = points.stream()
                               .mapToLong(Point::x)
                               .min()
                               .orElse(0L);
        final var maxX = points.stream()
                               .mapToLong(Point::x)
                               .max()
                               .orElse(0L);
        final var minY = points.stream()
                               .mapToLong(Point::y)
                               .min()
                               .orElse(0L);
        final var maxY = points.stream()
                               .mapToLong(Point::y)
                               .max()
                               .orElse(0L);
        
        final var sb = new StringBuilder();
        for (var y = minY; y <= maxY; y++) {
            for (var x = minX; x <= maxX; x++) {
                final var p = new Point(x, y);
                if (markers.contains(p)) {
                    sb.append(markerChar);
                } else if (points.contains(p)) {
                    sb.append(onChar);
                } else {
                    sb.append(offChar);
                }
            }
            sb.append('\n');
        }
        
        System.out.println(sb);
    }
}
