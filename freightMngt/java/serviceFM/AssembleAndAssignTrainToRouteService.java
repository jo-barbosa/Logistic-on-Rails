package serviceFM;

import domain.Pair;
import domainFM.*;
import dtoFM.*;
import graphs.Algorithms;
import graphs.EdgeWeights;
import graphs.Graph;
import reposFM.RailwayRepository;

import javax.sound.sampled.Line;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

/**
 * Service responsible for assembling a train consist (train + locomotives + freight wagons)
 * and assigning it to an existing {@link PlannedRoute}.
 *
 * <p>This service acts as a coordinator between:</p>
 * <ul>
 *   <li>The {@link RailwayRepository} (data access + in-memory caches)</li>
 *   <li>Domain objects ({@link Train}, {@link Locomotive}, {@link FreightWagon}, {@link PlannedRoute})</li>
 *   <li>DTOs used by the UI layer (e.g., {@link TrainDTO}, {@link LocomotiveDTO}, {@link FreightWagonDTO})</li>
 * </ul>
 *
 * <p>Main responsibilities:</p>
 * <ul>
 *   <li>Expose available trains/routes/locomotives/freight wagons for display</li>
 *   <li>Track user selections (selected train, selected route, selected locomotives)</li>
 *   <li>Build a {@link PlannedTrainRoute} and persist it through the repository</li>
 *   <li>Compute helper metrics such as distance from start node to wagon pickup node</li>
 * </ul>
 *
 * <p><b>Note:</b> This class assumes repository data has already been loaded and kept in-memory.
 * It does not directly mutate the database except through repository save methods.</p>
 */
public class AssembleAndAssignTrainToRouteService {
    /** Repository singleton used to access loaded domain data and persistence operations. */
    private RailwayRepository railwayRepo;

    /** In-memory map of planned routes indexed by plannedRouteId. */
    private Map<Integer, PlannedRoute> plannedRouteMap = new HashMap<>();

    /** Trains currently available (free) indexed by trainId. */
    private Map<Integer, Train> freeTrainMap;

    /** Train selected by the user for the planned route. */
    private Train selectedTrain;

    /** Locomotives currently in transit: locomotiveId -> (Locomotive, destination LineNode). */
    private Map<Integer, Pair<Locomotive, LineNode>> inTransitLocomotives;

    /** Locomotives currently free/available: locomotiveId -> Locomotive. */
    private Map<Integer, Locomotive> freeLocomotives;

    /** Locomotives selected by the user to assemble the train consist. */
    private Set<Locomotive> plannedLocomotives = new HashSet<>();

    /** All known freights indexed by freightId (includes assigned/unassigned). */
    private Map<Integer, Freight> completeFreightMap;

    /** Freight wagons currently in transit: freightWagonId -> (FreightWagon, destination LineNode). */
    private Map<Integer, Pair<FreightWagon, LineNode>> inTransitFreightWagons;

    /** Planned route selected by the user. */
    private PlannedRoute selectedPlannedRoute;

    /** Freight wagons required by the selected planned route (computed from selected route freights). */
    private Set<FreightWagon> plannedFreightWagons = new HashSet<>();

    /** Freights required by the selected planned route. */
    private Set<Freight> plannedFreights = new HashSet<>();

    /** Railway network graph (LineNodes as vertices, EdgeWeights for distance and electrification). */
    private Graph<LineNode, EdgeWeights> mapGraph;

    /**
     * Creates the service and pulls required data from the {@link RailwayRepository}.
     *
     * @throws SQLException if repository initialization triggers database access failures
     * @throws IOException if repository cannot load configuration/resources
     */
    public AssembleAndAssignTrainToRouteService() throws SQLException, IOException {
        this.railwayRepo = RailwayRepository.getInstance();
        this.freeTrainMap = railwayRepo.getFreeTrainMap();
        setUpPlannedRoutesMap();
        this.inTransitLocomotives = railwayRepo.getInTransitLocomotives();
        this.inTransitFreightWagons = railwayRepo.getInTransitFreightWagons();
        this.freeLocomotives = railwayRepo.getFreeLocomotives();
        this.completeFreightMap = railwayRepo.getCompleteFreightMap();
        this.mapGraph = railwayRepo.getMapGraph();
    }

    /**
     * Loads the planned routes from the repository into {@link #plannedRouteMap} for fast access.
     *
     * @throws SQLException if repository access triggers DB operations that fail
     * @throws IOException if repository access fails due to configuration/resources
     */
    private void setUpPlannedRoutesMap() throws SQLException, IOException {
        Set<PlannedRoute> plannedRoutesSet = railwayRepo.getPlannedRoutes();
        for (PlannedRoute plannedRoute : plannedRoutesSet) {
            plannedRouteMap.put(plannedRoute.getPlannedRouteId(), plannedRoute);
        }
    }


    /**
     * Selects a locomotive given its DTO.
     *
     * <p>Validates that a locomotive DTO is provided and delegates to {@link #selectLocomotive(int)}.</p>
     *
     * @param locomotiveDTO locomotive DTO selected by the UI
     * @throws IllegalArgumentException if {@code locomotiveDTO} is null
     */
    public void selectLocomotive(LocomotiveDTO locomotiveDTO) {
        if (locomotiveDTO == null) {
            throw new IllegalArgumentException("[ERROR] A valid Locomotive must be selected.");
        }
        selectLocomotive(locomotiveDTO.getLocomotiveId());
    }


    /**
     * Selects a free locomotive by its id and adds it to {@link #plannedLocomotives}.
     *
     * <p><b>Note:</b> This method assumes the locomotive exists in {@link #freeLocomotives}.
     * If it does not, {@code null} will be added and may cause errors later.
     * Consider adding a null-check here.</p>
     *
     * @param locomotiveId id of the locomotive to select
     */
    private void selectLocomotive(int locomotiveId) {
        Locomotive locomotive = freeLocomotives.get(locomotiveId);
        plannedLocomotives.add(locomotive);

    }


    /**
     * Selects a train given its DTO.
     *
     * @param trainDTO train DTO selected by the UI
     * @throws IllegalArgumentException if {@code trainDTO} is null
     */
    public void selectTrain(TrainDTO trainDTO) {
        if (trainDTO == null) {
            throw new IllegalArgumentException("[ERROR] A valid train must be selected first");
        }
        selectTrain(trainDTO.getTrainId());

    }

    /**
     * Selects a free train by its id and stores it as {@link #selectedTrain}.
     *
     * @param trainId id of the train to select
     * @throws IllegalArgumentException if no train exists with that id in {@link #freeTrainMap}
     */
    private void selectTrain(int trainId) {
        Train train = freeTrainMap.get(trainId);
        if (train == null) {
            throw new IllegalArgumentException("[ERROR] No train found with id: " + trainId);
        }
        this.selectedTrain = train;

    }

    /**
     * Selects a planned route given its DTO.
     *
     * <p>If the DTO is null, the method does nothing.</p>
     *
     * @param plannedRouteDTO planned route DTO selected by the UI
     */
    public void selectPlannedRoute(PlannedRouteDTO plannedRouteDTO) {
        if (plannedRouteDTO != null) {
            selectPlannedRoute(plannedRouteDTO.getPlannedRouteId());
        }
    }

    /**
     * Selects a planned route by id and builds the set of required freights and freight wagons.
     *
     * <p>Steps performed:</p>
     * <ul>
     *   <li>Clears previously selected planned freights and wagons</li>
     *   <li>Fetches planned route from {@link #plannedRouteMap}</li>
     *   <li>Loads freights required by the planned route</li>
     *   <li>For each freight, loads its wagons from {@link RailwayRepository#getFreightWagonsByFreightId(int)}</li>
     * </ul>
     *
     * @param plannedRouteId id of the planned route to select
     */
    private void selectPlannedRoute(int plannedRouteId) {
        this.plannedFreights.clear();
        this.plannedFreightWagons.clear();
        this.selectedPlannedRoute = plannedRouteMap.get(plannedRouteId);
        this.plannedFreights = selectedPlannedRoute.getPlannedFreights();
        for (Freight freight : plannedFreights) {
           Set<FreightWagon> freightWagons = railwayRepo.getFreightWagonsByFreightId(freight.getFreightId());
            plannedFreightWagons.addAll(freightWagons);
        }


    }

    /**
     * Calculates the shortest-path distance from a given start node to the pickup node (LineNodeA)
     * of the freight associated with a given {@link FreightWagon}.
     *
     * <p>The wagon itself stores {@code freightId}; pickup node is retrieved from {@link #completeFreightMap}.</p>
     *
     * @param startNode starting node (typically the start node of the planned route)
     * @param freightWagon freight wagon whose associated freight pickup location is the destination
     * @return shortest-path distance (meters/km depending on {@link EdgeWeights}) from start to pickup node
     */
    private double calculateDistanceFreightWagon(LineNode startNode, FreightWagon freightWagon) {
        final EdgeWeights zeroWeight = new EdgeWeights(0, true);
        LinkedList<LineNode> shortPath = new LinkedList<>();
        int freightId = freightWagon.getFreightId();
        Freight freight = completeFreightMap.get(freightId);
        LineNode parkedNode = freight.getLineNodeA();
        EdgeWeights lenPath = Algorithms.shortestPath(mapGraph,
                startNode,
                parkedNode,
                EdgeWeights.BY_DISTANCE,
                EdgeWeights.SUM_DISTANCE,
                zeroWeight,
                shortPath);
        return lenPath.getDistance();
    }

    /**
     * Placeholder for locomotive distance logic (e.g., distance from route start node to locomotive location).
     *
     * @param locomotive locomotive to evaluate
     */
    public void calculateDistanceLocomotive(Locomotive locomotive) {

    }

    /**
     * Validates the current selections and persists a new {@link PlannedTrainRoute}.
     *
     * <p>Validation rules:</p>
     * <ul>
     *   <li>A planned route must be selected</li>
     *   <li>A train must be selected</li>
     *   <li>At least one locomotive must be selected</li>
     * </ul>
     *
     * <p>Side effects:</p>
     * <ul>
     *   <li>Marks selected locomotives as selected (UI state)</li>
     *   <li>Marks train as selected</li>
     *   <li>Marks planned route as selected</li>
     *   <li>Saves planned train route in the repository</li>
     * </ul>
     *
     * @throws IllegalArgumentException if any required selection is missing
     */
    public void savePlannedTrainRoute() {
        if (selectedPlannedRoute == null) {
            throw new IllegalArgumentException("[ERROR] A valid PlannedRoute must be selected.");
        }

        if (selectedTrain == null) {
            throw new IllegalArgumentException("[ERROR] A valid Train must be selected.");
        }

        if (plannedLocomotives == null || plannedLocomotives.isEmpty()) {
            throw new IllegalArgumentException("[ERROR] At least one valid Locomotive must be selected.");
        }

        PlannedTrainRoute plannedTrainRoute = new PlannedTrainRoute
                (selectedPlannedRoute,
                selectedTrain,
                plannedFreightWagons,
                plannedLocomotives);

        for (Locomotive locomotive : plannedLocomotives) {
            locomotive.selectLocomotive();
        }

        selectedTrain.selectTrain();

        selectedPlannedRoute.selectRoute();

        railwayRepo.savePlannedTrainRoute(plannedTrainRoute);
    }

    /**
     * Returns all free trains converted to DTOs for UI display.
     *
     * @return map trainId -> TrainDTO for available trains
     * @throws SQLException kept for compatibility with caller signatures (no DB call is done here)
     */
    public Map<Integer, TrainDTO> getAvailableTrainsForDisplay() throws SQLException {
        Map<Integer, TrainDTO> availableTrainsDTO = new HashMap<>();
        for (Train train: freeTrainMap.values()) {
            TrainDTO dto = new TrainDTO(train);
            availableTrainsDTO.put(train.getTrainId(), dto);
        }
        return availableTrainsDTO;
    }

    /**
     * Returns locomotives currently in transit mapped to their destination station DTO.
     *
     * @return map LocomotiveDTO -> StationDTO representing the destination node
     */
    public Map<LocomotiveDTO, StationDTO> getInTransitLocomotivesForDisplay() {
        Map<LocomotiveDTO, StationDTO> map = new HashMap<>();
        for (Map.Entry<Integer, Pair<Locomotive, LineNode>> e : inTransitLocomotives.entrySet()) {
            Pair<Locomotive, LineNode> pair = e.getValue();
            if (pair == null) continue;

            Locomotive loco = pair.getKey();
            LineNode node = pair.getValue();

            if (loco == null || node == null) continue;

            StationDTO stationDTO = new StationDTO(node);

            LocomotiveDTO locoDTO = new LocomotiveDTO(loco);

            map.put(locoDTO, stationDTO);
        }
        return map;
    }

    /**
     * Returns all free locomotives (not already selected) as DTOs for UI display.
     *
     * @return map locomotiveId -> LocomotiveDTO
     */
    public Map<Integer, LocomotiveDTO> getFreeLocomotivesForDisplay() {
        Map<Integer, LocomotiveDTO> map = new HashMap<>();
        for (Locomotive loco : freeLocomotives.values()) {
            if (!loco.isSelected()) {
                LocomotiveDTO locoDTO = new LocomotiveDTO(loco);
                map.put(locoDTO.getLocomotiveId(), locoDTO);
            }
        }
        return map;
    }

    /**
     * Returns all planned routes as DTOs for UI display.
     *
     * @return map plannedRouteId -> PlannedRouteDTO
     * @throws SQLException kept for compatibility with caller signatures (no DB call is done here)
     */
    public Map<Integer, PlannedRouteDTO> getAvailablePlannedRoutesForDisplay() throws SQLException {
        Map<Integer, PlannedRouteDTO> map = new HashMap<>();
        for(PlannedRoute plannedRoute: plannedRouteMap.values()) {
            if (!plannedRoute.isSelected()) {
                PlannedRouteDTO dto = new PlannedRouteDTO(plannedRoute);
                map.put(dto.getPlannedRouteId(), dto);
            }
        }
        return map;
    }


    /**
     * Builds a display list of all wagons required by the selected planned route, enriched with:
     * <ul>
     *   <li>The station where the wagon is currently parked (freight pickup node)</li>
     *   <li>The distance from the planned route start node to that station</li>
     * </ul>
     *
     * <p>The result list is sorted by ascending distance.</p>
     *
     * @return list of entries (FreightWagonDTO -> (StationDTO, distance))
     * @throws SQLException kept for compatibility with caller signatures
     * @throws NullPointerException if {@link #selectedPlannedRoute} is not selected
     */
    public List<Map.Entry<FreightWagonDTO, Pair<StationDTO, Double>>> getRequiredWagonsForDisplay() throws SQLException {
        if (selectedPlannedRoute == null) {
            throw new NullPointerException("[ERROR] Please select a planned route first.");
        }

        LineNode startNode = selectedPlannedRoute.getStartNode();

        List<Map.Entry<FreightWagonDTO, Pair<StationDTO, Double>>> list = new ArrayList<>();
        for (FreightWagon fw : plannedFreightWagons) {
            double distance = calculateDistanceFreightWagon(startNode, fw);
            StationDTO stDTO = new StationDTO(getParkedLineNode(fw));
            FreightWagonDTO dto = new FreightWagonDTO(fw);
            list.add(new AbstractMap.SimpleEntry<>(dto, new Pair<>(stDTO, distance)));
        }

        list.sort(Comparator.comparingDouble(e -> e.getValue().getValue()));
        return list;
    }

    /**
     * Returns the node where a given wagon is parked (freight pickup node).
     *
     * @param fw freight wagon
     * @return pickup node for the wagon's freight (LineNodeA)
     */
    private LineNode getParkedLineNode(FreightWagon fw) {
        int freightId = fw.getFreightId();
        Freight freight = completeFreightMap.get(freightId);
        LineNode node = freight.getLineNodeA();
        return node;
    }

    /**
     * Returns freight wagons currently in transit mapped to their destination station DTO.
     *
     * @return map FreightWagonDTO -> StationDTO representing the destination node
     * @throws SQLException kept for compatibility with caller signatures
     */
    public Map<FreightWagonDTO, StationDTO> getInTransitFreightWagonsForDisplay() throws SQLException {
        Map<FreightWagonDTO, StationDTO> map = new HashMap<>();
        for (Map.Entry<Integer, Pair<FreightWagon, LineNode>> e : inTransitFreightWagons.entrySet()) {
            Pair<FreightWagon, LineNode> pair = e.getValue();
            if (pair == null) continue;

            FreightWagon fw = pair.getKey();
            LineNode node = pair.getValue();

            if (fw == null || node == null) continue;

            StationDTO stationDTO = new StationDTO(node);

            FreightWagonDTO fwDTO = new FreightWagonDTO(fw);

            map.put(fwDTO, stationDTO);
        }
        return map;
    }

    /**
     * Returns the locomotives selected by the user as DTOs for UI display.
     *
     * @return set of selected locomotives DTOs
     */
    public Set<LocomotiveDTO> getSelectedLocomotivesForDisplay() {
        Set<LocomotiveDTO> selectedLocomotives = new HashSet<>();
        for(Locomotive loco: plannedLocomotives) {
            LocomotiveDTO dto = new LocomotiveDTO(loco);
            selectedLocomotives.add(dto);
        }
        return selectedLocomotives;
    }
}
