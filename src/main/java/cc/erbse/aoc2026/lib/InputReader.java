package cc.erbse.aoc2026.lib;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class InputReader {
    private InputReader() {
    }
    
    public static List<String> readDay(final String day) {
        try {
            return Files.readAllLines(Path.of("src/main/resources/input/day%s.txt".formatted(day)));
        } catch (final IOException e) {
            throw new RuntimeException(e);
        }
    }
}
