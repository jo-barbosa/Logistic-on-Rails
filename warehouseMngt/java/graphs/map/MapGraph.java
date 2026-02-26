package graphs.map;

import graphs.Edge;
import graphs.CommonGraph;
import graphs.Graph;
import graphs.GraphWeight;

import java.util.*;


/**
 * Implementation of a graph using adjacency maps.
 * <p>
 * Each vertex is stored as a {@link MapVertex}, and adjacency information is held
 * using nested {@link Map} structures, allowing efficient lookup of outgoing edges.
 * </p>
 *
 * <p>
 * The graph supports both directed and undirected configurations. In undirected
 * graphs, insertion or removal of an edge automatically affects both directions.
 * </p>
 *
 * <p>
 * This implementation extends {@link CommonGraph}, inheriting fundamental graph
 * behavior such as vertex key assignment, vertex storage, and equality testing.
 * </p>
 *
 * @param <V> the type of the vertices
 * @param <E> the type of the edge weights, extending {@link GraphWeight}
 *
 * @see Graph
 * @see MapVertex
 */

public final class MapGraph<V, E extends GraphWeight> extends CommonGraph<V,E> {

    /** Mapping between vertex values and their associated adjacency structure. */
    final private Map<V, MapVertex<V, E>> mapVertices;  // all the Vertices of the graph

    /**
     * Constructs an empty graph.
     *
     * @param directed {@code true} for a directed graph, {@code false} for undirected
     */
    public MapGraph(boolean directed) {
        super(directed);
        mapVertices = new LinkedHashMap<>();
    }

    /**
     * Constructs a new graph by copying another graph.
     * <p>
     * The new graph will preserve the vertex set, edges, and directionality
     * of the original graph.
     * </p>
     *
     * @param g the graph to copy
     */
    public MapGraph(Graph<V,E> g) {
        this(g.isDirected());
        copy(g, this);
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public boolean validVertex(V vert) { return (mapVertices.get(vert) != null);   }


    /**
     * {@inheritDoc}
     */
    @Override
    public Collection<V> adjVertices(V vert) {
        if (!validVertex(vert))
            return null;
        MapVertex<V, E> vertexValues = mapVertices.get(vert);
        Collection<V> adjVertices = vertexValues.getAllAdjVerts();
        return adjVertices;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Collection<Edge<V, E>> edges() {

        ArrayList<Edge<V, E>> le = new ArrayList<>(numEdges);

        for (MapVertex<V, E> mv : mapVertices.values())
            le.addAll(mv.getAllOutEdges());

        return le;
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public Edge<V, E> edge(V vOrig, V vDest) {

        if (!validVertex(vOrig) || !validVertex(vDest))
            return null;

        MapVertex<V, E> mv = mapVertices.get(vOrig);

        return mv.getEdge(vDest);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Edge<V, E> edge(int vOrigKey, int vDestKey) {
        V vOrig = vertex(vOrigKey);
        V vDest = vertex(vDestKey);

        return edge(vOrig, vDest);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int outDegree(V vert) {

        if (!validVertex(vert))
            return -1;

        MapVertex<V, E> mv = mapVertices.get(vert);

        return mv.numAdjVerts();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int inDegree(V vert) {

        if (!validVertex(vert))
            return -1;

        int degree = 0;
        for (V otherVert : mapVertices.keySet())
            if (edge(otherVert, vert) != null)
                degree++;

        return degree;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Collection<Edge<V, E>> outgoingEdges(V vert) {

        if (!validVertex(vert))
            return null;

        MapVertex<V, E> mv = mapVertices.get(vert);

        return mv.getAllOutEdges();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Collection<Edge<V, E>> incomingEdges(V vert) {
        if (!validVertex(vert))
            return null;
        Collection<Edge<V,E>> incomingEdges = new ArrayList<>();

        for (MapVertex<V, E> mv : mapVertices.values()) {
            Edge<V, E> edge = mv.getEdge(vert);
            if (edge != null) {
                incomingEdges.add(edge);
            }
        }

        return incomingEdges;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean addVertex(V vert) {

        if (vert == null) throw new RuntimeException("Vertices cannot be null!");
        if (validVertex(vert))
            return false;

        MapVertex<V, E> mv = new MapVertex<>(vert);
        vertices.add(vert);
        mapVertices.put(vert, mv);
        numVerts++;

        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean addEdge(V vOrig, V vDest, E weight) {

        if (vOrig == null || vDest == null) throw new RuntimeException("Vertices cannot be null!");
        if (edge(vOrig, vDest) != null)
            return false;

        if (!validVertex(vOrig))
            addVertex(vOrig);

        if (!validVertex(vDest))
            addVertex(vDest);

        MapVertex<V, E> mvo = mapVertices.get(vOrig);
        MapVertex<V, E> mvd = mapVertices.get(vDest);

        Edge<V, E> newEdge = new Edge<>(mvo.getElement(), mvd.getElement(), weight);
        mvo.addAdjVert(mvd.getElement(), newEdge);
        numEdges++;

        //if graph is not direct insert other edge in the opposite direction
        if (!isDirected)
            // if vDest different vOrig
            if (edge(vDest, vOrig) == null) {
                Edge<V, E> otherEdge = new Edge<>( mvd.getElement(), mvo.getElement(), weight);
                mvd.addAdjVert(mvo.getElement(), otherEdge);
                numEdges++;
            }

        return true;
    }


    /**
     * EXCLUSIVE FOR USLP08, USLP09 and USLP10
     */
    @Override
    public boolean addEdge(Edge<V, E> newEdge) {
        V vOrig = newEdge.getVOrig();
        V vDest = newEdge.getVDest();
        E weight = newEdge.getWeight();
        if (vOrig == null || vDest == null) throw new RuntimeException("Vertices cannot be null!");
        if (edge(vOrig, vDest) != null)
            return false;

        if (!validVertex(vOrig))
            addVertex(vOrig);

        if (!validVertex(vDest))
            addVertex(vDest);

        MapVertex<V, E> mvo = mapVertices.get(vOrig);
        MapVertex<V, E> mvd = mapVertices.get(vDest);

        mvo.addAdjVert(mvd.getElement(), newEdge);
        numEdges++;

        //if graph is not direct insert other edge in the opposite direction
        if (!isDirected)
            // if vDest different vOrig
            if (edge(vDest, vOrig) == null) {
                Edge<V, E> otherEdge = new Edge<>( mvd.getElement(), mvo.getElement(), weight);
                mvd.addAdjVert(mvo.getElement(), otherEdge);
                numEdges++;
            }
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeVertex(V vert) {

        if (vert == null) throw new RuntimeException("Vertices cannot be null!");
        if (!validVertex(vert))
            return false;

        //remove all edges that point to vert
        for (Edge<V, E> edge : incomingEdges(vert)) {
            removeEdge(edge.getVOrig(), vert);
        }

        MapVertex<V, E> mv = mapVertices.get(vert);

        //The edges that live from vert are removed with the vertex
        numEdges -= mv.numAdjVerts();
        mapVertices.remove(vert);
        vertices.remove(vert);

        numVerts--;

        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeEdge(V vOrig, V vDest) {

        if (vOrig == null || vDest == null) throw new RuntimeException("Vertices cannot be null!");
        if (!validVertex(vOrig) || !validVertex(vDest))
            return false;

        Edge<V, E> edge = edge(vOrig, vDest);

        if (edge == null)
            return false;

        MapVertex<V, E> mvo = mapVertices.get(vOrig);

        mvo.remAdjVert(vDest);
        numEdges--;

        //if graph is not directed
        if (!isDirected) {
            edge = edge(vDest, vOrig);
            if (edge != null) {
                MapVertex<V, E> mvd = mapVertices.get(vDest);
                mvd.remAdjVert(vOrig);
                numEdges--;
            }
        }
        return true;
    }

    /**
     * Creates a deep copy of the graph.
     *
     * @return a new {@code MapGraph} that contains the same vertices and edges
     */
    @Override
    public MapGraph<V, E> clone() {

        MapGraph<V, E> g = new MapGraph<>(this.isDirected);

        copy(this,g);

        return g;
    }

    /**
     * Returns a string representation of the graph, including all vertices
     * and their outgoing edges.
     *
     * @return a human-readable description of the graph
     */
    @Override
    public String toString() {
        String s;
        if (numVerts == 0) {
            s = "\nGraph not defined!!";
        } else {
            s = "Graph: " + numVerts + " vertices, " + numEdges + " edges\n";
            for (MapVertex<V, E> mv : mapVertices.values())
                s += mv + "\n";
        }
        return s;
    }
}