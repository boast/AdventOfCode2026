package cc.erbse.aoc2026.lib;

import java.math.BigInteger;
import java.util.*;
import java.util.function.Function;
import java.util.function.LongPredicate;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

public class Algorithms {
    private Algorithms() {
    }
    
    public static long gcd(long a, long b) {
        while (b != 0) {
            final var temp = b;
            b = a % b;
            a = temp;
        }
        return Math.abs(a);
    }
    
    public static BigInteger gcd(final BigInteger a, final BigInteger b) {
        return a.gcd(b);
    }
    
    public static long lcm(final long a, final long b) {
        if (a == 0 || b == 0) {
            throw new ArithmeticException("LCM is not defined for zero");
        }
        final var div = a / gcd(a, b);
        return Math.abs(Math.multiplyExact(div, b));
    }
    
    public static BigInteger lcm(final BigInteger a, final BigInteger b) {
        if (a.equals(BigInteger.ZERO) || b.equals(BigInteger.ZERO)) {
            throw new ArithmeticException("LCM is not defined for zero");
        }
        final var div = a.divide(gcd(a, b));
        return div.multiply(b)
                  .abs();
    }
    
    public static long binarySearch(long min, long max, final LongPredicate predicate) {
        while (min < max) {
            final var mid = (min + max) >>> 1; // (min + max) / 2 but avoids overflow
            if (predicate.test(mid)) {
                max = mid;
            } else {
                min = mid + 1;
            }
        }
        return min;
    }
    
    public static BigInteger binarySearch(BigInteger min, BigInteger max, final Predicate<BigInteger> predicate) {
        while (min.compareTo(max) < 0) {
            final var mid = min.add(max)
                               .shiftRight(1);  // (min + max) / 2 but avoids overflow
            if (predicate.test(mid)) {
                max = mid;
            } else {
                min = mid.add(BigInteger.ONE);
            }
        }
        return min;
    }
    
    public record SearchResult<T>(Optional<T> goalNode, Set<T> visitedNodes) {
    }
    
    public sealed interface TraversalOrder permits TraversalOrder.BreadthFirst, TraversalOrder.DepthFirst {

        TraversalOrder BFS = new BreadthFirst();
        TraversalOrder DFS = new DepthFirst();

        <T> T remove(ArrayDeque<T> queue);

        final class BreadthFirst implements TraversalOrder {
            @Override
            public <T> T remove(final ArrayDeque<T> queue) {
                return queue.removeFirst();
            }
        }

        final class DepthFirst implements TraversalOrder {
            @Override
            public <T> T remove(final ArrayDeque<T> queue) {
                return queue.removeLast();
            }
        }
    }

    public static <T> SearchResult<T> search(
            final T start,
            final Function<T, Collection<T>> findNeighbors,
            final Predicate<T> isGoal,
            final TraversalOrder order
    ) {
        final var queue   = new ArrayDeque<>(Set.of(start));
        final var visited = new HashSet<T>();

        while (!queue.isEmpty()) {
            final var current = order.remove(queue);
            if (visited.contains(current)) {
                continue;
            }
            visited.add(current);

            if (isGoal.test(current)) {
                return new SearchResult<>(Optional.of(current), visited);
            }

            final var notVisitedNeighbors = findNeighbors.apply(current)
                    .stream()
                    .filter(n -> !visited.contains(n))
                    .toList();
            queue.addAll(notVisitedNeighbors);
        }

        return new SearchResult<>(Optional.empty(), visited);
    }

    public static <T> Set<T> traverse(
            final T start,
            final Function<T, Collection<T>> findNeighbors,
            final TraversalOrder order
    ) {
        return search(start, findNeighbors, _ -> false, order).visitedNodes();
    }

    public static <T> Map<T, Integer> distances(final T start, final Function<T, Collection<T>> findNeighbors) {
        final var distances = new HashMap<T, Integer>();
        distances.put(start, 0);
        final var queue = new ArrayDeque<>(List.of(start));

        while (!queue.isEmpty()) {
            final var current = queue.removeFirst();
            for (final var neighbor : findNeighbors.apply(current)) {
                if (!distances.containsKey(neighbor)) {
                    distances.put(neighbor, distances.get(current) + 1);
                    queue.addLast(neighbor);
                }
            }
        }

        return distances;
    }

    private record AStarStep<T>(T node, int steps, int priority) {
    }

    public static <T> OptionalInt aStar(
            final T start,
            final Function<T, Collection<T>> findNeighbors,
            final Predicate<T> isGoal,
            final ToIntFunction<T> estimateRemaining
    ) {
        final var queue   = new PriorityQueue<AStarStep<T>>(Comparator.comparingInt(AStarStep::priority));
        final var visited = new HashSet<T>();
        queue.add(new AStarStep<>(start, 0, estimateRemaining.applyAsInt(start)));

        while (!queue.isEmpty()) {
            final var current = queue.poll();
            if (isGoal.test(current.node())) {
                return OptionalInt.of(current.steps());
            }
            if (visited.add(current.node())) {
                final var steps = current.steps() + 1;
                for (final var neighbor : findNeighbors.apply(current.node())) {
                    if (!visited.contains(neighbor)) {
                        queue.add(new AStarStep<>(neighbor, steps, steps + estimateRemaining.applyAsInt(neighbor)));
                    }
                }
            }
        }

        return OptionalInt.empty();
    }
}
