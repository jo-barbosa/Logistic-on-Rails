package graphs;

import graphs.matrix.MatrixGraph;

import java.util.*;
import java.util.function.BinaryOperator;


public class Algorithms {

    /** Performs breadth-first search of a Graph starting in a vertex
     *
     * @param g Graph instance
     * @param vert vertex that will be the source of the search
     * @return a LinkedList with the vertices of breadth-first search
     */
    public static <V, E extends GraphWeight> LinkedList<V> BreadthFirstSearch(Graph<V, E> g, V vert) {
        if (!g.validVertex(vert)){
            return null;
        }
        LinkedList<V> queueBFS = new LinkedList<>();
        LinkedList<V> queueAux = new LinkedList<>();
        queueBFS.add(vert);
        queueAux.add(vert);

        Set<V> visited = new HashSet<>();
        visited.add(vert);
        while (!queueAux.isEmpty()) {
            V vertex = queueAux.removeFirst();
            Collection<V> adjVertices = g.adjVertices(vertex);
            if (adjVertices != null) {
                for (V adj : adjVertices) {
                    if (!visited.contains(adj)) {
                        queueAux.add(adj);
                        queueBFS.add(adj);
                        visited.add(adj);
                    }
                }
            }
        }
        return queueBFS;
    }

    /** Performs depth-first search starting in a vertex
     *
     * @param g Graph instance
     * @param vOrig vertex of graph g that will be the source of the search
     * @param visited set of previously visited vertices
     * @param queueDFS return LinkedList with vertices of depth-first search
     */
    private static <V, E extends GraphWeight> void DepthFirstSearch(Graph<V, E> g, V vOrig, boolean[] visited, LinkedList<V> queueDFS) {
        int index = g.key(vOrig);
        if (visited[index]) {
            return;
        }

        queueDFS.add(vOrig);
        visited[index] = true;
        Collection<V> adjV = g.adjVertices(vOrig);
        if (adjV == null) return;
        for (V adjVertex : adjV) {
            int adjIndex = g.key(adjVertex);
            if (!visited[adjIndex]) {
                DepthFirstSearch(g, adjVertex, visited, queueDFS);
            }
        }
    }

    /** Performs depth-first search starting in a vertex
     *
     * @param g Graph instance
     * @param vert vertex of graph g that will be the source of the search

     * @return a LinkedList with the vertices of depth-first search
     */
    public static <V, E extends GraphWeight> LinkedList<V> DepthFirstSearch(Graph<V, E> g, V vert) {
        if (!g.validVertex(vert)) {
            return null;
        } else {
            LinkedList<V> queueDFS = new LinkedList<>();
            int numVertices = g.numVertices();
            boolean[] visited = new boolean[numVertices];
            DepthFirstSearch(g, vert, visited, queueDFS);
            return queueDFS;
        }
    }

    /** Returns all paths from vOrig to vDest
     *
     * @param g       Graph instance
     * @param vOrig   Vertex that will be the source of the path
     * @param vDest   Vertex that will be the end of the path
     * @param visited set of discovered vertices
     * @param path    stack with vertices of the current path (the path is in reverse order)
     * @param paths   ArrayList with all the paths (in correct order)
     */
    private static <V, E extends GraphWeight> void allPaths(Graph<V, E> g, V vOrig, V vDest, boolean[] visited,
                                                            LinkedList<V> path, ArrayList<LinkedList<V>> paths) {

        int keyOrig = g.key(vOrig);
        visited[keyOrig] = true;

        path.addFirst(vOrig);

        if (vOrig.equals(vDest)) {
            LinkedList<V> correct = new LinkedList<>(path);
            Collections.reverse(correct);
            paths.add(correct);
        } else {
            for (V adj : g.adjVertices(vOrig)) {
                int keyAdj = g.key(adj);
                if (!visited[keyAdj]) {
                    allPaths(g, adj, vDest, visited, path, paths);
                }
            }
        }

        // backtrack
        path.removeFirst();
        visited[keyOrig] = false;
    }

    /** Returns all paths from vOrig to vDest
     *
     * @param g     Graph instance
     * @param vOrig information of the Vertex origin
     * @param vDest information of the Vertex destination
     * @return paths ArrayList with all paths from vOrig to vDest
     */
    public static <V, E extends GraphWeight> ArrayList<LinkedList<V>> allPaths(Graph<V, E> g, V vOrig, V vDest) {

        ArrayList<LinkedList<V>> paths = new ArrayList<>();

        if (g == null) return paths;

        if (!g.validVertex(vOrig) || !g.validVertex(vDest)) return paths;

        boolean[] visited = new boolean[g.numVertices()];
        LinkedList<V> path = new LinkedList<>();

        allPaths(g, vOrig, vDest, visited, path, paths);
        return paths;
    }

    /**
     * Helper class to store a vertex and its current distance in the PriorityQueue.
     */
    private static class PathNode<V, E> {
        V vertex;
        E distance;

        public PathNode(V vertex, E distance) {
            this.vertex = vertex;
            this.distance = distance;
        }
    }

    /**
     * Computes shortest-path distance from a source vertex to all reachable
     * vertices of a graph g with non-negative edge weights
     * This implementation uses Dijkstra's algorithm with a PriorityQueue.
     *
     * @param graph        Graph instance
     * @param vOrig    Vertex that will be the source of the path
     * @param visited  set of previously visited vertices
     * @param pathKeys minimum path vertices keys
     * @param dist     minimum distances
     */
    private static <V, E extends GraphWeight> void shortestPathDijkstra(Graph<V, E> graph, V vOrig,
                                                                        Comparator<E> ce, BinaryOperator<E> sum, E zero,
                                                                        boolean[] visited, V [] pathKeys, E [] dist) {

        int vkey = graph.key(vOrig);
        dist[vkey] = zero;
        pathKeys[vkey] = null;

        // Create PriorityQueue with a custom comparator that uses the comparator 'ce'
        // to order the PathNode based on the distance 'E'
        PriorityQueue<PathNode<V, E>> pq = new PriorityQueue<>(
                (n1, n2) -> ce.compare(n1.distance, n2.distance)
        );

        // Add origin
        pq.add(new PathNode<>(vOrig, zero));

        while (!pq.isEmpty()) {
            // Extract the vertex with the smallest distance from the queue
            PathNode<V, E> current = pq.poll();
            V vCurr = current.vertex;
            int vCurrKey = graph.key(vCurr);

            // Check if already visited
            // If we have already visited this node via a shorter path before, we ignore this entry
            if (visited[vCurrKey]) {
                continue;
            }
            visited[vCurrKey] = true;

            // Relax adjacent edges
            for (Edge<V, E> edge : graph.outgoingEdges(vCurr)) {
                V vAdj = edge.getVDest();
                int vAdjKey = graph.key(vAdj);
                // if not visited, try to relax
                if (!visited[vAdjKey]) {
                    // Calculate new distance: dist[vCurr] + edge_weight
                    E newDist = sum.apply(dist[vCurrKey], edge.getWeight());

                    // If the old distance is null (infinity) or the new one is smaller
                    if (dist[vAdjKey] == null || ce.compare(dist[vAdjKey], newDist) > 0) {
                        dist[vAdjKey] = newDist;
                        pathKeys[vAdjKey] = vCurr;

                        // Add to the queue for future processing
                        pq.add(new PathNode<>(vAdj, newDist));
                    }
                }
            }
        }
    }


    /** Shortest-path between two vertices
     *
     * @param g graph
     * @param vOrig origin vertex
     * @param vDest destination vertex
     * @param ce comparator between elements of type E
     * @param sum sum two elements of type E
     * @param zero neutral element of the sum in elements of type E
     * @param shortPath returns the vertices which make the shortest path
     * @return if vertices exist in the graph and are connected, true, false otherwise
     */
    public static <V, E extends GraphWeight> E shortestPath(Graph<V, E> g, V vOrig, V vDest,
                                                            Comparator<E> ce, BinaryOperator<E> sum, E zero,
                                                            LinkedList<V> shortPath) {
        if (g == null) return null;
        if (!g.validVertex(vOrig) || !g.validVertex(vDest)) return null;

        shortPath.clear();
        int numVerts = g.numVertices();
        boolean[] visited = new boolean[numVerts];

        // Generic arrays in Java are complicated, we use Object cast
        @SuppressWarnings("unchecked")
        V[] pathKeys = (V[]) new Object[numVerts];

        @SuppressWarnings("unchecked")
        E[] dist = (E[]) new GraphWeight[numVerts];

        // Run Dijkstra
        shortestPathDijkstra(g, vOrig, ce, sum, zero, visited, pathKeys, dist);

        // If there is no path (distance is null), return null
        E length = dist[g.key(vDest)];
        if (length == null) return null;

        // Reconstruct the path
        getPath(g, vOrig, vDest, pathKeys, shortPath);
        return length;
    }

    /** Shortest-path between a vertex and all other vertices
     *
     * @param g graph
     * @param vOrig start vertex
     * @param ce comparator between elements of type E
     * @param sum sum two elements of type E
     * @param zero neutral element of the sum in elements of type E
     * @param paths returns all the minimum paths
     * @param dists returns the corresponding minimum distances
     * @return if vOrig exists in the graph true, false otherwise
     */
    public static <V, E extends GraphWeight> boolean shortestPaths(Graph<V, E> g, V vOrig,
                                                                   Comparator<E> ce, BinaryOperator<E> sum, E zero,
                                                                   ArrayList<LinkedList<V>> paths, ArrayList<E> dists) {

        if (!g.validVertex(vOrig)) return false;

        paths.clear(); dists.clear();
        int numVerts = g.numVertices();
        boolean[] visited = new boolean[numVerts];

        @SuppressWarnings("unchecked")
        V[] pathKeys = (V[]) new Object[numVerts];

        @SuppressWarnings("unchecked")
        E[] dist = (E[]) new GraphWeight[numVerts];

        shortestPathDijkstra(g, vOrig, ce, sum, zero, visited, pathKeys, dist);

        // Fill the return lists for all vertices
        for (V vDest : g.vertices()) {
            int vDestId = g.key(vDest);
            dists.add(dist[vDestId]);
            LinkedList<V> shortPath = new LinkedList<>();
            if (dist[vDestId] != null) {
                getPath(g, vOrig, vDest, pathKeys, shortPath);
            }
            paths.add(shortPath);
        }
        return true;
    }

    /**
     * Extracts from pathKeys the minimum path between voInf and vdInf
     * The path is constructed from the end to the beginning
     *
     * @param g        Graph instance
     * @param vOrig    information of the Vertex origin
     * @param vDest    information of the Vertex destination
     * @param pathKeys minimum path vertices keys
     * @param path     stack with the minimum path (correct order)
     */
    private static <V, E extends GraphWeight> void getPath(Graph<V, E> g, V vOrig, V vDest,
                                                           V [] pathKeys, LinkedList<V> path) {

        if (vOrig != vDest) {
            path.push(vDest);
            V vPrev = pathKeys[g.key(vDest)];

            // Prevents infinite loops if there is an error in the logic (safety)
            if (vPrev == null) return;

            getPath(g, vOrig, vPrev, pathKeys, path);
        } else {
            path.push(vOrig);
        }
    }

    public static <V, E extends GraphWeight> List<Edge<V,E>> vertexPathToEdgePath(Graph<V, E> g, List<V> vertexPath) {
        if (vertexPath == null || vertexPath.size() < 2) return List.of();

        List<Edge<V,E>> edges = new ArrayList<>();
        for (int i = 0; i < vertexPath.size() - 1; i++) {
            V a = vertexPath.get(i);
            V b = vertexPath.get(i + 1);

            Edge<V, E> e = g.edge(a, b);
            if (e == null) {
                throw new IllegalArgumentException("No edge between " + a + " and " + b);
            }
            edges.add(e);
        }
        return edges;
    }

    public static <V, E extends GraphWeight> List<List<Edge<V,E>>> allEdgePaths(Graph<V, E> g, V vOrig, V vDest) {
        ArrayList<LinkedList<V>> vPaths = allPaths(g, vOrig, vDest);

        List<List<Edge<V,E>>> ePaths = new ArrayList<>();
        for (List<V> vp : vPaths) {
            ePaths.add(vertexPathToEdgePath(g, vp));
        }
        return ePaths;
    }


    /** Calculates the minimum distance graph using Floyd-Warshall
     *
     * @param g initial graph
     * @param ce comparator between elements of type E
     * @param sum sum two elements of type E
     * @return the minimum distance graph
     */
    public static <V, E extends GraphWeight> MatrixGraph<V, E> minDistGraph(Graph<V, E> g, Comparator<E> ce, BinaryOperator<E> sum) {
        int numVerts = g.numVertices();
        if (numVerts == 0) return null;

        MatrixGraph<V, E> minDist = new MatrixGraph<>(g.isDirected(), numVerts);
        // Add vertices to minDist graph
        for (V v : g.vertices()) {
            minDist.addVertex(v);
        }
        // ---------------------

        // Copy all edges from g to minDist
        for (V v : g.vertices()) {
            for (Edge<V, E> e : g.outgoingEdges(v)) {
                minDist.addEdge(v, e.getVDest(), e.getWeight());
            }
        }

        // 3. The Triple Loop of Floyd-Warshall
        // k = intermediate vertex, i = origin, j = destination
        for (int k = 0; k < numVerts; k++) {
            for (int i = 0; i < numVerts; i++) {
                // Optimization: If there is no path from i to k, it's useless to continue
                // We use the indices (integers) to access the internal matrix of MatrixGraph
                if (i != k && minDist.edge(i, k) != null) {
                    E distIK = minDist.edge(i, k).getWeight();

                    for (int j = 0; j < numVerts; j++) {
                        // If there is a path from k to j
                        if (i != j && k != j && minDist.edge(k, j) != null) {
                            E distKJ = minDist.edge(k, j).getWeight();

                            // Calculate new sum: dist(i,k) + dist(k,j)
                            E newDist = sum.apply(distIK, distKJ);

                            // Get the current edge (if it exists)
                            Edge<V, E> edgeIJ = minDist.edge(i, j);

                            if (edgeIJ == null || ce.compare(edgeIJ.getWeight(), newDist) > 0) {

                                if (edgeIJ != null) {
                                    minDist.removeEdge(g.vertex(i), g.vertex(j));
                                }

                                minDist.addEdge(g.vertex(i), g.vertex(j), newDist);
                            }
                        }
                    }
                }
            }
        }

        return minDist;
    }


}