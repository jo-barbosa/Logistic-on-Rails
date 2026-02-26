package graphs;

/**
 * Defines the contract for weight objects associated with graph edges.
 * <p>
 * A graph weight encapsulates multiple quantitative attributes
 * that describe an edge, such as:
 * </p>
 * <ul>
 *     <li><b>distance</b> — used in shortest path algorithms</li>
 *     <li><b>capacity</b> — used in maximum flow or bottleneck computations</li>
 *     <li><b>cost</b> — used in minimum-cost routing or optimization tasks</li>
 * </ul>
 *
 * <p>
 * Any class implementing this interface must provide accessor methods
 * for these components. Implementations may choose to support a subset
 * of these values (e.g., a distance-only weight), but the methods must
 * still return valid numeric values (typically zero when unused).
 * </p>
 *
 * <p>
 * This interface is designed to allow different graph algorithms to
 * operate on generic weight types without knowing their internal structure.
 * </p>
 *
 *
 * @see EdgeWeights
 * @see Edge
 */
public interface GraphWeight {

    /**
     * Returns the distance component of the weight.
     *
     * @return the distance value
     */
    public double getDistance();

    /**
     * Returns the capacity component of the weight.
     *
     * @return the capacity value
     */
    public int getCapacity();

    /**
     * Returns the cost component of the weight.
     *
     * @return the cost value
     */
    public double getCost();
}
