package graphs;

import java.util.Comparator;
import java.util.function.BinaryOperator;

/**
 * Represents a collection of weight attributes associated with a graph edge.
 * <p>
 * An {@code EdgeWeights} instance may include:
 * </p>
 * <ul>
 *     <li><b>distance</b> — typically used in shortest path algorithms</li>
 *     <li><b>capacity</b> — used in maximum flow or bottleneck algorithms</li>
 *     <li><b>cost</b> — used in minimum-cost flow or weighted routing</li>
 * </ul>
 *
 * <p>
 * The class implements {@link GraphWeight}, allowing it to be used
 * as the weight type for generic graph edges. Various constructors
 * allow creating weight objects from individual components or by copying.
 * </p>
 *
 * <p>
 * Several predefined {@link Comparator} and {@link BinaryOperator} instances
 * are also provided to support algorithmic operations such as aggregation,
 * bottleneck computation, and sorting.
 * </p>
 *
 * @see GraphWeight
 * @see Edge
 */
public class EdgeWeights implements GraphWeight {

    private double distance;
    private int capacity;
    private double cost;

    /**
     * Constructs a complete weight object with distance, capacity, and cost.
     *
     * @param distance the distance value
     * @param capacity the capacity value
     * @param cost     the cost value
     */
    public EdgeWeights(double distance, int capacity, double cost) {
        this.distance = distance;
        this.capacity = capacity;
        this.cost = cost;
    }

    /**
     * Constructs a weight object using a single value that is interpreted as
     * either distance or cost.
     *
     * @param value       the numeric value
     * @param isDistance  {@code true} if the value represents distance,
     *                    {@code false} if it represents cost
     */
    public EdgeWeights(double value, boolean isDistance) {
        if (isDistance) {
            this.distance = value;
            this.cost = 0;
        } else {
            this.distance = 0;
            this.cost = value;
        }
        this.capacity = 0;
    }

    /**
     * Constructs a weight object with only a capacity value.
     *
     * @param capacity the capacity value
     */
    public EdgeWeights(int capacity) {
        this.capacity = capacity;
        this.cost = 0;
        this.distance = 0;
    }

    /**
     * Copy constructor for deep copying another {@code EdgeWeights} instance.
     *
     * @param other the weight object to copy
     */
    public EdgeWeights(EdgeWeights other) {
        this.distance = other.distance;
        this.capacity = other.capacity;
        this.cost = other.cost;
    }

    /**
     * Returns the distance component.
     *
     * @return the distance value
     */
    public double getDistance() {
        return distance;
    }

    /**
     * Returns the capacity component.
     *
     * @return the capacity value
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Returns the cost component.
     *
     * @return the cost value
     */
    public double getCost() {
        return cost;
    }

    /**
     * Sets the distance value.
     *
     * @param newDistance the new distance
     */
    public void setDistance(double newDistance) {
        this.distance = newDistance;
    }

    /**
     * Sets the capacity value.
     *
     * @param newCapacity the new capacity
     */
    public void setCapacity(int newCapacity) {
        this.capacity = newCapacity;
    }

    /**
     * Sets the cost value.
     *
     * @param newCost the new cost
     */
    public void setCost(double newCost) {
        this.cost = newCost;
    }

    /**
     * Returns a tab-separated string representation containing distance,
     * capacity, and cost.
     *
     * @return a string representation of this weight object
     */
    @Override
    public String toString() {
        return (distance + "\t" + capacity + "\t" + cost);
    }

    // ------------------------------------------------------------
    //  Comparators
    // ------------------------------------------------------------


    /**
     * Comparator that orders {@code EdgeWeights} by ascending distance.
     */
    public static final Comparator<EdgeWeights> BY_DISTANCE =
            Comparator.comparingDouble(EdgeWeights::getDistance);

    /**
     * Comparator that orders {@code EdgeWeights} by ascending cost.
     */
    public static final Comparator<EdgeWeights> BY_COST =
            Comparator.comparingDouble(EdgeWeights::getCost);

    /**
     * Comparator that orders {@code EdgeWeights} by descending capacity.
     */
    public static final Comparator<EdgeWeights> BY_CAPACITY_DESC =
            Comparator.comparingInt(EdgeWeights::getCapacity).reversed();

    public static final Comparator<Edge<?, EdgeWeights>> EDGE_BY_DISTANCE =
            Comparator.comparing(edge -> edge.getWeight().getDistance());

    // ------------------------------------------------------------
    //  Binary Operators (for reducing/combining weights)
    // ------------------------------------------------------------

    /**
     * Combines two weights by summing distances and costs, and taking the
     * minimum capacity.
     */
    public static final BinaryOperator<EdgeWeights> SUM_DISTANCE =
            (a, b) -> new EdgeWeights(
                    a.getDistance() + b.getDistance(),
                    Math.min(a.getCapacity(), b.getCapacity()),
                    a.getCost() + b.getCost()
            );


    /**
     * Combines two weights by summing costs and distances, and taking the
     * minimum capacity.
     */
    public static final BinaryOperator<EdgeWeights> SUM_COST =
            (a, b) -> new EdgeWeights(
                    a.getDistance() + b.getDistance(),
                    Math.min(a.getCapacity(), b.getCapacity()),
                    a.getCost() + b.getCost()
            );

    /**
     * Combines two weights where the resulting capacity represents the bottleneck
     * (i.e., the minimum capacity along a path).
     */
    public static final BinaryOperator<EdgeWeights> BOTTLENECK_CAPACITY =
            (a, b) -> new EdgeWeights(
                    a.getDistance() + b.getDistance(),
                    Math.min(a.getCapacity(), b.getCapacity()),
                    a.getCost() + b.getCost()
            );

    // ------------------------------------------------------------
    //  Equality & Hashing
    // ------------------------------------------------------------

    /**
     * Compares two {@code EdgeWeights} objects for structural equality.
     * <p>
     * Two weights are equal if all three components (distance, capacity, cost)
     * are equal.
     * </p>
     *
     * @param o the object to compare
     * @return {@code true} if the objects have equal components,
     *         {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EdgeWeights)) return false;
        EdgeWeights other = (EdgeWeights) o;
        return Double.compare(distance, other.distance) == 0 &&
                capacity == other.capacity &&
                Double.compare(cost, other.cost) == 0;
    }

    /**
     * Generates a hash code consistent with {@link #equals(Object)}.
     *
     * @return the computed hash code
     */
    @Override
    public int hashCode() {
        int result = Double.hashCode(distance);
        result = 31 * result + Integer.hashCode(capacity);
        result = 31 * result + Double.hashCode(cost);
        return result;
    }
}
