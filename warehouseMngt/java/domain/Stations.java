package domain;

import graphs.EdgeWeights;
import graphs.Graph;
import graphs.map.MapGraph;
import graphs.matrix.MatrixGraph;
import trees.AVL;
import trees.KDTree;


import java.awt.geom.Point2D;
import java.util.*;

/**
 * Container class for managing a collection of stations with multiple sort indices.
 *
 * <p>
 * This class maintains:
 * </p>
 * <ul>
 *     <li>A master collection of all {@link Station} objects</li>
 *     <li>Three AVL-tree indices:
 *         <ul>
 *             <li>by Latitude</li>
 *             <li>by Longitude</li>
 *             <li>by TimezoneGroup + Country</li>
 *         </ul>
 *     </li>
 *     <li>A 2D KD-tree for spatial queries</li>
 *     <li>Graph structures ({@code MapGraph} and {@code MatrixGraph})
 *         storing station connections ({@link StationVertex}) with {@link EdgeWeights}</li>
 * </ul>
 *
 * <p>
 * The container supports loading stations, loading line edges,
 * removing stations, performing indexed queries,
 * and building a KD-tree for spatial searching.
 * </p>
 */
public class Stations {
    /** Factory for creating Station domain objects. */
    private StationFactory factory;

    /** Factory for creating StationVertex objects used in graphs. */
    private StationVertexFactory vertexFactory;

    /** Master list of all stations (no duplicates). */
    private HashSet<Station> stationList; // The master list remains a List

    /**
     * Index for Latitude lookup.
     * E = IndexNode<Double, Station>
     * Key (in IndexNode) = Latitude
     * Value (in IndexNode) = SortedSet<Station>
     */
    private AVL<IndexNode<Double, Station>> avlByLatitude;

    /**
     * Index for Longitude lookup.
     * E = IndexNode<Double, Station>
     * Key (in IndexNode) = Longitude
     * Value (in IndexNode) = SortedSet<Station>
     */
    private AVL<IndexNode<Double, Station>> avlByLongitude;

    /**
     * Index for TimezoneGroup + Country lookup.
     * E = IndexNode<TimezoneCountryKey, Station>
     * Key (in IndexNode) = TimezoneCountryKey
     * Value (in IndexNode) = SortedSet<Station>
     */
    private AVL<IndexNode<TimezoneCountryKey, Station>> avlByTimezoneGroupCountry;

    /**
     * Balanced 2D-tree spatial index over stations, built on (longitude, latitude).
     */
    private KDTree<Station> KDTree = new KDTree<>();

    /**
     * Map storing all StationVertex objects keyed by their stationId.
     * Used for graph construction.
     */
    private HashMap<Integer, StationVertex> stationVertexMap;

    /**
     * Directed map-based graph storing stations as vertices
     * and line edges as edges.
     */
    private Graph<StationVertex, EdgeWeights> mapGraph;

    /**
     * Directed matrix-based graph storing stations as vertices
     * and line edges as edges.
     */
    private Graph<StationVertex, EdgeWeights> matrixGraph;

    /** Cached Minimal Backbone Network (Minimum Spanning Tree / forest) computed for USEI12. */
    private Graph<StationVertex, EdgeWeights> minimalBackboneNetwork;

    /**
     * Undirected view of the rail network.
     * <p>
     * Used for algorithms that require an undirected graph (e.g., Minimum Spanning Tree).
     */
    private Graph<StationVertex, EdgeWeights> undirectedGraph;


    /**
     * Constructs an empty Stations container with initialized data structures.
     */
    public Stations() {
        this.factory = new StationFactory();
        this.vertexFactory = new StationVertexFactory();
        this.stationList = new HashSet<>();
        this.stationVertexMap = new HashMap<>();
        this.mapGraph = new MapGraph<>(/* directed? */ true);
        this.matrixGraph= new MatrixGraph<>(/* directed? */ true);
        this.undirectedGraph = new MapGraph<>(false);

        // Initialize the new E-based trees
        this.avlByLatitude = new AVL<>();
        this.avlByLongitude = new AVL<>();
        this.avlByTimezoneGroupCountry = new AVL<>();
    }

    /**
     * Loads a station vertex into both graph representations.
     * <p>
     * This method:
     * </p>
     * <ol>
     *     <li>Creates a {@link StationVertex} from raw data</li>
     *     <li>Stores it in {@code stationVertexMap}</li>
     * <li>Adds the vertex to the map graph, matrix graph, and undirected graph</li>
     *
     * </ol>
     *
     * @param stationVertexData the array containing vertex data
     *                          (see {@link StationVertexFactory})
     *
     * @throws IllegalArgumentException if the data format is invalid
     */
    public void loadStationVertex(String[] stationVertexData) {
        StationVertex newStationVertex = vertexFactory.create(stationVertexData);
        stationVertexMap.put(newStationVertex.getStationId(), newStationVertex);
        mapGraph.addVertex(newStationVertex);
        matrixGraph.addVertex(newStationVertex);
        undirectedGraph.addVertex(newStationVertex);
    }

    /**
     * Returns the internal map of station vertices, indexed by their station ID.
     * <p>
     * The returned map associates each station's unique identifier with its corresponding
     * {@link StationVertex} domain object.
     * @return a {@code HashMap<Integer, StationVertex>} mapping station IDs to StationVertex objects
     */
    public HashMap<Integer, StationVertex> getStationVertexMap() {
        return stationVertexMap;
    }

    /**
     * Retrieves a station vertex corresponding to the given station ID.
     * <p>
     * If no station exists with the specified ID, this method returns {@code null}.
     *
     * @param stationId the unique identifier of the station to retrieve
     * @return the {@link StationVertex} associated with the given ID,
     *         or {@code null} if no such station exists
     */
    public StationVertex getStationVertexById(int stationId) {
        return stationVertexMap.get(stationId);
    }

    /**
     * Loads a line edge into both graph representations.
     * <p>
     * Expected fields in {@code lineEdgeData}:
     * </p>
     * <pre>
     * [0] departure station ID
     * [1] arrival station ID
     * [2] distance
     * [3] capacity
     * [4] cost
     * </pre>
     *
     * <p>
     * This method retrieves the corresponding {@link StationVertex} objects,
     * creates an {@link EdgeWeights} object, and inserts the edge into
     * both {@code mapGraph} and {@code matrixGraph}.
     * </p>
     *
     * @param lineEdgeData the raw edge data
     * @throws IllegalArgumentException if the data is invalid or references unknown stations
     */
    public void loadLineEdge(String[] lineEdgeData) {
        if (lineEdgeData.length != 5) {
            throw new IllegalArgumentException(
                    "Line edges data must contain exactly 5 elements: departure_stid, arrival_stid, distance, capacity, cost");
        }

        try {
            int departureStId = Integer.parseInt(lineEdgeData[0]);
            int arrivalStId = Integer.parseInt(lineEdgeData[1]);
            double distance = Double.parseDouble(lineEdgeData[2]);
            int capacity = Integer.parseInt(lineEdgeData[3]);
            double cost = Double.parseDouble(lineEdgeData[4]);

            StationVertex departureSt = getStationVertex(departureStId);
            if (departureSt == null) {
                throw new IllegalArgumentException("Unknown departure station id: " + departureStId);
            }

            StationVertex arrivalSt = getStationVertex(arrivalStId);
            if (arrivalSt == null) {
                throw new IllegalArgumentException("Unknown arrival station id: " + arrivalStId);
            }

            EdgeWeights weights = new EdgeWeights(distance, capacity, cost);

            mapGraph.addEdge(departureSt, arrivalSt, weights);
            matrixGraph.addEdge(departureSt, arrivalSt, weights);
            undirectedGraph.addEdge(departureSt, arrivalSt, weights);

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number format in line edge data: " + e.getMessage());
        }
    }

    /**
     * Retrieves a StationVertex by station ID.
     *
     * @param stationId the unique station identifier
     * @return the StationVertex, or {@code null} if not found
     */

    public StationVertex getStationVertex(int stationId) {
        return stationVertexMap.get(stationId);
    }

    /**
     * Returns the map-based graph representation of the station network.
     *
     * @return the map graph
     */
    public Graph<StationVertex, EdgeWeights> getMapGraph() {
        return mapGraph;
    }

    /**
     * Returns the undirected graph representation of the rail network.
     *
     * @return the undirected station graph
     */
    public Graph<StationVertex, EdgeWeights> getUndirectedGraph() {
        return undirectedGraph;
    }

    /**
     * Replaces the current undirected graph representation of the rail network.
     * <p>
     * Useful for testing or for rebuilding the undirected graph from another source.
     *
     * @param undirectedGraph the new undirected graph to store
     */
    public void setUndirectedGraph(Graph<StationVertex, EdgeWeights> undirectedGraph) {
        this.undirectedGraph = undirectedGraph;
    }

    /**
     * Returns the matrix-based graph representation of the station network.
     *
     * @return the matrix graph
     */
    public Graph<StationVertex, EdgeWeights> getMatrixGraph(){
        return matrixGraph;
    }

    /**
     * Stores the computed Minimal Backbone Network (MST/forest) in the domain container.
     *
     * @param minimalBackboneNetwork the MST/forest graph to store
     */
    public void setMinimalBackboneNetwork(Graph<StationVertex, EdgeWeights> minimalBackboneNetwork) {
        this.minimalBackboneNetwork = minimalBackboneNetwork;
    }

    /**
     * Returns the previously computed Minimal Backbone Network (MST/forest).
     *
     * @return the minimal backbone network graph, or {@code null} if it has not been computed yet
     */
    public Graph<StationVertex, EdgeWeights> getMinimalBackboneNetwork() {
        if (minimalBackboneNetwork == null) {
            return null;
        } else {
            return minimalBackboneNetwork;
        }
    }

    /**
     * Loads a new station from data array and adds it to the master list
     * and all indices using the "find-then-update-or-insert" logic.
     *
     * @param data an array of station data (see StationFactory for format)
     * @throws IllegalArgumentException if data is invalid (see StationFactory.create)
     */
    public void loadStation(String[] data) {
        // 1. Create the Station object
        Station station = factory.create(data);

        stationList.add(station); // Add to the master list

        // --- 2. Update Latitude Index ---
        Double latKey = station.getLatitude();
        // Create a "dummy" key just for searching
        IndexNode<Double, Station> latDummyKey = new IndexNode<>(latKey);

        // Find the node that matches this key
        IndexNode<Double, Station> existingLatNode = avlByLatitude.find(latDummyKey);

        if (existingLatNode == null) {
            // Not found: Create a new IndexNode (with the station) and insert it
            avlByLatitude.insert(new IndexNode<>(latKey, station));
        } else {
            // Found: Add this station to the existing node's internal set
            existingLatNode.insertValue(station);
        }

        // --- 3. Update Longitude Index ---
        Double lonKey = station.getLongitude();
        IndexNode<Double, Station> lonDummyKey = new IndexNode<>(lonKey);
        IndexNode<Double, Station> existingLonNode = avlByLongitude.find(lonDummyKey);

        if (existingLonNode == null) {
            avlByLongitude.insert(new IndexNode<>(lonKey, station));
        } else {
            existingLonNode.insertValue(station);
        }

        // --- 4. Update Timezone/Country Index ---
        TimezoneCountryKey tzKey = new TimezoneCountryKey(station.getTimeZoneGroup(), station.getCountry());
        IndexNode<TimezoneCountryKey, Station> tzDummyKey = new IndexNode<>(tzKey);
        IndexNode<TimezoneCountryKey, Station> existingTzNode = avlByTimezoneGroupCountry.find(tzDummyKey);

        if (existingTzNode == null) {
            avlByTimezoneGroupCountry.insert(new IndexNode<>(tzKey, station));
        } else {
            existingTzNode.insertValue(station);
        }
    }

    /**
     * Removes a station from the collection and all indices.
     *
     * @param station The station to remove
     * @return true if the station was found and removed, false otherwise
     */
    public boolean removeStation(Station station) {
        // 1. Remove from master list
        if (!stationList.remove(station)) {
            return false; // Not in the collection
        }

        // 2. Remove from latitude index
        Double latKey = station.getLatitude();
        IndexNode<Double, Station> latNode = avlByLatitude.find(new IndexNode<>(latKey));
        if (latNode != null) {
            latNode.getValues().remove(station); // Remove station from internal set
            if (latNode.getValues().isEmpty()) {
                avlByLatitude.remove(latNode); // Remove entire node if set is empty
            }
        }

        // 3. Remove from longitude index
        Double lonKey = station.getLongitude();
        IndexNode<Double, Station> lonNode = avlByLongitude.find(new IndexNode<>(lonKey));
        if (lonNode != null) {
            lonNode.getValues().remove(station);
            if (lonNode.getValues().isEmpty()) {
                avlByLongitude.remove(lonNode);
            }
        }

        // 4. Remove from timezone/country index
        TimezoneCountryKey tzKey = new TimezoneCountryKey(station.getTimeZoneGroup(), station.getCountry());
        IndexNode<TimezoneCountryKey, Station> tzNode = avlByTimezoneGroupCountry.find(new IndexNode<>(tzKey));
        if (tzNode != null) {
            tzNode.getValues().remove(station);
            if (tzNode.getValues().isEmpty()) {
                avlByTimezoneGroupCountry.remove(tzNode);
            }
        }

        return true;
    }

    /**
     * Returns the total number of stations in the collection.
     *
     * @return the count of stations
     */
    public int size() {
        return stationList.size();
    }

    /**
     * Checks if the collection is empty.
     *
     * @return true if no stations are stored, false otherwise
     */
    public boolean isEmpty() {
        return stationList.isEmpty();
    }

    /**
     * Checks if a specific station exists in the collection.
     *
     * @param station The station to check
     * @return true if the station is in the collection, false otherwise
     */
    public boolean contains(Station station) {
        return stationList.contains(station);
    }

    /**
     * Clears all stations from the collection and indices.
     */
    public void clear() {
        stationList.clear();
        avlByLatitude = new AVL<>();
        avlByLongitude = new AVL<>();
        avlByTimezoneGroupCountry = new AVL<>();
    }

    // --- Getters for AVL trees (return type is now IndexNode) ---

    public AVL<IndexNode<Double, Station>> getAvlByLatitude() {
        return avlByLatitude;
    }

    public AVL<IndexNode<Double, Station>> getAvlByLongitude() {
        return avlByLongitude;
    }

    public AVL<IndexNode<TimezoneCountryKey, Station>> getAvlByTimezoneGroupCountry() {
        return avlByTimezoneGroupCountry;
    }

    /**
     * Returns a copy of the loaded stations as a List.
     * <p>
     * The internal collection is a {@link HashSet}, so ordering is not guaranteed.
     *
     * @return a List copy containing all stations currently stored
     */
    public List<Station> getStationList() {
        HashSet <Station> copySet = new HashSet<>(stationList);
        return new ArrayList<>(copySet);
    }

    //----------------------------------- Query Methods -----------------------------------//

    /**
     * Finds all unique stations at a specific latitude.
     *
     * @param latitude The exact latitude to search for.
     * @return A SortedSet of stations (ordered by name), or null if not found.
     */
    public SortedSet<Station> findStationsByLatitude(double latitude) {
        IndexNode<Double, Station> dummyKey = new IndexNode<>(latitude);
        IndexNode<Double, Station> resultNode = avlByLatitude.find(dummyKey);
        return (resultNode != null) ? resultNode.getValues() : null;
    }

    /**
     * Finds all unique stations at a specific longitude.
     *
     * @param longitude The exact longitude to search for.
     * @return A SortedSet of stations (ordered by name), or null if not found.
     */
    public SortedSet<Station> findStationsByLongitude(double longitude) {
        IndexNode<Double, Station> dummyKey = new IndexNode<>(longitude);
        IndexNode<Double, Station> resultNode = avlByLongitude.find(dummyKey);
        return (resultNode != null) ? resultNode.getValues() : null;
    }

    /**
     * Finds all unique stations for a given timezone group and country.
     *
     * @param timeZoneGroup The timezone group (e.g., "CET", "WET/GMT").
     * @param country The country code (e.g., "FR", "PT").
     * @return A SortedSet of stations (ordered by name), or null if not found.
     */
    public SortedSet<Station> findStationsByTimezoneGroupandCountry(String timeZoneGroup, String country) {
        TimezoneCountryKey key = new TimezoneCountryKey(timeZoneGroup, country);
        IndexNode<TimezoneCountryKey, Station> dummyKey = new IndexNode<>(key);
        IndexNode<TimezoneCountryKey, Station> resultNode = avlByTimezoneGroupCountry.find(dummyKey);
        return (resultNode != null) ? resultNode.getValues() : null;
    }

    /**
     * Flattens an Iterable of IndexNodes into a single List of all stations.
     * Helper method for range searches.
     */
    private List<Station> flattenNodeIterable(Iterable<IndexNode<Double, Station>> nodes) {
        List<Station> allStations = new ArrayList<>();
        if (nodes != null) {
            for (IndexNode<Double, Station> node : nodes) {
                if (node.getValues() != null) {
                    allStations.addAll(node.getValues());
                }
            }
        }
        return allStations;
    }

    /**
     * Flattens an Iterable of Timezone IndexNodes into a single List of all stations.
     * Helper method for range searches.
     */
    private List<Station> flattenTzNodeIterable(Iterable<IndexNode<TimezoneCountryKey, Station>> nodes) {
        List<Station> allStations = new ArrayList<>();
        if (nodes != null) {
            for (IndexNode<TimezoneCountryKey, Station> node : nodes) {
                if (node.getValues() != null) {
                    allStations.addAll(node.getValues());
                }
            }
        }
        return allStations;
    }

    /**
     * Finds all stations within a given latitude range (inclusive).
     *
     * @param minLat The minimum latitude.
     * @param maxLat The maximum latitude.
     * @return A List of all stations (from all keys) in the range.
     */
    public List<Station> findStationsByLatitudeRange(double minLat, double maxLat) {
        // Create min and max dummy nodes for the range search
        IndexNode<Double, Station> minKey = new IndexNode<>(minLat);
        IndexNode<Double, Station> maxKey = new IndexNode<>(maxLat);

        // searchRange returns Iterable<IndexNode<...>>
        Iterable<IndexNode<Double, Station>> nodes = avlByLatitude.searchRange(minKey, maxKey);

        // Flatten the list of lists into a single list
        return flattenNodeIterable(nodes);
    }

    /**
     * Finds all stations within a given longitude range (inclusive).
     *
     * @param minLon The minimum longitude.
     * @param maxLon The maximum longitude.
     * @return A List of all stations (from all keys) in the range.
     */
    public List<Station> findStationsByLongitudeRange(double minLon, double maxLon) {
        IndexNode<Double, Station> minKey = new IndexNode<>(minLon);
        IndexNode<Double, Station> maxKey = new IndexNode<>(maxLon);

        Iterable<IndexNode<Double, Station>> nodes = avlByLongitude.searchRange(minKey, maxKey);

        return flattenNodeIterable(nodes);
    }

    /**
     * Finds all stations for a given timezone group.
     *
     * @param timeZoneGroup The timezone group (e.g., "CET", "WET/GMT").
     * @return A List of all stations (from all countries) in that group.
     */
    public List<Station> findStationsByTimezoneGroup(String timeZoneGroup) {
        // Find all countries within this one group
        TimezoneCountryKey minTzKey = new TimezoneCountryKey(timeZoneGroup, ""); // Smallest possible country string
        TimezoneCountryKey maxTzKey = new TimezoneCountryKey(timeZoneGroup, Character.toString(Character.MAX_VALUE).repeat(3)); // Largest possible

        IndexNode<TimezoneCountryKey, Station> minKey = new IndexNode<>(minTzKey);
        IndexNode<TimezoneCountryKey, Station> maxKey = new IndexNode<>(maxTzKey);

        Iterable<IndexNode<TimezoneCountryKey, Station>> nodes = avlByTimezoneGroupCountry.searchRange(minKey, maxKey);

        return flattenTzNodeIterable(nodes);
    }

    /**
     * Builds the 2D-tree of stations in bulk using the existing
     * AVL indexes by longitude and latitude.
     * <p>
     * This method performs the following steps:
     * <ol>
     *   <li>Iterates over the {@code avlByLongitude} index (X-axis) in-order and
     *       groups {@link Station} instances into buckets keyed by their
     *       {@link Point2D.Double} coordinates, producing an X-sorted view.</li>
     *   <li>Iterates over the {@code avlByLatitude} index (Y-axis) in-order and
     *       groups the same {@link Station} instances into buckets keyed by their
     *       coordinates, producing a Y-sorted view.</li>
     *   <li>Delegates to {@link KDTree#bulkBuild(Map, Map)} to construct the
     *       balanced KD-tree from both X- and Y-sorted buckets.</li>
     * </ol>
     * The method assumes that {@code avlByLongitude} and {@code avlByLatitude}
     * are already populated and consistent with each other.
     */
    public void bulkBuildKDTree() {
        // 1) Build the X-sorted view (by longitude)
        Map<Point2D.Double, LinkedList<Station>> bucketByX = new LinkedHashMap<>();
        List<Station> sortedByX = new ArrayList<>();
        for (IndexNode<Double, Station> node : avlByLongitude.inOrder()) {
            SortedSet<Station> vals = node.getValues();
            if (vals != null && !vals.isEmpty()) {
                for (Station station : vals) {
                    Point2D.Double p = station.getPoint();
                    bucketByX.computeIfAbsent(p, k -> new LinkedList<>()).add(station);
                }
            }
        }

        // 2) Build the Y-sorted view (by latitude)
        Map<Point2D.Double, LinkedList<Station>> bucketByY = new LinkedHashMap<>();
        List<Station> sortedByY = new ArrayList<>();
        for (IndexNode<Double, Station> node : avlByLatitude.inOrder()) {
            SortedSet<Station> vals = node.getValues();
            if (vals != null && !vals.isEmpty()) {
                for (Station station : vals) {
                    Point2D.Double p = station.getPoint();
                    bucketByY.computeIfAbsent(p, k -> new LinkedList<>()).add(station);
                }
            }
        }

        KDTree.bulkBuild(bucketByX, bucketByY);
    }


    /**
     * Returns the KD-tree spatial index over all valid stations.
     * <p>
     * The returned {@link KDTree} is built on the station coordinates
     * (longitude, latitude) and can be used to perform spatial queries
     * (range search, nearest neighbour, etc.) once {@link #bulkBuildKDTree()}
     * has been called.
     *
     * @return the KD-tree of stations
     */
    public KDTree<Station> getKDTStation(){
        return KDTree;
    }

    /**
     * Returns the distinct bucket sizes currently used in the KD-tree.
     * <p>
     * A bucket size typically represents the maximum number of points
     * stored in a leaf node of the KD-tree before a split occurs
     * (depending on the KD-tree implementation).
     *
     * @return a set containing all distinct bucket sizes present in the KD-tree
     */
    public Set<Integer> getDistinctBucketSizes(){
        return KDTree.distinctBucketSizes();
    }

    /**
     * Returns the current height of the KD-tree.
     * <p>
     * The height is usually defined as the number of edges on the longest
     * path from the root node to a leaf node.
     *
     * @return the height of the KD-tree
     */
    public int getKdTreeHeight(){
        return KDTree.treeHeight();
    }

    /**
     * Returns the total number of nodes currently stored in the KD-tree.
     *
     * @return the number of nodes in the KD-tree
     */
    public int getNodeCount(){
        return KDTree.nodeCount();
    }
}