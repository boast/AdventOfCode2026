package cc.erbse.aoc2026.lib;

import java.util.Collection;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;

@SuppressWarnings("unused")
public class Functions {
    private Functions() {
    }
    
    public static <T> int maxOf(final Collection<T> items, final ToIntFunction<T> func) {
        return items.stream()
                    .mapToInt(func)
                    .max()
                    .orElseThrow();
    }
    
    public static <T> int minOf(final Collection<T> items, final ToIntFunction<T> func) {
        return items.stream()
                    .mapToInt(func)
                    .min()
                    .orElseThrow();
    }
    
    public static <T> long maxOf(final Collection<T> items, final ToLongFunction<T> func) {
        return items.stream()
                    .mapToLong(func)
                    .max()
                    .orElseThrow();
    }
    
    public static <T> long minOf(final Collection<T> items, final ToLongFunction<T> func) {
        return items.stream()
                    .mapToLong(func)
                    .min()
                    .orElseThrow();
    }
    
    public static <T> double maxOf(final Collection<T> items, final ToDoubleFunction<T> func) {
        return items.stream()
                    .mapToDouble(func)
                    .max()
                    .orElseThrow();
    }
    
    public static <T> double minOf(final Collection<T> items, final ToDoubleFunction<T> func) {
        return items.stream()
                    .mapToDouble(func)
                    .min()
                    .orElseThrow();
    }
    
    public static int digits(final Integer value) {
        if (value == 0) {
            return 1;
        }
        return (int) Math.log10(Math.abs(value)) + 1;
    }
    
    public static int digits(final Long value) {
        if (value == 0L) {
            return 1;
        }
        return (int) Math.log10(Math.abs(value)) + 1;
    }
}
