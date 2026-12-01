package cc.erbse.aoc2026.lib;

import java.math.BigInteger;
import java.util.*;
import java.util.function.Function;
import java.util.function.LongPredicate;
import java.util.function.Predicate;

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
    
    public sealed interface SearchType permits SearchType.BreadthFirstSearchType, SearchType.DepthFirstSearchType {
        
        SearchType BFS = new BreadthFirstSearchType();
        SearchType DFS = new DepthFirstSearchType();
        
        <T> T remove(ArrayDeque<T> queue);
        
        final class BreadthFirstSearchType implements SearchType {
            @Override
            public <T> T remove(final ArrayDeque<T> queue) {
                return queue.removeFirst();
            }
        }
        
        final class DepthFirstSearchType implements SearchType {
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
            final SearchType searchType
    ) {
        final var queue   = new ArrayDeque<>(Set.of(start));
        final var visited = new HashSet<T>();
        
        while (!queue.isEmpty()) {
            final var current = searchType.remove(queue);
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
}
