package cc.erbse.aoc2026.days;

import cc.erbse.aoc2026.lib.Offset;
import cc.erbse.aoc2026.lib.Point;
import com.microsoft.z3.*;

import java.math.BigInteger;
import java.util.List;

public class Day07 extends DayBase {

    private static final String TARGET_PART1 = "SHOVEL";
    private static final String TARGET_PART2 = "X";

    public Day07() {
        super("07");
    }

    static void main(final String[] ignoredArgs) {
        new Day07().execute();
    }

    @Override
    protected Object part1(final List<String> input) {
        return locate(input, TARGET_PART1);
    }

    @Override
    protected Object part2(final List<String> input) {
        return locate(input, TARGET_PART2);
    }

    private static String locate(final List<String> input, final String target) {
        try (final var context = new Context()) {
            final var plane  = new Plane(context);
            final var solver = context.mkSolver();
            final var constraints = input.stream()
                    .map(plane::constraint)
                    .toArray(BoolExpr[]::new);
            solver.add(constraints);

            if (solver.check() != Status.SATISFIABLE) {
                throw new IllegalStateException("Location instructions contradict each other");
            }
            final var model = solver.getModel();

            return valueOf(model, plane.x(target)) + "," + valueOf(model, plane.y(target));
        }
    }

    private static long valueOf(final Model model, final RealExpr coordinate) {
        final var value = (RatNum) model.eval(coordinate, true);
        if (!value.getBigIntDenominator().equals(BigInteger.ONE)) {
            throw new IllegalStateException("Coordinate is not a whole number: " + value);
        }
        return value.getBigIntNumerator().longValueExact();
    }

    private record Plane(Context context) {

        RealExpr x(final String name) {
            return context.mkRealConst(name + ".x");
        }

        RealExpr y(final String name) {
            return context.mkRealConst(name + ".y");
        }

        BoolExpr constraint(final String line) {
            final var words = line.split(" ");
            final var name  = words[0];
            return switch (words[2]) {
                case "at" -> at(name, parsePoint(words[3]));
                case "between" -> between(name, words[3], words[5]);
                default -> {
                    final var offset = parsePoint(words[2]);
                    yield relative(name, words[4], new Offset(offset.x(), offset.y()));
                }
            };
        }

        private BoolExpr at(final String name, final Point position) {
            return context.mkAnd(
                    context.mkEq(x(name), context.mkReal(position.x())),
                    context.mkEq(y(name), context.mkReal(position.y()))
            );
        }

        private BoolExpr relative(final String name, final String origin, final Offset offset) {
            return context.mkAnd(
                    context.mkEq(x(name), context.mkAdd(x(origin), context.mkReal(offset.dx()))),
                    context.mkEq(y(name), context.mkAdd(y(origin), context.mkReal(offset.dy())))
            );
        }

        private BoolExpr between(final String name, final String first, final String second) {
            final var two = context.mkReal(2);
            return context.mkAnd(
                    context.mkEq(context.mkMul(two, x(name)), context.mkAdd(x(first), x(second))),
                    context.mkEq(context.mkMul(two, y(name)), context.mkAdd(y(first), y(second)))
            );
        }
    }

    private static Point parsePoint(final String text) {
        final var parts = text.split(",");
        return new Point(Long.parseLong(parts[0]), Long.parseLong(parts[1]));
    }
}
