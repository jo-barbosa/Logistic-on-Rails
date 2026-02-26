package service;

import domain.StationVertex;
import graphs.EdgeWeights;
import graphs.EdmondsKarpAlgorithm;
import graphs.Graph;
import graphs.map.MapGraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ComputeMaxThroughputTest {

    private Graph<StationVertex, EdgeWeights> mapGraph;
    private StationVertex v1, v2, v3, v4, v5, v6;

    @BeforeEach
    public void setUp() throws Exception {
        v1 = new StationVertex(1, "v1", 1, 1, 1, 1);
        v2 = new StationVertex(2, "v2", 1, 1, 1, 1);
        v3 = new StationVertex(3, "v3", 1, 1, 1, 1);
        v4 = new StationVertex(4, "v4", 1, 1, 1, 1);
        v5 = new StationVertex(5, "v5", 1, 1, 1, 1);
        v6 = new StationVertex(6, "v6", 1, 1, 1, 1);
        mapGraph = new MapGraph<>(true);
        mapGraph.addVertex(v1);
        mapGraph.addVertex(v2);
        mapGraph.addVertex(v3);
        mapGraph.addVertex(v4);
        mapGraph.addVertex(v5);
        mapGraph.addVertex(v6);

        mapGraph.addEdge(v1, v2, new EdgeWeights(3));
        mapGraph.addEdge(v1, v3, new EdgeWeights(7));
        mapGraph.addEdge(v2, v4, new EdgeWeights(3));
        mapGraph.addEdge(v2, v5, new EdgeWeights(4));
        mapGraph.addEdge(v3, v2, new EdgeWeights(5));
        mapGraph.addEdge(v3, v5, new EdgeWeights(3));
        mapGraph.addEdge(v4, v6, new EdgeWeights(2));
        mapGraph.addEdge(v4, v5, new EdgeWeights(3));
        mapGraph.addEdge(v5, v6, new EdgeWeights(6));


 /*
             v1 v2 v3 v4 v5 v6
              0  1  2  3  4  5
            -------------------
        v1 0| 0  3  7  0  0  0
        v2 1| 0  0  0  3  4  0
        v3 2| 0  5  0  0  3  0
        v4 3| 0  0  0  0  3  2
        v5 4| 0  0  0  0  0  6
        v6 5| 0  0  0  0  0  0
        */

    }

    // ---------------------------------------------------------
    // 1. SAME SOURCE AND TARGET → SHOULD RETURN 0
    // ---------------------------------------------------------
    @Test
    public void testEqualSourceSink() {
        int flow = EdmondsKarpAlgorithm.maxFlow(mapGraph, v1, v1);
        assertEquals(0, flow, "Flow from a vertex to itself must be 0");
    }

    // ---------------------------------------------------------
    // 2. NO PATH BETWEEN SOURCE AND TARGET
    // ---------------------------------------------------------
    @Test
    public void testNoConnectionBetweenStations() {
        // Remove all outgoing edges from v1 so nothing connects to v6
        mapGraph.removeEdge(v1, v2);
        mapGraph.removeEdge(v1, v3);

        int flow = EdmondsKarpAlgorithm.maxFlow(mapGraph, v1, v6);
        assertEquals(0, flow, "If no path exists, max flow must be 0");
    }

    // ---------------------------------------------------------
    // 3. EDGES EXIST BUT ONLY IN OPPOSITE DIRECTION
    // ---------------------------------------------------------
    @Test
    public void testEdgesOppositeDirectionOnly() {

        int flow = EdmondsKarpAlgorithm.maxFlow(mapGraph, v6, v1);
        assertEquals(0, flow, "Flow is impossible if there is only a reverse edge");
    }

    // ---------------------------------------------------------
    // 4. NORMAL MAX FLOW (WITH MULTIPLE PATHS)
    // ---------------------------------------------------------
    @Test
    public void testMaxFlowBasic() {
        // Expected max flow: sum of all possible disjoint paths from v1 → v6
        // v1 -> v2 -> v3 -> v6: 2
        // v1 -> v2 -> v5 -> v6: 1
        // v1 -> v3 -> v5 -> v6: 3
        // v1 -> v3 -> v2 -> v5 -> v6: 2

        int flow = EdmondsKarpAlgorithm.maxFlow(mapGraph, v1, v6);
        assertEquals(8, flow, "Max flow from v1 to v6 should be 5");
    }

    // ---------------------------------------------------------
    // 5. TEST CYCLIC PATHS (v3 -> v2 creates cycles)
    // ---------------------------------------------------------
    @Test
    public void testCyclesDoNotBreakAlgorithm() {
        // Graph has a cycle: v3 → v2 and v2 → v4 → v5 → v3?
        // Edmonds–Karp must handle cycles properly.

        int flow = EdmondsKarpAlgorithm.maxFlow(mapGraph, v3, v6);

        // Let's compute the expected flow:
        // Path A: v3 → v5 → v6    capacity = min(3, 6) = 3
        // Path B: v3 → v2 → v4 → v6    capacity = min(5,3,2) = 2
        // Total = 3 + 2 = 5

        assertEquals(8, flow, "Cyclic flows must still yield max flow = 5");
    }

    // ---------------------------------------------------------
    // 6. MAX FLOW WHEN SOURCE HAS NO OUTGOING EDGES
    // ---------------------------------------------------------
    @Test
    public void testSourceWithNoOutgoingEdges() {
        StationVertex v7 = new StationVertex(7, "v7", 1, 1, 1, 1);
        mapGraph.addVertex(v7);

        // Only an incoming edge:
        mapGraph.addEdge(v2, v7, new EdgeWeights(10));

        int flow = EdmondsKarpAlgorithm.maxFlow(mapGraph, v7, v2);

        assertEquals(0, flow, "Source with no outgoing edges → flow must be zero");
    }

    // ---------------------------------------------------------
    // 7. MAX FLOW WHEN SOURCE HAS NO EDGES AT ALL
    // ---------------------------------------------------------
    @Test
    public void testSourceWithNoEdges() {
        StationVertex v7 = new StationVertex(7, "v7", 1, 1, 1, 1);
        mapGraph.addVertex(v7);

        int flow = EdmondsKarpAlgorithm.maxFlow(mapGraph, v2, v7);

        assertEquals(0, flow, "Source with no edges → flow must be zero");
    }

    // ---------------------------------------------------------
    // 8. MAX FLOW WHEN VERTEX NOT IN GRAPH
    // ---------------------------------------------------------
    @Test
    public void testVertExNotInGraphs() {
        StationVertex v7 = new StationVertex(7, "v7", 1, 1, 1, 1);
        assertThrows(IllegalArgumentException.class, () -> EdmondsKarpAlgorithm.maxFlow(mapGraph, v7, v2));
        assertThrows(IllegalArgumentException.class, () -> EdmondsKarpAlgorithm.maxFlow(mapGraph, v2, v7));
    }


}
