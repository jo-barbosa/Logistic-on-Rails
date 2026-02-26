package domain;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.Objects;

/**
 * This class represents the "Element" (E) to be stored in AVL<E>.
 * It "disguises" a Key-Value pair (K, V) to fit into a Set-based model.
 *
 * @param <K> The type of the search Key (e.g., Double, TimezoneCountryKey).
 * @param <V> The type of the Value to be stored in the list (e.g., Station).
 */
public class IndexNode<K extends Comparable<K>, V extends Comparable<V>>
        implements Comparable<IndexNode<K, V>> {

    // The Key (e.g., 40.5)
    private final K key;

    // The Value (the list of stations)
    private SortedSet<V> values;


    /**
     * Used ONLY to create a search object (for the .find() method).
     * @param key The key to search for.
     */
    public IndexNode(K key) {
        this.key = key;
        this.values = null; // No list needed for searching
    }

    /**
     * Constructor to create a NEW node with its first value.
     * @param key The key for this new node.
     * @param firstValue The first value
     */
    public IndexNode(K key, V firstValue) {
        this.key = key;
        // "Lazy Initialization" happens here, at the moment of creation.
        this.values = new TreeSet<>();
        this.values.add(firstValue);
    }

    /**
     * Gets the key for this node.
     * @return The key (K).
     */
    public K getKey() {
        return key;
    }

    /**
     * Gets the set of values.
     * @return The SortedSet<V> of values.
     */
    public SortedSet<V> getValues() {
        return values;
    }

    /**
     * Inserts a new value into this node's set.
     * @param value The value (V) to add.
     */
    public void insertValue(V value) {
        if (this.values == null) {
            this.values = new TreeSet<>();
        }

        // The TreeSet handles sorting and duplicate checks
        this.values.add(value);
    }


    /**
     * The `compareTo` method that the `AVL<E>` will use.
     * It compares ONLY the key (K).
     */
    @Override
    public int compareTo(IndexNode<K, V> other) {
        return this.key.compareTo(other.key);
    }

    /**
     * The `equals` method that your `BST/AVL.find(E)` will use.
     * Must be consistent with `compareTo`, therefore
     * it compares ONLY the key (K).
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        @SuppressWarnings("unchecked")
        IndexNode<K, V> that = (IndexNode<K, V>) obj;

        return this.key.equals(that.key);
    }

    /**
     * The `hashCode`
     * Based ONLY on the key.
     */
    @Override
    public int hashCode() {
        return Objects.hash(key);
    }
}