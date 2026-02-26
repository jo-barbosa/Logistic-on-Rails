package graphs.map;

import graphs.Algorithms;
import graphs.Edge;
import graphs.EdgeWeights;
import graphs.Graph;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class MapAlgorithmsTest {

    final Graph<String, EdgeWeights> completeMap = new MapGraph<>(false);
    Graph<String, EdgeWeights> incompleteMap = new MapGraph<>(false);

    final EdgeWeights zeroWeight = new EdgeWeights(0, true);

    public MapAlgorithmsTest() {
    }

    @BeforeEach
    public void setUp() {

        completeMap.addVertex("Porto");
        completeMap.addVertex("Braga");
        completeMap.addVertex("Vila Real");
        completeMap.addVertex("Aveiro");
        completeMap.addVertex("Coimbra");
        completeMap.addVertex("Leiria");

        completeMap.addVertex("Viseu");
        completeMap.addVertex("Guarda");
        completeMap.addVertex("Castelo Branco");
        completeMap.addVertex("Lisboa");
        completeMap.addVertex("Faro");

        completeMap.addEdge("Porto", "Aveiro", new EdgeWeights(75, true));
        completeMap.addEdge("Porto", "Braga", new EdgeWeights(60, true));
        completeMap.addEdge("Porto", "Vila Real", new EdgeWeights(100, true));
        completeMap.addEdge("Viseu", "Guarda", new EdgeWeights(75, true));
        completeMap.addEdge("Guarda", "Castelo Branco", new EdgeWeights(100, true));
        completeMap.addEdge("Aveiro", "Coimbra", new EdgeWeights(60, true));
        completeMap.addEdge("Coimbra", "Lisboa", new EdgeWeights(200, true));
        completeMap.addEdge("Coimbra", "Leiria", new EdgeWeights(80, true));
        completeMap.addEdge("Aveiro", "Leiria", new EdgeWeights(120, true));
        completeMap.addEdge("Leiria", "Lisboa", new EdgeWeights(150, true));

        incompleteMap = completeMap.clone();

        completeMap.addEdge("Aveiro", "Viseu", new EdgeWeights(85, true));
        completeMap.addEdge("Leiria", "Castelo Branco", new EdgeWeights(170, true));
        completeMap.addEdge("Lisboa", "Faro", new EdgeWeights(280, true));
    }

    private void checkContentEquals(List<String> l1, List<String> l2, String msg) {
        Collections.sort(l1);
        Collections.sort(l2);
        assertEquals(l1, l2, msg);
    }

    /**
     * Test of BreadthFirstSearch method, of class Algorithms.
     */
    @Test
    public void testBreadthFirstSearch() {
        System.out.println("Test BreadthFirstSearch");

        Assertions.assertNull(Algorithms.BreadthFirstSearch(completeMap, "LX"), "Should be null if vertex does not exist");

        LinkedList<String> path = Algorithms.BreadthFirstSearch(incompleteMap, "Faro");

        assertEquals(1, path.size(), "Should be just one");

        assertEquals("Faro", path.peekFirst());

        path = Algorithms.BreadthFirstSearch(incompleteMap, "Porto");
        assertEquals(7, path.size(), "Should give seven vertices");

        assertEquals("Porto", path.removeFirst(), "BreathFirst Porto");

        LinkedList<String> expected = new LinkedList<>(Arrays.asList("Aveiro", "Braga", "Vila Real"));
        checkContentEquals(expected, path.subList(0, 3), "BreathFirst Porto");

        expected = new LinkedList<>(Arrays.asList("Coimbra", "Leiria"));
        checkContentEquals(expected, path.subList(3, 5), "BreathFirst Porto");

        expected = new LinkedList<>(Arrays.asList("Lisboa"));
        checkContentEquals(expected, path.subList(5, 6), "BreathFirst Porto");

        path = Algorithms.BreadthFirstSearch(incompleteMap, "Viseu");
        expected = new LinkedList<>(Arrays.asList("Viseu", "Guarda", "Castelo Branco"));
        assertEquals(expected, path, "BreathFirst Viseu");
    }

    /**
     * Test of DepthFirstSearch method, of class Algorithms.
     */
    @Test
    public void testDepthFirstSearch() {
        System.out.println("Test of DepthFirstSearch");

        assertNull(Algorithms.DepthFirstSearch(completeMap, "LX"), "Should be null if vertex does not exist");

        LinkedList<String> path = Algorithms.DepthFirstSearch(incompleteMap, "Faro");
        assertEquals(1, path.size(), "Should be just one");

        assertEquals("Faro", path.peekFirst());

        path = Algorithms.BreadthFirstSearch(incompleteMap, "Porto");
        assertEquals(7, path.size(), "Should give seven vertices");

        assertEquals("Porto", path.removeFirst(), "DepthFirst Porto");
        assertTrue(new LinkedList<>(Arrays.asList("Aveiro", "Braga", "Vila Real")).contains(path.removeFirst()), "DepthFirst Porto");

        path = Algorithms.BreadthFirstSearch(incompleteMap, "Viseu");
        List<String> expected = new LinkedList<>(Arrays.asList("Viseu", "Guarda", "Castelo Branco"));
        assertEquals(expected, path, "DepthFirst Viseu");
    }

    /**
     * Test of shortestPath method, of class Algorithms.
     */
    @Test
    public void testShortestPath() {
        System.out.println("Test of shortest path");

        LinkedList<String> shortPath = new LinkedList<>();

        EdgeWeights lenPath = Algorithms.shortestPath(completeMap,
                "Porto",
                "LX",
                EdgeWeights.BY_DISTANCE,
                EdgeWeights.SUM_DISTANCE,
                zeroWeight,
                shortPath);
        assertNull(lenPath, "Length path should be null if vertex does not exist");
        assertEquals(0, shortPath.size(), "Shortest Path does not exist");

        lenPath = Algorithms.shortestPath(
                incompleteMap,
                "Porto",
                "Faro",                    // disconnected in incompleteMap
                EdgeWeights.BY_DISTANCE,
                EdgeWeights.SUM_DISTANCE,
                zeroWeight,
                shortPath);
        assertNull(lenPath, "Length path should be null if vertex does not exist");
        assertEquals(0, shortPath.size(), "Shortest Path does not exist");

        lenPath = Algorithms.shortestPath(
                completeMap,
                "Porto",
                "Porto",
                EdgeWeights.BY_DISTANCE,
                EdgeWeights.SUM_DISTANCE,
                zeroWeight,
                shortPath);
        assertEquals(0, lenPath.getDistance(), "Length path should be 0 if vertices are the same");
        assertEquals(Arrays.asList("Porto"), shortPath, "Shortest Path only contains Porto");

        lenPath = Algorithms.shortestPath(
                incompleteMap,
                "Porto",
                "Lisboa",
                EdgeWeights.BY_DISTANCE,
                EdgeWeights.SUM_DISTANCE,
                zeroWeight,
                shortPath);
        assertEquals(335, lenPath.getDistance(), "Length path should be 0 if vertices are the same");
        assertEquals(Arrays.asList("Porto", "Aveiro", "Coimbra", "Lisboa"), shortPath, "Shortest Path Porto - Lisboa");

        lenPath = Algorithms.shortestPath(
                incompleteMap,
                "Braga",
                "Leiria",
                EdgeWeights.BY_DISTANCE,
                EdgeWeights.SUM_DISTANCE,
                zeroWeight,
                shortPath);
        assertEquals(255, lenPath.getDistance(), "Length path should be 0 if vertices are the same");
        assertEquals(Arrays.asList("Braga", "Porto", "Aveiro", "Leiria"), shortPath, "Shortest Path Braga - Leiria");

        lenPath = Algorithms.shortestPath(
                completeMap,
                "Porto",
                "Castelo Branco",
                EdgeWeights.BY_DISTANCE,
                EdgeWeights.SUM_DISTANCE,
                zeroWeight,
                shortPath);
        assertEquals(335, lenPath.getDistance(), "Length path should be 0 if vertices are the same");
        assertEquals(Arrays.asList("Porto", "Aveiro", "Viseu", "Guarda", "Castelo Branco"), shortPath, "Shortest Path Porto - Castelo Branco");

        //Changing Edge: Aveiro-Viseu with Edge: Leiria-C.Branco
        //should change shortest path between Porto and Castelo Branco

        completeMap.removeEdge("Aveiro", "Viseu");
        completeMap.addEdge("Leiria", "Castelo Branco", new EdgeWeights(170, true));

        lenPath = Algorithms.shortestPath(
                completeMap,
                "Porto",
                "Castelo Branco",
                EdgeWeights.BY_DISTANCE,
                EdgeWeights.SUM_DISTANCE,
                zeroWeight,
                shortPath);
        assertEquals(365, lenPath.getDistance(), "Length path should be 0 if vertices are the same");
        assertEquals(Arrays.asList("Porto", "Aveiro", "Leiria", "Castelo Branco"), shortPath, "Shortest Path Porto - Castelo Branco");
    }

    /**
     * Test of shortestPaths method, of class Algorithms.
     */
    @Test
    public void testShortestPaths() {
        System.out.println("Test of shortest path");

        ArrayList<LinkedList<String>> paths = new ArrayList<>();
        ArrayList<EdgeWeights> dists = new ArrayList<>();

        Algorithms.shortestPaths(
                completeMap,
                "Porto",
                EdgeWeights.BY_DISTANCE,
                EdgeWeights.SUM_DISTANCE,
                zeroWeight,
                paths,
                dists
        );

        assertEquals(paths.size(), dists.size(), "There should be as many paths as sizes");
        assertEquals(completeMap.numVertices(), paths.size(), "There should be a path to every vertex");
        assertEquals(Arrays.asList("Porto"), paths.get(completeMap.key("Porto")), "Number of nodes should be 1 if source and vertex are the same");
        assertEquals(Arrays.asList("Porto", "Aveiro", "Coimbra", "Lisboa"), paths.get(completeMap.key("Lisboa")), "Path to Lisbon");
        assertEquals(Arrays.asList("Porto", "Aveiro", "Viseu", "Guarda", "Castelo Branco"), paths.get(completeMap.key("Castelo Branco")), "Path to Castelo Branco");
        EdgeWeights distCB = dists.get(completeMap.key("Castelo Branco"));
        assertNotNull(distCB);
        assertEquals(335.0, distCB.getDistance(), 0.0001,
                "Path between Porto and Castelo Branco should be 335 Km");

        //Changing Edge: Aveiro-Viseu with Edge: Leiria-C.Branco
        //should change shortest path between Porto and Castelo Branco
        completeMap.removeEdge("Aveiro", "Viseu");
        completeMap.addEdge("Leiria", "Castelo Branco", new EdgeWeights(170, true));
        Algorithms.shortestPaths(
                completeMap,
                "Porto",
                EdgeWeights.BY_DISTANCE,
                EdgeWeights.SUM_DISTANCE,
                zeroWeight,
                paths,
                dists
        );
        distCB = dists.get(completeMap.key("Castelo Branco"));
        assertNotNull(distCB);
        assertEquals(365.0, distCB.getDistance(), 0.0001,
                "Path between Porto and Castelo Branco should now be 365 Km");
        assertEquals(Arrays.asList("Porto", "Aveiro", "Leiria", "Castelo Branco"), paths.get(completeMap.key("Castelo Branco")), "Path to Castelo Branco");

        Algorithms.shortestPaths(
                incompleteMap,
                "Porto",
                EdgeWeights.BY_DISTANCE,
                EdgeWeights.SUM_DISTANCE,
                zeroWeight,
                paths,
                dists
        );
        assertNull(dists.get(completeMap.key("Faro")), "Length path should be null if there is no path");
        EdgeWeights distLisboa = dists.get(completeMap.key("Lisboa"));
        assertNotNull(distLisboa);
        assertEquals(335.0, distLisboa.getDistance(), 0.0001,
                "Path between Porto and Lisboa should be 335 Km");

        Algorithms.shortestPaths(
                incompleteMap,
                "Braga",
                EdgeWeights.BY_DISTANCE,
                EdgeWeights.SUM_DISTANCE,
                zeroWeight,
                paths,
                dists
        );
        EdgeWeights distLeiria = dists.get(completeMap.key("Leiria"));
        assertNotNull(distLeiria);
        assertEquals(255.0, distLeiria.getDistance(), 0.0001,
                "Path between Braga and Leiria should be 255 Km");
        assertEquals(Arrays.asList("Braga", "Porto", "Aveiro", "Leiria"), paths.get(completeMap.key("Leiria")), "Path to Leiria");
    }
    
    /**
     * Test minimum distance graph using Floyd-Warshall.
     */
    @Test
    public void testminDistGraph() {
    
        throw new UnsupportedOperationException("Not supported yet.");
        
    }
}