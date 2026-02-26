package service;

import graphs.Algorithms;
import graphs.Edge;
import graphs.EdgeWeights;
import graphs.Graph;
import graphs.matrix.MatrixGraph;

import java.util.*;

public class HubScoreService {
    private static final double WEIGHT_BETWEENNESS = 0.35;
    private static final double WEIGHT_CLOSENESS = 0.35;
    private static final double WEIGHT_STRENGTH = 0.30;
    private static final double EPSILON = 0.0001; // Tolerance for double comparisons

    /**
     * Inner class to hold the stats for a single station.
     */
    public static class HubStats<V> {
        private V station;
        private int degree;
        private double strength;
        private double closeness;
        private double betweenness;
        private double normalizedStrength;
        private double normalizedCloseness;
        private double normalizedBetweenness;
        private double hubScore;

        public HubStats(V station) {
            this.station = station;
        }

        public V getStation() { return station; }
        public int getDegree() { return degree; }
        public double getStrength() { return strength; }
        public double getCloseness() { return closeness; }
        public double getBetweenness() { return betweenness; }
        public double getNormalizedStrength() { return normalizedStrength; }
        public double getNormalizedCloseness() { return normalizedCloseness; }
        public double getNormalizedBetweenness() { return normalizedBetweenness; }
        public double getHubScore() { return hubScore; }

        @Override
        public String toString() {
            return String.format("Station: %s | Deg: %d | Str: %.4f | Betw: %.4f | Clos: %.4f | SCORE: %.4f",
                    station.toString(), degree, normalizedStrength, normalizedBetweenness, normalizedCloseness, hubScore);
        }
    }
    /**
     * Analyzes the given graph to compute hub scores for each station.
     *
     * @param graph The graph representing stations and their connections.
     * @param <V>   The type of the vertices in the graph.
     * @return A list of HubStats ordered by hub score in descending order.
     */
    public <V> List<HubStats<V>> analyzeHubs(Graph<V, EdgeWeights> graph) {

        System.out.println("Starting analysis...");
        long startTime = System.currentTimeMillis();

        List<V> vertices = graph.vertices();
        int numberOfVertices = vertices.size();
        boolean isDirected = graph.isDirected();

        // 1. Stats Array (Fast access by index)
        // Instead of a slow HashMap, we use a simple array.
        HubStats<V>[] statsArr = new HubStats[numberOfVertices];
        for (int i = 0; i < numberOfVertices; i++) {
            statsArr[i] = new HubStats<>(vertices.get(i));
        }

        // =================================================================
        // 2. Calculate Distance Matrix (Floyd-Warshall)
        // =================================================================
//        System.out.println("Calculating Distances...");
        MatrixGraph<V, EdgeWeights> minDistGraph = Algorithms.minDistGraph(
                graph,
                EdgeWeights.BY_DISTANCE,
                EdgeWeights.SUM_DISTANCE
        );

        // CREATE PRIMITIVE MATRIX CACHE (double[][])
//        System.out.println("Creating primitive matrix cache...");
        double[][] distMatrix = new double[numberOfVertices][numberOfVertices];

        // Initialize with infinity
        for (double[] row : distMatrix) Arrays.fill(row, Double.POSITIVE_INFINITY);

        // Fill the primitive matrix

        for (int i = 0; i < numberOfVertices; i++) {
            V vI = vertices.get(i);
            int keyI = minDistGraph.key(vI);

            for (int j = 0; j < numberOfVertices; j++) {
                if (i == j) {
                    distMatrix[i][j] = 0;
                    continue;
                }
                V vJ = vertices.get(j);
                int keyJ = minDistGraph.key(vJ);

                Edge<V, EdgeWeights> e = minDistGraph.edge(keyI, keyJ);
                if (e != null) {
                    distMatrix[i][j] = e.getWeight().getDistance();
                }
            }
        }

        // =================================================================
        // 3. Closeness
        // =================================================================
        double maxCloseness = 0;
        for (int i = 0; i < numberOfVertices; i++) {
            double sumInvertedDist = 0;
            for (int j = 0; j < numberOfVertices; j++) {
                if (i == j) continue;
                double distance = distMatrix[i][j];
                // Ignore infinities and zeros
                if (distance != Double.POSITIVE_INFINITY && distance > 0) {
                    sumInvertedDist += (1.0 / distance);
                }
            }
            statsArr[i].closeness = sumInvertedDist;
            if (sumInvertedDist > maxCloseness) maxCloseness = sumInvertedDist;
        }

        // =================================================================
        // 4. Degree & Strength
        // =================================================================
        double maxStrength = 0;
        for (int i = 0; i < numberOfVertices; i++) {
            V v = vertices.get(i);
            Collection<Edge<V, EdgeWeights>> outgoing = graph.outgoingEdges(v);

            if (!isDirected) {
                // Undirected: Count only outgoing edges (equal to incoming)
                statsArr[i].degree = outgoing.size();
                double str = 0;
                for (Edge<V, EdgeWeights> e : outgoing) str += e.getWeight().getCapacity();
                statsArr[i].strength = str;
            } else {
                // Directed: Sum incoming and outgoing edges
                Collection<Edge<V, EdgeWeights>> incoming = graph.incomingEdges(v);
                statsArr[i].degree = outgoing.size() + incoming.size();
                double str = 0;
                for (Edge<V, EdgeWeights> e : outgoing) str += e.getWeight().getCapacity();
                for (Edge<V, EdgeWeights> e : incoming) str += e.getWeight().getCapacity();
                statsArr[i].strength = str;
            }
            if (statsArr[i].strength > maxStrength) maxStrength = statsArr[i].strength;
        }

        // =================================================================
        // 5. Betweenness
        // =================================================================
//        System.out.println("Calculating Betweenness...");


        for (int i = 0; i < numberOfVertices; i++) {

            // Optimization: If Undirected, start j at i+1
            // to avoid counting pair (A,B) and then (B,A)
            int startJ = isDirected ? 0 : i + 1;

            for (int j = startJ; j < numberOfVertices; j++) {
                if (i == j) continue;

                double distTotal = distMatrix[i][j];
                if (distTotal == Double.POSITIVE_INFINITY) continue;

                for (int k = 0; k < numberOfVertices; k++) {
                    if (k == i || k == j) continue;

                    //distances
                    double dIK = distMatrix[i][k];
                    double dKJ = distMatrix[k][j];

                    if (dIK != Double.POSITIVE_INFINITY && dKJ != Double.POSITIVE_INFINITY) {
                        if (Math.abs((dIK + dKJ) - distTotal) < EPSILON) {
                            statsArr[k].betweenness++;
                        }
                    }
                }
            }
        }

        // Find the maximum
        double maxBetweenness = 0;
        for (HubStats<V> station : statsArr) {
            if (station.betweenness > maxBetweenness) maxBetweenness = station.betweenness;
        }

        // =================================================================
        // 6. Final Normalization
        // =================================================================
        List<HubStats<V>> resultList = new ArrayList<>(Arrays.asList(statsArr));

        for (HubStats<V> station : resultList) {
            station.normalizedBetweenness = (maxBetweenness > 0) ? station.betweenness / maxBetweenness : 0;
            station.normalizedCloseness = (maxCloseness > 0) ? station.closeness / maxCloseness : 0;
            station.normalizedStrength = (maxStrength > 0) ? station.strength / maxStrength : 0;

            station.hubScore = (WEIGHT_BETWEENNESS * station.normalizedBetweenness)
                    + (WEIGHT_CLOSENESS * station.normalizedCloseness)
                    + (WEIGHT_STRENGTH * station.normalizedStrength);
        }

        resultList.sort((s1, s2) -> Double.compare(s2.hubScore, s1.hubScore));

        long duration = System.currentTimeMillis() - startTime;
        System.out.println("Analysis completed in: " + duration + " ms");

        return resultList;
    }
}