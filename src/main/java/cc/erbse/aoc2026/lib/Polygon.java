package cc.erbse.aoc2026.lib;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static java.lang.Math.*;

/**
 * Simple (not self-intersecting) polygon with integer vertices, closed automatically from the last vertex back to
 * the first. Edges may be of any slope.
 * <p>
 * Use when: a loop or dig plan encloses an area that is far too large to flood fill. Only the corners are needed,
 * not every boundary cell.
 * <pre>{@code
 * var vertices = new ArrayList<Point>();
 * var position = Point.ORIGIN;
 * for (var line : input) {
 *     vertices.add(position);
 *     position = position.add(Direction.of(line.charAt(0)), steps(line));
 * }
 * new Polygon(vertices).latticePoints();   // cells dug out, trench included
 * }</pre>
 *
 * @param vertices corners in walking order, clockwise or counterclockwise
 */
public record Polygon(List<Point> vertices) {

    /**
     * Creates the polygon from an immutable copy of the vertices.
     */
    public Polygon {
        vertices = List.copyOf(vertices);
    }

    /**
     * Geometric area via the shoelace formula, measured between the vertex coordinates (cell centers).
     * <p>
     * Why it works: the cross product of two consecutive vertices is twice the signed area of the triangle they span
     * with the origin. Walking around the polygon, triangles covering the inside add up while the parts outside the
     * polygon are covered once in each direction and cancel. The sign only depends on the walking direction, hence
     * the absolute value.
     *
     * @return area, a multiple of {@code 0.5}
     */
    public double area() {
        return twiceArea() / 2.0;
    }

    /**
     * Integer points lying on the edges. An edge with offset {@code (dx, dy)} contains {@code gcd(|dx|, |dy|)} points
     * when its start is excluded.
     * <p>
     * Why it works: with {@code g = gcd(dx, dy)} the smallest integer step along the edge is {@code (dx / g, dy / g)},
     * any smaller fraction would not be an integer in both coordinates. The edge consists of exactly {@code g} such
     * steps. Excluding the start avoids counting each vertex twice.
     *
     * @return number of boundary points
     */
    public long boundaryPoints() {
        return edges()
                .mapToLong(edge -> {
                    final var offset = edge.from().offsetTo(edge.to());
                    return NumberTheory.gcd(offset.dx(), offset.dy());
                })
                .reduce(0L, Math::addExact);
    }

    /**
     * Integer points strictly inside, via Pick's theorem {@code A = I + B / 2 - 1}.
     * <p>
     * Use when: "how many tiles are enclosed by the loop?", with the loop pipes being the vertices.
     * <p>
     * Why it works: Pick's theorem holds for every simple polygon with integer vertices. Each interior point owns one
     * unit of area. A boundary point owns the part of its surrounding unit that lies inside, half of it on a straight
     * edge. At the corners this part is a bit more or less than half, and walking once around the polygon these
     * deviations add up to exactly one full turn, the {@code - 1}. Area and boundary points are known, so
     * {@code I = A - B / 2 + 1}.
     *
     * @return number of interior points
     */
    public long interiorPoints() {
        return (twiceArea() - boundaryPoints() + 2) / 2;
    }

    /**
     * Integer points inside or on the boundary, i.e. the number of grid cells covered when the boundary cells count.
     *
     * @return interior plus boundary points
     */
    public long latticePoints() {
        return addExact(interiorPoints(), boundaryPoints());
    }

    private long twiceArea() {
        return abs(edges()
                .mapToLong(edge -> edge.from().crossProduct(edge.to()))
                .reduce(0L, Math::addExact));
    }

    private record Edge(Point from, Point to) {
    }

    private Stream<Edge> edges() {
        return IntStream.range(0, vertices.size())
                .mapToObj(i -> new Edge(vertices.get(i), vertices.get((i + 1) % vertices.size())));
    }
}
