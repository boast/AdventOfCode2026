package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DirectionTest {

    @ParameterizedTest
    @CsvSource({"^,UP", "U,UP", ">,RIGHT", "R,RIGHT", "v,DOWN", "D,DOWN", "<,LEFT", "L,LEFT"})
    void of(final char symbolOrLetter, final Direction expected) {
        assertThat(Direction.of(symbolOrLetter)).isEqualTo(expected);
    }

    @Test
    void ofThrowsOnUnknownCharacter() {
        assertThatThrownBy(() -> Direction.of('x')).isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @EnumSource(Direction.class)
    void turnsAreConsistent(final Direction direction) {
        assertThat(direction.turnRight90().turnLeft90()).isEqualTo(direction);
        assertThat(direction.turnRight90().turnRight90()).isEqualTo(direction.opposite());
        assertThat(direction.toPoint().add(direction.opposite())).isEqualTo(Point.ORIGIN);
        assertThat(direction.isHorizontal()).isEqualTo(direction.toPoint().y() == 0);
    }

    @ParameterizedTest
    @EnumSource(DirectionWithDiagonal.class)
    void diagonalTurnsAreConsistent(final DirectionWithDiagonal direction) {
        assertThat(direction.turnRight45().turnLeft45()).isEqualTo(direction);
        assertThat(direction.turnRight90().turnRight90()).isEqualTo(direction.opposite());
        assertThat(direction.toPoint().add(direction.opposite())).isEqualTo(Point.ORIGIN);
    }
}
