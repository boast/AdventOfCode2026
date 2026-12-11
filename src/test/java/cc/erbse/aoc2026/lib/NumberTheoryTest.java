package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigInteger;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;

class NumberTheoryTest {

    @ParameterizedTest
    @CsvSource({
            "48,18,6", "56,98,14", "101,10,1", "-48,18,6", "48,-18,6", "-48,-18,6", "0,5,5", "5,0,5", "0,0,0"
    })
    void gcd(final long a, final long b, final long expected) {
        final var actual = NumberTheory.gcd(a, b);

        assertThat(actual).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
            "48,18,6", "56,98,14", "101,10,1", "-48,18,6", "48,-18,6", "-48,-18,6", "0,5,5", "5,0,5", "0,0,0"
    })
    void gcd(final BigInteger a, final BigInteger b, final BigInteger expected) {
        final var actual = NumberTheory.gcd(a, b);

        assertThat(actual).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
            "4,6,12", "7,5,35", "-4,6,12", "4,-6,12", "-4,-6,12"
    })
    void lcm(final long a, final long b, final long expected) {
        final var actual = NumberTheory.lcm(a, b);

        assertThat(actual).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
            "4,6,12", "7,5,35", "-4,6,12", "4,-6,12", "-4,-6,12"
    })
    void lcm(final BigInteger a, final BigInteger b, final BigInteger expected) {
        final var actual = NumberTheory.lcm(a, b);

        assertThat(actual).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
            "0,1", "1,0", "0,0"
    })
    void lcmWithZeroThrows(final long a, final long b) {
        final var throwable = catchThrowable(() -> NumberTheory.lcm(a, b));

        assertThat(throwable).isInstanceOf(ArithmeticException.class);
    }

    @ParameterizedTest
    @CsvSource({
            "0,1", "1,0", "0,0"
    })
    void lcmWithZeroThrows(final BigInteger a, final BigInteger b) {
        final var throwable = catchThrowable(() -> NumberTheory.lcm(a, b));

        assertThat(throwable).isInstanceOf(ArithmeticException.class);
    }

    @Test
    void chineseRemainder() {
        final var congruences = List.of(
                new NumberTheory.Congruence(0, 7),
                new NumberTheory.Congruence(-1, 13),
                new NumberTheory.Congruence(-4, 59),
                new NumberTheory.Congruence(-6, 31),
                new NumberTheory.Congruence(-7, 19)
        );

        assertThat(NumberTheory.chineseRemainder(congruences)).isEqualTo(1068781);
    }

    @Test
    void chineseRemainderWithNonCoprimeModuli() {
        final var congruences = List.of(new NumberTheory.Congruence(2, 4), new NumberTheory.Congruence(4, 6));

        assertThat(NumberTheory.chineseRemainder(congruences)).isEqualTo(10);
    }

    @Test
    void chineseRemainderThrowsWithoutSolution() {
        final var congruences = List.of(new NumberTheory.Congruence(1, 4), new NumberTheory.Congruence(2, 6));

        assertThatThrownBy(() -> NumberTheory.chineseRemainder(congruences)).isInstanceOf(ArithmeticException.class);
    }

    @ParameterizedTest
    @CsvSource({
            "0,1", "7,1", "-7,1", "10,2", "99,2", "-100,3", "999999999999999999,18", "1000000000000000000,19",
            "9223372036854775807,19", "-9223372036854775808,19"
    })
    void digits(final long value, final int expected) {
        assertThat(NumberTheory.digits(value)).isEqualTo(expected);
    }
}
