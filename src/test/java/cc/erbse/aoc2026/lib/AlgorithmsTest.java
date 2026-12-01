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
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.LongPredicate;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static cc.erbse.aoc2026.lib.Algorithms.SearchType.BFS;
import static cc.erbse.aoc2026.lib.Algorithms.SearchType.DFS;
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
}