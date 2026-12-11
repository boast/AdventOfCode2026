package cc.erbse.aoc2026.days;

import java.util.List;

import static cc.erbse.aoc2026.lib.InputReader.readDay;

public abstract class DayBase {
    protected final List<String> input;
    protected final String       day;

    protected DayBase() {
        this.day = getClass().getSimpleName().replace("Day", "");
        this.input = readDay(day);
    }

    protected abstract Object part1(final List<String> input);

    protected abstract Object part2(final List<String> input);

    public void execute() {
        System.out.printf("AoC 2026 - Day %s%n", day);
        System.out.printf("Part 1: %s%n", part1(input));
        System.out.printf("Part 2: %s%n", part2(input));
    }
}
