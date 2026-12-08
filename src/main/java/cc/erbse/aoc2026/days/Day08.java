package cc.erbse.aoc2026.days;

import java.math.BigInteger;
import java.util.List;

public class Day08 extends DayBase {

    private static final long PART1_OFFSET = 0L;
    private static final long PART2_OFFSET = 100_000_000_000_000L;

    public Day08() {
        super("08");
    }

    static void main(final String[] ignoredArgs) {
        new Day08().execute();
    }

    @Override
    protected Object part1(final List<String> input) {
        return solve(Password.parse(input, PART1_OFFSET));
    }

    @Override
    protected Object part2(final List<String> input) {
        return solve(Password.parse(input, PART2_OFFSET));
    }

    private static String solve(final Password password) {
        final var sb = new StringBuilder(password.length());
        for (var p = password.start(); p < password.end(); p++) {
            sb.append(charAt(password.seed(), p));
        }
        return sb.toString();
    }

    private static char charAt(final String seed, final long position) {
        var p = position;
        while (p >= seed.length()) {
            p = source(p - seed.length());
        }
        return seed.charAt((int) p);
    }

    private static long source(final long generated) {
        final var block = triangularRoot(generated);
        final var indexInBlock = generated - triangular(block);
        return 2 * block - indexInBlock;
    }

    private static long triangularRoot(final long t) {
        return (sqrt(8 * t + 1) - 1) / 2;
    }

    private static long triangular(final long n) {
        return n * (n + 1) / 2;
    }

    private static long sqrt(final long n) {
        return BigInteger.valueOf(n).sqrt().longValueExact();
    }

    private record Password(String seed, long start, int length) {
        static Password parse(final List<String> input, final long offset) {
            return new Password(
                    value(input.get(0)),
                    Long.parseLong(value(input.get(1))) - 1 + offset,
                    Integer.parseInt(value(input.get(2)))
            );
        }

        private static String value(final String line) {
            return line.substring(line.indexOf(": ") + 2);
        }

        long end() {
            return start + length;
        }
    }
}
