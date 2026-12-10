package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.LongPredicate;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static cc.erbse.aoc2026.lib.Algorithms.TraversalOrder.BFS;
import static cc.erbse.aoc2026.lib.Algorithms.TraversalOrder.DFS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlgorithmsTest {
    
    @ParameterizedTest
    @CsvSource({
            "48,18,6", "56,98,14", "101,10,1", "-48,18,6", "48,-18,6", "-48,-18,6", "0,5,5", "5,0,5", "0,0,0"
    })
    void gcd(final long a, final long b, final long expected) {
        final var actual = Algorithms.gcd(a, b);
        
        assertThat(actual).isEqualTo(expected);
    }
    
    @ParameterizedTest
    @CsvSource({
            "48,18,6", "56,98,14", "101,10,1", "-48,18,6", "48,-18,6", "-48,-18,6", "0,5,5", "5,0,5", "0,0,0"
    })
    void gcd(final BigInteger a, final BigInteger b, final BigInteger expected) {
        final var actual = Algorithms.gcd(a, b);
        
        assertThat(actual).isEqualTo(expected);
    }
    
    @ParameterizedTest
    @CsvSource({
            "4,6,12", "7,5,35", "-4,6,12", "4,-6,12", "-4,-6,12"
    })
    void lcm(final long a, final long b, final long expected) {
        final var actual = Algorithms.lcm(a, b);
        
        assertThat(actual).isEqualTo(expected);
    }
    
    @ParameterizedTest
    @CsvSource({
            "4,6,12", "7,5,35", "-4,6,12", "4,-6,12", "-4,-6,12"
    })
    void lcm(final BigInteger a, final BigInteger b, final BigInteger expected) {
        final var actual = Algorithms.lcm(a, b);
        
        assertThat(actual).isEqualTo(expected);
    }
    
    @ParameterizedTest
    @CsvSource({
            "0,1", "1,0", "0,0"
    })
    void lcmWithZeroThrows(final long a, final long b) {
        final var throwable = catchThrowable(() -> Algorithms.lcm(a, b));
        
        assertThat(throwable).isInstanceOf(ArithmeticException.class);
    }
    
    @ParameterizedTest
    @CsvSource({
            "0,1", "1,0", "0,0"
    })
    void lcmWithZeroThrows(final BigInteger a, final BigInteger b) {
        final var throwable = catchThrowable(() -> Algorithms.lcm(a, b));
        
        assertThat(throwable).isInstanceOf(ArithmeticException.class);
    }
    
    @Test
    void binarySearch(@Mock final LongPredicate predicate) {
        when(predicate.test(5L)).thenReturn(false);
        when(predicate.test(8L)).thenReturn(true);
        when(predicate.test(7L)).thenReturn(true);
        final var actual = Algorithms.binarySearch(0, 10, predicate);
        
        assertThat(actual).isEqualTo(7);
    }
    
    @Test
    void binarySearch(@Mock final Predicate<BigInteger> predicate) {
        when(predicate.test(BigInteger.valueOf(5L))).thenReturn(false);
        when(predicate.test(BigInteger.valueOf(8L))).thenReturn(true);
        when(predicate.test(BigInteger.valueOf(7L))).thenReturn(true);
        final var actual = Algorithms.binarySearch(BigInteger.ZERO, BigInteger.TEN, predicate);
        
        assertThat(actual).isEqualTo(BigInteger.valueOf(7L));
    }
    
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
        final var actualBfs = Algorithms.search("S", graph::get, node -> node.equals("G"), BFS);
        final var actualDfs = Algorithms.search("S", graph::get, node -> node.equals("G"), DFS);
        
        assertThat(actualBfs.goalNode()).hasValue("G");
        assertThat(actualBfs.visitedNodes()).containsExactlyInAnyOrderElementsOf(expectedVisitedBfs);
        assertThat(actualDfs.goalNode()).hasValue("G");
        assertThat(actualDfs.visitedNodes()).containsExactlyInAnyOrderElementsOf(expectedVisitedDfs);
    }

    @ParameterizedTest
    @MethodSource("traversalOrders")
    void traverseVisitsEveryReachableNodeOnce(final Algorithms.TraversalOrder order) {
        final Map<String, List<String>> graph = Map.of(
                "S", List.of("A"), //
                "A", List.of("B", "G"), //
                "B", List.of("A"), //
                "G", List.of(), //
                "C", List.of("S")
        );
        final var expanded = new ArrayList<String>();

        final var actual = Algorithms.traverse("S", node -> {
            expanded.add(node);
            return graph.get(node);
        }, order);

        assertThat(actual).containsExactlyInAnyOrder("S", "A", "B", "G");
        assertThat(expanded).containsExactlyInAnyOrder("S", "A", "B", "G");
    }

    @ParameterizedTest
    @MethodSource("traversalOrders")
    void traverseExpandsEachGridCellOnce(final Algorithms.TraversalOrder order) {
        final var size     = 10;
        final var expanded = new ArrayList<List<Integer>>();

        final var actual = Algorithms.traverse(List.of(0, 0), cell -> {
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

        final var actual = Algorithms.distances("S", graph::get);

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

        final var actual = Algorithms.aStar("S", graph::get, node -> node.equals("G"), estimates::get);

        assertThat(actual).hasValue(2);
    }

    @Test
    void aStarIsEmptyWhenGoalIsUnreachable() {
        final Map<String, List<String>> graph = Map.of(
                "S", List.of("A"), //
                "A", List.of("S"), //
                "G", List.of()
        );

        final var actual = Algorithms.aStar("S", graph::get, node -> node.equals("G"), _ -> 0);

        assertThat(actual).isEmpty();
    }

    private static Stream<Algorithms.TraversalOrder> traversalOrders() {
        return Stream.of(BFS, DFS);
    }
}