package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static cc.erbse.aoc2026.lib.Graphs.TraversalOrder.BFS;
import static cc.erbse.aoc2026.lib.Graphs.TraversalOrder.DFS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class GraphsTest {

    private static Stream<Arguments> searchBfsAndDfs() {
        return Stream.of(
                // S->-A->-B->-G
                arguments(
                        Map.of(
                                "S", List.of("A"), //
                                "A", List.of("B"), //
                                "B", List.of("G"), //
                                "G", List.of() //
                        ), //
                        Set.of("S", "A", "B", "G"), //
                        Set.of("S", "A", "B", "G")
                ),
                // S->-A->-G
                // |--->---|
                arguments(
                        Map.of(
                                "S", List.of("A", "G"), //
                                "A", List.of("G"), //
                                "G", List.of() //
                        ), //
                        Set.of("S", "A", "G"), //
                        Set.of("S", "G")
                ),
                // S->-A-<->-B
                //     |-->--G
                arguments(
                        Map.of(
                                "S", List.of("A"), //
                                "A", List.of("B", "G"), //
                                "B", List.of("A"), //
                                "G", List.of() //
                        ), //
                        Set.of("S", "A", "B", "G"), //
                        Set.of("S", "A", "G")
                ),
                //     |-->--G
                // S->-A-<->-B
                arguments(
                        Map.of(
                                "S", List.of("A"), //
                                "A", List.of("G", "B"), //
                                "B", List.of("A"), //
                                "G", List.of() //
                        ), //
                        Set.of("S", "A", "G"), //
                        Set.of("S", "A", "B", "G")
                )
        );
    }

    @ParameterizedTest
    @MethodSource
    void searchBfsAndDfs(
            final Map<String, List<String>> graph,
            final Set<String> expectedVisitedBfs,
            final Set<String> expectedVisitedDfs
    ) {
        final var actualBfs = Graphs.search("S", graph::get, node -> node.equals("G"), BFS);
        final var actualDfs = Graphs.search("S", graph::get, node -> node.equals("G"), DFS);

        assertThat(actualBfs.goalNode()).hasValue("G");
        assertThat(actualBfs.visitedNodes()).containsExactlyInAnyOrderElementsOf(expectedVisitedBfs);
        assertThat(actualDfs.goalNode()).hasValue("G");
        assertThat(actualDfs.visitedNodes()).containsExactlyInAnyOrderElementsOf(expectedVisitedDfs);
    }

    @ParameterizedTest
    @MethodSource("traversalOrders")
    void traverseVisitsEveryReachableNodeOnce(final Graphs.TraversalOrder order) {
        final Map<String, List<String>> graph = Map.of(
                "S", List.of("A"), //
                "A", List.of("B", "G"), //
                "B", List.of("A"), //
                "G", List.of(), //
                "C", List.of("S")
        );
        final var expanded = new ArrayList<String>();

        final var actual = Graphs.traverse("S", node -> {
            expanded.add(node);
            return graph.get(node);
        }, order);

        assertThat(actual).containsExactlyInAnyOrder("S", "A", "B", "G");
        assertThat(expanded).containsExactlyInAnyOrder("S", "A", "B", "G");
    }

    @ParameterizedTest
    @MethodSource("traversalOrders")
    void traverseExpandsEachGridCellOnce(final Graphs.TraversalOrder order) {
        final var size     = 10;
        final var expanded = new ArrayList<List<Integer>>();

        final var actual = Graphs.traverse(List.of(0, 0), cell -> {
            expanded.add(cell);
            final var x = cell.get(0);
            final var y = cell.get(1);
            return Stream.of(List.of(x + 1, y), List.of(x, y + 1), List.of(x - 1, y), List.of(x, y - 1))
                    .filter(n -> n.get(0) >= 0 && n.get(0) < size && n.get(1) >= 0 && n.get(1) < size)
                    .toList();
        }, order);

        assertThat(actual).hasSize(size * size);
        assertThat(expanded).hasSize(size * size);
    }

    @Test
    void distancesAreShortestStepCountsToReachableNodes() {
        final Map<String, List<String>> graph = Map.of(
                "S", List.of("A", "C"), //
                "A", List.of("B", "S"), //
                "B", List.of("G"), //
                "C", List.of("G"), //
                "G", List.of(), //
                "X", List.of("S")
        );

        final var actual = Graphs.distances("S", graph::get);

        assertThat(actual).containsExactlyInAnyOrderEntriesOf(Map.of("S", 0, "A", 1, "C", 1, "B", 2, "G", 2));
    }

    @Test
    void aStarFindsFewestStepsToGoal() {
        final Map<String, List<String>> graph = Map.of(
                "S", List.of("A", "C"), //
                "A", List.of("B"), //
                "B", List.of("G"), //
                "C", List.of("G"), //
                "G", List.of()
        );
        final Map<String, Integer> estimates = Map.of("S", 2, "A", 2, "B", 1, "C", 1, "G", 0);

        final var actual = Graphs.aStar("S", graph::get, node -> node.equals("G"), estimates::get);

        assertThat(actual).hasValue(2);
    }

    @Test
    void aStarIsEmptyWhenGoalIsUnreachable() {
        final Map<String, List<String>> graph = Map.of(
                "S", List.of("A"), //
                "A", List.of("S"), //
                "G", List.of()
        );

        final var actual = Graphs.aStar("S", graph::get, node -> node.equals("G"), _ -> 0);

        assertThat(actual).isEmpty();
    }

    @Test
    void searchAndTraverseDefaultToBreadthFirst() {
        final Map<String, List<String>> graph = Map.of(
                "S", List.of("A", "G"), //
                "A", List.of("G"), //
                "G", List.of() //
        );

        assertThat(Graphs.search("S", graph::get, node -> node.equals("G")))
                .isEqualTo(Graphs.search("S", graph::get, node -> node.equals("G"), BFS));
        assertThat(Graphs.traverse("S", graph::get)).containsExactlyInAnyOrder("S", "A", "G");
    }

    @Test
    void shortestDistanceCountsFewestSteps() {
        final Map<String, List<String>> graph = Map.of(
                "S", List.of("A", "C"), //
                "A", List.of("B"), //
                "B", List.of("G"), //
                "C", List.of("G"), //
                "G", List.of()
        );

        assertThat(Graphs.shortestDistance("S", graph::get, node -> node.equals("G"))).hasValue(2);
        assertThat(Graphs.shortestDistance("A", graph::get, node -> node.equals("C"))).isEmpty();
    }

    @Test
    void dijkstraFindsCheapestPath() {
        final Map<String, Map<String, Long>> graph = Map.of(
                "S", Map.of("A", 1L, "G", 10L), //
                "A", Map.of("B", 2L), //
                "B", Map.of("G", 3L), //
                "G", Map.of()
        );

        assertThat(Graphs.dijkstra("S", graph::get, node -> node.equals("G"))).hasValue(6);
        assertThat(Graphs.dijkstra("G", graph::get, node -> node.equals("S"))).isEmpty();
    }

    @Test
    void countPathsInDirectedAcyclicGraph() {
        final Map<String, List<String>> graph = Map.of(
                "S", List.of("A", "B"), //
                "A", List.of("C", "G"), //
                "B", List.of("C"), //
                "C", List.of("G", "X"), //
                "X", List.of(), //
                "G", List.of()
        );

        assertThat(Graphs.countPaths("S", "G", graph::get)).isEqualTo(3);
        assertThat(Graphs.countPaths("G", "S", graph::get)).isZero();
    }

    @Test
    void countPathsDoesNotExpandNodesTwice() {
        final var expanded = new ArrayList<Integer>();

        final var actual = Graphs.countPaths(0, 60, node -> {
            expanded.add(node);
            return node < 60 ? List.of(node + 1, node + 2) : List.of();
        });

        assertThat(actual).isEqualTo(2504730781961L);
        assertThat(expanded).doesNotHaveDuplicates();
    }

    private static Stream<Graphs.TraversalOrder> traversalOrders() {
        return Stream.of(BFS, DFS);
    }
}
