package service;

import domain.StationVertex;
import graphs.EdgeWeights;
import graphs.Graph;
import graphs.map.MapGraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import repos.WMSRepository;
import service.RiskAwarePathService.PathResult;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RiskAwarePathServiceTest {

    // Fields for Unit Testing (Dummy Graph)
    private Graph<StationVertex, EdgeWeights> graph;
    private StationVertex v1, v2, v3, v4, v5, v6, v7;

    // Service instance under test
    private final RiskAwarePathService service = new RiskAwarePathService();

    /*
     * SETUP FOR UNIT TESTS (Dummy Graph)
     * Runs before every test method
     */
    @BeforeEach
    public void setUp() {
        // Initialize Graph (Directed)
        graph = new MapGraph<>(true);

        // Create Vertices (ID, Name, dummy coordinates...)
        v1 = new StationVertex(1, "V1", 1, 1, 1, 1);
        v2 = new StationVertex(2, "V2", 1, 1, 1, 1);
        v3 = new StationVertex(3, "V3", 1, 1, 1, 1);
        v4 = new StationVertex(4, "V4", 1, 1, 1, 1);
        v5 = new StationVertex(5, "V5", 1, 1, 1, 1);
        v6 = new StationVertex(6, "V6", 1, 1, 1, 1);
        v7 = new StationVertex(7, "V7", 1, 1, 1, 1); // Isolated

        // Add Vertices to the graph
        graph.addVertex(v1); graph.addVertex(v2); graph.addVertex(v3);
        graph.addVertex(v4); graph.addVertex(v5); graph.addVertex(v6); graph.addVertex(v7);

        // Scenario 1: Path A (Cost 20) vs Path B (Cost 3 with Bonus)
//                       (10)          (10)
//                [V1] -------> [V2] -------> [V3]
//                  |                          ^
//                  | (5)                      | (-2)
//                  +---------> [V4] ----------+

        graph.addEdge(v1, v2, new EdgeWeights(10, 0, 10)); // V1->V2 cost 10
        graph.addEdge(v2, v3, new EdgeWeights(10, 0, 10)); // V2->V3 cost 10
        graph.addEdge(v1, v4, new EdgeWeights(5, 0, 5));   // V1->V4 cost 5
        graph.addEdge(v4, v3, new EdgeWeights(5, 0, -2));  // V4->V3 cost -2 (bonus)

        // Scenario 2: Negative Cycle (V5 <-> V6)
        graph.addEdge(v5, v6, new EdgeWeights(2, 0, 2));
        graph.addEdge(v6, v5, new EdgeWeights(2, 0, -5));
    }

    @Test
    public void testShortestPathWithNegativeEdges() {
        // The algorithm must prefer the path V1 -> V4 -> V3 (Cost 3)
        // over V1 -> V2 -> V3 (Cost 20), even though V4->V3 is negative.
        PathResult result = service.calculateShortestPath(graph, v1, v3);

        assertFalse(result.hasNegativeCycle(), "Should not detect a negative cycle in this path.");
        assertEquals(3.0, result.getTotalCost(), 0.001, "Total cost should be 3.0 (5 + (-2))");

        LinkedList<StationVertex> path = result.getPath();
        assertEquals(3, path.size());
        assertEquals(v4, path.get(1), "Path must pass through the bonus edge node V4");
    }

    @Test
    public void testNegativeCycleDetection() {
        // V5 -> V6 -> V5 creates a net cost of -3. Infinite loop.
        PathResult result = service.calculateShortestPath(graph, v5, v6);

        assertTrue(result.hasNegativeCycle(), "Should detect a negative cycle.");
        assertEquals(Double.NEGATIVE_INFINITY, result.getTotalCost());
        assertFalse(result.getPath().isEmpty());
    }

    @Test
    public void testUnreachableDestination() {
        PathResult result = service.calculateShortestPath(graph, v1, v7);

        assertFalse(result.hasNegativeCycle());
        assertEquals(Double.MAX_VALUE, result.getTotalCost());
        assertTrue(result.getPath().isEmpty());
    }

    @Test
    public void testSourceEqualsDestination() {
        PathResult result = service.calculateShortestPath(graph, v1, v1);

        assertFalse(result.hasNegativeCycle());
        assertEquals(0.0, result.getTotalCost());
        assertEquals(1, result.getPath().size());
    }

    @Test
    public void testPositiveCycle() {
        // V2 -> V1 (Cost 100) creates a cycle V1->V2->V1 (Cost 110).
        // Positive cycles should be ignored by the optimizer.
        graph.addEdge(v2, v1, new EdgeWeights(10, 0, 100));

        PathResult result = service.calculateShortestPath(graph, v1, v3);

        assertFalse(result.hasNegativeCycle());
        assertEquals(3.0, result.getTotalCost(), "Should still choose the optimal path via V4");
    }


    /* Testing Real Data from CSV)
     * Justification for Bellman-Ford algorithm
     * <p>Scans the production graph to count edges with negative costs.</p>
     */
    @Test
    void countNegativeCostEdges() {
        System.out.println("TEST: JUSTIFYING ALGORITHM CHOICE");

        // 1. Arrange: Load real data (ignoring 'this.graph' from setUp)
        WMSRepository repo = WMSRepository.getInstance();
        Graph<StationVertex, EdgeWeights> realGraph = repo.getStations().getMapGraph();

        assertNotNull(realGraph, "Production graph must be loaded via DataLoader.");

        // 2. Act: Count negative edges
        int negativeEdgesCount = 0;
        int totalEdges = 0;

        for (StationVertex v : realGraph.vertices()) {
            for (var edge : realGraph.outgoingEdges(v)) {
                totalEdges++;
                if (edge.getWeight().getCost() < 0) {
                    negativeEdgesCount++;
                }
            }
        }

        System.out.println("Total Edges in Network: " + totalEdges);
        System.out.println("Negative Cost Edges Found: " + negativeEdgesCount);

        // 3. Assert
        if (negativeEdgesCount > 0) {
            System.out.println("CONCLUSION: Negative edges exist. Bellman-Ford is REQUIRED. \n");
        }
        assertTrue(negativeEdgesCount > 0, "Expected to find negative edges in 'lines.csv'.");
    }

    /**
     * TEST: DATA INTEGRITY AUDIT
     * <p>Runs Bellman-Ford from EVERY station to ensure no negative cycles exist.</p>
     */
    @Test
    void auditForNegativeCycles() {
        System.out.println("\n - TEST: AUDIT NEGATIVE CYCLES -");

        // 1. Arrange
        WMSRepository repo = WMSRepository.getInstance();
        Graph<StationVertex, EdgeWeights> realGraph = repo.getStations().getMapGraph();

        assertNotNull(realGraph, "Graph not loaded.");

        List<StationVertex> allStations = new ArrayList<>();
        for (StationVertex v : realGraph.vertices()) {
            allStations.add(v);
        }

        int totalStations = allStations.size();
        System.out.println("Starting full audit on " + totalStations + " stations...");

        boolean negativeCycleFound = false;
        String failureDetails = "";
        int count = 0;

        // 2. Act: Sweep the entire graph
        for (StationVertex source : allStations) {
            // Check component reachable from 'source'
            var result = service.calculateShortestPath(realGraph, source, source);

            if (result.hasNegativeCycle()) {
                negativeCycleFound = true;
                failureDetails = "CRITICAL: Negative cycle reachable from " + source.getStationName();
                break;
            }
            count++;
        }

        System.out.println("Audit Finished. Processed: " + count + "/" + totalStations);

        // 3. Assert
        if (negativeCycleFound) {
            System.err.println(failureDetails);
        } else {
            System.out.println("SUCCESS: No negative cycles found in production data. \n");
        }

        assertFalse(negativeCycleFound, "Production dataset contains negative cycles!");
    }
}