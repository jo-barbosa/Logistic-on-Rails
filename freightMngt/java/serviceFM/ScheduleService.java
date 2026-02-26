package serviceFM;

import domainFM.*;
import dtoFM.PlannedTrainRouteDTO;
import dtoFM.ScheduleDTO;
import dtoFM.StationDTO;
import graphs.Edge;
import graphs.EdgeWeights;
import graphs.Graph;
import reposFM.RailwayRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Service responsible for scheduling and dispatching planned train routes.
 *
 * <p>This service bridges in-memory planning model (planned routes / planned train routes)
 * with persistence in the database (routes, route segments, train-freight, train-locomotive, schedules).</p>
 *
 * <h2>Automatic path definition</h2>
 * <p>The automatic path is computed by concatenating shortest paths between consecutive planned stops.
 * The resulting vertex path is then converted into a list of {@link RailLine} edges plus per-edge direction
 * (A2B vs B2A) so that route segments can be stored correctly.</p>
 *
 * <p><b>Note:</b> The service relies on the repository as the source of truth and refreshes cached maps
 * after persistence (e.g., {@code reloadRouteAndSegments()}, {@code reloadSchedules()}).</p>
 */
public class ScheduleService {
    /** Repository singleton providing DB access and cached domain maps. */
    private RailwayRepository repository;

    /** Graph of line nodes and rail lines, used for shortest path computations. */
    private Graph<LineNode, EdgeWeights> mapGraph;

    /** Cache of planned routes indexed by plannedRouteId. */
    private Map<Integer, PlannedRoute> plannedRouteMap;

    /** Cache of planned train routes indexed by plannedTrainRouteId. */
    private Map<Integer, PlannedTrainRoute> plannedTrainRouteMap;

    /** Cache of persisted routes indexed by routeId. */
    private Map<Integer, Route> routeMap;

    /** Cache of active schedules indexed by scheduleId. */
    private Map<Integer, Schedule> scheduleMap;

    private PlannedTrainRoute selectedPlannedTrainRoute;
    private LinkedList<LineNode> manualPathNodes;
    private LinkedList<LineNode> toVisit;
    private Map<Integer, LineNode> lineNodeMap;
    private LineNode currentLineNode;

    /**
     * Creates the service, obtaining the repository singleton and loading the required cached maps.
     *
     * @throws SQLException if any repository DB call fails
     * @throws IOException if configuration loading fails (repository initialization)
     */
    public ScheduleService() throws SQLException, IOException {
        this.repository = RailwayRepository.getInstance();
        this.mapGraph = repository.getMapGraph();
        this.routeMap = repository.getRouteMap();
        this.scheduleMap = repository.getActiveScheduleMap();
        this.plannedRouteMap = new HashMap<>();
        this.plannedTrainRouteMap = new HashMap<>();
        setUpPlannedRouteMap();
        setUpPlannedTrainRouteMap();
        this.manualPathNodes = new LinkedList<>();
        this.selectedPlannedTrainRoute = null;
        this.lineNodeMap = new HashMap<>();
        setUpLineNodeMap();
    }

    private void setUpLineNodeMap() {
        ArrayList<LineNode> lineNodes = mapGraph.vertices();
        for (LineNode lineNode : lineNodes) {
            lineNodeMap.put(lineNode.getNodeId(), lineNode);
        }
    }

    /**
     * Loads all planned train routes from the repository into {@link #plannedTrainRouteMap}.
     *
     * @throws SQLException if repository access fails
     * @throws IOException if repository initialization/config fails
     */
    public void setUpPlannedTrainRouteMap() throws SQLException, IOException {
        Set<PlannedTrainRoute> set = repository.getPlannedTrainRoutes();
        for (PlannedTrainRoute plannedTrainRoute : set) {
            plannedTrainRouteMap.put(plannedTrainRoute.getPlannedTrainRouteId(), plannedTrainRoute);
        }

    }

    /**
     * Loads all planned routes from the repository into {@link #plannedRouteMap}.
     *
     * @throws SQLException if repository access fails
     * @throws IOException if repository initialization/config fails
     */
    public void setUpPlannedRouteMap() throws SQLException, IOException {
        Set<PlannedRoute> plannedRoutesSet = repository.getPlannedRoutes();
        for (PlannedRoute plannedRoute : plannedRoutesSet) {
            plannedRouteMap.put(plannedRoute.getPlannedRouteId(), plannedRoute);
        }
    }

    /**
     * Defines the full path for a planned route automatically by:
     * <ol>
     *   <li>Taking the user-defined stops (plannedRouteNodes).</li>
     *   <li>Computing shortest path vertices between each consecutive pair of stops.</li>
     *   <li>Concatenating legs into one full vertex path.</li>
     *   <li>Converting the vertex path into a rail line edge path + directions (A2B / B2A).</li>
     * </ol>
     *
     * <p>The computed data is stored back inside {@code plannedRoute} via:
     * {@code setFullVertexPath()}, {@code setFullRailLinePath()}, {@code setDirections()}.</p>
     *
     * @param plannedRoute the route whose path should be computed and updated
     * @throws IllegalArgumentException if fewer than two stops exist, or if no path exists between two stops
     * @throws IllegalStateException if an expected rail line edge between two consecutive vertices is missing
     */
    public void definePathAutomatically (PlannedRoute plannedRoute) {
        List<Boolean> directions = new ArrayList<>();
        LinkedList<LineNode> stops = plannedRoute.getPlannedRouteNodes();
        if (stops == null || stops.size() < 2) {
            throw new IllegalArgumentException("You must define at least a start and an end stop.");
        }

        LinkedList<LineNode> fullVertexPath = new LinkedList<>();

        for (int i = 0; i < stops.size() - 1; i++) {
            LineNode a = stops.get(i);
            LineNode b = stops.get(i + 1);

            List<LineNode> leg = shortestPathVertices(mapGraph, a, b);
            if (leg.isEmpty()) {
                throw new IllegalArgumentException("No path exists between stop " + a + " and stop " + b);
            }

            if (fullVertexPath.isEmpty()) {
                fullVertexPath.addAll(leg);
            } else {
                fullVertexPath.addAll(leg.subList(1, leg.size()));
            }
        }

        // Convert vertex path -> edges
        LinkedList<RailLine> fullRailLinePath = new LinkedList<>();
        double totalLength = 0.0;

        for (int i = 0; i < fullVertexPath.size() - 1; i++) {
            LineNode u = fullVertexPath.get(i);
            LineNode v = fullVertexPath.get(i + 1);

            Edge<LineNode, EdgeWeights> eUV = mapGraph.edge(u, v);
            Edge<LineNode, EdgeWeights> eVU = mapGraph.edge(v, u);

            RailLine rl;
            boolean forward; // true means u->v matches RailLine's stored direction (A2B), false means B2A

            if (eUV instanceof RailLine) {
                rl = (RailLine) eUV;
                forward = true;
            } else if (eVU instanceof RailLine) {
                rl = (RailLine) eVU;
                forward = false;
            } else {
                throw new IllegalStateException(
                        "Missing RailLine between " + u + " and " + v + " (step " + (i + 1) + ")."
                );
            }

            fullRailLinePath.add(rl);
            directions.add(forward);
        }

        plannedRoute.setFullVertexPath(fullVertexPath);
        plannedRoute.setFullRailLinePath(fullRailLinePath);
        plannedRoute.setDirections(directions);

    }

    /**
     * Computes a shortest path (as a list of vertices) between {@code source} and {@code target}
     * using Dijkstra's algorithm over edge distances.
     *
     * <p>The graph is assumed to provide adjacency via {@code adjVertices(u)} and edge objects
     * whose {@code getDistance()} returns the weight.</p>
     *
     * @param g the graph
     * @param source start node
     * @param target destination node
     * @return ordered list of vertices from source to target (inclusive), or an empty list if no path exists
     */
    public List<LineNode> shortestPathVertices(Graph<LineNode, EdgeWeights> g, LineNode source, LineNode target) {
        Map<LineNode, Double> dist = new HashMap<>();
        Map<LineNode, LineNode> prev = new HashMap<>();
        Set<LineNode> visited = new HashSet<>();

        PriorityQueue<LineNode> pq = new PriorityQueue<>(Comparator.comparingDouble(dist::get));
        dist.put(source, 0.0);
        pq.add(source);

        while (!pq.isEmpty()) {
            LineNode u = pq.poll();
            if (!visited.add(u)) continue;
            if (u.equals(target)) break;

            for (LineNode v : g.adjVertices(u)) {
                Edge<LineNode, EdgeWeights> e = g.edge(u, v);
                if (e == null) continue;

                double alt = dist.get(u) + e.getDistance();
                if (alt < dist.getOrDefault(v, Double.POSITIVE_INFINITY)) {
                    dist.put(v, alt);
                    prev.put(v, u);
                    pq.add(v);
                }
            }
        }

        if (!dist.containsKey(target)) return List.of(); // no path

        LinkedList<LineNode> path = new LinkedList<>();
        for (LineNode at = target; at != null; at = prev.get(at)) {
            path.addFirst(at);
            if (at.equals(source)) break;
        }
        return path;
    }

    /**
     * Persists a planned route as a new {@link Route} in the database and writes its route segments.
     *
     * <p>This method:</p>
     * <ol>
     *   <li>Calls the repository to create a new DB route and returns the DB {@code routeId}.</li>
     *   <li>Iterates the computed rail line path + direction flags to create sequential route segments.</li>
     *   <li>Reloads route caches from the repository so the in-memory route map is up-to-date.</li>
     * </ol>
     *
     * @param plannedRoute the planned route (must already contain a computed rail line path + directions)
     * @return the newly created database route id
     * @throws SQLException if any DB insert fails
     */
    public int savePlannedRouteInDB(PlannedRoute plannedRoute) throws SQLException {
        // ========== DATABASE WRITES COMMENTED OUT FOR GUI TESTING ==========
        // Uncomment these lines to enable actual database persistence

        int routeId = repository.savePlannedRouteInDB(plannedRoute);
        List<LineNode> plannedRouteNodes = plannedRoute.getPlannedRouteNodes();
        LinkedList<RailLine> fullRailLinePath = plannedRoute.getFullRailLinePath();
        List<Boolean> directions = plannedRoute.getRailLineDirections();
        for (int i = 0; i < fullRailLinePath.size(); i++) {
            RailLine rl = fullRailLinePath.get(i);
            boolean A2B = directions.get(i);
            int lineId = rl.getRailLineId();
            repository.saveRouteSegmentInDB(routeId, lineId, A2B);
            System.out.println(routeId + " " + lineId + " " + A2B);
        }
        repository.reloadRouteAndSegments();
        this.routeMap = repository.getRouteMap();
        return routeId;


        // Mock return value for testing
//        System.out.println("[GUI TEST MODE] savePlannedRouteInDB called but DB writes are disabled");
//        return 999; // Mock route ID for testing
        // ===================================================================
    }

    /**
     * Schedules a planned train route by its id (automatic scheduling).
     *
     * <p>This method locates the {@link PlannedTrainRoute} instance and delegates to
     * {@link #automaticScheduleTrainRoute(PlannedTrainRoute)}.</p>
     *
     * @param plannedTrainRouteId the planned train route id
     * @throws SQLException if DB persistence fails
     * @throws IllegalArgumentException if no planned train route exists with the given id
     */
    public void automaticScheduleTrainRoute(int plannedTrainRouteId) throws SQLException {
        Map<Integer, PlannedTrainRoute> map = new HashMap<>();
        Set<PlannedTrainRoute> set = repository.getPlannedTrainRoutes();
        for (PlannedTrainRoute ptr: set) {
            map.put(ptr.getPlannedTrainRouteId(), ptr);
        }

        PlannedTrainRoute ptr = map.get(plannedTrainRouteId);
        if (ptr == null) {
            throw new IllegalArgumentException("[ERROR] No such planned train route with id " + plannedTrainRouteId);
        } else {
            automaticScheduleTrainRoute(ptr);
            ptr.setScheduled();
        }
    }

    /**
     * Fully automatic scheduling workflow for a planned train route:
     * <ol>
     *   <li>Compute the path for the underlying planned route.</li>
     *   <li>Persist the route + route segments in DB.</li>
     *   <li>Associate all planned freights with the train (TrainFreight rows).</li>
     *   <li>Associate all planned locomotives with the train (TrainLocomotive rows).</li>
     *   <li>Create a schedule entry for the train on the persisted route.</li>
     *   <li>Reload active schedules from repository.</li>
     * </ol>
     *
     * @param pTR the planned train route
     * @throws SQLException if any DB operation fails
     */
    private void automaticScheduleTrainRoute(PlannedTrainRoute pTR) throws SQLException {
        PlannedRoute plannedRoute = pTR.getPlannedRoute();
        definePathAutomatically(plannedRoute);
        int routeId = savePlannedRouteInDB(plannedRoute);
        int trainId = pTR.getTrain().getTrainId();
        Set<Freight> plannedFreights = plannedRoute.getPlannedFreights();
        LocalDate now = LocalDate.now();

        // ========== DATABASE WRITES COMMENTED OUT FOR GUI TESTING ==========
        // Uncomment these lines to enable actual database persistence

//        System.out.println("[GUI TEST MODE] automaticScheduleTrainRoute called - DB writes disabled");
//        System.out.println("[GUI TEST MODE] Would save TrainFreight for " + plannedFreights.size() + " freights");
//        System.out.println("[GUI TEST MODE] Would save TrainLocomotive for " + pTR.getLocomotives().size() + " locomotives");
//        System.out.println("[GUI TEST MODE] Would save Schedule for train " + trainId + " on route " + routeId);


        for (Freight freight : plannedFreights) {
            int freightId = freight.getFreightId();
            repository.saveTrainFreight(freightId, trainId, now);
        }

        Set<Locomotive> plannedLocos = pTR.getLocomotives();
        for (Locomotive locomotive : plannedLocos) {
            int locoId = locomotive.getLocomotiveId();
            repository.saveTrainLocomotive(locoId, trainId, now);
        }

        LocalDateTime now2 = LocalDateTime.now();

        repository.saveSchedule(trainId, routeId, now2);
        repository.reloadSchedules();
        this.scheduleMap = repository.getActiveScheduleMap();

        // ===================================================================

    }

    /**
     * Placeholder for a manual path definition approach.
     * Currently unused; intended for future UI-driven selection of lines/segments.
     *
     * @param plannedRoute the planned route to define manually
     */
    public void definePathManually (PlannedRoute plannedRoute) {
    }

    /**
     * Builds a DTO map for planned train routes, suitable for UI presentation.
     *
     * @return map of plannedTrainRouteId to DTO
     */
    public Map<Integer, PlannedTrainRouteDTO> getPlannedTrainRoutesForDisplay() {
        Map<Integer, PlannedTrainRouteDTO> dtoMap = new HashMap<>();
        Set<PlannedTrainRoute> set = repository.getPlannedTrainRoutes();
        for (PlannedTrainRoute ptr: set) {
            if (!ptr.isScheduled()) {
                dtoMap.put(ptr.getPlannedTrainRouteId(), new PlannedTrainRouteDTO(ptr));
            }
        }
        return dtoMap;
    }

    /**
     * Builds a DTO map for the currently active schedules, suitable for UI presentation.
     *
     * @return map of scheduleId to DTO
     */
    public Map<Integer, ScheduleDTO> getSchedulesForDisplay() {
        Map<Integer, ScheduleDTO> dtoMap = new HashMap<>();
        for (Schedule schedule : scheduleMap.values()) {
            dtoMap.put(schedule.getScheduleId(), new ScheduleDTO(schedule));
        }
        return dtoMap;
    }

    public void manualScheduleTrainRoute(int plannedPTRId) throws SQLException {
        PlannedTrainRoute plannedTrainRoute = plannedTrainRouteMap.get(plannedPTRId);
        if (plannedTrainRoute == null) {
            throw new IllegalArgumentException("[ERROR] No such planned route with id " + plannedPTRId);
        }
        selectedPlannedTrainRoute = plannedTrainRoute;
        currentLineNode = plannedTrainRoute.getPlannedRoute().getStartNode();
        manualPathNodes.add(currentLineNode);
        this.toVisit = new LinkedList<>(selectedPlannedTrainRoute.getPlannedRoute().getPlannedRouteNodes());
    }

    public void selectStationForManualPath(int stationId) throws SQLException {
        LineNode node = lineNodeMap.get(stationId);
        if (node == null) {
            throw new IllegalArgumentException("[ERROR] No such line node with id " + stationId);
        }
        manualPathNodes.add(node);
        currentLineNode = node;
    }

    public Map<Integer, StationDTO> getStationsForManualPath() throws SQLException {
        if (currentLineNode == null) {
            throw new IllegalArgumentException("[ERROR] Something went wrong: no current line node");
        }
        Map<Integer, StationDTO> dtoMap = new HashMap<>();
        Collection<LineNode> adjNodes = mapGraph.adjVertices(currentLineNode);
        for (LineNode adjNode : adjNodes) {
            dtoMap.put(adjNode.getNodeId(), new StationDTO(adjNode));
        }
        return dtoMap;
    }

    public void saveManualPathInDB() throws SQLException {


        if (selectedPlannedTrainRoute == null) {
            throw new IllegalArgumentException("[ERROR] No planned train route selected for manual path definition");
        }

        if (manualPathNodes.isEmpty()) {
            throw new IllegalArgumentException("[ERROR] No manual path found");
        }

        if (manualPathNodes.size() < toVisit.size()) {
            throw new IllegalArgumentException("[ERROR] Manual path not sufficient to fulfill the planned route");
        }

        PlannedRoute plannedRoute = selectedPlannedTrainRoute.getPlannedRoute();
        List<Boolean> directions = new ArrayList<>();

        // Convert vertex path -> edges
        LinkedList<RailLine> fullRailLinePath = new LinkedList<>();

        for (int i = 0; i < manualPathNodes.size() - 1; i++) {
            LineNode u = manualPathNodes.get(i);
            LineNode v = manualPathNodes.get(i + 1);

            Edge<LineNode, EdgeWeights> eUV = mapGraph.edge(u, v);
            Edge<LineNode, EdgeWeights> eVU = mapGraph.edge(v, u);

            RailLine rl;
            boolean forward; // true means u->v matches RailLine's stored direction (A2B), false means B2A

            if (eUV instanceof RailLine) {
                rl = (RailLine) eUV;
                forward = true;
            } else if (eVU instanceof RailLine) {
                rl = (RailLine) eVU;
                forward = false;
            } else {
                throw new IllegalStateException(
                        "Missing RailLine between " + u + " and " + v + " (step " + (i + 1) + ")."
                );
            }

            fullRailLinePath.add(rl);
            directions.add(forward);
        }

        plannedRoute.setFullVertexPath(manualPathNodes);
        plannedRoute.setFullRailLinePath(fullRailLinePath);
        plannedRoute.setDirections(directions);

        int routeId = savePlannedRouteInDB(plannedRoute);
        int trainId = selectedPlannedTrainRoute.getTrain().getTrainId();
        Set<Freight> plannedFreights = plannedRoute.getPlannedFreights();
        LocalDate now = LocalDate.now();
        for (Freight freight : plannedFreights) {
            int freightId = freight.getFreightId();
            repository.saveTrainFreight(freightId, trainId, now);
        }

        Set<Locomotive> plannedLocos = selectedPlannedTrainRoute.getLocomotives();
        for (Locomotive locomotive : plannedLocos) {
            int locoId = locomotive.getLocomotiveId();
            repository.saveTrainLocomotive(locoId, trainId, now);
        }

        LocalDateTime now2 = LocalDateTime.now();

        repository.saveSchedule(trainId, routeId, now2);
        repository.reloadSchedules();
        this.scheduleMap = repository.getActiveScheduleMap();
        selectedPlannedTrainRoute.setScheduled();

    }



}
