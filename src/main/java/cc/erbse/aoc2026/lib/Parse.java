package cc.erbse.aoc2026.lib;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

/**
 * Extracts numbers and sections from raw puzzle input.
 */
public class Parse {

    private static final Pattern INTEGER = Pattern.compile("-?\\d+");

    private Parse() {
    }

    /**
     * Every integer in the text, in order, ignoring everything else. A {@code -} directly before digits is a sign,
     * so ranges like {@code "3-5"} must be parsed with {@link Range#parse(String)} instead.
     * <p>
     * Use when: the line format is noisy but only the numbers matter.
     * <pre>{@code
     * Parse.longs("p=0,4 v=3,-3");   // [0, 4, 3, -3]
     * }</pre>
     *
     * @param text any text
     * @return all numbers, empty if there are none
     */
    public static List<Long> longs(final String text) {
        return INTEGER.matcher(text)
                .results()
                .map(MatchResult::group)
                .map(Long::parseLong)
                .toList();
    }

    /**
     * Every integer in the text as {@code int}, see {@link #longs(String)}.
     * <pre>{@code
     * Parse.ints("Button A: X+94, Y+34");   // [94, 34]
     * }</pre>
     *
     * @param text any text
     * @return all numbers, empty if there are none
     */
    public static List<Integer> ints(final String text) {
        return INTEGER.matcher(text)
                .results()
                .map(MatchResult::group)
                .map(Integer::parseInt)
                .toList();
    }

    /**
     * Every single digit character as number, everything else is skipped.
     * <pre>{@code
     * Parse.digits("987654321111111");   // [9, 8, 7, ...]
     * }</pre>
     *
     * @param text any text
     * @return digit values in order
     */
    public static List<Integer> digits(final String text) {
        return text.chars()
                .filter(Character::isDigit)
                .map(digit -> digit - '0')
                .boxed()
                .toList();
    }

    /**
     * Splits the input at blank lines into sections. Several blank lines in a row and blank lines at the start or end
     * do not create empty sections.
     * <p>
     * Use when: the input has several parts ("rules, blank line, updates") or several maps one after another.
     * <pre>{@code
     * var blocks  = Parse.blocks(input);
     * var ranges  = blocks.get(0).stream().map(Range::parse).toList();
     * var numbers = blocks.get(1);
     * }</pre>
     *
     * @param lines input lines
     * @return non-empty sections in order
     */
    public static List<List<String>> blocks(final List<String> lines) {
        final var blocks = new ArrayList<List<String>>();
        var       block  = new ArrayList<String>();
        for (final var line : lines) {
            if (line.isBlank()) {
                addIfNotEmpty(blocks, block);
                block = new ArrayList<>();
            } else {
                block.add(line);
            }
        }
        addIfNotEmpty(blocks, block);
        return List.copyOf(blocks);
    }

    private static void addIfNotEmpty(final List<List<String>> blocks, final List<String> block) {
        if (!block.isEmpty()) {
            blocks.add(List.copyOf(block));
        }
    }
}
