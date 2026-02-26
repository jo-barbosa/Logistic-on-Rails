package service;

import domain.StationVertex;
import domain.Stations;
import graphs.Edge;
import graphs.EdgeWeights;
import graphs.Graph;
import graphs.KruskalsAlgorithm;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

/**
 * Service for USEI12 — Minimal Backbone Network.
 * <p>
 * Responsibilities:
 * <ul>
 *   <li>Compute the Minimal Backbone Network as a Minimum Spanning Tree (MST) over the rail network,
 *       treated as undirected and weighted by distance.</li>
 *   <li>Store the resulting MST inside {@link Stations} for later reuse.</li>
 *   <li>Export the MST to a GraphViz DOT representation with fixed XY coordinates.</li>
 *   <li>Generate an SVG visualization using GraphViz {@code neato} based on the DOT file.</li>
 * </ul>
 *
 * <p><b>Important implementation note:</b> In the underlying undirected graph representation,
 * edges may be stored twice (A→B and B→A). During DOT export we filter duplicates so each undirected
 * corridor is printed only once.
 */
public class ComputeMinimalBackboneNetworkService {
    /**
     * Repository of stations and their corresponding network graph.
     */
    private Stations stations;

    /** Default output path for the DOT export file. */
    public static final String EXPORT_DOT_PATH = "minimalBackboneNetwork.dot";

    /** Default output path for the SVG export file. */
    public static final String EXPORT_SVG_PATH = "minimalBackboneNetwork.svg";

    /** Comparator for Kruskal: sorts edges by distance (ascending). */

    private static final Comparator<EdgeWeights> DISTANCE_COMPARATOR =
            Comparator.comparingDouble(EdgeWeights::getDistance);

    /**
     * Creates the service with a reference to the stations repository.
     *
     * @param stations stations repository providing access to the network graph and storage for results
     */
    public ComputeMinimalBackboneNetworkService(Stations stations) {
        this.stations = stations;
    }

    /**
     * Computes the Minimal Backbone Network (Minimum Spanning Tree) for the current undirected graph.
     * <p>
     * The method retrieves the undirected graph from {@link Stations}, computes an MST using
     * {@link KruskalsAlgorithm}, and stores the resulting MST back in {@link Stations}.
     *
     * @return {@code true} if the MST was computed and stored successfully
     * @throws IllegalStateException if the undirected graph is not initialized
     */
    public boolean computeMinimalBackboneNetwork() {
        Graph<StationVertex, EdgeWeights> originalGraph = stations.getUndirectedGraph();

        if (originalGraph == null) {
            throw new IllegalStateException("Graph not initialized: cannot compute minimal network.");
        }

        // Compute MST using Kruskal
        Graph<StationVertex, EdgeWeights> mst =
                KruskalsAlgorithm.minimumSpanningTree(originalGraph, DISTANCE_COMPARATOR);

        // Save MST back in the repository so other US can use it
        stations.setMinimalBackboneNetwork(mst);
/*        System.out.println("Original Graph vertices: " + originalGraph.numVertices());
        System.out.println("Original Graph edges: " + originalGraph.numEdges());
        System.out.println("Minimal backbone network vertices: " + mst.numVertices());
        System.out.println("Minimal backbone network edges: " + mst.numEdges());*/
        return true;
    }

    /**
     * Generates a DOT representation of the Minimal Backbone Network.
     * <p>
     * The DOT output:
     * <ul>
     *   <li>Uses GraphViz {@code neato} layout (suitable for fixed coordinates).</li>
     *   <li>Places each station at its stored XY coordinates using {@code pos="x,y!"}.</li>
     *   <li>Represents each station as a small colored circle with the name as an external label
     *       (via {@code xlabel}).</li>
     *   <li>Filters duplicate edges in undirected graphs so each corridor is drawn once.</li>
     * </ul>
     *
     * @return a String containing the DOT file content
     * @throws IllegalStateException if the MST has not been computed yet
     */
    public String exportMinimalBackboneToDOT() {
        Graph<StationVertex, EdgeWeights> mst = stations.getMinimalBackboneNetwork();

        if (mst == null) {
            throw new IllegalStateException("Minimal backbone network has not been computed yet.");
        }

        StringBuilder sb = new StringBuilder();

        sb.append("graph MinimalBackboneNetwork {\n");
        sb.append("  layout=neato;\n");
        sb.append("  overlap=false;\n");
        sb.append("  splines=false;\n");
        sb.append("  node [shape=circle, fixedsize=true, width=0.6, height=0.6, "
                + "style=filled, fillcolor=\"#ff6b6b\", color=\"#333333\", penwidth=0.6];\n");
        sb.append("  edge [color=\"#3366cc\", penwidth=1.2];\n");

        // Nodes
        for (StationVertex v : mst.vertices()) {
            sb.append(String.format(
                    "  \"%s\" [pos=\"%.2f,%.2f!\", label=\"\", xlabel=\"%s\", "
                            + "shape=circle, fixedsize=true, width=0.1, height=0.1, "
                            + "style=filled, fillcolor=\"#ff6b6b\", color=\"#333333\", penwidth=0.6, fontsize=3];\n",
                    v.getStationName(),
                    v.getCoordX(),
                    v.getCoordY(),
                    v.getStationName().replace("\"", "\\\"")
            ));
        }

        // Edges
        Set<String> printed = new HashSet<>();

        for (Edge<StationVertex, EdgeWeights> e : mst.edges()) {
            int id1 = e.getVOrig().getStationId();
            int id2 = e.getVDest().getStationId();

            String key = (id1 <= id2) ? (id1 + "||" + id2) : (id2 + "||" + id1);

            if (printed.add(key)) {
                sb.append(String.format(
                        "  \"%s\" -- \"%s\" [color=\"#3366cc\", penwidth=1.2];\n",
                        e.getVOrig().getStationName(),
                        e.getVDest().getStationName()
                ));
            }
        }

        sb.append("}\n");
        return sb.toString();
    }

    /**
     * Writes the DOT representation of the Minimal Backbone Network to disk.
     * <p>
     * The file is written to {@link #EXPORT_DOT_PATH}.
     */
    public void writeDOTToFile() {
        try {
            Files.writeString(Path.of(EXPORT_DOT_PATH), exportMinimalBackboneToDOT());
            System.out.println("DOT file exported to: " + EXPORT_DOT_PATH);
        } catch (IOException e) {
            System.err.println("Error writing DOT file: " + e.getMessage());
        }
    }

    /**
     * Generates an SVG visualization using GraphViz {@code neato}.
     * <p>
     * This method executes:
     * <pre>
     * neato -Tsvg minimalBackboneNetwork.dot -o minimalBackboneNetwork.svg
     * </pre>
     * The resulting SVG is saved to {@link #EXPORT_SVG_PATH}.
     */
    public void generateSVG()  {
        try {
            new ProcessBuilder("neato", "-Tsvg", EXPORT_DOT_PATH, "-o", EXPORT_SVG_PATH)
                    .inheritIO()
                    .start()
                    .waitFor();

            System.out.println("SVG file created: " + EXPORT_SVG_PATH);

        } catch (IOException | InterruptedException e) {
            System.err.println("Error generating SVG: " + e.getMessage());
        }
    }

    /**
     * Convenience method that exports the Minimal Backbone Network by:
     * <ol>
     *   <li>Writing the DOT file to disk</li>
     *   <li>Generating the corresponding SVG via GraphViz {@code neato}</li>
     * </ol>
     */
    public void exportMinimalBackboneNetwork(){
        writeDOTToFile();
        generateSVG();
    }

}
