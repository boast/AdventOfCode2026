package cc.erbse.aoc2026.lib;

import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Aggregations and combinations over collections that the JDK lacks.
 */
public class CollectionUtils {
    private CollectionUtils() {
    }

    /**
     * Largest {@code int} property of all items.
     * <pre>{@code
     * maxOf(lines, String::length);
     * }</pre>
     *
     * @param items non-empty items
     * @param func  property to compare
     * @param <T>   item type
     * @return the maximum property value
     * @throws NoSuchElementException if {@code items} is empty
     */
    public static <T> int maxOf(final Collection<T> items, final ToIntFunction<T> func) {
        return items.stream()
                .mapToInt(func)
                .max()
                .orElseThrow();
    }

    /**
     * Smallest {@code int} property of all items.
     *
     * @param items non-empty items
     * @param func  property to compare
     * @param <T>   item type
     * @return the minimum property value
     * @throws NoSuchElementException if {@code items} is empty
     */
    public static <T> int minOf(final Collection<T> items, final ToIntFunction<T> func) {
        return items.stream()
                .mapToInt(func)
                .min()
                .orElseThrow();
    }

    /**
     * Largest {@code long} property of all items.
     * <pre>{@code
     * maxOf(points, Point::x);
     * }</pre>
     *
     * @param items non-empty items
     * @param func  property to compare
     * @param <T>   item type
     * @return the maximum property value
     * @throws NoSuchElementException if {@code items} is empty
     */
    public static <T> long maxOf(final Collection<T> items, final ToLongFunction<T> func) {
        return items.stream()
                .mapToLong(func)
                .max()
                .orElseThrow();
    }

    /**
     * Smallest {@code long} property of all items.
     *
     * @param items non-empty items
     * @param func  property to compare
     * @param <T>   item type
     * @return the minimum property value
     * @throws NoSuchElementException if {@code items} is empty
     */
    public static <T> long minOf(final Collection<T> items, final ToLongFunction<T> func) {
        return items.stream()
                .mapToLong(func)
                .min()
                .orElseThrow();
    }

    /**
     * Largest {@code double} property of all items.
     *
     * @param items non-empty items
     * @param func  property to compare
     * @param <T>   item type
     * @return the maximum property value
     * @throws NoSuchElementException if {@code items} is empty
     */
    public static <T> double maxOf(final Collection<T> items, final ToDoubleFunction<T> func) {
        return items.stream()
                .mapToDouble(func)
                .max()
                .orElseThrow();
    }

    /**
     * Smallest {@code double} property of all items.
     *
     * @param items non-empty items
     * @param func  property to compare
     * @param <T>   item type
     * @return the minimum property value
     * @throws NoSuchElementException if {@code items} is empty
     */
    public static <T> double minOf(final Collection<T> items, final ToDoubleFunction<T> func) {
        return items.stream()
                .mapToDouble(func)
                .min()
                .orElseThrow();
    }

    /**
     * The one and only item, fails loudly otherwise.
     * <p>
     * Use when: the puzzle guarantees exactly one answer and a silent {@code findFirst()} would hide a bug.
     * <pre>{@code
     * single(spans).interval().from();
     * }</pre>
     *
     * @param items collection expected to hold exactly one item
     * @param <T>   item type
     * @return the single item
     * @throws NoSuchElementException if there are zero or several items
     */
    public static <T> T single(final Collection<T> items) {
        return single(items, _ -> true);
    }

    /**
     * The one and only item matching the filter, fails loudly otherwise.
     * <pre>{@code
     * single(network.lights(), light -> isEquidistant(light));
     * }</pre>
     *
     * @param items  items to search
     * @param filter condition exactly one item must fulfil
     * @param <T>    item type
     * @return the single matching item
     * @throws NoSuchElementException if no or several items match
     */
    public static <T> T single(final Collection<T> items, final Predicate<T> filter) {
        final var matches = items.stream()
                .filter(filter)
                .limit(2)
                .toList();
        if (matches.size() != 1) {
            throw new NoSuchElementException(matches.isEmpty() ? "No match" : "More than one match");
        }
        return matches.getFirst();
    }

    /**
     * Every unordered pair of distinct positions, each pair once: {@code [a, b, c]} gives {@code (a,b) (a,c) (b,c)}.
     * <p>
     * Use when: "connect the closest junction boxes", "largest rectangle between two red tiles", any all-pairs check.
     * <p>
     * Why it works: each item is only combined with the items after it, so {@code (b, a)} is never produced once
     * {@code (a, b)} was, and no item is paired with itself.
     * <pre>{@code
     * pairs(boxes).sorted(comparing(p -> p.first().squaredDistanceTo(p.second()))).limit(1000);
     * }</pre>
     *
     * @param items items to combine, order defines which item is {@code first}
     * @param <T>   item type
     * @return lazy stream of {@code n * (n - 1) / 2} pairs
     */
    public static <T> Stream<Pair<T>> pairs(final List<T> items) {
        return IntStream.range(0, items.size())
                .boxed()
                .flatMap(i -> items.subList(i + 1, items.size())
                        .stream()
                        .map(second -> new Pair<>(items.get(i), second)));
    }
}
