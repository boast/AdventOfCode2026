package cc.erbse.aoc2026.lib;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Union-find: keeps elements in disjoint groups and merges groups in nearly constant time.
 * <p>
 * Every group is a tree, its root is the representative. {@link #find} walks up to the root and then points every
 * element on the way directly at it (path compression). {@link #union} hangs the smaller tree below the larger one
 * (union by size), so trees stay flat.
 * <p>
 * Why it works: elements are in the same group exactly when they lead to the same root, so merging two groups only
 * needs one pointer from root to root. Union by size keeps every tree at most {@code log n} high (an element only
 * gets deeper when its tree at least doubles), and path compression flattens whatever {@code find} walks through.
 * Together the cost per operation is practically constant.
 * <p>
 * Use when: connections are added one by one and you repeatedly ask "are these already connected?" or "how big are
 * the circuits now?", e.g. Kruskal's minimum spanning tree.
 * <pre>{@code
 * var circuits = new DisjointSet<>(boxes);
 * pairs(boxes).sorted(byDistance).limit(1000).forEach(p -> circuits.union(p.first(), p.second()));
 * circuits.sets().stream().map(Set::size)...
 * }</pre>
 *
 * @param <T> element type, needs proper {@code equals}/{@code hashCode}
 */
public class DisjointSet<T> {

    private final Map<T, T>       parents = new HashMap<>();
    private final Map<T, Integer> sizes   = new HashMap<>();

    /**
     * Empty union-find, elements are added on first use.
     */
    public DisjointSet() {
    }

    /**
     * Union-find with every element in its own group.
     *
     * @param elements initial elements
     */
    public DisjointSet(final Collection<T> elements) {
        elements.forEach(this::add);
    }

    /**
     * Adds an element as its own group, does nothing if it is already known.
     *
     * @param element element to add
     */
    public void add(final T element) {
        if (!parents.containsKey(element)) {
            parents.put(element, element);
            sizes.put(element, 1);
        }
    }

    /**
     * Representative of the element's group. Two elements are in the same group if they have the same
     * representative. Unknown elements are added first.
     *
     * @param element any element
     * @return the root of its group
     */
    public T find(final T element) {
        add(element);
        var root = element;
        while (!parents.get(root).equals(root)) {
            root = parents.get(root);
        }
        var current = element;
        while (!current.equals(root)) {
            final var next = parents.get(current);
            parents.put(current, root);
            current = next;
        }
        return root;
    }

    /**
     * Merges the groups of both elements.
     * <pre>{@code
     * if (circuits.union(a, b) && circuits.count() == 1) { lastConnection = ...; }
     * }</pre>
     *
     * @param a element of the first group
     * @param b element of the second group
     * @return {@code true} if two groups were merged, {@code false} if both already were in the same group
     */
    public boolean union(final T a, final T b) {
        final var rootA = find(a);
        final var rootB = find(b);
        if (rootA.equals(rootB)) {
            return false;
        }
        final var larger  = sizes.get(rootA) >= sizes.get(rootB) ? rootA : rootB;
        final var smaller = larger.equals(rootA) ? rootB : rootA;
        parents.put(smaller, larger);
        sizes.put(larger, sizes.get(larger) + sizes.remove(smaller));
        return true;
    }

    /**
     * Whether both elements are in the same group.
     *
     * @param a first element
     * @param b second element
     * @return {@code true} if they are connected
     */
    public boolean connected(final T a, final T b) {
        return find(a).equals(find(b));
    }

    /**
     * Number of elements in the element's group.
     *
     * @param element any element
     * @return group size, at least {@code 1}
     */
    public int sizeOf(final T element) {
        return sizes.get(find(element));
    }

    /**
     * Number of groups.
     *
     * @return group count, {@code 1} means everything is connected
     */
    public int count() {
        return sizes.size();
    }

    /**
     * All groups with their elements.
     *
     * @return one set per group
     */
    public Collection<Set<T>> sets() {
        return parents.keySet()
                .stream()
                .collect(Collectors.groupingBy(this::find, Collectors.toSet()))
                .values();
    }
}
