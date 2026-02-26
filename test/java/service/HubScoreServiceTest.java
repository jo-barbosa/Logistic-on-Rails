package service;

import domain.StationVertex;
import graphs.Algorithms;
import graphs.Edge;
import graphs.EdgeWeights;
import graphs.Graph;
import graphs.map.MapGraph;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HubScoreServiceTest {
    private Graph<StationVertex, EdgeWeights> graph;
    //20 vertices
    private StationVertex v1, v2, v3, v4, v5, v6, v7, v8, v9, v10,
            v11, v12, v13, v14, v15, v16, v17, v18, v19, v20;
    private final EdgeWeights zero = new EdgeWeights(0, 0,0);
    private final HubScoreService service = new HubScoreService();

    @BeforeEach
    public void setUp() throws Exception {

        // 1. Create 20 Vertices (v1 to v20)

        v1 = new StationVertex(1, "v1", 1, 1, 1, 1);
        v2 = new StationVertex(2, "v2", 1, 1, 1, 1);
        v3 = new StationVertex(3, "v3", 1, 1, 1, 1);
        v4 = new StationVertex(4, "v4", 1, 1, 1, 1);
        v5 = new StationVertex(5, "v5", 1, 1, 1, 1);
        v6 = new StationVertex(6, "v6", 1, 1, 1, 1);
        v7 = new StationVertex(7, "v7", 1, 1, 1, 1);
        v8 = new StationVertex(8, "v8", 1, 1, 1, 1);
        v9 = new StationVertex(9, "v9", 1, 1, 1, 1);
        v10 = new StationVertex(10, "v10", 1, 1, 1, 1);
        v11 = new StationVertex(11, "v11", 1, 1, 1, 1);
        v12 = new StationVertex(12, "v12", 1, 1, 1, 1);
        v13 = new StationVertex(13, "v13", 1, 1, 1, 1);
        v14 = new StationVertex(14, "v14", 1, 1, 1, 1);
        v15 = new StationVertex(15, "v15", 1, 1, 1, 1);
        v16 = new StationVertex(16, "v16", 1, 1, 1, 1);
        v17 = new StationVertex(17, "v17", 1, 1, 1, 1);
        v18 = new StationVertex(18, "v18", 1, 1, 1, 1);
        v19 = new StationVertex(19, "v19", 1, 1, 1, 1);
        v20 = new StationVertex(20, "v20", 1, 1, 1, 1);

        // 2. Initialize Graph and Add Vertices
        Graph<StationVertex, EdgeWeights> mapGraph = new MapGraph<>(false);

        mapGraph.addVertex(v1); mapGraph.addVertex(v2); mapGraph.addVertex(v3); mapGraph.addVertex(v4); mapGraph.addVertex(v5);
        mapGraph.addVertex(v6); mapGraph.addVertex(v7); mapGraph.addVertex(v8); mapGraph.addVertex(v9); mapGraph.addVertex(v10);
        mapGraph.addVertex(v11); mapGraph.addVertex(v12); mapGraph.addVertex(v13); mapGraph.addVertex(v14); mapGraph.addVertex(v15);
        mapGraph.addVertex(v16); mapGraph.addVertex(v17); mapGraph.addVertex(v18); mapGraph.addVertex(v19); mapGraph.addVertex(v20);
// Example correction: Add Capacity (2nd argument)
// Main lines get capacity 100, secondary lines get 50

// --- Zone A: Distribution (Strong lines) ---
        mapGraph.addEdge(v1, v2, new EdgeWeights(3.0, 100, 3.0));
        mapGraph.addEdge(v1, v3, new EdgeWeights(4.0, 100, 4.0));
        mapGraph.addEdge(v1, v4, new EdgeWeights(2.0, 100, 2.0)); // v1 will have Strength 300!

        mapGraph.addEdge(v2, v5, new EdgeWeights(2.0, 100, 2.0));
        mapGraph.addEdge(v3, v5, new EdgeWeights(2.0, 100, 2.0));
        mapGraph.addEdge(v4, v5, new EdgeWeights(2.0, 100, 2.0));

// --- Zone B: The "Corridor" ---
        mapGraph.addEdge(v5, v6, new EdgeWeights(5.0, 80, 5.0));
        mapGraph.addEdge(v6, v7, new EdgeWeights(5.0, 80, 5.0));
        mapGraph.addEdge(v7, v8, new EdgeWeights(5.0, 80, 5.0));
        mapGraph.addEdge(v8, v9, new EdgeWeights(5.0, 80, 5.0));
        mapGraph.addEdge(v9, v10, new EdgeWeights(5.0, 80, 5.0));

// --- Zone C: Central Hub (v10) ---
        mapGraph.addEdge(v10, v11, new EdgeWeights(3.0, 100, 3.0));
        mapGraph.addEdge(v10, v12, new EdgeWeights(3.0, 100, 3.0));
// Return v10->v4
        mapGraph.addEdge(v10, v4, new EdgeWeights(5.0, 50, 5.0));
// v10 will have Strength 250 (100+100+50)

// --- Return v20->v10 ---
        mapGraph.addEdge(v20, v10, new EdgeWeights(15.0, 50, 15.0));

// Upper/Lower Paths
        mapGraph.addEdge(v11, v13, new EdgeWeights(4.0, 60, 4.0));
        mapGraph.addEdge(v13, v15, new EdgeWeights(4.0, 60, 4.0));
        mapGraph.addEdge(v12, v14, new EdgeWeights(4.0, 60, 4.0));
        mapGraph.addEdge(v14, v15, new EdgeWeights(4.0, 60, 4.0));

// --- Zone D: Final ---
        mapGraph.addEdge(v15, v16, new EdgeWeights(2.0, 50, 2.0));
        mapGraph.addEdge(v16, v17, new EdgeWeights(2.0, 50, 2.0));
        mapGraph.addEdge(v17, v18, new EdgeWeights(2.0, 50, 2.0));
        mapGraph.addEdge(v18, v19, new EdgeWeights(2.0, 50, 2.0));
        mapGraph.addEdge(v19, v20, new EdgeWeights(2.0, 50, 2.0));

// The Long Cycle (V20 -> V1)
        mapGraph.addEdge(v20, v1, new EdgeWeights(10.0, 100, 10.0));

// Shortcut (V5 -> V15)
        mapGraph.addEdge(v5, v15, new EdgeWeights(30.0, 20, 30.0)); // Low capacity on shortcut

        this.graph = mapGraph;

        /*
         * ADJACENCY MATRIX (Distances) - UNDIRECTED GRAPH (SYMMETRIC)
         * * v1  v2  v3  v4  v5  v6  v7  v8  v9 v10 v11 v12 v13 v14 v15 v16 v17 v18 v19 v20
         * ------------------------------------------------------------------------------------
         * v1 |  0   3   4   2   0   0   0   0   0   0   0   0   0   0   0   0   0   0   0  10
         * v2 |  3   0   0   0   2   0   0   0   0   0   0   0   0   0   0   0   0   0   0   0
         * v3 |  4   0   0   0   2   0   0   0   0   0   0   0   0   0   0   0   0   0   0   0
         * v4 |  2   0   0   0   2   0   0   0   0   5   0   0   0   0   0   0   0   0   0   0
         * v5 |  0   2   2   2   0   5   0   0   0   0   0   0   0   0  30   0   0   0   0   0
         * v6 |  0   0   0   0   5   0   5   0   0   0   0   0   0   0   0   0   0   0   0   0
         * v7 |  0   0   0   0   0   5   0   5   0   0   0   0   0   0   0   0   0   0   0   0
         * v8 |  0   0   0   0   0   0   5   0   5   0   0   0   0   0   0   0   0   0   0   0
         * v9 |  0   0   0   0   0   0   0   5   0   5   0   0   0   0   0   0   0   0   0   0
         * v10|  0   0   0   5   0   0   0   0   5   0   3   3   0   0   0   0   0   0   0  15
         * v11|  0   0   0   0   0   0   0   0   0   3   0   0   4   0   0   0   0   0   0   0
         * v12|  0   0   0   0   0   0   0   0   0   3   0   0   0   4   0   0   0   0   0   0
         * v13|  0   0   0   0   0   0   0   0   0   0   4   0   0   0   4   0   0   0   0   0
         * v14|  0   0   0   0   0   0   0   0   0   0   0   4   0   0   4   0   0   0   0   0
         * v15|  0   0   0   0  30   0   0   0   0   0   0   0   4   4   0   2   0   0   0   0
         * v16|  0   0   0   0   0   0   0   0   0   0   0   0   0   0   2   0   2   0   0   0
         * v17|  0   0   0   0   0   0   0   0   0   0   0   0   0   0   0   2   0   2   0   0
         * v18|  0   0   0   0   0   0   0   0   0   0   0   0   0   0   0   0   2   0   2   0
         * v19|  0   0   0   0   0   0   0   0   0   0   0   0   0   0   0   0   0   2   0   2
         * v20| 10   0   0   0   0   0   0   0   0  15   0   0   0   0   0   0   0   0   2   0
         */
    }

    @Test
    void analyzeHubs() {

    }

    /**
     * Test: Simple Shortest Path (v1 -> v5)
     * Verifies it chooses path v1->v4->v5 (Cost 4) instead of v1->v2->v5 (Cost 5).
     */
    @Test
    void testShortestPath_SimpleConvergence() {
        LinkedList<StationVertex> path = new LinkedList<>();
        EdgeWeights dist = Algorithms.shortestPath(graph, v1, v5,
                EdgeWeights.BY_DISTANCE, EdgeWeights.SUM_DISTANCE, zero, path);

        assertNotNull(dist);
        assertEquals(4.0, dist.getDistance(), 0.01);

        // Verify path: [v1, v4, v5]
        assertEquals(3, path.size());
        assertEquals(v1, path.get(0));
        assertEquals(v4, path.get(1));
        assertEquals(v5, path.get(2));
    }



    /**
     * Test: Shortest path (v5 -> v15) in undirected graph
     * Path Via Corridor: v5->v6->v7->v8->v9->v10->v11->v13->v15 = 36
     * Direct Shortcut Path: v5->v15 = 30
     * Path via v4: v5->v4->v10->v11->v13->v15 = 2+5+3+4+4 = 18 (SHORTEST!)
     */
    @Test
    void testShortestPath_ShortcutBehavior() {
        LinkedList<StationVertex> path = new LinkedList<>();
        EdgeWeights dist = Algorithms.shortestPath(graph, v5, v15,
                EdgeWeights.BY_DISTANCE, EdgeWeights.SUM_DISTANCE,zero, path);

        assertNotNull(dist);
        assertEquals(18.0, dist.getDistance(), 0.01, "Should choose path via v4 with weight 18");

        // Path should include v4 and v10
        assertTrue(path.size() >= 2);
        assertEquals(v5, path.getFirst());
        assertEquals(v15, path.getLast());
        assertTrue(path.contains(v4), "Path should go through v4");
    }

    /**
     * Test: Loop Decision (v20 -> v4)
     * Option A (Full Reset): v20 -> v1 (10) -> v4 (2) = Cost 12.
     * Option B (Mid Return): v20 -> v10 (15) -> v4 (5) = Cost 20.
     * Algorithm should be smart and choose to go back to the start (Option A).
     */
    @Test
    void testShortestPath_SmartLoopChoice() {
        LinkedList<StationVertex> path = new LinkedList<>();
        EdgeWeights dist = Algorithms.shortestPath(graph, v20, v4,
                EdgeWeights.BY_DISTANCE, EdgeWeights.SUM_DISTANCE, zero, path);

        assertNotNull(dist);
        assertEquals(12.0, dist.getDistance(), 0.01, "Should go via v1 (12.0) instead of v10 (20.0)");

        // Expected path: v20 -> v1 -> v4
        assertEquals(3, path.size());
        assertEquals(v1, path.get(1)); // Middle must be v1
    }

    /**
     * Test: Invalid Vertex
     */
    @Test
    void testShortestPath_InvalidVertex() {
        LinkedList<StationVertex> path = new LinkedList<>();
        StationVertex ghost = new StationVertex(999, "Ghost", 0,0,0,0);

        EdgeWeights dist = Algorithms.shortestPath(graph, v1, ghost,
                EdgeWeights.BY_DISTANCE, EdgeWeights.SUM_DISTANCE, zero, path);

        assertNull(dist, "Distance should be null for invalid vertex");
        assertTrue(path.isEmpty());
    }

    /**
     * Test: ShortestPaths (All paths from v10)
     * Verifies correct distance calculation for multiple destinations simultaneously.
     */
    @Test
    void testShortestPaths_FromHubV10() {
        ArrayList<LinkedList<StationVertex>> paths = new ArrayList<>();
        ArrayList<EdgeWeights> dists = new ArrayList<>();

        boolean result = Algorithms.shortestPaths(graph, v10,
                EdgeWeights.BY_DISTANCE, EdgeWeights.SUM_DISTANCE, zero, paths, dists);

        assertTrue(result);
        assertEquals(graph.numVertices(), dists.size());

        // Validate specific distances from v10

        // 1. To v11 (Direct neighbor): Cost 3
        int keyV11 = graph.key(new StationVertex(11, "dummy",0,0,0,0)); // Or use original reference if possible
        // Note: MapGraph uses StationVertex object as key, we need original reference or proper equals
        // Assuming StationVertex implements equals() by ID only

        // Let's find indices manually if equals is not implemented by ID only
        int idxV11 = -1, idxV15 = -1, idxV4 = -1;
        for(StationVertex v : graph.vertices()) {
            if (v.getStationId() == 11) idxV11 = graph.key(v);
            if (v.getStationId() == 15) idxV15 = graph.key(v);
            if (v.getStationId() == 4)  idxV4  = graph.key(v);
        }

        // v10 -> v11 = 3.0
        assertEquals(3.0, dists.get(idxV11).getDistance(), 0.01);

        // v10 -> v15 (via v11/v13): 3 + 4 + 4 = 11.0
        assertEquals(11.0, dists.get(idxV15).getDistance(), 0.01);

        // v10 -> v4 (Retorno direto): 5.0
        assertEquals(5.0, dists.get(idxV4).getDistance(), 0.01);
    }
    /**
     * Basic Test: Verifies list is populated and sorted by Score.
     */
    @Test
    void testAnalyzeHubs_SortingAndSize() {
        List<HubScoreService.HubStats<StationVertex>> results = service.analyzeHubs(graph);

        // 1. Verify size
        assertNotNull(results);
        assertEquals(20, results.size(), "Result list should contain all 20 vertices.");

        // 2. Verify Sorting (Descending by HubScore)
        for (int i = 0; i < results.size() - 1; i++) {
            double currentScore = results.get(i).getHubScore();
            double nextScore = results.get(i + 1).getHubScore();

            assertTrue(currentScore >= nextScore,
                    "List should be sorted descending. Index " + i + " (" + currentScore + ") < " + (i+1) + " (" + nextScore + ")");
        }
    }

    /**
     * Known Metrics Test (Degree).
     * Validates absolute values we know to be true from graph construction.
     * For UNDIRECTED graph: Degree = number of edges connected to vertex
     */
    @Test
    void testAnalyzeHubs_KnownDegrees() {
        List<HubScoreService.HubStats<StationVertex>> results = service.analyzeHubs(graph);

        // Helper to find stats for a specific vertex
        HubScoreService.HubStats<StationVertex> statV1 = findStat(results, v1);
        HubScoreService.HubStats<StationVertex> statV10 = findStat(results, v10);
        HubScoreService.HubStats<StationVertex> statV6 = findStat(results, v6);

        // v1: edges (v2, v3, v4, v20) = 4
        assertEquals(4, statV1.getDegree(), "v1 should have degree 4");

        // v10: edges (v4, v9, v11, v12, v20) = 5
        assertEquals(5, statV10.getDegree(), "v10 should have degree 5");

        // v6: edges (v5, v7) = 2
        assertEquals(2, statV6.getDegree(), "v6 (corridor node) should have degree 2");
    }

    /**
     * Centrality Logic Test (Strength + Betweenness + Closeness).
     * Validates that final ranking reflects combination of Capacity and Topology.
     * For UNDIRECTED graph: Strength = sum of capacities of connected edges
     */
    @Test
    void testAnalyzeHubs_TopContenders() {
        List<HubScoreService.HubStats<StationVertex>> results = service.analyzeHubs(graph);

        // 1. Validate Top 4 - v4 is a bridge between v1, v5 and v10
        StationVertex rank1 = results.get(0).getStation();
        StationVertex rank2 = results.get(1).getStation();
        StationVertex rank3 = results.get(2).getStation();
        StationVertex rank4 = results.get(3).getStation();

        // Debug
//        System.out.println("=== Top 5 Hub Rankings ===");
//        for (int i = 0; i < Math.min(5, results.size()); i++) {
//            System.out.println("#" + (i+1) + ": " + results.get(i).toString());
//        }

        // v1: 400, v5: 400, v4: 250 (mas alta betweenness), v10: 380
        List<StationVertex> top4 = List.of(rank1, rank2, rank3, rank4);
        assertTrue(top4.contains(v1), "v1 should be in top 4");
        assertTrue(top4.contains(v5), "v5 should be in top 4");
        assertTrue(top4.contains(v4), "v4 should be in top 4 (bridge)");
        assertTrue(top4.contains(v10), "v10 should be in top 4");

        // 2. Validate Strength
        HubScoreService.HubStats<StationVertex> statV10 = findStat(results, v10);
        assertEquals(380.0, statV10.getStrength(), 0.01);

        HubScoreService.HubStats<StationVertex> statV1 = findStat(results, v1);
        assertEquals(400.0, statV1.getStrength(), 0.01);

        HubScoreService.HubStats<StationVertex> statV5 = findStat(results, v5);
        assertEquals(400.0, statV5.getStrength(), 0.01);

        HubScoreService.HubStats<StationVertex> statV4 = findStat(results, v4);
        assertEquals(250.0, statV4.getStrength(), 0.01);

        // 3. Verify top 5
        List<StationVertex> top5 = new ArrayList<>();
        for (int i = 0; i < Math.min(5, results.size()); i++) {
            top5.add(results.get(i).getStation());
        }
        assertTrue(top5.contains(v1), "v1 in top 5");
        assertTrue(top5.contains(v5), "v5 in top 5");
        assertTrue(top5.contains(v10), "v10 in top 5");
        assertTrue(top5.contains(v4), "v4 in top 5");
    }

    // --- Helper Method ---
    private HubScoreService.HubStats<StationVertex> findStat(List<HubScoreService.HubStats<StationVertex>> list, StationVertex v) {
        return list.stream()
                .filter(s -> s.getStation().equals(v))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Station " + v.getStationName() + " not found in results"));
    }

    @Test
    void testAnalyzeHubs_allDegrees() {
        List<HubScoreService.HubStats<StationVertex>> results = service.analyzeHubs(graph);

        // For undirected graph: degree = outDegree (which equals inDegree)
        for (HubScoreService.HubStats<StationVertex> stat : results) {
            StationVertex v = stat.getStation();
            int expectedDegree = graph.outDegree(v);
            assertEquals(expectedDegree, stat.getDegree(),
                    "Degree mismatch for " + v.getStationName());
        }
    }

    /**
     * Test: Validate that normalized values are between 0 and 1
     */
    @Test
    void testAnalyzeHubs_NormalizedValues() {
        List<HubScoreService.HubStats<StationVertex>> results = service.analyzeHubs(graph);

        for (HubScoreService.HubStats<StationVertex> stat : results) {
            // All normalized values must be between 0 and 1
            assertTrue(stat.getNormalizedBetweenness() >= 0 && stat.getNormalizedBetweenness() <= 1,
                    "Normalized betweenness should be between 0 and 1 for " + stat.getStation().getStationName());
            assertTrue(stat.getNormalizedCloseness() >= 0 && stat.getNormalizedCloseness() <= 1,
                    "Normalized closeness should be between 0 and 1 for " + stat.getStation().getStationName());
            assertTrue(stat.getNormalizedStrength() >= 0 && stat.getNormalizedStrength() <= 1,
                    "Normalized strength should be between 0 and 1 for " + stat.getStation().getStationName());

            // HubScore must be the weighted average of normalized values
            double expectedScore = (0.35 * stat.getNormalizedBetweenness()) +
                                   (0.35 * stat.getNormalizedCloseness()) +
                                   (0.30 * stat.getNormalizedStrength());
            assertEquals(expectedScore, stat.getHubScore(), 0.0001,
                    "HubScore should match weighted average for " + stat.getStation().getStationName());
        }

        // At least one vertex must have normalized value = 1.0 for each metric
        boolean hasMaxBetweenness = results.stream().anyMatch(s -> s.getNormalizedBetweenness() == 1.0);
        boolean hasMaxCloseness = results.stream().anyMatch(s -> s.getNormalizedCloseness() == 1.0);
        boolean hasMaxStrength = results.stream().anyMatch(s -> s.getNormalizedStrength() == 1.0);

        assertTrue(hasMaxBetweenness, "At least one vertex should have normalized betweenness = 1.0");
        assertTrue(hasMaxCloseness, "At least one vertex should have normalized closeness = 1.0");
        assertTrue(hasMaxStrength, "At least one vertex should have normalized strength = 1.0");
    }

    /**
     * Test: Empty Graph
     * Verifies that the service handles an empty graph gracefully
     */
    @Test
    void testAnalyzeHubs_EmptyGraph() {
        Graph<StationVertex, EdgeWeights> emptyGraph = new MapGraph<>(false);
        List<HubScoreService.HubStats<StationVertex>> results = service.analyzeHubs(emptyGraph);

        assertNotNull(results);
        assertTrue(results.isEmpty(), "Empty graph should return empty results");
    }

    /**
     * Test: Single Vertex Graph
     * A graph with one vertex should have all metrics set to 0
     */
    @Test
    void testAnalyzeHubs_SingleVertex() {
        Graph<StationVertex, EdgeWeights> singleGraph = new MapGraph<>(false);
        StationVertex single = new StationVertex(1, "Single", 1, 1, 1, 1);
        singleGraph.addVertex(single);

        List<HubScoreService.HubStats<StationVertex>> results = service.analyzeHubs(singleGraph);

        assertEquals(1, results.size());
        HubScoreService.HubStats<StationVertex> stat = results.get(0);

        assertEquals(0, stat.getDegree(), "Single vertex should have degree 0");
        assertEquals(0.0, stat.getStrength(), 0.01, "Single vertex should have strength 0");
        assertEquals(0.0, stat.getCloseness(), 0.01, "Single vertex should have closeness 0");
        assertEquals(0.0, stat.getBetweenness(), 0.01, "Single vertex should have betweenness 0");
        assertEquals(0.0, stat.getHubScore(), 0.01, "Single vertex should have hub score 0");
    }

    /**
     * Test: Two Connected Vertices
     * Simple graph with A-B connection (undirected)
     */
    @Test
    void testAnalyzeHubs_TwoVertices() {
        Graph<StationVertex, EdgeWeights> twoGraph = new MapGraph<>(false);
        StationVertex vA = new StationVertex(1, "A", 1, 1, 1, 1);
        StationVertex vB = new StationVertex(2, "B", 1, 1, 1, 1);

        twoGraph.addVertex(vA);
        twoGraph.addVertex(vB);
        twoGraph.addEdge(vA, vB, new EdgeWeights(10.0, 100, 10.0));

        List<HubScoreService.HubStats<StationVertex>> results = service.analyzeHubs(twoGraph);

        assertEquals(2, results.size());

        HubScoreService.HubStats<StationVertex> statA = findStat(results, vA);
        HubScoreService.HubStats<StationVertex> statB = findStat(results, vB);

        // Grafo não direcionado: ambos têm 1 aresta
        assertEquals(1, statA.getDegree());
        assertEquals(100.0, statA.getStrength(), 0.01);

        assertEquals(1, statB.getDegree());
        assertEquals(100.0, statB.getStrength(), 0.01);

        // No intermediate vertices, so betweenness should be 0 for both
        assertEquals(0.0, statA.getBetweenness(), 0.01);
        assertEquals(0.0, statB.getBetweenness(), 0.01);
    }

    /**
     * Test: Linear Chain Graph (A-B-C-D) undirected
     * Middle vertices should have higher betweenness
     */
    @Test
    void testAnalyzeHubs_LinearChain() {
        Graph<StationVertex, EdgeWeights> chainGraph = new MapGraph<>(false);
        StationVertex vA = new StationVertex(1, "A", 1, 1, 1, 1);
        StationVertex vB = new StationVertex(2, "B", 1, 1, 1, 1);
        StationVertex vC = new StationVertex(3, "C", 1, 1, 1, 1);
        StationVertex vD = new StationVertex(4, "D", 1, 1, 1, 1);

        chainGraph.addVertex(vA);
        chainGraph.addVertex(vB);
        chainGraph.addVertex(vC);
        chainGraph.addVertex(vD);

        chainGraph.addEdge(vA, vB, new EdgeWeights(1.0, 50, 1.0));
        chainGraph.addEdge(vB, vC, new EdgeWeights(1.0, 50, 1.0));
        chainGraph.addEdge(vC, vD, new EdgeWeights(1.0, 50, 1.0));

        List<HubScoreService.HubStats<StationVertex>> results = service.analyzeHubs(chainGraph);

        HubScoreService.HubStats<StationVertex> statA = findStat(results, vA);
        HubScoreService.HubStats<StationVertex> statB = findStat(results, vB);
        HubScoreService.HubStats<StationVertex> statC = findStat(results, vC);
        HubScoreService.HubStats<StationVertex> statD = findStat(results, vD);

        // B and C should have higher betweenness than A and D
        assertTrue(statB.getBetweenness() > statA.getBetweenness(),
                "B should have higher betweenness than A (endpoint)");
        assertTrue(statC.getBetweenness() > statD.getBetweenness(),
                "C should have higher betweenness than D (endpoint)");

        // A and D (endpoints) should have betweenness of 0
        assertEquals(0.0, statA.getBetweenness(), 0.01, "Endpoint A should have betweenness 0");
        assertEquals(0.0, statD.getBetweenness(), 0.01, "Endpoint D should have betweenness 0");
    }

    /**
     * Test: Star Topology (Central hub with spokes) undirected
     * Central vertex should dominate in all metrics
     */
    @Test
    void testAnalyzeHubs_StarTopology() {
        Graph<StationVertex, EdgeWeights> starGraph = new MapGraph<>(false);
        StationVertex center = new StationVertex(1, "Center", 1, 1, 1, 1);
        StationVertex spoke1 = new StationVertex(2, "Spoke1", 1, 1, 1, 1);
        StationVertex spoke2 = new StationVertex(3, "Spoke2", 1, 1, 1, 1);
        StationVertex spoke3 = new StationVertex(4, "Spoke3", 1, 1, 1, 1);
        StationVertex spoke4 = new StationVertex(5, "Spoke4", 1, 1, 1, 1);

        starGraph.addVertex(center);
        starGraph.addVertex(spoke1);
        starGraph.addVertex(spoke2);
        starGraph.addVertex(spoke3);
        starGraph.addVertex(spoke4);

        starGraph.addEdge(center, spoke1, new EdgeWeights(1.0, 100, 1.0));
        starGraph.addEdge(center, spoke2, new EdgeWeights(1.0, 100, 1.0));
        starGraph.addEdge(center, spoke3, new EdgeWeights(1.0, 100, 1.0));
        starGraph.addEdge(center, spoke4, new EdgeWeights(1.0, 100, 1.0));

        List<HubScoreService.HubStats<StationVertex>> results = service.analyzeHubs(starGraph);

        // Center should be ranked #1
        assertEquals(center, results.get(0).getStation(), "Center should be the top hub in star topology");

        HubScoreService.HubStats<StationVertex> centerStat = results.get(0);

        // Center should have highest degree
        assertEquals(4, centerStat.getDegree());

        // Center should have highest strength
        assertEquals(400.0, centerStat.getStrength(), 0.01);

        // All normalized metrics should be 1.0 for the center (it's the only one with any centrality)
        assertEquals(1.0, centerStat.getNormalizedStrength(), 0.01);
        assertEquals(1.0, centerStat.getNormalizedCloseness(), 0.01);
    }

    /**
     * Test: Disconnected Graph
     * Tests behavior when graph has multiple components
     */
    @Test
    void testAnalyzeHubs_DisconnectedComponents() {
        Graph<StationVertex, EdgeWeights> disconnectedGraph = new MapGraph<>(false);

        // Component 1: A-B
        StationVertex vA = new StationVertex(1, "A", 1, 1, 1, 1);
        StationVertex vB = new StationVertex(2, "B", 1, 1, 1, 1);

        // Component 2: C-D
        StationVertex vC = new StationVertex(3, "C", 1, 1, 1, 1);
        StationVertex vD = new StationVertex(4, "D", 1, 1, 1, 1);

        disconnectedGraph.addVertex(vA);
        disconnectedGraph.addVertex(vB);
        disconnectedGraph.addVertex(vC);
        disconnectedGraph.addVertex(vD);

        disconnectedGraph.addEdge(vA, vB, new EdgeWeights(1.0, 100, 1.0));
        disconnectedGraph.addEdge(vC, vD, new EdgeWeights(1.0, 100, 1.0));

        List<HubScoreService.HubStats<StationVertex>> results = service.analyzeHubs(disconnectedGraph);

        assertNotNull(results);
        assertEquals(4, results.size());

        // All vertices should have 0 betweenness (no intermediate vertices in their components)
        for (HubScoreService.HubStats<StationVertex> stat : results) {
            assertEquals(0.0, stat.getBetweenness(), 0.01,
                    "Vertices in simple disconnected pairs should have betweenness 0");
        }
    }

    /**
     * Test: Multiple Shortest Paths (Diamond Graph) undirected
     * Tests that betweenness is properly distributed when multiple equal paths exist
     *      A
     *     / \
     *    B   C
     *     \ /
     *      D
     */
    @Test
    void testAnalyzeHubs_MultipleShortestPaths() {
        Graph<StationVertex, EdgeWeights> diamondGraph = new MapGraph<>(false);
        StationVertex vA = new StationVertex(1, "A", 1, 1, 1, 1);
        StationVertex vB = new StationVertex(2, "B", 1, 1, 1, 1);
        StationVertex vC = new StationVertex(3, "C", 1, 1, 1, 1);
        StationVertex vD = new StationVertex(4, "D", 1, 1, 1, 1);

        diamondGraph.addVertex(vA);
        diamondGraph.addVertex(vB);
        diamondGraph.addVertex(vC);
        diamondGraph.addVertex(vD);

        // Create diamond: A-B-D and A-C-D with equal weights
        diamondGraph.addEdge(vA, vB, new EdgeWeights(1.0, 50, 1.0));
        diamondGraph.addEdge(vA, vC, new EdgeWeights(1.0, 50, 1.0));
        diamondGraph.addEdge(vB, vD, new EdgeWeights(1.0, 50, 1.0));
        diamondGraph.addEdge(vC, vD, new EdgeWeights(1.0, 50, 1.0));

        List<HubScoreService.HubStats<StationVertex>> results = service.analyzeHubs(diamondGraph);

        HubScoreService.HubStats<StationVertex> statB = findStat(results, vB);
        HubScoreService.HubStats<StationVertex> statC = findStat(results, vC);

        // B and C should have equal betweenness (both are on 1 of 2 equal shortest paths from A to D)
        assertEquals(statB.getBetweenness(), statC.getBetweenness(), 0.01,
                "B and C should have equal betweenness in diamond graph");

        // B and C should each get credit for being on one of two paths
        assertTrue(statB.getBetweenness() > 0, "B should have positive betweenness");
        assertTrue(statC.getBetweenness() > 0, "C should have positive betweenness");
    }

    /**
     * Test: Zero Capacity Edges
     * Verifies handling of edges with zero capacity
     */
    @Test
    void testAnalyzeHubs_ZeroCapacityEdges() {
        Graph<StationVertex, EdgeWeights> zeroCapGraph = new MapGraph<>(false);
        StationVertex vA = new StationVertex(1, "A", 1, 1, 1, 1);
        StationVertex vB = new StationVertex(2, "B", 1, 1, 1, 1);

        zeroCapGraph.addVertex(vA);
        zeroCapGraph.addVertex(vB);
        zeroCapGraph.addEdge(vA, vB, new EdgeWeights(1.0, 0, 1.0));

        List<HubScoreService.HubStats<StationVertex>> results = service.analyzeHubs(zeroCapGraph);

        HubScoreService.HubStats<StationVertex> statA = findStat(results, vA);
        HubScoreService.HubStats<StationVertex> statB = findStat(results, vB);

        assertEquals(0.0, statA.getStrength(), 0.01, "Vertex with zero capacity edge should have zero strength");
        assertEquals(0.0, statB.getStrength(), 0.01, "Vertex with zero capacity edge should have zero strength");
    }

    /**
     * Test: Different Capacities in undirected graph
     * Tests vertices with different edge capacities
     */
    @Test
    void testAnalyzeHubs_AsymmetricCapacities() {
        Graph<StationVertex, EdgeWeights> asymGraph = new MapGraph<>(false);
        StationVertex vA = new StationVertex(1, "A", 1, 1, 1, 1);
        StationVertex vB = new StationVertex(2, "B", 1, 1, 1, 1);
        StationVertex vC = new StationVertex(3, "C", 1, 1, 1, 1);

        asymGraph.addVertex(vA);
        asymGraph.addVertex(vB);
        asymGraph.addVertex(vC);

        // B has high capacity edge with A, low capacity edge with C
        asymGraph.addEdge(vA, vB, new EdgeWeights(1.0, 500, 1.0));
        asymGraph.addEdge(vB, vC, new EdgeWeights(1.0, 10, 1.0));

        List<HubScoreService.HubStats<StationVertex>> results = service.analyzeHubs(asymGraph);

        HubScoreService.HubStats<StationVertex> statB = findStat(results, vB);

        // B's strength should be sum of both edges
        assertEquals(510.0, statB.getStrength(), 0.01, "Strength should sum all edge capacities");
    }

    /**
     * Test: Self Loop in undirected graph
     * Tests behavior with a vertex that has an edge to itself
     */
    @Test
    void testAnalyzeHubs_SelfLoop() {
        Graph<StationVertex, EdgeWeights> loopGraph = new MapGraph<>(false);
        StationVertex vA = new StationVertex(1, "A", 1, 1, 1, 1);
        StationVertex vB = new StationVertex(2, "B", 1, 1, 1, 1);

        loopGraph.addVertex(vA);
        loopGraph.addVertex(vB);

        // Self-loop on A
        loopGraph.addEdge(vA, vA, new EdgeWeights(1.0, 100, 1.0));
        loopGraph.addEdge(vA, vB, new EdgeWeights(1.0, 50, 1.0));

        List<HubScoreService.HubStats<StationVertex>> results = service.analyzeHubs(loopGraph);

        assertNotNull(results);
        assertEquals(2, results.size());

        HubScoreService.HubStats<StationVertex> statA = findStat(results, vA);
        HubScoreService.HubStats<StationVertex> statB = findStat(results, vB);

//        System.out.println("=== Self-Loop Test Debug ===");
//        System.out.println("A: " + statA.toString());
//        System.out.println("B: " + statB.toString());

        // A has at least one edge (to B), and possibly the self-loop
        assertTrue(statA.getDegree() >= 1,
                "A should have degree at least 1 (edge to B)");

        // Strength should be at least 50 (A-B edge)
        assertTrue(statA.getStrength() >= 50.0,
                "A's strength should be at least 50 (A-B edge)");

        // A should have higher or equal hub score than B
        assertTrue(statA.getHubScore() >= statB.getHubScore(),
                "A with self-loop should have hub score >= B");

        // B should have degree 1 (edge with A)
        assertEquals(1, statB.getDegree(), "B should have degree 1 (edge with A)");
        assertEquals(50.0, statB.getStrength(), 0.01, "B's strength should be 50 (edge with A)");
    }

    /**
     * Test: Complete Graph (K4) undirected
     * Every vertex connects to every other vertex
     */
    @Test
    void testAnalyzeHubs_CompleteGraph() {
        Graph<StationVertex, EdgeWeights> completeGraph = new MapGraph<>(false);
        StationVertex v1 = new StationVertex(1, "V1", 1, 1, 1, 1);
        StationVertex v2 = new StationVertex(2, "V2", 1, 1, 1, 1);
        StationVertex v3 = new StationVertex(3, "V3", 1, 1, 1, 1);
        StationVertex v4 = new StationVertex(4, "V4", 1, 1, 1, 1);

        completeGraph.addVertex(v1);
        completeGraph.addVertex(v2);
        completeGraph.addVertex(v3);
        completeGraph.addVertex(v4);

        // Connect every vertex to every other vertex
        int capacity = 100;
        for (StationVertex from : completeGraph.vertices()) {
            for (StationVertex to : completeGraph.vertices()) {
                if (!from.equals(to) && from.getStationId() < to.getStationId()) {
                    // In undirected graph, only add edge once per pair
                    completeGraph.addEdge(from, to, new EdgeWeights(1.0, capacity, 1.0));
                }
            }
        }

        List<HubScoreService.HubStats<StationVertex>> results = service.analyzeHubs(completeGraph);

        // In a complete graph, all vertices should have identical metrics
        HubScoreService.HubStats<StationVertex> first = results.get(0);

        for (HubScoreService.HubStats<StationVertex> stat : results) {
            assertEquals(3, stat.getDegree(), "All vertices in K4 should have degree 3 (connected to 3 others)");
            assertEquals(300.0, stat.getStrength(), 0.01, "All vertices should have same strength");
            assertEquals(first.getCloseness(), stat.getCloseness(), 0.01,
                    "All vertices in complete graph should have same closeness");
            assertEquals(0.0, stat.getBetweenness(), 0.01,
                    "No vertex should have betweenness in complete graph (direct paths exist)");
            assertEquals(first.getHubScore(), stat.getHubScore(), 0.01,
                    "All vertices should have identical hub scores");
        }
    }

    /**
     * Test: Leaf Nodes Analysis
     * Verifies that leaf nodes (degree 1) are properly ranked
     */
    @Test
    void testAnalyzeHubs_LeafNodes() {
        List<HubScoreService.HubStats<StationVertex>> results = service.analyzeHubs(graph);

        // v16, v17, v18, v19 are leaf-like nodes in the tail of the graph
        HubScoreService.HubStats<StationVertex> statV19 = findStat(results, v19);
        HubScoreService.HubStats<StationVertex> statV1 = findStat(results, v1);
        HubScoreService.HubStats<StationVertex> statV5 = findStat(results, v5);
        HubScoreService.HubStats<StationVertex> statV10 = findStat(results, v10);

//        System.out.println("=== Leaf Node Test Debug ===");
//        System.out.println("v19: " + statV19.toString());
//        System.out.println("v1: " + statV1.toString());
//        System.out.println("v5: " + statV5.toString());
//        System.out.println("v10: " + statV10.toString());

        // Leaf nodes should have lower hub scores than major hubs (v1, v5, v10)
        // v19 is on the path from many starting points to v20, so compare to top tier hubs
        int rankV19 = results.indexOf(statV19);
        int rankV1 = results.indexOf(statV1);
        int rankV5 = results.indexOf(statV5);
        int rankV10 = results.indexOf(statV10);

        // v19 should be ranked lower than at least two of the major hubs
        int betterThanV19Count = 0;
        if (rankV1 < rankV19) betterThanV19Count++;
        if (rankV5 < rankV19) betterThanV19Count++;
        if (rankV10 < rankV19) betterThanV19Count++;

        assertTrue(betterThanV19Count >= 2,
                "At least 2 major hubs (v1, v5, v10) should rank higher than leaf node v19");

        // v19 has limited connectivity (only edges with v18 and v20)
        assertTrue(statV19.getDegree() <= 2,
                "v19 should have low degree (1 in, 1 out at most)");
    }

    /**
     * Test: Bottleneck Detection
     * v15 should be detected as a bottleneck (all paths from v5 onwards converge through it)
     */
    @Test
    void testAnalyzeHubs_BottleneckDetection() {
        List<HubScoreService.HubStats<StationVertex>> results = service.analyzeHubs(graph);

        HubScoreService.HubStats<StationVertex> statV15 = findStat(results, v15);
        HubScoreService.HubStats<StationVertex> statV16 = findStat(results, v16);
        HubScoreService.HubStats<StationVertex> statV17 = findStat(results, v17);
        HubScoreService.HubStats<StationVertex> statV18 = findStat(results, v18);

//        System.out.println("=== Bottleneck Test Debug ===");
//        System.out.println("v15: " + statV15.toString());
//        System.out.println("v16: " + statV16.toString());
//        System.out.println("v17: " + statV17.toString());
//        System.out.println("v18: " + statV18.toString());

        // v15 is a convergence point (paths from v11->v13 and v12->v14 converge, plus shortcut from v5)
        // It should have multiple incoming edges
        int incomingV15 = 0;
        for (Edge<StationVertex, EdgeWeights> edge : graph.incomingEdges(v15)) {
            incomingV15++;
        }
        assertTrue(incomingV15 >= 2,
                "Convergence point v15 should have at least 2 incoming edges");

        // v15 should have positive betweenness (it's on paths between other vertices)
        assertTrue(statV15.getBetweenness() > 0,
                "Convergence point v15 should have positive betweenness");

        // v15 should rank better than at least one of the downstream nodes
        int rankV15 = results.indexOf(statV15);
        int rankV16 = results.indexOf(statV16);
        int rankV17 = results.indexOf(statV17);
        int rankV18 = results.indexOf(statV18);

        assertTrue(rankV15 < rankV17 || rankV15 < rankV18,
                "Convergence point v15 should rank higher than some downstream nodes (v17 or v18)");

        // v15 should have higher strength than downstream nodes (receives from multiple sources)
        assertTrue(statV15.getStrength() > statV17.getStrength(),
                "v15 should have higher strength than downstream v17");
    }

}
