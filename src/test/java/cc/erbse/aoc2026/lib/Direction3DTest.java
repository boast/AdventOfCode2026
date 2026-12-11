package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class Direction3DTest {

    @ParameterizedTest
    @EnumSource(Direction3D.class)
    void oppositeCancelsOut(final Direction3D direction) {
        assertThat(direction.opposite().opposite()).isEqualTo(direction);
        assertThat(Point3D.ORIGIN.add(direction).add(direction.opposite())).isEqualTo(Point3D.ORIGIN);
    }

    @Test
    void directionsAreTheSixUnitSteps() {
        final var steps = Arrays.stream(Direction3D.values())
                .map(Direction3D::toPoint3D)
                .toList();

        assertThat(steps).doesNotHaveDuplicates()
                .allMatch(step -> step.manhattanDistance(Point3D.ORIGIN) == 1);
    }

}
