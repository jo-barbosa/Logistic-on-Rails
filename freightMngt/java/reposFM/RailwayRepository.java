package reposFM;


import domain.Pair;
import domainFM.*;
import graphs.EdgeWeights;
import graphs.Graph;
import graphs.map.MapGraph;
import infraFM.OracleConnectionFactory;
import uiFM.SchedulerConsoleUIOld;

import javax.sql.DataSource;
import java.io.IOException;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * RailwayRepository is the application's data-access + in-memory cache layer.
 *
 * <p>Responsibilities:</p>
 * <ul>
 *   <li>Creates and holds a JDBC {@link Connection} to the Oracle DB (via a {@link DataSource}).</li>
 *   <li>Loads (caches) railway network entities (nodes, lines, segments) into memory.</li>
 *   <li>Loads (caches) freight entities and their wagons into memory.</li>
 *   <li>Loads (caches) operational state:
 *     <ul>
 *       <li>locomotives in transit + their destination node</li>
 *       <li>freight wagons in transit + their destination node</li>
 *       <li>free locomotives</li>
 *       <li>free trains</li>
 *     </ul>
 *   </li>
 *   <li>Provides getters to expose these cached collections to the rest of the application.</li>
 *   <li>Stores planned routes/train routes created by the planner (in-memory).</li>
 * </ul>
 *
 * <p>Important notes:</p>
 * <ul>
 *   <li>This repository uses PL/SQL functions returning {@code SYS_REFCURSOR} and consumes them via
 *       {@link CallableStatement} with {@link Types#REF_CURSOR}.</li>
 *   <li>Loading order matters because later loads depend on maps created earlier (e.g., lines require nodes,
 *       segments require lines, in-transit entities require wagons/nodes already loaded).</li>
 *   <li>This class implements a simple Singleton pattern via {@link #getInstance()}.</li>
 * </ul>
 */
public class RailwayRepository {

    /**Singleton instance */
    private static RailwayRepository instance;

    /** Cached LineNodes keyed by NodeID */
    private Map<Integer, LineNode> lineNodeMap;

    /** Cashed RailLines keyed by LineID */
    private Map<Integer, RailLine> railLineMap;

    /** Graph representation of the map (nodes as vertices, lines as edges). */
    private Graph<LineNode, EdgeWeights> mapGraph;

    /** JDBC connection used to call the database functions. */
    private Connection conn;

    /** Cached map of ALL freights (complete dataset), keyed by FreightId. */
    private Map<Integer, Freight> completeFreightMap;

    /** Cached map of freights that are not assigned to any train (subset of completeFreightMap), keyed by FreightId. */
    private Map<Integer, Freight> unassignedFreightMap;

    /** In-memory set of planned routes created by the planner (application-level, not necessarily persisted). */
    private Set<PlannedRoute> plannedRoutes;


    /**
     * Cached map of FreightWagons grouped by FreightId.
     * Key: FreightId
     * Value: Set of FreightWagon rows belonging to that freight.
     */
    private Map<Integer, Set<FreightWagon>> freightWagonMap;

    /**
     * Cached map of locomotives currently in transit.
     * Key: LocomotiveId
     * Value: Pair(Locomotive, Destination LineNode)
     */
    private Map<Integer, Pair<Locomotive, LineNode>> inTransitLocomotives;

    /**
     * Cached map of freight wagons currently in transit.
     * Key: FreightWagonId
     * Value: Pair(FreightWagon, Destination LineNode)
     */
    private Map<Integer, Pair<FreightWagon, LineNode>> inTransitFreightWagons;

    /** Cached map of locomotives considered "free" (not in transit/available), keyed by LocomotiveId. */
    private Map<Integer, Locomotive> freeLocomotives;

    /** Cached map of trains considered "free" (available), keyed by TrainId. */
    private Map<Integer, Train> freeTrainMap;

    /** In-memory set of planned train routes created by the planner (application-level). */
    private Set<PlannedTrainRoute> plannedTrainRoutes;

    /** In-memory Map of routes: key = routeid, value = route. */
    private Map<Integer, Route> routeMap;

    /** In-memory Map of schedules: key = scheduleid, value = schedule. */
    private Map<Integer, Schedule> activeScheduleMap = new HashMap<>();

    /**
     * Builds the repository by:
     * <ol>
     *   <li>Loading DB credentials from {@code /application.properties}.</li>
     *   <li>Creating a {@link DataSource} and opening a {@link Connection}.</li>
     *   <li>Initializing internal caches.</li>
     *   <li>Loading entities from the database in a dependency-safe order.</li>
     * </ol>
     *
     * @throws SQLException if a DB error occurs when creating the connection or calling functions.
     * @throws IOException if the application properties cannot be read.
     * @throws IllegalStateException if {@code /application.properties} is missing from the classpath.
     */
    public RailwayRepository() throws SQLException, IOException {
        Properties p = new Properties();
        var in = SchedulerConsoleUIOld.class.getResourceAsStream("/application.properties");
        if (in == null) throw new IllegalStateException("Missing /application.properties on classpath");
        p.load(in);

        DataSource dataSource = new OracleConnectionFactory(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password")
        ).getDataSource();

        this.conn =  dataSource.getConnection();
        this.lineNodeMap = new HashMap<Integer, LineNode>();
        this.railLineMap = new HashMap<Integer, RailLine>();
        this.mapGraph = new MapGraph<>(false);
        this.completeFreightMap = new TreeMap<>();
        this.unassignedFreightMap = new HashMap<>();
        this.freightWagonMap = new HashMap<>();
        this.inTransitLocomotives = new HashMap<>();
        this.inTransitFreightWagons = new HashMap<>();
        this.freeLocomotives = new HashMap<>();
        this.freeTrainMap = new HashMap<>();
        this.plannedTrainRoutes = new HashSet<>();
        this.routeMap = new HashMap<>();

        // Load order matters:
        loadLineNodes(conn);
        loadRaillines(conn);
        loadLineSegments(conn);
        loadCompleteFreightMap(conn);
        loadUnassignedFreights(conn);
        loadFreightWagons(conn);
        loadInTransitLocomotives(conn);
        loadInTransitFreightWagons(conn);
        loadFreeLocomotives(conn);
        loadFreeTrains(conn);
        this.plannedRoutes = new HashSet<>();

        loadRouteMap(conn);
        loadRouteLinesAndSegments(conn);
        loadActiveSchedules(conn);
    }

    /**
     * Returns the singleton repository instance, creating it on first call.
     *
     * @return singleton {@link RailwayRepository} instance
     * @throws SQLException if DB connectivity fails during construction
     * @throws IOException if configuration reading fails during construction
     */
    public static RailwayRepository getInstance() throws SQLException, IOException {
        if (instance == null) {
            instance = new RailwayRepository();
        }
        return instance;
    }

    /**
     * Loads all line nodes into {@link #lineNodeMap} and adds them as vertices to {@link #mapGraph}.
     *
     * <p>DB function:</p>
     * <ul>
     *   <li>{@code G313LAPR.list_line_nodes()}</li>
     * </ul>
     *
     * @param conn active JDBC connection
     * @throws SQLException if the function call fails
     */
    private void loadLineNodes(Connection conn) throws SQLException {
        String sql = "{ ? = call G313LAPR.list_line_nodes() }";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.REF_CURSOR);
            cs.execute();
            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    int nodeId = rs.getInt("NodeId");
                    String name = rs.getString("Name");
                    LineNode lineNode = new LineNode(nodeId, name);
                    lineNodeMap.put(nodeId, lineNode);
                    mapGraph.addVertex(lineNode);
                }
            }

        }
    }

    /**
     * Loads all railway lines into {@link #railLineMap} and adds them as edges to {@link #mapGraph}.
     *
     * <p>DB function:</p>
     * <ul>
     *   <li>{@code G313LAPR.list_rail_lines()}</li>
     * </ul>
     *
     * <p>Requires:</p>
     * <ul>
     *   <li>{@link #lineNodeMap} already loaded (to resolve NodeIdA/NodeIdB into {@link LineNode} objects).</li>
     * </ul>
     *
     * @param conn active JDBC connection
     * @throws SQLException if the function call fails
     */
    private void loadRaillines(Connection conn) throws SQLException {
        String sql = "{ ? = call G313LAPR.list_rail_lines() }"; // add schema if needed

        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.REF_CURSOR);
            cs.execute();

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    int lineId   = rs.getInt("LineId");
                    String name  = rs.getString("Name");
                    LineNode vOrig = lineNodeMap.get(rs.getInt("NodeIdA"));
                    LineNode vDest   = lineNodeMap.get(rs.getInt("NodeIdB"));
                    double len   = rs.getDouble("LengthM");
                    RailLine railLine = new RailLine(lineId, name, vOrig, vDest, len);
                    railLineMap.put(railLine.getRailLineId(), railLine);
                    mapGraph.addEdge(railLine);
                }
            }
        }
    }


    /**
     * Loads all {@link LineSegment}s for each {@link RailLine} and attaches them to that line.
     *
     * <p>DB function:</p>
     * <ul>
     *   <li>{@code G313LAPR.list_line_segments_by_line(p_line_id)}</li>
     * </ul>
     *
     * <p>Requires:</p>
     * <ul>
     *   <li>{@link #railLineMap} already loaded (to iterate lines and attach segments).</li>
     * </ul>
     *
     * @param conn active JDBC connection
     * @throws SQLException if the function calls fail
     */
    private void loadLineSegments(Connection conn) throws SQLException {
        final String sql = "{ ? = call G313LAPR.list_line_segments_by_line(?) }";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, java.sql.Types.REF_CURSOR);
            for (RailLine railLine : railLineMap.values()) {
                cs.setInt(2, railLine.getRailLineId());
                cs.execute();
                try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                    while (rs.next()) {
                        LineSegment seg = new LineSegment(
                                rs.getInt("LineSegmentId"),
                                rs.getInt("TrackTypeId"),
                                rs.getInt("LineId"),
                                rs.getInt("IsElectrified"),
                                rs.getDouble("LengthM"),
                                rs.getDouble("MaxWeightKGM"),
                                rs.getDouble("SpeedLimitKMH"),
                                rs.getInt("SeqNo")
                        );
                        railLine.addSegment(seg);
                    }
                }
            }
        }
    }

    /**
     * Loads the subset of freights that are currently unassigned (i.e., not present in TrainFreight),
     * and stores them in {@link #unassignedFreightMap}.
     *
     * <p>DB function:</p>
     * <ul>
     *   <li>{@code G313LAPR.list_unassigned_freights()}</li>
     * </ul>
     *
     * <p>Implementation detail:</p>
     * <ul>
     *   <li>This method does NOT rebuild Freight objects; it references existing Freight objects from
     *       {@link #completeFreightMap}.</li>
     * </ul>
     *
     * @param conn active JDBC connection
     * @throws SQLException if the function call fails
     */
    private void loadUnassignedFreights(Connection conn) throws SQLException {
        final String sql = "{ ? = call G313LAPR.list_unassigned_freights() }";

        try (CallableStatement cs = conn.prepareCall(sql)) {

            cs.registerOutParameter(1, java.sql.Types.REF_CURSOR);
            cs.execute();

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    int freightId = rs.getInt("FreightId");
                    Freight freight = completeFreightMap.get(freightId);
                    unassignedFreightMap.put(freight.getFreightId(), freight);
                }
            }
        }
    }

    /**
     * Loads all freights (complete dataset) into {@link #completeFreightMap}.
     *
     * <p>DB functions:</p>
     * <ul>
     *   <li>{@code G313LAPR.list_all_freights()}</li>
     *   <li>{@code G313LAPR.get_freight_weight_t(p_freight_id)}</li>
     * </ul>
     *
     * <p>Each Freight is created with:</p>
     * <ul>
     *   <li>FreightId</li>
     *   <li>Origin node (NodeA) resolved into {@link LineNode}</li>
     *   <li>Destination node (NodeB) resolved into {@link LineNode}</li>
     *   <li>StartDate / EndDate (read as {@link LocalDate})</li>
     *   <li>Total weight (tons) computed by the DB function</li>
     * </ul>
     *
     * <p>Requires:</p>
     * <ul>
     *   <li>{@link #lineNodeMap} already loaded (to resolve NodeA/NodeB).</li>
     * </ul>
     *
     * @param conn active JDBC connection
     * @throws SQLException if the function calls fail
     */
    private void loadCompleteFreightMap(Connection conn) throws SQLException {
        final String sql = "{ ? = call G313LAPR.list_all_freights() }";
        final String sqlWeight = "{ ? = call G313LAPR.get_freight_weight_t(?) }";

        try (CallableStatement cs = conn.prepareCall(sql);
             CallableStatement csW = conn.prepareCall(sqlWeight)) {

            cs.registerOutParameter(1, java.sql.Types.REF_CURSOR);
            cs.execute();

            // prepare weight callable once
            csW.registerOutParameter(1, java.sql.Types.NUMERIC);

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    int freightId = rs.getInt("FreightId");

                    int nodeAid = rs.getInt("NodeA");
                    LineNode nodeA = lineNodeMap.get(nodeAid);

                    int nodeBid = rs.getInt("NodeB");
                    LineNode nodeB = lineNodeMap.get(nodeBid);

                    LocalDate startDate = rs.getObject("STARTDATE", LocalDate.class);
                    LocalDate endDate   = rs.getObject("ENDDATE", LocalDate.class);

                    // --- get weight (tons) from DB function
                    csW.setInt(2, freightId);
                    csW.execute();
                    double weightT = csW.getDouble(1); // NUMERIC -> double

                    // Freight constructor must accept weightT (add it to your class)
                    Freight freight = new Freight(freightId, nodeA, nodeB, startDate, endDate, weightT);
                    completeFreightMap.put(freight.getFreightId(), freight);
                }
            }
        }
    }

    /**
     * @return cached map of nodes (NodeId -> LineNode)
     */
    public Map<Integer, LineNode> getLineNodeMap() {
        return lineNodeMap;
    }

    /**
     * @return cached map of rail lines (LineId -> RailLine)
     */
    public Map<Integer, RailLine> getRailLineMap() {
        return railLineMap;
    }

    /**
     * @return graph representation of the railway map
     */
    public Graph<LineNode, EdgeWeights> getMapGraph() {
        return mapGraph;
    }

    /**
     * @return cached map of unassigned freights (FreightId -> Freight)
     */
    public Map<Integer, Freight> getUnassignedFreightMap() {
        return unassignedFreightMap;
    }

    /*public List<Freight> getToLoadFreightsAtNode(int nodeId) throws SQLException {    List<Freight> freights = new ArrayList<>();
        final String sql = "{ ? = call G313LAPR.list_freights_pickup_at_node(?) }";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.REF_CURSOR);
            cs.setInt(2, nodeId);      // bind input
            cs.execute();

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    int freightId = rs.getInt("FreightId");

                    Freight freight = freightMap.get(freightId);
                    if (freight != null) {
                        freights.add(freight);
                    }
                }
            }
        }

        return freights;
    }

    public List<Freight> getToUnloadFreightsAtNode(int nodeId) throws SQLException {
        List<Freight> freights = new ArrayList<>();
        final String sql = "{ ? = call G313LAPR.list_freights_dropoff_at_node(?) }";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.REF_CURSOR);
            cs.setInt(2, nodeId);
            cs.execute();

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    int freightId = rs.getInt("FreightId");

                    Freight freight = freightMap.get(freightId);
                    if (freight != null) {
                        freights.add(freight);
                    }
                }
            }
        }
        return freights;
    }*/

/*    public static void main(String[] args) throws Exception {
        RailwayRepository repo = new RailwayRepository();
        Map<Integer, Route> routeMap = repo.getRouteMap();
        for (Route route : routeMap.values()) {
            System.out.println(route);
            List<LineSegment> segments = route.getOrderedLineSegments();
            for (LineSegment segment : segments) {
                System.out.println(segment);
            }
        }
    }*/

    /**
     * Saves a planned route in memory.
     *
     * <p>This does not automatically persist it to the database.</p>
     *
     * @param plannedRoute planned route to store
     * @throws IllegalArgumentException if plannedRoute is null
     */
    public void savePlannedRoute(PlannedRoute plannedRoute) {
        if (plannedRoute == null) throw new IllegalArgumentException("plannedRoute is null");

        plannedRoutes.add(plannedRoute);
    }

    /**
     * @return in-memory set of planned routes
     */
    public Set<PlannedRoute> getPlannedRoutes() {
        return plannedRoutes;
    }

    /**
     * Loads all FreightWagons for every Freight in {@link #completeFreightMap} and groups them by FreightId
     * into {@link #freightWagonMap}.
     *
     * <p>DB function:</p>
     * <ul>
     *   <li>{@code G313LAPR.list_freight_wagons(p_freight_id)}</li>
     * </ul>
     *
     * <p>Data structure:</p>
     * <ul>
     *   <li>Key: FreightId</li>
     *   <li>Value: Set of FreightWagon objects belonging to that freight</li>
     * </ul>
     *
     * @param conn active JDBC connection
     * @throws SQLException if function calls fail
     */
    public void loadFreightWagons(Connection conn) throws SQLException {

        final String sql = "{ ? = call G313LAPR.list_freight_wagons(?) }";

        for (Integer freightId : completeFreightMap.keySet()) {
            Set<FreightWagon> wagons = new HashSet<>();

            try (CallableStatement cs = conn.prepareCall(sql)) {
                cs.registerOutParameter(1, Types.REF_CURSOR);
                cs.setInt(2, freightId);
                cs.execute();

                try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                    while (rs.next()) {
                        int freightWagonId = rs.getInt("FreightWagonId");
                        int fId            = rs.getInt("FreightId");
                        int wagonId        = rs.getInt("WagonId");

                        LocalDate startDate = rs.getObject("StartDate", LocalDate.class);
                        LocalDate endDate   = rs.getObject("EndDate", LocalDate.class);

                        double lengthM  = rs.getDouble("LengthM");
                        double weightT  = rs.getDouble("WeightT");
                        double maxSpeed = rs.getDouble("MaxSpeed");
                        String wagonType = rs.getString("WagonType");

                        FreightWagon fw = new FreightWagon(
                                freightWagonId,
                                fId,
                                wagonId,
                                startDate,
                                endDate,
                                lengthM,
                                weightT,
                                maxSpeed,
                                wagonType
                        );

                        wagons.add(fw);
                    }
                }
            }
            freightWagonMap.put(freightId, wagons);
        }
    }

    /**
     * Returns the cached set of FreightWagons for a given freight id.
     *
     * @param freightId freight identifier
     * @return set of FreightWagon objects for that freight, or null if none were loaded
     */
    public Set<FreightWagon> getFreightWagonsByFreightId(int freightId) {
        return freightWagonMap.get(freightId);
    }

    /**
     * Loads locomotives that are currently "in transit" and maps each to its destination {@link LineNode}.
     *
     * <p>DB function:</p>
     * <ul>
     *   <li>{@code G313LAPR.list_locomotives_in_transit()}</li>
     * </ul>
     *
     * <p>Populates:</p>
     * <ul>
     *   <li>{@link #inTransitLocomotives} as LocomotiveId -> Pair(Locomotive, destination node)</li>
     * </ul>
     *
     * @param conn active JDBC connection
     * @throws SQLException if function call fails
     */
    public void loadInTransitLocomotives(Connection conn) throws SQLException {
        final String sql = "{ ? = call G313LAPR.list_locomotives_in_transit() }";

        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.REF_CURSOR);
            cs.execute();

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    int locoId = rs.getInt("LocomotiveId");
                    String name = rs.getString("Name");
                    double totalWeightT = rs.getDouble("TotalWeightT");
                    double powerKw = rs.getDouble("PowerKW");
                    double maxSpeed = rs.getDouble("MaxSpeed");
                    double lengthM = rs.getDouble("LengthM");
                    double widthM = rs.getDouble("WidthM");
                    double heightM = rs.getDouble("HeightM");
                    double operationalSpeedKmH = rs.getDouble("OperationalSpeedKmH");
                    double tractionKN = rs.getDouble("TractionKN");

                    int endNodeId = rs.getInt("EndNodeId");
                    LineNode endNode = lineNodeMap.get(endNodeId); // your existing map

                    Locomotive loco = new Locomotive(
                            locoId, name, totalWeightT, powerKw,
                            maxSpeed, lengthM, widthM, heightM,
                            operationalSpeedKmH, tractionKN
                    );

                    inTransitLocomotives.put(locoId, new Pair<>(loco, endNode));
                }
            }
        }
    }

    /**
     * Loads FreightWagons that are currently "in transit" and maps each to its destination {@link LineNode}.
     *
     * <p>DB function:</p>
     * <ul>
     *   <li>{@code G313LAPR.list_in_transit_freight_wagons()}</li>
     * </ul>
     *
     * <p>Requires:</p>
     * <ul>
     *   <li>{@link #freightWagonMap} already loaded (so FreightWagonId can be resolved to a FreightWagon object).</li>
     *   <li>{@link #lineNodeMap} already loaded (so DestinationNodeId can be resolved).</li>
     * </ul>
     *
     * <p>Populates:</p>
     * <ul>
     *   <li>{@link #inTransitFreightWagons} as FreightWagonId -> Pair(FreightWagon, destination node)</li>
     * </ul>
     *
     * @param conn active JDBC connection
     * @throws SQLException if function call fails
     */
    private void loadInTransitFreightWagons(Connection conn) throws SQLException {
        inTransitFreightWagons.clear();
        // Build an index for quick lookup: freightWagonId -> FreightWagon
        Map<Integer, FreightWagon> freightWagonById = new HashMap<>();
        for (Set<FreightWagon> set : freightWagonMap.values()) {
            for (FreightWagon fw : set) {
                freightWagonById.put(fw.getFreightWagonId(), fw);
            }
        }

        final String sql = "{ ? = call G313LAPR.list_in_transit_freight_wagons() }";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.REF_CURSOR);
            cs.execute();

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    int freightWagonId   = rs.getInt("FreightWagonId");
                    int destinationNodeId = rs.getInt("DestinationNodeId");

                    FreightWagon wagon = freightWagonById.get(freightWagonId);
                    LineNode destNode  = lineNodeMap.get(destinationNodeId);

                    // Safety: only store if we can resolve both objects
                    if (wagon != null && destNode != null) {
                        inTransitFreightWagons.put(freightWagonId, new Pair<FreightWagon, LineNode> (wagon, destNode));
                    } else {
                        System.out.println("wagon or destNode is null");
                    }
                }
            }
        }
    }

    /**
     * @return cached in-transit freight wagons (FreightWagonId -> Pair(FreightWagon, destination node))
     */
    public Map<Integer, Pair<FreightWagon, LineNode>> getInTransitFreightWagons() {
        return inTransitFreightWagons;
    }
    
    /**
     * @return cached in-transit locomotives (LocomotiveId -> Pair(Locomotive, destination node))
     */
    public Map<Integer, Pair<Locomotive, LineNode>> getInTransitLocomotives() {
        return inTransitLocomotives;
    }

    /**
     * @return cached free locomotives (LocomotiveId -> Locomotive)
     */
    public Map<Integer, Locomotive> getFreeLocomotives() {
        return freeLocomotives;
    }

    /**
     * Loads locomotives considered "free" (available) into {@link #freeLocomotives}.
     *
     * <p>DB function:</p>
     * <ul>
     *   <li>{@code G313LAPR.list_free_locomotives()}</li>
     * </ul>
     *
     * @param conn active JDBC connection
     * @throws SQLException if function call fails
     */
    public void loadFreeLocomotives(Connection conn) throws SQLException {
        freeLocomotives.clear();

        final String sql = "{ ? = call G313LAPR.list_free_locomotives() }";

        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.REF_CURSOR);
            cs.execute();

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    int locoId = rs.getInt("LocomotiveId");
                    String name = rs.getString("Name");
                    double totalWeightT = rs.getDouble("TotalWeightT");
                    double powerKw = rs.getDouble("PowerKW");
                    double maxSpeed = rs.getDouble("MaxSpeed");
                    double lengthM = rs.getDouble("LengthM");
                    double widthM = rs.getDouble("WidthM");
                    double heightM = rs.getDouble("HeightM");
                    double operationalSpeedKmH = rs.getDouble("OperationalSpeedKmH");
                    double tractionKN = rs.getDouble("TractionKN");

                    Locomotive loco = new Locomotive(
                            locoId, name, totalWeightT, powerKw,
                            maxSpeed, lengthM, widthM, heightM,
                            operationalSpeedKmH, tractionKN
                    );

                    freeLocomotives.put(locoId, loco);
                }
            }
        }
    }

    /**
     * Loads trains considered "free" (available) into {@link #freeTrainMap}.
     *
     * <p>DB function:</p>
     * <ul>
     *   <li>{@code G313LAPR.list_free_trains()}</li>
     * </ul>
     *
     * @param conn active JDBC connection
     * @throws SQLException if function call fails
     */
    public void loadFreeTrains(Connection conn) throws SQLException {
        freeTrainMap.clear();

        final String sql = "{ ? = call G313LAPR.list_free_trains() }";

        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.REF_CURSOR);
            cs.execute();

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    int trainId = rs.getInt("TrainId");
                    String code = rs.getString("Code");
                    double maxLength = rs.getDouble("MaxLength");

                    Train train = new Train(trainId, code, maxLength);
                    freeTrainMap.put(trainId, train);
                }
            }
        }
    }

    /**
     * @return cached free trains (TrainId -> Train)
     */
    public Map<Integer, Train> getFreeTrainMap() {
        return freeTrainMap;
    }

    /**
     * Saves a planned train route in memory.
     *
     * @param plannedTrainRoute planned train route
     */
    public void savePlannedTrainRoute(PlannedTrainRoute plannedTrainRoute) {
        plannedTrainRoutes.add(plannedTrainRoute);
    }

    public Set<PlannedTrainRoute> getPlannedTrainRoutes() {
        return plannedTrainRoutes;
    }

    /**
     * @return cached full map of freights (FreightId -> Freight)
     */
    public Map<Integer, Freight> getCompleteFreightMap() {
        return completeFreightMap;
    }

    /**
     * loads all routes from DB into an In-memory routeMap
     */

    public void loadRouteMap(Connection conn) throws SQLException {
        routeMap.clear();
        final String sql = "{ ? = call G313LAPR.list_routes() }";

        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.REF_CURSOR);
            cs.execute();

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    int routeId = rs.getInt("RouteId");
                    String name = rs.getString("Name");

                    Route route = new Route(routeId, name);
                    routeMap.put(routeId, route);
                }
            }
        }
    }

    /**
     * loads all lines and linesegments to the corresponding route (in order)
     */
    public void loadRouteLinesAndSegments(Connection conn) throws SQLException {
        final String sql = "{ ? = call G313LAPR.list_route_segments_by_route(?) }";

        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.REF_CURSOR);

            for (Route route : routeMap.values()) {
                cs.setInt(2, route.getRouteId());
                cs.execute();

                try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                    while (rs.next()) {
                        int lineId = rs.getInt("LineId");
                        String direction = rs.getString("Direction"); // 'A2B' or 'B2A'

                        // StopAtNodeB can be NUMBER(1) or nullable
                        int stopInt = rs.getInt("StopAtNodB");
                        boolean stopAtNodeB = !rs.wasNull() && stopInt == 1;

                        RailLine railLine = railLineMap.get(lineId);
                        if (railLine == null) {
                            throw new IllegalStateException(
                                    "RouteId=" + route.getRouteId() +
                                            " references missing RailLine LineId=" + lineId
                            );
                        }

                        route.addRailLine(railLine);

                        boolean a2b;
                        if ("A2B".equalsIgnoreCase(direction)) {
                            a2b = true;
                        } else if ("B2A".equalsIgnoreCase(direction)) {
                            a2b = false;
                        } else {
                            throw new IllegalStateException(
                                    "Invalid direction '" + direction + "' for RouteId=" +
                                            route.getRouteId() + ", LineId=" + lineId
                            );
                        }

                        route.addLineSegments(railLine, a2b);

                        if (stopAtNodeB) {
                            route.addStopLineNodes(railLine);
                        }
                    }
                }
            }
        }
    }

    public Map<Integer, Route> getRouteMap() {
        return routeMap;
    }

    /**
     * saves a planned route in DB
     */
    public int savePlannedRouteInDB(PlannedRoute plannedRoute) throws SQLException {
        String name = "PlannedRoute " + plannedRoute.getPlannedRouteId() + "." + plannedRoute.getStartNode().getNodeId();
        int routeId;
        final String sql = "{ ? = call G313LAPR.create_route(?) }";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.NUMERIC);
            cs.setString(2, name);
            cs.execute();
            routeId = cs.getInt(1);
        }
        //System.out.println("Saved PlannedRoute to DB");
        return routeId;
    }


    /**
     * saves a route segment in DB
     */
    public void saveRouteSegmentInDB(int routeId, int lineId, boolean A2B) throws SQLException {
        String direction;
        if (A2B) {
            direction = "A2B";
        } else {
            direction = "B2A";
        }

        final String sql = "{ ? = call G313LAPR.add_route_segment(?,?,?,?) }";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.REF_CURSOR);

            cs.setInt(2, routeId);
            cs.setInt(3, lineId);
            cs.setString(4, direction);      // "A2B" or "B2A"
            cs.setInt(5, 0);

            cs.execute();

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    int seqNo = rs.getInt("SeqNo");
                    //System.out.println("Saved SeqNo=" + seqNo);
                }
            }
        }
    }

    public void reloadRouteAndSegments() throws SQLException {
      loadRouteMap(conn);
      loadRouteLinesAndSegments(conn);
    }

    public Map<Integer, Schedule> getActiveScheduleMap() {
        return activeScheduleMap;
    }

    private void loadActiveSchedules(Connection conn) throws SQLException {
        activeScheduleMap.clear();

        final String sql = "{ ? = call G313LAPR.list_active_schedules(?) }";

        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.REF_CURSOR);

            cs.setDate(2, java.sql.Date.valueOf(java.time.LocalDate.now()));

            cs.execute();

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    int scheduleId = rs.getInt("ScheduleId");
                    int trainId    = rs.getInt("TrainId");
                    int routeId    = rs.getInt("RouteId");
                    Route route = routeMap.get(routeId);

                    LocalDateTime dpTime = rs.getObject("DepartureTime", LocalDateTime.class);
                    LocalDateTime arrTime   = rs.getObject("ArrivalTime", LocalDateTime.class);

                    if (route == null) {
                        throw new IllegalStateException(String.format("Route %d not found.", routeId));
                    }

                    Set<Locomotive> locomotives = getTrainLocomotives(trainId);
                    Set<FreightWagon> freightWagons = getTrainFreightWagons(trainId);


                    Schedule schedule = new Schedule(scheduleId, trainId, route, dpTime, arrTime, locomotives, freightWagons);
                    activeScheduleMap.put(scheduleId, schedule);
                }
            }
        }
    }

    public void reloadSchedules() throws SQLException {
        activeScheduleMap.clear();
        loadActiveSchedules(conn);
    }

    public Set<FreightWagon> getTrainFreightWagons(int trainId) throws SQLException {
        Set<FreightWagon> wagons = new HashSet<>();

        final String sql = "{ ? = call G313LAPR.list_train_freight_wagons(?, ?) }";

        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.REF_CURSOR);
            cs.setInt(2, trainId);

            cs.setDate(3, Date.valueOf(LocalDate.now()));

            cs.execute();

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    int freightWagonId = rs.getInt("FreightWagonId");
                    int freightId      = rs.getInt("FreightId");
                    int wagonId        = rs.getInt("WagonId");

                    LocalDate startDate = rs.getDate("StartDate").toLocalDate();
                    java.sql.Date endSql = rs.getDate("EndDate");
                    LocalDate endDate = (endSql == null) ? null : endSql.toLocalDate();

                    double lengthM  = rs.getDouble("LengthM");
                    double weightT  = rs.getDouble("WeightT");
                    double maxSpeed = rs.getDouble("MaxSpeed");
                    String wagonType = rs.getString("WagonType");

                    FreightWagon fw = new FreightWagon(
                            freightWagonId,
                            freightId,
                            wagonId,
                            startDate,
                            endDate,
                            lengthM,
                            weightT,
                            maxSpeed,
                            wagonType
                    );

                    wagons.add(fw);
                }
            }
        }

        return wagons;
    }

    public Set<Locomotive> getTrainLocomotives(int trainId) throws SQLException {
        Set<Locomotive> locomotives = new HashSet<>();

        final String sql = "{ ? = call G313LAPR.list_train_locomotives(?, ?) }";

        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.REF_CURSOR);
            cs.setInt(2, trainId);

            // pass date (if you want "today", just pass LocalDate.now())
            cs.setDate(3, Date.valueOf(LocalDate.now()));

            cs.execute();

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    Locomotive loco = new Locomotive(
                            rs.getInt("LocomotiveId"),
                            rs.getString("Name"),
                            rs.getDouble("TotalWeightT"),
                            rs.getDouble("PowerKW"),
                            rs.getDouble("MaxSpeed"),
                            rs.getDouble("LengthM"),
                            rs.getDouble("WidthM"),
                            rs.getDouble("HeightM"),
                            rs.getDouble("OperationalSpeedKmH"),
                            rs.getDouble("TractionKN")
                    );
                    locomotives.add(loco);
                }
            }
        }

        return locomotives;
    }

    public void saveTrainLocomotive(int locomotiveId, int trainId, LocalDate now) throws SQLException {
        final String sql = "{ ? = call G313LAPR.link_locomotive_with_train(?, ?, ?) }";

        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.REF_CURSOR);

            cs.setInt(2, locomotiveId);
            cs.setInt(3, trainId);
            cs.setDate(4, java.sql.Date.valueOf(now));

            cs.execute();

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                if (rs.next()) {
                    int trainLocomotiveId = rs.getInt("TrainLocomotiveId");
                    int returnedTrainId   = rs.getInt("TrainId");
                    int returnedLocoId    = rs.getInt("LocoId");
                    LocalDate returnedStartDate = rs.getDate("StartDate").toLocalDate();

                } else {
                    throw new SQLException("link_locomotive_with_train returned an empty cursor.");
                }
            }
        }

    }

    public void saveTrainFreight (int freightId, int trainId, LocalDate now) throws SQLException {
        final String sql = "{ ? = call G313LAPR.link_freight_with_train(?, ?, ?) }";

        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.REF_CURSOR);
            cs.setInt(2, freightId);
            cs.setInt(3, trainId);
            cs.setDate(4, java.sql.Date.valueOf(now));

            cs.execute();

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                if (rs.next()) {
                    int returnedFreightId = rs.getInt("FreightId");
                    int returnedTrainId   = rs.getInt("TrainId");

                } else {
                    throw new SQLException("link_freight_with_train returned an empty cursor.");
                }
            }
        }
    }

    public void saveSchedule(int trainId, int routeId, LocalDateTime now) throws SQLException {
        final String sql = "{ ? = call G313LAPR.create_schedule(?, ?, ?) }";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.REF_CURSOR);

            cs.setInt(2, trainId);
            cs.setInt(3, routeId);
            cs.setTimestamp(4, Timestamp.valueOf(now));

            cs.execute();
            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                if (rs.next()) {
                    int scheduleId = rs.getInt("ScheduleId");
                    // load into Schedule object if you want
                }
            }
        }
    }

}
