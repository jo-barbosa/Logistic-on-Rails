package graphs;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Abstract base class providing common functionality for graph implementations.
 * <p>
 * This class implements the core behavior shared by all graphs in the system,
 * including vertex management, edge counting, vertex lookup operations, and
 * equality comparison. Concrete subclasses are responsible for implementing
 * storage of edges and the methods defined in {@link Graph}.
 * </p>
 *
 * <p>
 * The graph stores vertices in an internal {@link ArrayList} to maintain
 * a consistent numeric key for each vertex, allowing efficient index-based
 * lookup through the {@link #key(Object)} and {@link #vertex(int)} methods.
 * </p>
 *
 * <p>
 * This class supports both directed and undirected graphs, controlled by the
 * {@code isDirected} flag provided at construction.
 * </p>
 *
 * @param <V> the vertex type
 * @param <E> the edge weight type, which must implement {@link GraphWeight}
 *
 * @see Graph
 * @see GraphWeight
 */

public abstract class CommonGraph <V,E extends GraphWeight> implements Graph<V,E> {
    protected int numVerts;
    protected int numEdges;
    protected final boolean isDirected;
    protected ArrayList<V> vertices;       // Used to maintain a numeric key to each vertex

    /**
     * Constructs a new graph with the specified direction property.
     *
     * @param directed {@code true} if the graph is directed,
     *                 {@code false} if the graph is undirected
     */
    public CommonGraph(boolean directed) {
        numVerts = 0;
        numEdges = 0;
        isDirected = directed;
        vertices = new ArrayList<>();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isDirected() {
        return isDirected;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int numVertices() {
        return numVerts;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ArrayList<V> vertices() {
        return new ArrayList<>(vertices);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean validVertex(V vert) { return vertices.contains(vert);   }

    /**
     * {@inheritDoc}
     */
    @Override
    public int key(V vert) {
        return vertices.indexOf(vert);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public V vertex(int key) {
        if ((key < 0) || (key>=numVerts)) return null;
        return vertices.get(key);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public V vertex(Predicate<V> p) {
        for (V v : vertices) {
            if (p.test(v)) return v;
        }
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int numEdges() {
        return numEdges;
    }

    /**
     * Copies all vertices and edges from one graph to another.
     * <p>
     * The operation preserves all graph structure but duplicates the underlying
     * vertex and edge storage into the destination graph.
     * </p>
     *
     * @param from the source graph
     * @param to   the destination graph
     */

    protected void copy(Graph <V,E> from, Graph <V,E> to) {
        //insert all vertices
        for (V v : from.vertices()) {
            to.addVertex(v);
        }

        //insert all edges
        for (Edge<V, E> e : from.edges()) {
            to.addEdge(e.getVOrig(), e.getVDest(), e.getWeight());
        }
    }

    /**
     * Compares this graph with another object for structural equality.
     * <p>
     * Two graphs are considered equal if:
     * </p>
     * <ul>
     *     <li>They contain the same number of vertices and edges</li>
     *     <li>They have the same directed/undirected property</li>
     *     <li>They contain equal sets of vertices</li>
     *     <li>They contain equal sets of edges</li>
     * </ul>
     *
     * @param otherObj the object to compare with
     * @return {@code true} if the two graphs represent the same structure,
     *         {@code false} otherwise
     */

    @Override
    public boolean equals(Object otherObj) {

        if (this == otherObj)
            return true;

        if (!(otherObj instanceof Graph<?, ?>))
            return false;

        @SuppressWarnings("unchecked") Graph<V, E> otherGraph = (Graph<V, E>) otherObj;

        if (numVerts != otherGraph.numVertices() || numEdges != otherGraph.numEdges() || isDirected() != otherGraph.isDirected())
            return false;

        // graph must have same vertices
        Collection<V> tvc = this.vertices();
        tvc.removeAll(otherGraph.vertices());
        if (tvc.size() > 0 ) return false;

        // graph must have same edges
        Collection<Edge<V, E>> tec = this.edges();
        tec.removeAll(otherGraph.edges());
        return (tec.size() == 0);
    }

    /**
     * Creates a deep copy of the graph.
     *
     * @return a new graph instance that replicates the structure and data of this graph
     */
    public abstract Graph<V, E> clone();

    /**
     * Computes a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code of this graph
     */
    @Override
    public int hashCode() {
        return Objects.hash(numVerts, numEdges, isDirected, vertices);
    }
}
