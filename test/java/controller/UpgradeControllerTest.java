package controller;

import graphs.Graph;
import graphs.GraphWeight;
import graphs.UpgradePlanner.UpgradePlanResult;
import graphs.map.MapGraph;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link UpgradeController}.
 *
 * Tests verify that the controller correctly delegates to the UpgradePlanner
 * and handles both successful upgrade scheduling and cycle detection scenarios.
 */
public class UpgradeControllerTest {

    /**
     * Simple GraphWeight implementation for testing purposes.
     */
    private static class TestWeight implements GraphWeight {
        private final double distance;

        public TestWeight(double distance) {
            this.distance = distance;
        }

        @Override
        public double getDistance() {
            return distance;
        }

        @Override
        public int getCapacity() {
            return 0;
        }

        @Override
        public double getCost() {
            return 0.0;
        }
    }


    /**
     * Verifies that the controller is successfully created with a valid graph.
     */
    @Test
    public void constructor_validGraph_notNull() {
        Graph<String, TestWeight> graph = new MapGraph<>(true);
        UpgradeController<String, TestWeight> controller = new UpgradeController<>(graph);
        assertNotNull(controller);
    }

    /**
     * Verifies that getUpgradeSchedule returns a valid result for an empty graph.
     */
    @Test
    public void getUpgradeSchedule_emptyGraph_returnsEmptyResult() {
        Graph<String, TestWeight> graph = new MapGraph<>(true);
        UpgradeController<String, TestWeight> controller = new UpgradeController<>(graph);

        UpgradePlanResult<String, TestWeight> result = controller.getUpgradeSchedule();

        assertNotNull(result);
        assertFalse(result.hasCycles);
        assertTrue(result.upgradeOrder.isEmpty());
        assertTrue(result.stationsInCycles.isEmpty());
        assertTrue(result.cycleLinks.isEmpty());
    }

    /**
     * Verifies that a graph with a single vertex returns a schedule with that vertex.
     */
    @Test
    public void getUpgradeSchedule_singleVertex_returnsVertexInOrder() {
        Graph<String, TestWeight> graph = new MapGraph<>(true);
        graph.addVertex("A");

        UpgradeController<String, TestWeight> controller = new UpgradeController<>(graph);
        UpgradePlanResult<String, TestWeight> result = controller.getUpgradeSchedule();

        assertNotNull(result);
        assertFalse(result.hasCycles);
        assertEquals(1, result.upgradeOrder.size());
        assertEquals("A", result.upgradeOrder.get(0));
    }

    /**
     * Verifies that a simple linear dependency chain is correctly ordered.
     * A -> B -> C should result in upgrade order: A, B, C
     */
    @Test
    public void getUpgradeSchedule_linearChain_returnsCorrectOrder() {
        Graph<String, TestWeight> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addEdge("A", "B", new TestWeight(1.0));
        graph.addEdge("B", "C", new TestWeight(1.0));

        UpgradeController<String, TestWeight> controller = new UpgradeController<>(graph);
        UpgradePlanResult<String, TestWeight> result = controller.getUpgradeSchedule();

        assertNotNull(result);
        assertFalse(result.hasCycles);
        assertEquals(3, result.upgradeOrder.size());
        assertEquals(Arrays.asList("A", "B", "C"), result.upgradeOrder);
    }

    /**
     * Verifies that a graph with multiple independent chains is correctly ordered.
     * A -> B and C -> D should result in a valid topological order.
     */
    @Test
    public void getUpgradeSchedule_multipleChains_returnsValidOrder() {
        Graph<String, TestWeight> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addVertex("D");
        graph.addEdge("A", "B", new TestWeight(1.0));
        graph.addEdge("C", "D", new TestWeight(1.0));

        UpgradeController<String, TestWeight> controller = new UpgradeController<>(graph);
        UpgradePlanResult<String, TestWeight> result = controller.getUpgradeSchedule();

        assertNotNull(result);
        assertFalse(result.hasCycles);
        assertEquals(4, result.upgradeOrder.size());

        // Verify topological order: A must come before B, C must come before D
        int indexA = result.upgradeOrder.indexOf("A");
        int indexB = result.upgradeOrder.indexOf("B");
        int indexC = result.upgradeOrder.indexOf("C");
        int indexD = result.upgradeOrder.indexOf("D");

        assertTrue(indexA < indexB);
        assertTrue(indexC < indexD);
    }

    /**
     * Verifies that a graph with a diamond dependency pattern is correctly ordered.
     * A -> B, A -> C, B -> D, C -> D should result in valid topological order.
     */
    @Test
    public void getUpgradeSchedule_diamondDependency_returnsValidOrder() {
        Graph<String, TestWeight> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addVertex("D");
        graph.addEdge("A", "B", new TestWeight(1.0));
        graph.addEdge("A", "C", new TestWeight(1.0));
        graph.addEdge("B", "D", new TestWeight(1.0));
        graph.addEdge("C", "D", new TestWeight(1.0));

        UpgradeController<String, TestWeight> controller = new UpgradeController<>(graph);
        UpgradePlanResult<String, TestWeight> result = controller.getUpgradeSchedule();

        assertNotNull(result);
        assertFalse(result.hasCycles);
        assertEquals(4, result.upgradeOrder.size());

        // Verify topological constraints
        int indexA = result.upgradeOrder.indexOf("A");
        int indexB = result.upgradeOrder.indexOf("B");
        int indexC = result.upgradeOrder.indexOf("C");
        int indexD = result.upgradeOrder.indexOf("D");

        assertTrue(indexA < indexB);
        assertTrue(indexA < indexC);
        assertTrue(indexB < indexD);
        assertTrue(indexC < indexD);
    }

    /**
     * Verifies that a simple cycle (A -> B -> A) is detected.
     */
    @Test
    public void getUpgradeSchedule_simpleCycle_detectsCycle() {
        Graph<String, TestWeight> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addEdge("A", "B", new TestWeight(1.0));
        graph.addEdge("B", "A", new TestWeight(1.0));

        UpgradeController<String, TestWeight> controller = new UpgradeController<>(graph);
        UpgradePlanResult<String, TestWeight> result = controller.getUpgradeSchedule();

        assertNotNull(result);
        assertTrue(result.hasCycles);
        assertTrue(result.upgradeOrder.isEmpty());
        assertFalse(result.stationsInCycles.isEmpty());
        assertFalse(result.cycleLinks.isEmpty());
    }

    /**
     * Verifies that a self-loop (A -> A) is detected as a cycle.
     */
    @Test
    public void getUpgradeSchedule_selfLoop_detectsCycle() {
        Graph<String, TestWeight> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addEdge("A", "A", new TestWeight(1.0));

        UpgradeController<String, TestWeight> controller = new UpgradeController<>(graph);
        UpgradePlanResult<String, TestWeight> result = controller.getUpgradeSchedule();

        assertNotNull(result);
        assertTrue(result.hasCycles);
        assertTrue(result.upgradeOrder.isEmpty());
        assertTrue(result.stationsInCycles.contains("A"));
    }

    /**
     * Verifies that a complex cycle (A -> B -> C -> A) is detected.
     */
    @Test
    public void getUpgradeSchedule_threeStageCycle_detectsCycle() {
        Graph<String, TestWeight> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addEdge("A", "B", new TestWeight(1.0));
        graph.addEdge("B", "C", new TestWeight(1.0));
        graph.addEdge("C", "A", new TestWeight(1.0));

        UpgradeController<String, TestWeight> controller = new UpgradeController<>(graph);
        UpgradePlanResult<String, TestWeight> result = controller.getUpgradeSchedule();

        assertNotNull(result);
        assertTrue(result.hasCycles);
        assertTrue(result.upgradeOrder.isEmpty());
        assertEquals(new HashSet<>(Arrays.asList("A", "B", "C")), result.stationsInCycles);
    }

    /**
     * Verifies that a graph with a cycle and independent vertices detects the cycle.
     * A -> B -> A (cycle) and C -> D (valid chain)
     */
    @Test
    public void getUpgradeSchedule_cycleWithIndependentChain_detectsCycle() {
        Graph<String, TestWeight> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addVertex("D");
        graph.addEdge("A", "B", new TestWeight(1.0));
        graph.addEdge("B", "A", new TestWeight(1.0));
        graph.addEdge("C", "D", new TestWeight(1.0));

        UpgradeController<String, TestWeight> controller = new UpgradeController<>(graph);
        UpgradePlanResult<String, TestWeight> result = controller.getUpgradeSchedule();

        assertNotNull(result);
        assertTrue(result.hasCycles);
        assertTrue(result.upgradeOrder.isEmpty());
        assertFalse(result.stationsInCycles.isEmpty());
    }

    /**
     * Verifies that disconnected vertices (no edges) are all included in the upgrade order.
     */
    @Test
    public void getUpgradeSchedule_disconnectedVertices_allIncludedInOrder() {
        Graph<String, TestWeight> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");

        UpgradeController<String, TestWeight> controller = new UpgradeController<>(graph);
        UpgradePlanResult<String, TestWeight> result = controller.getUpgradeSchedule();

        assertNotNull(result);
        assertFalse(result.hasCycles);
        assertEquals(3, result.upgradeOrder.size());
        assertTrue(result.upgradeOrder.contains("A"));
        assertTrue(result.upgradeOrder.contains("B"));
        assertTrue(result.upgradeOrder.contains("C"));
    }

    /**
     * Verifies that the result object correctly reflects no cycles for valid DAG.
     */
    @Test
    public void getUpgradeSchedule_validDAG_noCycleFieldsEmpty() {
        Graph<String, TestWeight> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addEdge("A", "B", new TestWeight(1.0));

        UpgradeController<String, TestWeight> controller = new UpgradeController<>(graph);
        UpgradePlanResult<String, TestWeight> result = controller.getUpgradeSchedule();

        assertFalse(result.hasCycles);
        assertTrue(result.stationsInCycles.isEmpty());
        assertTrue(result.cycleLinks.isEmpty());
        assertFalse(result.upgradeOrder.isEmpty());
    }

    /**
     * Verifies that the result object correctly reflects cycle detection.
     */
    @Test
    public void getUpgradeSchedule_withCycle_cycleFieldsPopulated() {
        Graph<String, TestWeight> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addEdge("A", "B", new TestWeight(1.0));
        graph.addEdge("B", "A", new TestWeight(1.0));

        UpgradeController<String, TestWeight> controller = new UpgradeController<>(graph);
        UpgradePlanResult<String, TestWeight> result = controller.getUpgradeSchedule();

        assertTrue(result.hasCycles);
        assertFalse(result.stationsInCycles.isEmpty());
        assertFalse(result.cycleLinks.isEmpty());
        assertTrue(result.upgradeOrder.isEmpty());
    }

    /**
     * Verifies behavior with Integer vertices (different vertex type).
     */
    @Test
    public void getUpgradeSchedule_integerVertices_worksCorrectly() {
        Graph<Integer, TestWeight> graph = new MapGraph<>(true);
        graph.addVertex(1);
        graph.addVertex(2);
        graph.addVertex(3);
        graph.addEdge(1, 2, new TestWeight(1.0));
        graph.addEdge(2, 3, new TestWeight(1.0));

        UpgradeController<Integer, TestWeight> controller = new UpgradeController<>(graph);
        UpgradePlanResult<Integer, TestWeight> result = controller.getUpgradeSchedule();

        assertNotNull(result);
        assertFalse(result.hasCycles);
        assertEquals(3, result.upgradeOrder.size());
        assertEquals(Arrays.asList(1, 2, 3), result.upgradeOrder);
    }

    /**
     * Verifies that multiple calls to getUpgradeSchedule produce consistent results.
     */
    @Test
    public void getUpgradeSchedule_multipleCalls_consistentResults() {
        Graph<String, TestWeight> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addEdge("A", "B", new TestWeight(1.0));

        UpgradeController<String, TestWeight> controller = new UpgradeController<>(graph);

        UpgradePlanResult<String, TestWeight> result1 = controller.getUpgradeSchedule();
        UpgradePlanResult<String, TestWeight> result2 = controller.getUpgradeSchedule();

        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(result1.hasCycles, result2.hasCycles);
        assertEquals(result1.upgradeOrder, result2.upgradeOrder);
    }
}

