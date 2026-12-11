package cc.erbse.aoc2026.lib;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Reads puzzle inputs from {@code src/main/resources/input/dayXX.txt}.
 */
public class InputReader {
    private InputReader() {
    }

    /**
     * Lines of a day's input.
     * <pre>{@code
     * InputReader.readDay(7);   // reads day07.txt
     * }</pre>
     *
     * @param day day number, zero padded to two digits
     * @return all lines without line separators
     */
    public static List<String> readDay(final int day) {
        return readDay("%02d".formatted(day));
    }

    /**
     * Lines of a day's input.
     *
     * @param day day as used in the file name, e.g. {@code "07"}
     * @return all lines without line separators
     * @throws UncheckedIOException if the file cannot be read
     */
    public static List<String> readDay(final String day) {
        try {
            return Files.readAllLines(Path.of("src/main/resources/input/day%s.txt".formatted(day)));
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
