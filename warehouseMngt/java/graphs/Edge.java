package graphs;

import java.util.Objects;

/**
 * Represents a connection (edge) between two vertices in a graph, optionally
 * containing a weight of type {@link GraphWeight}.
 *
 * <p>
 * Each edge stores:
 * </p>
 * <ul>
 *     <li>The origin vertex</li>
 *     <li>The destination vertex</li>
 *     <li>An associated weight (distance, capacity, cost)</li>
 * </ul>
 *
 * <p>
 * The class is immutable with respect to the origin and destination vertices,
 * but the edge weight may be modified after construction.
 * </p>
 *
 * @param <V> the vertex type
 * @param <E> the weight type, which must extend {@link GraphWeight}
 *
 * @see GraphWeight
 * @see Graph
 */
public class Edge<V, E extends GraphWeight> {
    /** Origin vertex of the edge. */
    final private V vOrig;

    /** Destination vertex of the edge. */
    final private V vDest;

    /** Edge weight containing distance, capacity, or cost information. */
    private E weight;

    /**
     * Constructs a new edge connecting two vertices with the given weight.
     *
     * @param vOrig  the origin vertex (must not be {@code null})
     * @param vDest  the destination vertex (must not be {@code null})
     * @param weight the edge weight; may be {@code null} depending on the graph type
     *               and extend {@code GraphWeight}
     *
     * @throws RuntimeException if either vertex is {@code null}
     */
    public Edge(V vOrig, V vDest, E weight) {
        if ((vOrig == null) || (vDest == null)) throw new RuntimeException("Edge vertices cannot be null!");
        this.vOrig = vOrig;
        this.vDest = vDest;
        this.weight = weight;
    }

    /**
     * Returns the origin vertex of this edge.
     *
     * @return the origin vertex
     */
    public V getVOrig() {
        return vOrig;
    }

    /**
     * Returns the destination vertex of this edge.
     *
     * @return the destination vertex
     */
    public V getVDest() {
        return vDest;
    }

    /**
     * Returns the weight object associated with this edge.
     *
     * @return the edge weight
     */
    public E getWeight() {
        return weight;
    }

    /**
     * Returns the cost value stored in the edge weight.
     *
     * @return the cost of the edge
     */
    public double getCost() {
        return weight.getCost();
    }

    /**
     * Returns the capacity value stored in the edge weight.
     *
     * @return the capacity of the edge
     */
    public int getCapacity() {
        return weight.getCapacity();
    }

    /**
     * Returns the distance value stored in the edge weight.
     *
     * @return the distance of the edge
     */
    public double getDistance() {
        return weight.getDistance();
    }


    /**
     * Sets a new weight for the edge.
     *
     * @param weight the new weight to assign
     */
    public void setWeight(E weight) {
        this.weight = weight;
    }

    /**
     * Returns a string representation of the edge, including origin,
     * destination, and weight values.
     *
     * @return a formatted string describing the edge
     */
    @Override
    public String toString() {
        return String.format("%s -> %s\nWeight: %s", vOrig, vDest, weight);
    }

    /**
     * Compares this edge with another object for equality.
     * <p>
     * Two edges are considered equal if they share the same origin and
     * destination vertices. Weight values are not considered for equality.
     * </p>
     *
     * @param o the object to compare with
     * @return {@code true} if the edges have the same endpoints, {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        @SuppressWarnings("unchecked") Edge<V, E> edge = (Edge<V, E>) o;
        return  vOrig.equals(edge.vOrig) &&
                vDest.equals(edge.vDest);
    }

    /**
     * Returns a hash code for this edge based on its origin and destination vertices.
     *
     * @return the hash code of the edge
     */
    @Override
    public int hashCode() {
        return Objects.hash(vOrig, vDest);
    }
}
