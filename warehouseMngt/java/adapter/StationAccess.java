package adapter;


/**
 * Adapts a KD-tree value (V) to the fields needed by filters and sorting.
 * @param <V> the KD-tree value type (for example, a Station domain object)
 */
public interface StationAccess<V> {
    /**
     * Returns the display name for the value. Used for deterministic tie-breaking
     * and for human-readable output.
     *
     * @param v the value instance
     * @return a non-null name string for the value
     */
    String name(V v);

    /**
     * Returns the ISO 3166-1 alpha-2 country code for the value (e.g. "PT", "ES").
     *
     * @param v the value instance
     * @return a 2-letter country code, or a canonical value such as {@code "ALL"} when not filtering by country
     */
    String country(V v);

    /**
     * Indicates whether the value represents a city station.
     *
     * @param v the value instance
     * @return {@code true} if the value is a city station, {@code false} otherwise
     */
    boolean isCity(V v);

    /**
     * Indicates whether the value represents a main station.
     *
     * @param v the value instance
     * @return {@code true} if the value is a main station, {@code false} otherwise
     */
    boolean isMainStation(V v);
}
