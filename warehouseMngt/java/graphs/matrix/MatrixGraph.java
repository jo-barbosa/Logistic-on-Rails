package graphs.matrix;

import graphs.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

/**
 * Graph implementation based on an adjacency matrix.
 * <p>
 * A {@code MatrixGraph} stores edges in a 2-dimensional array
 * {@code edgeMatrix[i][j]}, where each element represents an
 * {@link Edge} from vertex {@code i} to vertex {@code j}.
 * </p>
 *
 *
 * <p>
 * Like {@link graphs.map.MapGraph}, this implementation supports both directed and
 * undirected graphs. In undirected graphs, adding an edge between two
 * vertices automatically inserts the reverse edge.
 * </p>
 *
 * @param <V> the vertex type
 * @param <E> the edge weight type, which must extend {@link GraphWeight}
 *
 * @see CommonGraph
 * @see Edge
 * @see GraphWeight
 */
public final class MatrixGraph<V,E extends GraphWeight> extends CommonGraph<V,E> {

    /** Default initial adjacency matrix size. */
    public static final int INITIAL_CAPACITY = 10;

    /** Factor used when resizing the adjacency matrix. */
    public static final float RESIZE_FACTOR = 1.5F;

    /** The adjacency matrix storing edges between vertices. */
    Edge<V,E> [][] edgeMatrix;

    /**
     * Creates a directed or undirected empty graph with a given initial capacity.
     *
     * @param directed whether the graph is directed
     * @param initialCapacity initial matrix size
     */
    @SuppressWarnings("unchecked")
    public MatrixGraph(boolean directed, int initialCapacity) {
        super(directed);
        edgeMatrix = (Edge <V,E> [][])( new Edge<?, ?>[initialCapacity][initialCapacity]);
    }

    /**
     * Creates a graph with default initial capacity.
     *
     * @param directed whether the graph is directed
     */
    public MatrixGraph(boolean directed) {
        this(directed, INITIAL_CAPACITY);
    }

    /**
     * Constructs a new matrix graph by copying another graph.
     *
     * @param g the graph to copy
     */
    public MatrixGraph(Graph <V,E> g) {
        this(g.isDirected(), g.numVertices());
        copy(g, this);
    }

    /**
     * Constructs a matrix graph from raw data.
     *
     * @param directed whether the graph is directed
     * @param vs the vertex list
     * @param m a raw matrix of edge weights
     */
    public MatrixGraph(boolean directed, ArrayList <V> vs, E [][] m) {
        this(directed, vs.size());
        numVerts = vs.size();
        vertices = new ArrayList<>(vs);
        for (int i = 0 ; i < numVerts ; i++)
            for (int j = 0 ; j < numVerts ; j++)
                if (j != i && m[i][j] != null)
                    addEdge(vertices.get(i), vertices.get(j),m[i][j]);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Collection<V> adjVertices(V vert) {
        int index = key(vert);
        if (index == -1)
            return null;

        ArrayList<V> outVertices = new ArrayList<>();
        for (int i = 0; i < numVerts; i++)
            if (edgeMatrix[index][i] != null)
                outVertices.add(vertices.get(i));
        return outVertices;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Collection<Edge<V, E>> edges() {
        Collection<Edge<V, E>> edges = new ArrayList<>();
        for (int i = 0; i < numVerts; i++) {
            for (int j = 0; j < numVerts; j++) {
                if (edgeMatrix[i][j] != null) {
                    edges.add(edgeMatrix[i][j]);
                }
            }
        }
        return edges;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Edge<V, E> edge(V vOrig, V vDest) {
        int vOrigKey = key(vOrig);
        int vDestKey = key(vDest);

        if ((vOrigKey < 0) || (vDestKey < 0))
            return null;

        return edgeMatrix[vOrigKey][vDestKey];
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Edge<V, E> edge(int vOrigKey, int vDestKey) {
        if (vOrigKey >= numVerts && vDestKey >= numVerts)
            return null;
        return edgeMatrix[vOrigKey][vDestKey];
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int outDegree(V vert) {
        int vertKey = key(vert);
        if (vertKey == -1)
            return -1;

        int edgeCount = 0;
        for (int i = 0; i < numVerts; i++)
            if (edgeMatrix[vertKey][i] != null)
                edgeCount++;
        return edgeCount;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int inDegree(V vert) {
        int vertKey = key(vert);
        if (vertKey == -1)
            return -1;

        int edgeCount = 0;
        for (int i = 0; i < numVerts; i++)
            if (edgeMatrix[i][vertKey] != null)
                edgeCount++;
        return edgeCount;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Collection<Edge<V, E>> outgoingEdges(V vert) {
        Collection<Edge<V, E>> outEdges = new ArrayList<>();

        int index = key(vert);
        if (index == -1) {
            return null;
        }

        for (int j = 0; j < numVerts; j++) {
            if (edgeMatrix[index][j] != null) {
                outEdges.add(edgeMatrix[index][j]);
            }
        }
        return outEdges;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Collection<Edge<V, E>> incomingEdges(V vert) {
        Collection <Edge<V, E>> ce = new ArrayList<>();
        int vertKey = key(vert);
        if (vertKey == -1)
            return ce;

        for (int i = 0; i < numVerts; i++)
            if (edgeMatrix[i][vertKey] != null)
                ce.add(edgeMatrix[i][vertKey]);
        return ce;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean addVertex(V vert) {
        int vertKey = key(vert);
        if (vertKey != -1)
            return false;

        vertices.add(vert);
        numVerts++;
        resizeMatrix();
        return true;
    }

    /**
     * Resizes the adjacency matrix when the vertex count grows beyond its capacity.
     */
    private void resizeMatrix() {
        if(edgeMatrix.length < numVerts){
            int newSize = (int) (edgeMatrix.length * RESIZE_FACTOR);

            @SuppressWarnings("unchecked")
            Edge <V,E>[][] temp = (Edge <V,E>[][]) new Edge<?, ?> [newSize][newSize];
            for (int i = 0; i < edgeMatrix.length; i++)
                temp[i] = Arrays.copyOf(edgeMatrix[i], newSize);
            edgeMatrix = temp;
        }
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

        int vOrigKey = key(vOrig);
        int vDestKey = key(vDest);

        edgeMatrix[vOrigKey][vDestKey] = new Edge<>(vOrig, vDest, weight );
        numEdges++;
        if (!isDirected) {
            edgeMatrix[vDestKey][vOrigKey] = new Edge<>(vDest, vOrig, weight );
            numEdges++;
        }
        return true;
    }

    /**
     * EXCLUSIVE FOR USLP08, USLP09, USLP10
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

        int vOrigKey = key(vOrig);
        int vDestKey = key(vDest);

        edgeMatrix[vOrigKey][vDestKey] = new Edge<>(vOrig, vDest, weight );
        numEdges++;
        if (!isDirected) {
            edgeMatrix[vDestKey][vOrigKey] = new Edge<>(vDest, vOrig, weight );
            numEdges++;
        }
        return true;
    }



    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeVertex(V vert) {
        int vertKey = key(vert);
        if (vertKey == -1)
            return false;

        // first let's remove edges from the vertex
        for (int i = 0; i < numVerts; i++)
            removeEdge(vertKey,i);
        if (isDirected) {
            // first let's remove edges to the vertex
            for (int i = 0; i < numVerts; i++)
                removeEdge(i, vertKey);
        }

        // remove shifts left all vertices after the one removed
        // It is necessary to collapse the edge matrix
        for (int i = vertKey; i < numVerts - 1; i++) {
            for (int j = 0; j < numVerts; j++) {
                edgeMatrix[i][j] = edgeMatrix[i + 1][j];
            }
        }
        for (int i = vertKey; i < numVerts - 1; i++) {
            for (int j = 0; j < numVerts; j++) {
                edgeMatrix[j][i] = edgeMatrix[j][i + 1];
            }
        }
        for (int j = 0; j < numVerts; j++) {
            edgeMatrix[j][numVerts - 1] = null;
            edgeMatrix[numVerts - 1][j] = null;
        }

        vertices.remove(vert);
        numVerts--;
        return true;
    }

    /**
     * Removes an edge from the matrix by index.
     */
    private void removeEdge(int vOrigKey, int vDestKey) {
        if (edgeMatrix[vOrigKey][vDestKey] != null) {
            edgeMatrix[vOrigKey][vDestKey] = null;
            numEdges--;
        }
        if (!isDirected && (edgeMatrix[vDestKey][vOrigKey] != null)) {
            edgeMatrix[vDestKey][vOrigKey] = null;
            numEdges--;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeEdge(V vOrig, V vDest) {
        int vOrigKey = key(vOrig);
        int vDestKey = key(vDest);

        if ((vOrigKey < 0) || (vDestKey < 0) || (edgeMatrix[vOrigKey][vDestKey] == null))
            return false;

        removeEdge(vOrigKey,vDestKey);
        return true;
    }

    /**
     * Creates a deep copy of this graph.
     *
     * @return a cloned {@code MatrixGraph}
     */
    @Override
    public MatrixGraph<V, E> clone() {
        MatrixGraph<V, E> g = new MatrixGraph<>(this.isDirected, this.edgeMatrix.length);

        copy(this,g);

        return g;
    }

    /**
     * Returns a detailed string representation of the matrix graph,
     * including vertices, adjacency matrix, and edges.
     *
     * @return a formatted description of the graph
     */

    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("Vertices:\n");
        for (int i = 0 ; i < numVerts ; i++)
            sb.append(vertices.get(i)+"\n");

        sb.append("\nMatrix:\n");

        sb.append("  ");
        for (int i = 0 ; i < numVerts ; i++)
        {
            sb.append(" |  "+ i + " ");
        }
        sb.append("\n");

        // aligned only when vertices < 10
        for (int i = 0 ; i < numVerts ; i++)
        {
            sb.append(" "+ i + " ");
            for (int j = 0 ; j < numVerts ; j++)
                if(edgeMatrix[i][j] != null)
                    sb.append("|  X  ");
                else
                    sb.append("|     ");
            sb.append("\n");
        }

        sb.append("\nEdges:\n");

        for (int i = 0; i < numVerts ; i++)
            for (int j = 0 ; j < numVerts; j++)
                if (edgeMatrix[i][j] != null)
                    sb.append("From " + i + " to " + j + "-> "+ edgeMatrix[i][j] + "\n");

        sb.append("\n");

        return sb.toString();
    }
}
