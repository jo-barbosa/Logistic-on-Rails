package graphs;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.Queue;

/**
 * Implementation of the Edmonds–Karp algorithm for computing the maximum flow
 * between a source and sink vertex in a directed graph.
 * <p>
 * Edmonds–Karp is a specific implementation of the Ford–Fulkerson method that uses
 * BFS (breadth-first search) to find the shortest augmenting path (in terms of edge count)
 * in the residual graph.
 *
 * <V> the type representing vertices
 * <E> the type representing edge weight/capacity (must implement {@link GraphWeight})
 */
public class EdmondsKarpAlgorithm {


    /**
     * Computes the maximum flow between a source vertex and a sink vertex in the given graph.
     *
     * @param graph  the graph where flow is computed
     * @param source the source vertex (must exist in the graph)
     * @param sink   the sink vertex (must exist in the graph)
     * @return the maximum possible flow from {@code source} to {@code sink}
     *
     * @throws IllegalArgumentException if source or sink are not valid vertices in the graph
     */
    public static <V, E extends GraphWeight> int maxFlow(Graph<V, E> graph, V source, V sink) {
        if (!graph.validVertex(source) || !graph.validVertex(sink)) {
            throw new IllegalArgumentException("Source or sink is not a valid vertex in the graph.");
        }

        final int numVertices = graph.numVertices();
        final int sourceKey = graph.key(source);
        final int sinkKey = graph.key(sink);

        if (sourceKey == sinkKey) return 0; // flow from a vertex to itself is zero

        // ========== Build residualCapacity matrix
        int[][] residualCapacity = new int[numVertices][numVertices];

        for (Edge<V, E> edge : graph.edges()) {
            int u = graph.key(edge.getVOrig());
            int v = graph.key(edge.getVDest());
            residualCapacity[u][v] += edge.getCapacity();
        }

        int maxFlow = 0;
        int[] parent = new int[numVertices];

        // ==========  Repeatedly find augmenting paths and push flow through them
        while (bfsResidual(graph, residualCapacity, sourceKey, sinkKey, parent)) {

            // Find minimum residualCapacity capacity along that path
            int v = sinkKey;
            int u = parent[v];

            // Initialize with the capacity of the first edge
            int pathFlow = residualCapacity[u][v];

            while (v != sourceKey) {
                int prev = parent[v];
                pathFlow = Math.min(pathFlow, residualCapacity[prev][v]);
                v = prev;
            }

            // Update residualCapacity capacities along the path
            v = sinkKey;
            while (v != sourceKey) {
                u = parent[v];
                residualCapacity[u][v] -= pathFlow; // reduce forward capacity
                residualCapacity[v][u] += pathFlow; // increase backward capacity
                v = u;
            }

            // Add path flow to total flow
            maxFlow += pathFlow;
        }

        return maxFlow;
    }

    private static <V, E extends GraphWeight> boolean bfsResidual(Graph<V, E> g,
                                           int[][] residual,
                                           int sourceKey, int sinkKey,
                                           int[] parent) {
        int n = g.numVertices();
        boolean[] visited = new boolean[n];

        for (int i = 0; i < parent.length; i++) {
            parent[i] = -1;
        }


        Queue<Integer> q = new LinkedList<>();
        q.add(sourceKey);
        visited[sourceKey] = true;

        while (!q.isEmpty()) {
            int u = q.remove();

            // explore all possible v in residual graph
            for (int v = 0; v < n; v++) {
                if (!visited[v] && residual[u][v] > 0) {
                    visited[v] = true;
                    parent[v] = u;
                    if (v == sinkKey) {
                        return true; // reached sink
                    }
                    q.add(v);
                }
            }
        }
        return false; // no augmenting path
    }
}
