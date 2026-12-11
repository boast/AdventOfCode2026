package cc.erbse.aoc2026.lib;

/**
 * Two items belonging together, e.g. an unordered pair from {@link CollectionUtils#pairs(java.util.List)}.
 *
 * @param first  first item
 * @param second second item
 * @param <T>    item type
 */
public record Pair<T>(T first, T second) {
}
