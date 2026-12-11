package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class DisjointSetTest {

    @Test
    void startsWithSingletons() {
        final var sets = new DisjointSet<>(List.of("a", "b", "c"));

        assertThat(sets.count()).isEqualTo(3);
        assertThat(sets.connected("a", "b")).isFalse();
        assertThat(sets.sizeOf("a")).isEqualTo(1);
    }

    @Test
    void unionConnectsTransitively() {
        final var sets = new DisjointSet<>(List.of("a", "b", "c", "d"));

        assertThat(sets.union("a", "b")).isTrue();
        assertThat(sets.union("b", "c")).isTrue();
        assertThat(sets.union("a", "c")).isFalse();

        assertThat(sets.connected("a", "c")).isTrue();
        assertThat(sets.connected("a", "d")).isFalse();
        assertThat(sets.sizeOf("c")).isEqualTo(3);
        assertThat(sets.count()).isEqualTo(2);
        assertThat(sets.sets()).containsExactlyInAnyOrder(Set.of("a", "b", "c"), Set.of("d"));
    }

    @Test
    void unknownElementsAreAddedOnDemand() {
        final var sets = new DisjointSet<Integer>();

        sets.union(1, 2);

        assertThat(sets.count()).isEqualTo(1);
        assertThat(sets.connected(3, 3)).isTrue();
        assertThat(sets.count()).isEqualTo(2);
    }
}
