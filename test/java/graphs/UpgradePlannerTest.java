package graphs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import graphs.map.MapGraph;

/**
 * Unit tests for the DFS implementation of the UpgradePlanner (USEI11).
 */
public class UpgradePlannerTest {

    /**
     * Test DFS upgrade order without cycles.
     */
    @Test
    public void testDFSUpgradeOrder_Success() {
        Graph<String, EdgeWeights> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addEdge("A", "B", new EdgeWeights(1.0, 10, 1.0));

        UpgradePlanner.UpgradePlanResult<String, EdgeWeights> result = UpgradePlanner.computeUpgradeSchedule(graph);

        assertFalse(result.hasCycles);
        assertEquals("A", result.upgradeOrder.get(0));
        assertEquals("B", result.upgradeOrder.get(1));
    }

    /**
     * Test DFS upgrade order with cycles.
     */
    @Test
    public void testDFSUpgradeOrder_Cycle() {
        Graph<String, EdgeWeights> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addEdge("A", "B", new EdgeWeights(1.0, 10, 1.0));
        graph.addEdge("B", "A", new EdgeWeights(1.0, 10, 1.0));

        UpgradePlanner.UpgradePlanResult<String, EdgeWeights> result = UpgradePlanner.computeUpgradeSchedule(graph);

        assertTrue(result.hasCycles);
        assertTrue(result.stationsInCycles.contains("A"));
    }

    /**
     * Test DFS upgrade order with multiple dependencies.
     */
    @Test
    public void testDFSUpgradeOrder_MultipleDependencies() {
        Graph<String, EdgeWeights> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addEdge("A", "B", new EdgeWeights(1.0, 10, 1.0));
        graph.addEdge("A", "C", new EdgeWeights(1.0, 10, 1.0));
        graph.addEdge("B", "C", new EdgeWeights(1.0, 10, 1.0));

        UpgradePlanner.UpgradePlanResult<String, EdgeWeights> result = UpgradePlanner.computeUpgradeSchedule(graph);

        assertFalse(result.hasCycles);
        assertEquals("A", result.upgradeOrder.get(0));
        assertEquals("B", result.upgradeOrder.get(1));
        assertEquals("C", result.upgradeOrder.get(2));
    }


}