package domain;

/**
 * Value object representing a coordinate in the warehouse layout.
 *
 * <p>Coordinates are expressed as an aisle (a) and a bay (b). This record is immutable
 * and provides a simple textual representation via {@link #toString()}.</p>
 *
 * @param a the aisle index (non-negative)
 * @param b the bay index (non-negative)
 */
public record Coordinate(int a, int b) {
    /**
     * Canonical compact constructor which validates input.
     *
     * @throws IllegalArgumentException if either aisle or bay is negative
     */
    public Coordinate {
        if (a < 0 || b < 0) {
            throw new IllegalArgumentException("aisle and bay must be non-negative: a=" + a + ", b=" + b);
        }
    }

    /**
     * Returns a short string representation of this coordinate in the form {@code "(a,b)"}.
     *
     * @return a string representing the aisle and bay of this coordinate
     */
    @Override
    public String toString() {
        return "(" + a + "," + b + ")";
    }
}