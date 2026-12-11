package cc.erbse.aoc2026.lib;

import java.math.BigInteger;
import java.util.Collection;

/**
 * Integer arithmetic beyond {@link Math}: divisors, multiples, congruences and digits.
 */
public class NumberTheory {
    private NumberTheory() {
    }

    /**
     * Greatest common divisor (Euclid), always non-negative.
     * <p>
     * Use when: reducing a step to its smallest lattice step, or as building block for {@link #lcm(long, long)}.
     * <p>
     * Why it works: every common divisor of {@code a} and {@code b} also divides {@code a - k * b}, so
     * {@code gcd(a, b) == gcd(b, a % b)}. The remainder shrinks every round and reaches {@code 0}, where
     * {@code gcd(a, 0) == a}.
     * <pre>{@code
     * gcd(48, 18);   // 6
     * gcd(-4, 0);    // 4
     * }</pre>
     *
     * @param a first number, any sign
     * @param b second number, any sign
     * @return the greatest common divisor, {@code 0} only if both are {@code 0}
     */
    public static long gcd(long a, long b) {
        while (b != 0) {
            final var temp = b;
            b = a % b;
            a = temp;
        }
        return Math.abs(a);
    }

    /**
     * Greatest common divisor for numbers that do not fit into a {@code long}.
     *
     * @param a first number, any sign
     * @param b second number, any sign
     * @return the greatest common divisor, always non-negative
     */
    public static BigInteger gcd(final BigInteger a, final BigInteger b) {
        return a.gcd(b);
    }

    /**
     * Least common multiple, always positive, throws on overflow.
     * <p>
     * Use when: several independent loops with different periods must line up again
     * ("when are all ghosts at a Z node at the same time?").
     * <p>
     * Why it works: {@code a * b == gcd(a, b) * lcm(a, b)}. Dividing before multiplying keeps the intermediate value
     * small, so only a result that really does not fit overflows.
     * <pre>{@code
     * periods.stream().reduce(1L, NumberTheory::lcm);
     * }</pre>
     *
     * @param a first number, must not be {@code 0}
     * @param b second number, must not be {@code 0}
     * @return the least common multiple
     * @throws ArithmeticException if one of the numbers is {@code 0} or the result overflows
     */
    public static long lcm(final long a, final long b) {
        if (a == 0 || b == 0) {
            throw new ArithmeticException("LCM is not defined for zero");
        }
        final var div = a / gcd(a, b);
        return Math.abs(Math.multiplyExact(div, b));
    }

    /**
     * Least common multiple for numbers that do not fit into a {@code long}.
     *
     * @param a first number, must not be {@code 0}
     * @param b second number, must not be {@code 0}
     * @return the least common multiple, always positive
     * @throws ArithmeticException if one of the numbers is {@code 0}
     */
    public static BigInteger lcm(final BigInteger a, final BigInteger b) {
        if (a.equals(BigInteger.ZERO) || b.equals(BigInteger.ZERO)) {
            throw new ArithmeticException("LCM is not defined for zero");
        }
        final var div = a.divide(gcd(a, b));
        return div.multiply(b)
                .abs();
    }

    /**
     * The condition {@code x mod modulus == remainder}.
     *
     * @param remainder wanted remainder, may be negative ({@code -3} means "3 before the next multiple")
     * @param modulus   positive modulus
     */
    public record Congruence(long remainder, long modulus) {
    }

    /**
     * Chinese remainder theorem: the smallest non-negative {@code x} that satisfies all congruences. Moduli do not need
     * to be coprime. Solved by sieving: step by the lcm of the moduli handled so far until the next one fits.
     * <p>
     * Use when: "find the first timestamp where bus {@code i} departs {@code i} minutes after t" or several cycles
     * with an offset must align.
     * <p>
     * Why it works: after handling some congruences, {@code solution} satisfies all of them and {@code step} is the lcm
     * of their moduli. Adding {@code step} keeps every handled congruence true, because {@code step} is a multiple of
     * each modulus. The remainders of {@code solution, solution + step, ...} modulo the next modulus repeat after at
     * most {@code modulus} attempts, so if the wanted remainder has not shown up by then, it never will.
     * <pre>{@code
     * chineseRemainder(List.of(new Congruence(0, 7), new Congruence(-1, 13), new Congruence(-4, 59)));
     * }</pre>
     *
     * @param congruences conditions to satisfy, an empty collection yields {@code 0}
     * @return the smallest non-negative solution
     * @throws ArithmeticException if the congruences contradict each other or the solution overflows
     */
    public static long chineseRemainder(final Collection<Congruence> congruences) {
        var solution = 0L;
        var step     = 1L;
        for (final var congruence : congruences) {
            final var remainder = Math.floorMod(congruence.remainder(), congruence.modulus());
            var       attempts  = 0L;
            while (Math.floorMod(solution, congruence.modulus()) != remainder) {
                if (attempts == congruence.modulus()) {
                    throw new ArithmeticException("No solution for " + congruences);
                }
                solution = Math.addExact(solution, step);
                attempts++;
            }
            step = lcm(step, congruence.modulus());
        }
        return solution;
    }

    /**
     * Number of decimal digits, the sign does not count.
     * <p>
     * Why a loop and not {@code log10}: a {@code double} cannot hold every large {@code long} exactly, so
     * {@code 999999999999999999} rounds up to {@code 1e18} and {@code log10} would report 19 digits. Integer division
     * is exact, and dividing the negative value directly also works for {@code Long.MIN_VALUE}, whose absolute value
     * does not fit into a {@code long}.
     * <pre>{@code
     * digits(0);      // 1
     * digits(-120);   // 3
     * }</pre>
     *
     * @param value any number
     * @return digit count, at least {@code 1}
     */
    public static int digits(final long value) {
        var remaining = value / 10;
        var count     = 1;
        while (remaining != 0) {
            remaining /= 10;
            count++;
        }
        return count;
    }
}
