package service;

import domain.StationVertex;
import graphs.Edge;
import graphs.EdgeWeights;
import graphs.Graph;

import java.util.Arrays;
import java.util.LinkedList;

/**
 * Service responsible for calculating Risk-Aware Shortest Paths.
 * <p>
 * This service implements the <b>Bellman-Ford algorithm</b> to handle edge costs
 * that combine distance and penalties/bonuses (which may result in negative weights).
 * It also detects negative cycles.
 * </p>
 */
public class RiskAwarePathService {

    /**
     * Inner class to represent the result of the path finding operation.
     * Encapsulates the path, the cost, and whether a negative cycle was found.
     */
    public static class PathResult {
        private final LinkedList<StationVertex> path;
        private final double totalCost;
        private final boolean hasNegativeCycle;

        public PathResult(LinkedList<StationVertex> path, double totalCost, boolean hasNegativeCycle) {
            this.path = path;
            this.totalCost = totalCost;
            this.hasNegativeCycle = hasNegativeCycle;
        }

        public LinkedList<StationVertex> getPath() { return path; }
        public double getTotalCost() { return totalCost; }
        public boolean hasNegativeCycle() { return hasNegativeCycle; }
    }

    /**
     * Calculates the shortest path between two stations using the Bellman-Ford algorithm.
     * <p>
     * The function computes the shortest path from the source vertex to the destination vertex.
     * It can handle graphs with negative weights but no negative cycles.
     * If a negative cycle is reachable from the source, it is reported.
     * </p>
     *
     * @param graph  The railway network graph.
     * @param vOrig  The source station.
     * @param vDest  The destination station.
     * @return A PathResult containing the path, cost, or the negative cycle if one exists.
     */
    public PathResult calculateShortestPath(Graph<StationVertex, EdgeWeights> graph, StationVertex vOrig, StationVertex vDest) {
        if (!graph.validVertex(vOrig) || !graph.validVertex(vDest)) {
            return new PathResult(new LinkedList<>(), 0.0, false);
        }

        int numVerts = graph.numVertices();
        double[] dist = new double[numVerts];
        int[] predecessors = new int[numVerts];

        // Step 1: Initialize distances from source to all other vertices as INFINITE
        Arrays.fill(dist, Double.MAX_VALUE);
        Arrays.fill(predecessors, -1);

        int sourceIndex = graph.key(vOrig);
        dist[sourceIndex] = 0;

        // Step 2: Relax all edges |V| - 1 times.
        // A simple shortest path from source to any other vertex can have at most |V| - 1 edges.
        for (int i = 1; i < numVerts; i++) {
            boolean updated = false;
            for (StationVertex u : graph.vertices()) {
                int uIndex = graph.key(u);

                // If vertex u is not reachable, skip it
                if (dist[uIndex] == Double.MAX_VALUE) continue;

                for (Edge<StationVertex, EdgeWeights> edge : graph.outgoingEdges(u)) {
                    StationVertex v = edge.getVDest();
                    int vIndex = graph.key(v);
                    double weight = edge.getWeight().getCost();

                    if (dist[uIndex] + weight < dist[vIndex]) {
                        dist[vIndex] = dist[uIndex] + weight;
                        predecessors[vIndex] = uIndex;
                        updated = true;
                    }
                }
            }
            // If no distance was updated, then the shortest paths have been finalized
            if (!updated) break;
        }

        // Step 3: Check for negative-weight cycles.
        // The above step guarantees shortest distances if the graph doesn't contain
        // negative weight cycles. If we get a shorter path, then there is a cycle.
        for (StationVertex u : graph.vertices()) {
            int uIndex = graph.key(u);
            if (dist[uIndex] == Double.MAX_VALUE) continue;

            for (Edge<StationVertex, EdgeWeights> edge : graph.outgoingEdges(u)) {
                StationVertex v = edge.getVDest();
                int vIndex = graph.key(v);
                double weight = edge.getWeight().getCost();

                if (dist[uIndex] + weight < dist[vIndex]) {
                    // Negative cycle detected
                    LinkedList<StationVertex> cyclePath = reconstructNegativeCycle(graph, predecessors, vIndex);
                    return new PathResult(cyclePath, Double.NEGATIVE_INFINITY, true);
                }
            }
        }

        // Step 4: Reconstruct the path from source to destination
        LinkedList<StationVertex> path = new LinkedList<>();
        int targetIndex = graph.key(vDest);

        if (dist[targetIndex] == Double.MAX_VALUE) {
            // Destination is unreachable
            return new PathResult(path, Double.MAX_VALUE, false);
        }

        reconstructPath(graph, predecessors, sourceIndex, targetIndex, path);

        return new PathResult(path, dist[targetIndex], false);
    }

    // Helper to reconstruct the path from source to destination
    private void reconstructPath(Graph<StationVertex, EdgeWeights> graph, int[] predecessors, int sourceIndex, int targetIndex, LinkedList<StationVertex> path) {
        int curr = targetIndex;
        while (curr != -1) {
            path.addFirst(graph.vertex(curr));
            if (curr == sourceIndex) break;
            curr = predecessors[curr];
        }
    }

    // Helper to extract the negative cycle loop
    private LinkedList<StationVertex> reconstructNegativeCycle(Graph<StationVertex, EdgeWeights> graph, int[] predecessors, int startNodeIndex) {
        LinkedList<StationVertex> cycle = new LinkedList<>();
        int numVerts = graph.numVertices();

        // Trace back V times to ensure we are inside the cycle loop
        int curr = startNodeIndex;
        for (int i = 0; i < numVerts; i++) {
            curr = predecessors[curr];
        }

        // Capture the cycle vertices
        int cycleStart = curr;
        cycle.addFirst(graph.vertex(curr));
        curr = predecessors[curr];

        while (curr != cycleStart && curr != -1) {
            cycle.addFirst(graph.vertex(curr));
            curr = predecessors[curr];
        }
        cycle.addFirst(graph.vertex(cycleStart)); // Close the loop
        return cycle;
    }
}