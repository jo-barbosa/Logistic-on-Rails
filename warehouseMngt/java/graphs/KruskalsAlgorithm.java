package graphs;

import graphs.map.MapGraph;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

/**
 * Kruskal's algorithm implementation for computing a Minimum Spanning Tree (MST).
 * <p>
 * This implementation expects an <b>undirected</b> weighted graph and returns a new graph
 * containing the MST (or a minimum spanning forest if the input graph is disconnected).
 *
 * <p><b>Cycle detection strategy:</b>
 * Instead of using Union-Find (Disjoint Set), this version detects cycles by running a
 * depth-first search (DFS) on the partially built MST for each candidate edge and checking
 * whether the destination vertex is already reachable from the origin vertex.
 *
 */
public class KruskalsAlgorithm {

    /**
     * Computes the Minimum Spanning Tree (MST) of the given undirected graph using Kruskal's algorithm.
     * <p>
     * The algorithm:
     * <ol>
     *   <li>Creates an empty undirected graph {@code mst}</li>
     *   <li>Adds all vertices from {@code g} into {@code mst}</li>
     *   <li>Sorts all edges of {@code g} by weight (using the provided comparator)</li>
     *   <li>Iterates edges in ascending order and adds an edge if it does not create a cycle</li>
     * </ol>
     * If {@code g} is disconnected, the result is a minimum spanning <i>forest</i>.
     *
     * @param g          input graph (must be undirected)
     * @param comparator comparator used to sort edge weights (e.g., by distance)
     * @param <V>        vertex type
     * @param <E>        edge weight type (must implement {@link GraphWeight})
     * @return a new graph containing the MST (or spanning forest) of {@code g}
     *
     * @throws IllegalArgumentException if {@code g} is directed
     * @throws NullPointerException     if {@code g} or {@code comparator} is {@code null}
     */
    public static <V, E extends GraphWeight> Graph<V,E> minimumSpanningTree(Graph<V, E> g, Comparator<E> comparator) {
       if (g.isDirected()) {
           throw new IllegalArgumentException("Kruskal algorithm requires an undirected graph.");
       }

        // 1. Create empty MST graph
        Graph<V, E> mst = new MapGraph<>(false);

        // 2. Add all vertices
        for (V v : g.vertices()) {
            mst.addVertex(v);
        }

        // 3. Get all edges and sort them by weight
        List<Edge<V, E>> edges = new ArrayList<>(g.edges());
        edges.sort(Comparator.comparing(Edge::getWeight, comparator));

        // 4. Process edges in ascending order
        for (Edge<V, E> e : edges) {

            V vOrig = e.getVOrig();
            V vDest = e.getVDest();

            // Check if adding this edge creates a cycle:
            // If vDest NOT reachable from vOrig in mst → safe edge
            LinkedList<V> reachable = Algorithms.DepthFirstSearch(mst, vOrig);

            if (reachable == null) continue;

            if (!reachable.contains(vDest)) {
                mst.addEdge(vOrig, vDest, e.getWeight());
            }
        }

        return mst;
    }

}
