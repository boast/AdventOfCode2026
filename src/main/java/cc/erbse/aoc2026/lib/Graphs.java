package cc.erbse.aoc2026.lib;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

/**
 * Graph search and path algorithms. Nodes can be any type with proper {@code equals}/{@code hashCode} (records,
 * {@link Point}, strings, lists of points, ...). Graphs are never built up front: every algorithm asks a neighbor
 * function for the edges of the node it is currently looking at.
 */
public class Graphs {
    private Graphs() {
    }

    /**
     * Outcome of {@link #search}.
     *
     * @param goalNode     the first node matching the goal, empty if none is reachable
     * @param visitedNodes every node expanded until the goal was found (or all reachable nodes)
     * @param <T>          node type
     */
    public record SearchResult<T>(Optional<T> goalNode, Set<T> visitedNodes) {
    }

    /**
     * Order in which {@link #search} and {@link #traverse} expand nodes. {@link #BFS} expands level by level (finds
     * the goal with the fewest steps), {@link #DFS} follows one branch as deep as possible first.
     */
    public sealed interface TraversalOrder permits TraversalOrder.BreadthFirst, TraversalOrder.DepthFirst {

        /**
         * Breadth-first: oldest discovered node first (queue).
         */
        TraversalOrder BFS = new BreadthFirst();

        /**
         * Depth-first: newest discovered node first (stack).
         */
        TraversalOrder DFS = new DepthFirst();

        /**
         * Takes the next node to expand out of the frontier.
         *
         * @param queue frontier of discovered but not yet expanded nodes
         * @param <T>   node type
         * @return the next node to expand
         */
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

    /**
     * Explores the graph from {@code start} until a node matches the goal. Every node is expanded at most once.
     * <p>
     * Use when: you only need to know whether (and which) goal is reachable, not how far away it is.
     * <p>
     * Why it works: a node can be queued several times by different neighbors, but it is marked visited when it is
     * taken out, and later copies are skipped. So every node is expanded once and the search ends on finite graphs.
     * <pre>{@code
     * search(start, p -> openNeighbors(p), p -> p.equals(exit), DFS).goalNode().isPresent();
     * }</pre>
     *
     * @param start         node to start from
     * @param findNeighbors edges of a node, may contain already visited nodes
     * @param isGoal        stops the search as soon as it matches an expanded node
     * @param order         {@link TraversalOrder#BFS} or {@link TraversalOrder#DFS}
     * @param <T>           node type
     * @return the goal (if found) and all nodes expanded so far
     */
    public static <T> SearchResult<T> search(
            final T start,
            final Function<T, Collection<T>> findNeighbors,
            final Predicate<T> isGoal,
            final TraversalOrder order
    ) {
        final var queue   = new ArrayDeque<>(List.of(start));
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

    /**
     * {@link #search(Object, Function, Predicate, TraversalOrder)} in breadth-first order.
     *
     * @param start         node to start from
     * @param findNeighbors edges of a node
     * @param isGoal        stops the search as soon as it matches an expanded node
     * @param <T>           node type
     * @return the goal (if found) and all nodes expanded so far
     */
    public static <T> SearchResult<T> search(
            final T start,
            final Function<T, Collection<T>> findNeighbors,
            final Predicate<T> isGoal
    ) {
        return search(start, findNeighbors, isGoal, TraversalOrder.BFS);
    }

    /**
     * Flood fill: every node reachable from {@code start}, breadth-first.
     * <p>
     * Use when: measuring a region, finding connected components, or filling the outside of a 3D droplet.
     * <pre>{@code
     * var region = traverse(plot, p -> p.neighbors().stream().filter(sameType).toList());
     * region.size();
     * }</pre>
     *
     * @param start         node to start from, part of the result
     * @param findNeighbors edges of a node
     * @param <T>           node type
     * @return all reachable nodes including {@code start}
     */
    public static <T> Set<T> traverse(final T start, final Function<T, Collection<T>> findNeighbors) {
        return traverse(start, findNeighbors, TraversalOrder.BFS);
    }

    /**
     * Flood fill in the given order. The result is the same for both orders, only the expansion order differs.
     *
     * @param start         node to start from, part of the result
     * @param findNeighbors edges of a node
     * @param order         {@link TraversalOrder#BFS} or {@link TraversalOrder#DFS}
     * @param <T>           node type
     * @return all reachable nodes including {@code start}
     */
    public static <T> Set<T> traverse(
            final T start,
            final Function<T, Collection<T>> findNeighbors,
            final TraversalOrder order
    ) {
        return search(start, findNeighbors, _ -> false, order).visitedNodes();
    }

    /**
     * Fewest steps from {@code start} to every reachable node (breadth-first, every edge costs 1).
     * <p>
     * Use when: you need distances to many nodes at once, e.g. "all cells within 20 steps" or comparing distances
     * from two different starts. For a single goal prefer {@link #shortestDistance}.
     * <p>
     * Why it works: the queue holds all nodes of distance {@code d} before any of distance {@code d + 1}, so nodes
     * are discovered in order of their distance. The first discovery of a node is therefore the shortest one and
     * never needs an update.
     * <pre>{@code
     * var fromStart = distances(start, this::openNeighbors);
     * var fromEnd   = distances(end, this::openNeighbors);
     * }</pre>
     *
     * @param start         node with distance {@code 0}
     * @param findNeighbors edges of a node
     * @param <T>           node type
     * @return step count per reachable node, unreachable nodes are missing
     */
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

    /**
     * A* search: fewest steps (every edge costs 1) to the first goal, guided by an estimate of the remaining steps.
     * The estimate must never be larger than the real remaining steps and must not drop by more than 1 per step,
     * otherwise the result may not be the minimum. Distances like manhattan or "worst robot to its shelter" fulfil
     * both.
     * <p>
     * Use when: the state space is huge (several robots, keys collected, ...) and a cheap lower bound exists, like the
     * manhattan distance to the exit.
     * <p>
     * Why it works: nodes are expanded by {@code steps so far + estimate}, a lower bound for any path through them.
     * When a goal comes out of the queue, every other queued path already has a lower bound at least as large, so none
     * of them can reach a goal in fewer steps. The estimate only steers which nodes are expanded first; a good one
     * skips most of the state space, {@code 0} expands everything like BFS.
     * <pre>{@code
     * aStar(start, this::moves, p -> p.equals(exit), p -> (int) p.manhattanDistance(exit));
     * }</pre>
     *
     * @param start             node to start from
     * @param findNeighbors     edges of a node
     * @param isGoal            matches the node(s) to reach
     * @param estimateRemaining lower bound of the steps still needed from a node, {@code 0} turns this into BFS
     * @param <T>               node type
     * @return fewest steps to a goal, empty if no goal is reachable
     */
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

    /**
     * Fewest steps to the first goal (every edge costs 1).
     * <p>
     * Use when: classic maze "how many steps to the exit?".
     * <pre>{@code
     * shortestDistance(start, this::openNeighbors, p -> p.equals(exit)).orElseThrow();
     * }</pre>
     *
     * @param start         node to start from
     * @param findNeighbors edges of a node
     * @param isGoal        matches the node(s) to reach
     * @param <T>           node type
     * @return fewest steps to a goal, empty if no goal is reachable
     */
    public static <T> OptionalInt shortestDistance(
            final T start,
            final Function<T, Collection<T>> findNeighbors,
            final Predicate<T> isGoal
    ) {
        return aStar(start, findNeighbors, isGoal, _ -> 0);
    }

    private record DijkstraStep<T>(T node, long cost) {
    }

    /**
     * Dijkstra: cheapest total cost to the first goal when edges have different non-negative costs.
     * <p>
     * Use when: moves cost differently, e.g. "a step costs 1, a turn costs 1000" or "entering a cell costs its digit".
     * Put everything that influences future moves (position, facing, steps in a row) into the node.
     * <p>
     * Why it works: the queue always hands out the cheapest known node. Since no edge has a negative cost, any other
     * route to that node would pass through a queued node that is already at least as expensive, so its cost is
     * final. A node may sit in the queue several times with different costs; only the cheapest copy is expanded,
     * the rest is skipped as visited.
     * <pre>{@code
     * record Reindeer(Point position, Direction facing) {}
     * dijkstra(new Reindeer(start, RIGHT),
     *          r -> Map.of(r.forward(), 1L, r.turnLeft(), 1000L, r.turnRight(), 1000L),
     *          r -> r.position().equals(end));
     * }</pre>
     *
     * @param start                 node to start from, cost {@code 0}
     * @param findWeightedNeighbors edges of a node with the cost to move along them, must not be negative
     * @param isGoal                matches the node(s) to reach
     * @param <T>                   node type
     * @return cheapest cost to a goal, empty if no goal is reachable
     */
    public static <T> OptionalLong dijkstra(
            final T start,
            final Function<T, Map<T, Long>> findWeightedNeighbors,
            final Predicate<T> isGoal
    ) {
        final var queue   = new PriorityQueue<DijkstraStep<T>>(Comparator.comparingLong(DijkstraStep::cost));
        final var visited = new HashSet<T>();
        queue.add(new DijkstraStep<>(start, 0));

        while (!queue.isEmpty()) {
            final var current = queue.poll();
            if (isGoal.test(current.node())) {
                return OptionalLong.of(current.cost());
            }
            if (visited.add(current.node())) {
                findWeightedNeighbors.apply(current.node())
                        .forEach((neighbor, weight) -> {
                            if (!visited.contains(neighbor)) {
                                queue.add(new DijkstraStep<>(neighbor, Math.addExact(current.cost(), weight)));
                            }
                        });
            }
        }

        return OptionalLong.empty();
    }

    /**
     * Number of distinct paths from {@code start} to {@code goal} in a directed graph without cycles. Each node is
     * expanded once (memoized), so even astronomically many paths are counted in linear time.
     * <p>
     * Use when: "how many different ways lead from you to out?", "how many arrangements build this towel?".
     * A path through mandatory nodes is the product of the segments: {@code paths(a, b) * paths(b, c)}.
     * <p>
     * Why it works: every path to the goal leaves the node through exactly one neighbor, so
     * {@code paths(node) == sum of paths(neighbor)}. Without cycles the recursion always ends at the goal or at dead
     * ends ({@code 0}). The count of a node does not depend on how it was reached, so it is computed once and reused.
     * <pre>{@code
     * countPaths("you", "out", devices::get);
     * }</pre>
     *
     * @param start         first node of every path
     * @param goal          last node of every path
     * @param findNeighbors outgoing edges of a node, must not lead back to an earlier node
     * @param <T>           node type
     * @return number of paths, {@code 1} if start equals goal
     * @throws ArithmeticException if the count overflows a {@code long}
     */
    public static <T> long countPaths(final T start, final T goal, final Function<T, Collection<T>> findNeighbors) {
        return countPaths(start, goal, findNeighbors, new HashMap<>());
    }

    private static <T> long countPaths(
            final T current,
            final T goal,
            final Function<T, Collection<T>> findNeighbors,
            final Map<T, Long> memo
    ) {
        if (current.equals(goal)) {
            return 1;
        }
        final var known = memo.get(current);
        if (known != null) {
            return known;
        }
        var paths = 0L;
        for (final var neighbor : findNeighbors.apply(current)) {
            paths = Math.addExact(paths, countPaths(neighbor, goal, findNeighbors, memo));
        }
        memo.put(current, paths);
        return paths;
    }
}
