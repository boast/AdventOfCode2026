package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InputReaderTest {
    
    @Test
    void readDay() {
        final var actual = InputReader.readDay("01");
        
        assertThat(actual).isNotEmpty();
    }
}