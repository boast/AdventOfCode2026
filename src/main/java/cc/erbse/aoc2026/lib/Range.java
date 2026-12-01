package cc.erbse.aoc2026.lib;

public record Range(long min, long max) {
    public Range {
        if (min > max) {
            throw new IllegalArgumentException("min must be less than or equal to max");
        }
    }
    
    public static Range from(final String input) {
        final var parts = input.split("-");
        return new Range(Long.parseLong(parts[0]), Long.parseLong(parts[1]));
    }
    
    public Range merge(final Range other) {
        return new Range(Math.min(this.min, other.min), Math.max(this.max, other.max));
    }
    
    public boolean contains(final long value) {
        return value >= min && value <= max;
    }
    
    public long sizeInclusive() {
        return max - min + 1;
    }
}
