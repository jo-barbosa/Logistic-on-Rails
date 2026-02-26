package graphs.map;

import graphs.Edge;
import graphs.GraphWeight;

import java.util.*;

/**
 * Represents an internal vertex structure used in {@link MapGraph}.
 * <p>
 * A {@code MapVertex} stores:
 * </p>
 * <ul>
 *     <li>The vertex value (of generic type {@code V})</li>
 *     <li>A mapping of adjacent vertices to the outgoing {@link Edge} objects</li>
 * </ul>
 *
 * <p>
 * Each vertex maintains its outgoing connections in a {@link LinkedHashMap},
 * which preserves insertion order and provides efficient lookup.
 * </p>
 *
 * @param <V> the vertex value type
 * @param <E> the edge weight type, extending {@link GraphWeight}
 *
 * @see MapGraph
 * @see Edge
 * @see GraphWeight
 */
public class MapVertex<V, E extends GraphWeight> {

    /** The stored vertex element. */
    final private V element;

    /** Map of adjacent vertices and their corresponding outgoing edges. */
    final private Map<V, Edge<V, E>> outVerts;    // Adjacent vertices

    /**
     * Creates a new vertex wrapper containing the given vertex value.
     *
     * @param vert the vertex element to store; must not be {@code null}
     *
     * @throws RuntimeException if the provided element is {@code null}
     */
    public MapVertex(V vert) {
        if (vert == null) throw new RuntimeException("Vertice information cannot be null!");
        element = vert;
        outVerts = new LinkedHashMap<>();
    }

    /**
     * Returns the vertex element wrapped by this object.
     *
     * @return the vertex element
     */
    public V getElement() {
        return element;
    }

    /**
     * Adds an outgoing edge to an adjacent vertex.
     *
     * @param vAdj the adjacent vertex
     * @param edge the edge connecting this vertex to {@code vAdj}
     */
    public void addAdjVert(V vAdj, Edge<V, E> edge) {
        outVerts.put(vAdj, edge);
    }

    /**
     * Removes the outgoing edge to the specified adjacent vertex, if present.
     *
     * @param vAdj the adjacent vertex whose edge will be removed
     */
    public void remAdjVert(V vAdj) {
        outVerts.remove(vAdj);
    }

    /**
     * Retrieves the outgoing edge connecting this vertex to the given adjacent vertex.
     *
     * @param vAdj the adjacent vertex
     * @return the corresponding edge, or {@code null} if no edge exists
     */
    public Edge<V, E> getEdge(V vAdj) {
        return outVerts.get(vAdj);
    }

    /**
     * Returns the number of outgoing edges from this vertex.
     *
     * @return the number of adjacent vertices
     */
    public int numAdjVerts() {
        return outVerts.size();
    }

    /**
     * Returns a collection of all adjacent vertices.
     * <p>
     * The returned collection is a copy and is safe to modify.
     * </p>
     *
     * @return a list of all adjacent vertices
     */
    public Collection<V> getAllAdjVerts() {
        return new ArrayList<>(outVerts.keySet());
    }

    /**
     * Returns a collection of all outgoing edges from this vertex.
     * <p>
     * The returned collection is a copy and is safe to modify.
     * </p>
     *
     * @return a list of all outgoing edges
     */
    public Collection<Edge<V, E>> getAllOutEdges() {
        return new ArrayList<>(outVerts.values());
    }

    /**
     * Returns a string representation of the vertex and its outgoing edges.
     *
     * @return a textual description of the vertex and its adjacency list
     */
    @Override
    public String toString() {
        String st = element + ": \n";
        if (!outVerts.isEmpty())
            for (V vert : outVerts.keySet())
                st += outVerts.get(vert);

        return st;
    }
}

