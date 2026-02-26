package service;

import domain.StationVertex;
import domain.Stations;
import graphs.*;
import graphs.map.MapGraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repos.WMSRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class ComputeMinimalBackboneNetworkTest {

    private WMSRepository repo;
    private static final Comparator<EdgeWeights> DISTANCE_COMPARATOR =
            Comparator.comparingDouble(EdgeWeights::getDistance);
    private Graph<StationVertex, EdgeWeights> mapGraph;
    private StationVertex v1, v2, v3, v4, v5, v6;

    @BeforeEach
    public void setUp() {

        v1 = new StationVertex(1, "v1", 1, 1, 1, 1);
        v2 = new StationVertex(2, "v2", 1, 1, 1, 2);
        v3 = new StationVertex(3, "v3", 1, 1, 1, 3);
        v4 = new StationVertex(4, "v4", 1, 1, 2, 1);
        v5 = new StationVertex(5, "v5", 1, 1, 1.5, 2);
        v6 = new StationVertex(6, "v6", 1, 1, 2, 3);

        mapGraph = new MapGraph<>(false); // undirected graph

        mapGraph.addVertex(v1);
        mapGraph.addVertex(v2);
        mapGraph.addVertex(v3);
        mapGraph.addVertex(v4);
        mapGraph.addVertex(v5);
        mapGraph.addVertex(v6);

        mapGraph.addEdge(v1, v2, new EdgeWeights(3, true));
        mapGraph.addEdge(v1, v3, new EdgeWeights(7, true));
        mapGraph.addEdge(v2, v3, new EdgeWeights(5, true));
        mapGraph.addEdge(v2, v4, new EdgeWeights(3, true));
        mapGraph.addEdge(v2, v5, new EdgeWeights(4, true));
        mapGraph.addEdge(v3, v5, new EdgeWeights(3, true));
        mapGraph.addEdge(v4, v5, new EdgeWeights(3, true));
        mapGraph.addEdge(v4, v6, new EdgeWeights(2, true));
        mapGraph.addEdge(v5, v6, new EdgeWeights(6, true));
    }

    // ---------------------------------------------------------
    // 1. SINGLE VERTEX → EMPTY BACKBONE
    // ---------------------------------------------------------
    @Test
    public void testSingleVertexGraph() {
        Graph<StationVertex, EdgeWeights> g = new MapGraph<>(false);
        g.addVertex(v1);

        Graph<StationVertex, EdgeWeights> backbone =
                KruskalsAlgorithm.minimumSpanningTree(g, DISTANCE_COMPARATOR);

        assertEquals(1, backbone.numVertices());
        assertEquals(0, backbone.numEdges());
    }

    // ---------------------------------------------------------
    // 2. DISCONNECTED GRAPH → FOREST
    // ---------------------------------------------------------
    @Test
    public void testDisconnectedGraph() {
        mapGraph.removeEdge(v4, v6);
        mapGraph.removeEdge(v5, v6);

        Graph<StationVertex, EdgeWeights> backbone =
                KruskalsAlgorithm.minimumSpanningTree(mapGraph, DISTANCE_COMPARATOR);

        assertEquals(mapGraph.numVertices(), backbone.numVertices());
        assertEquals(backbone.numEdges()/2, backbone.numVertices() - 2);
    }

    // ---------------------------------------------------------
    // 3. BASIC MST EDGE COUNT
    // ---------------------------------------------------------
    @Test
    public void testEdgeCountIsVMinusOne() {
        Graph<StationVertex, EdgeWeights> backbone =
                KruskalsAlgorithm.minimumSpanningTree(mapGraph, DISTANCE_COMPARATOR);

        // undirected graphs store duplicate edges, so the real numEdges is half
        assertEquals(
                mapGraph.numVertices() - 1,
                backbone.numEdges()/2,
                "A spanning tree must have |V| - 1 edges"
        );
    }

    // ---------------------------------------------------------
    // 4. MINIMUM TOTAL WEIGHT
    // ---------------------------------------------------------
    @Test
    public void testMinimumTotalWeight() {
        Graph<StationVertex, EdgeWeights> backbone =
                KruskalsAlgorithm.minimumSpanningTree(mapGraph, DISTANCE_COMPARATOR);

        Collection<Edge<StationVertex, EdgeWeights>> edges = backbone.edges();
        double totalDistance = 0;
        for (Edge<StationVertex, EdgeWeights> edge : edges) {
//            System.out.println(edge);
            totalDistance += edge.getDistance();
        }

        totalDistance = totalDistance / 2; // undirected graphs store duplicate edges (a->b, b->a)

        // Expected MST edges:
        // v4–v6 (2)
        // v1–v2 (3)
        // v2–v4 (3)
        // v3–v5 (3)
        // v6–v4 (2)
        // TOTAL = 14

        assertEquals(14, totalDistance);
    }

    // ---------------------------------------------------------
    // 5. ALL ORIGINAL VERTICES MUST BE PRESENT
    // ---------------------------------------------------------
    @Test
    public void testAllVerticesPreserved() {
        Graph<StationVertex, EdgeWeights> mst =
                KruskalsAlgorithm.minimumSpanningTree(mapGraph, DISTANCE_COMPARATOR);

        assertEquals(mapGraph.numVertices(), mst.numVertices());

        for (StationVertex v : mapGraph.vertices()) {
            assertTrue(mst.validVertex(v), "MST is missing vertex: " + v.getStationName());
        }
    }


    // ---------------------------------------------------------
    // 6. NULL GRAPH
    // ---------------------------------------------------------
    @Test
    public void testNullGraph() {
        assertThrows(
                NullPointerException.class,
                () -> KruskalsAlgorithm.minimumSpanningTree(null, DISTANCE_COMPARATOR)
        );
    }

    // ---------------------------------------------------------
    // 7. DIRECTED GRAPH
    // ---------------------------------------------------------
    @Test
    public void testDirectedGraph() {
        Graph<StationVertex, EdgeWeights> directedGraph = new MapGraph<>(true);
        directedGraph.addVertex(v1);
        directedGraph.addVertex(v2);
        directedGraph.addVertex(v3);
        directedGraph.addVertex(v4);
        directedGraph.addVertex(v5);
        directedGraph.addVertex(v6);
        directedGraph.addEdge(v1, v2, new EdgeWeights(3, true));
        directedGraph.addEdge(v2, v3, new EdgeWeights(3, true));
        directedGraph.addEdge(v3, v4, new EdgeWeights(3, true));
        directedGraph.addEdge(v4, v5, new EdgeWeights(3, true));
        directedGraph.addEdge(v5, v6, new EdgeWeights(3, true));
        assertThrows(
                IllegalArgumentException.class,
                () -> KruskalsAlgorithm.minimumSpanningTree(directedGraph, DISTANCE_COMPARATOR)
        );
    }


    // ---------------------------------------------------------
    // 8. MST GRAPH CONNECTIVITY
    // ---------------------------------------------------------
    @Test
    public void testMSTIsConnectedWhenOriginalIsConnected() {
        // original connected
        LinkedList<StationVertex> origReach = Algorithms.BreadthFirstSearch(mapGraph, v1);
        assertNotNull(origReach);
        assertEquals(mapGraph.numVertices(), origReach.size(),
                "Original graph should be connected for this test");

        Graph<StationVertex, EdgeWeights> mst =
                KruskalsAlgorithm.minimumSpanningTree(mapGraph, DISTANCE_COMPARATOR);

        LinkedList<StationVertex> mstReach = Algorithms.BreadthFirstSearch(mst, v1);
        assertNotNull(mstReach);
        assertEquals(mst.numVertices(), mstReach.size(),
                "MST must be connected if original graph is connected");
    }

    // ---------------------------------------------------------
    // 9. GRAPH WITH DISCONNECTED VERTEX
    // ---------------------------------------------------------
    @Test
    public void testMSTPreservesDisconnectedComponents() {
        // Disconnect v6
        mapGraph.removeEdge(v4, v6);
        mapGraph.removeEdge(v5, v6);

        // In original graph, BFS from v1 should NOT reach v6
        LinkedList<StationVertex> origReach = Algorithms.BreadthFirstSearch(mapGraph, v1);
        assertNotNull(origReach);
        assertFalse(origReach.contains(v6), "v6 should be disconnected in original graph");

        Graph<StationVertex, EdgeWeights> mst =
                KruskalsAlgorithm.minimumSpanningTree(mapGraph, DISTANCE_COMPARATOR);

        // In MST, v6 must still be unreachable from v1
        LinkedList<StationVertex> mstReach = Algorithms.BreadthFirstSearch(mst, v1);
        assertNotNull(mstReach);
        assertFalse(mstReach.contains(v6), "v6 should remain disconnected in MST");
    }

    // ---------------------------------------------------------
    // 10. EVERY VERTEX IS REACHABLE
    // ---------------------------------------------------------
    @Test
    public void testEveryVertexReachableInMST() {
        Graph<StationVertex, EdgeWeights> mst =
                KruskalsAlgorithm.minimumSpanningTree(mapGraph, DISTANCE_COMPARATOR);

        for (StationVertex v : mst.vertices()) {
            LinkedList<StationVertex> reach = Algorithms.BreadthFirstSearch(mst, v);
            assertNotNull(reach);
            assertEquals(mst.numVertices(), reach.size(),
                    "MST is fully connected starting from: " + v.getStationName());
        }
    }

    // ---------------------------------------------------------
    // 11. EXPECTED EDGES IN MST
    // ---------------------------------------------------------
    @Test
    public void testExpectedEdgesInMST() {
        Graph<StationVertex, EdgeWeights> mst =
                KruskalsAlgorithm.minimumSpanningTree(mapGraph, DISTANCE_COMPARATOR);

/*      test V1 connected to v2 (1 outgoing edge)
        test V2 connected to v4 and v1 (2 outgoing edge)
        test V4 connected to v2, v6 and v5 (3 outgoing edge)
        test V6 connected to v4 (1 outgoing edge)
        test V5 connected to v4 and v3 (2 outgoing edge)
        test V3 connected to v5 (1 outgoing edge)

        */

        Collection<StationVertex> adj;

        adj = mst.adjVertices(v1);
        assertNotNull(adj);
        assertEquals(1, adj.size());
        assertTrue(adj.contains(v2));


        adj = mst.adjVertices(v2);
        assertNotNull(adj);
        assertEquals(2, adj.size());
        assertTrue(adj.contains(v1));
        assertTrue(adj.contains(v4));

        adj = mst.adjVertices(v3);
        assertNotNull(adj);
        assertEquals(1, adj.size());
        assertTrue(adj.contains(v5));

        adj = mst.adjVertices(v4);
        assertNotNull(adj);
        assertEquals(3, adj.size());
        assertTrue(adj.contains(v2));
        assertTrue(adj.contains(v5));
        assertTrue(adj.contains(v6));

        adj = mst.adjVertices(v5);
        assertNotNull(adj);
        assertEquals(2, adj.size());
        assertTrue(adj.contains(v3));
        assertTrue(adj.contains(v4));

        adj = mst.adjVertices(v6);
        assertNotNull(adj);
        assertEquals(1, adj.size());
        assertTrue(adj.contains(v4));

    }


    // ---------------------------------------------------------
    // 12. DOT FILE IS CREATED
    // ---------------------------------------------------------
    @Test
    public void testDOTFileIsCreated() throws IOException {
        Stations stations = new Stations();
        ComputeMinimalBackboneNetworkService service = new ComputeMinimalBackboneNetworkService(stations);
        stations.setUndirectedGraph(mapGraph);
        service.computeMinimalBackboneNetwork();
        service.writeDOTToFile();

        Path dotPath = Path.of(ComputeMinimalBackboneNetworkService.EXPORT_DOT_PATH);
        assertTrue(Files.exists(dotPath), "DOT file should exist");
        assertTrue(Files.size(dotPath) > 0, "DOT file should not be empty");

        String content = Files.readString(dotPath);
        assertTrue(content.contains("graph MinimalBackboneNetwork"), "DOT header missing");
        assertTrue(content.contains("layout=neato"), "Expected neato layout missing");

    }

    // ---------------------------------------------------------
    // 13. SVG FILE IS CREATED
    // ---------------------------------------------------------

    @Test
    public void testSVGFileIsCreated() throws IOException {
        Stations stations = new Stations();
        ComputeMinimalBackboneNetworkService service = new ComputeMinimalBackboneNetworkService(stations);

        stations.setUndirectedGraph(mapGraph);
        service.computeMinimalBackboneNetwork();

        service.writeDOTToFile();

        service.generateSVG();

        // Assert
        Path svgPath = Path.of(ComputeMinimalBackboneNetworkService.EXPORT_SVG_PATH);
        assertTrue(Files.exists(svgPath), "SVG file should exist");
        assertTrue(Files.size(svgPath) > 0, "SVG file should not be empty");

        String content = Files.readString(svgPath);
        assertTrue(content.contains("<svg"), "SVG header missing");
    }
}
