package serviceFM;

import domainFM.Freight;
import domainFM.LineNode;
import domainFM.PlannedRoute;
import domainFM.FreightStatus;
import dtoFM.FreightDTO;
import dtoFM.RouteStepDTO;
import graphs.Algorithms;
import graphs.EdgeWeights;
import graphs.Graph;
import reposFM.RailwayRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

/**
 * Service responsible for building a planned railway route by selecting freights
 * and generating the corresponding sequence of {@link LineNode} stops.
 * <p>
 * The service maintains:
 * <ul>
 *   <li>A list of planned route nodes (ordered) representing the route path.</li>
 *   <li>A status map for each freight (pickup → deliver → unavailable).</li>
 *   <li>An action timeline (human-readable) describing pickup/delivery actions.</li>
 *   <li>A list of {@link RouteStepDTO} describing each route step.</li>
 *   <li>A set of selected freights for the planned route.</li>
 * </ul>
 * </p>
 * <p>
 * When the user selects a freight:
 * <ul>
 *   <li>If freight status is {@code TOPICKUP}, the pickup node is appended.</li>
 *   <li>If freight status is {@code TODELIEVER}, the delivery node is appended.</li>
 *   <li>The selected node must be reachable from the last route node, otherwise an exception is thrown.</li>
 *   <li>The freight status advances to the next stage.</li>
 * </ul>
 * </p>
 */
public class PlanARouteService {
    /** Repository used to load the network graph and persist planned routes. */
    private RailwayRepository railwayRepo;

    /** Graph representing the railway network. */
    private Graph<LineNode, EdgeWeights> mapGraph;

    /** Map of node identifiers to {@link LineNode} instances. */
    private Map<Integer, LineNode> lineNodeMap;

    /** Ordered list of nodes that compose the planned route. */
    private LinkedList<LineNode> plannedRouteNodes;

    /** Map of freight identifiers to {@link Freight} instances. */
    private Map<Integer, Freight> freightMap;

    /** Current status for each freight. */
    private Map<Freight, FreightStatus> freightStatusMap;

    /** Human-readable actions (pickup/dropoff) corresponding to user selections. */
    private LinkedList<String> actionTimeLine;

    /** DTO steps that represent route actions in a structured format. */
    private LinkedList<RouteStepDTO> routeStepDTOs;

    /** Freights included in the planned route. */
    private Set<Freight> plannedFreights;

    /**
     * Creates a new planning service instance by loading data from the repository.
     *
     * @throws SQLException if repository/database access fails
     * @throws IOException  if configuration/resources cannot be loaded
     */
    public PlanARouteService() throws SQLException, IOException {
        this.railwayRepo = RailwayRepository.getInstance();
        this.mapGraph = railwayRepo.getMapGraph();
        this.lineNodeMap = railwayRepo.getLineNodeMap();
        this.plannedRouteNodes = new LinkedList<>();
        this.freightMap = railwayRepo.getUnassignedFreightMap();
        this.freightStatusMap = new HashMap();
        initFreightStatusMap();
        this.actionTimeLine = new LinkedList<>();
        this.plannedFreights = new HashSet<>();
        this.routeStepDTOs = new LinkedList<>();
    }


    /**
     * Initializes {@link #freightStatusMap} with all repository freights set to {@link FreightStatus#TOPICKUP}.
     *
     * @throws SQLException if freight data cannot be accessed (kept for compatibility with caller signature)
     */
    public void initFreightStatusMap() throws SQLException {
        for (Freight freight : freightMap.values()) {
            freightStatusMap.put(freight, FreightStatus.TOPICKUP);
        }
    }

    /**
     * Selects a freight (by DTO id) and adds the appropriate next stop (pickup or delivery)
     * to the planned route.
     *
     * @param freightDTO DTO representing the freight selected by the user
     *
     * @throws IllegalArgumentException if the freight cannot be found or is {@code null}
     * @throws IllegalStateException    if the next stop is unreachable or freight is not available
     */
    public void selectFreight(FreightDTO freightDTO) {
        int freightId = freightDTO.getFreightId();
        Freight freight = freightMap.get(freightId);
        chooseFreightPoint(freight);
    }

    /**
     * Based on the current {@link FreightStatus} of the given freight, chooses the correct
     * next node (pickup or dropoff), validates reachability, records the action, and advances
     * freight status.
     *
     * <ul>
     *   <li>{@code TOPICKUP}: adds {@code freight.getLineNodeA()}</li>
     *   <li>{@code TODELIEVER}: adds {@code freight.getLineNodeB()}</li>
     *   <li>{@code NOTAVAILABLE}: throws</li>
     * </ul>
     *
     * @param freight freight to process
     *
     * @throws IllegalArgumentException if freight is {@code null} or not tracked in {@link #freightStatusMap}
     * @throws IllegalStateException    if the chosen next node is unreachable from the last planned node
     *                                  or if the freight is already completed
     */
    public void chooseFreightPoint(Freight freight) {
        if (freight == null) {
            throw new IllegalArgumentException("Freight cannot be null");
        }

        FreightStatus status = freightStatusMap.get(freight);
        if (status == null) {
            throw new IllegalArgumentException(
                    "Freight " + freight + " is not tracked in freightMap. Call setFreightMap() first (or add it explicitly)."
            );
        }

        switch (status) {
            case TOPICKUP -> {
                LineNode next = freight.getLineNodeA();
                ensureReachableFromLast(next);                 // <-- CHECK FIRST
                if (plannedRouteNodes.isEmpty() || !plannedRouteNodes.getLast().equals(next)) {
                    plannedRouteNodes.add(next);
                }
                addToActionTimeLine(freight); // add it to the output string
                plannedFreights.add(freight);
                freightStatusMap.put(freight, status.next());
            }
            case TODELIEVER -> {
                LineNode next = freight.getLineNodeB();
                ensureReachableFromLast(next);                 // <-- CHECK FIRST
                if (plannedRouteNodes.isEmpty() || !plannedRouteNodes.getLast().equals(next)) {
                    plannedRouteNodes.add(next);
                }
                addToActionTimeLine(freight); // add it to the output string
                freightStatusMap.put(freight, status.next());
            }
            case NOTAVAILABLE -> {
                throw new IllegalStateException("This freight is not available (already completed).");
            }
        }
    }

    /**
     * Returns the current planned route nodes in insertion order.
     *
     * @return planned route node list
     */
    public LinkedList<LineNode> getPlannedRoute() {
        return plannedRouteNodes;
    }

    /**
     * Returns the full freight status map (including unavailable or already assigned freights).
     *
     * @return map of freights to their status
     */
    public Map<Freight, FreightStatus> getCompleteFreightMap() {
        return freightStatusMap;
    }

    /**
     * Returns only freights that are not assigned to a route and are in {@link FreightStatus#TOPICKUP}
     * or {@link FreightStatus#TODELIEVER}.
     *
     * @return filtered map of available freights to their current status
     */
    public Map<Freight, FreightStatus> getAvaialbleFreightMap() {
        Map<Freight, FreightStatus> available = new HashMap<>();

        for (Map.Entry<Freight, FreightStatus> entry : freightStatusMap.entrySet()) {
            FreightStatus status = entry.getValue();
            if (!(entry.getKey().isAssignedToRoute())){
                if (status == FreightStatus.TOPICKUP || status == FreightStatus.TODELIEVER) {
                    available.put(entry.getKey(), status);
                }
            }
        }

        return available;
    }

    /**
     * Returns the list of human-readable action strings.
     *
     * @return action timeline
     */
    public LinkedList<String> getActionTimeLine() {
        return actionTimeLine;
    }

    /**
     * Adds a pickup or delivery action for the given freight to the timeline and to the DTO step list,
     * based on its current status.
     *
     * @param freight freight for which the action should be recorded
     *
     * @throws IllegalArgumentException if freight is {@code null} or not tracked
     * @throws IllegalStateException    if freight is {@link FreightStatus#NOTAVAILABLE}
     */
    public void addToActionTimeLine(Freight freight) {
        if (freight == null) throw new IllegalArgumentException("Freight cannot be null");

        FreightStatus status = freightStatusMap.get(freight);
        if (status == null) {
            throw new IllegalArgumentException("Freight not tracked. Call setFreightMap() first.");
        }

        switch (status) {
            case TOPICKUP -> {
                RouteStepDTO stepDTO = new RouteStepDTO(freight.getLineNodeA().getName(),
                        freight.getFreightId(),
                        RouteStepDTO.ActionType.LOAD);
                routeStepDTOs.add(stepDTO);
                actionTimeLine.add(String.format(
                        "Pick up freight %s at %s",
                        freight.getFreightId(), freight.getLineNodeA().getName()
                ));
            }
            case TODELIEVER -> {
                RouteStepDTO stepDTO = new RouteStepDTO(freight.getLineNodeB().getName(),
                        freight.getFreightId(),
                        RouteStepDTO.ActionType.UNLOAD);
                routeStepDTOs.add(stepDTO);
                actionTimeLine.add(String.format(
                        "Drop off freight %s at %s",
                        freight.getFreightId(), freight.getLineNodeB().getName()
                ));

            }
            case NOTAVAILABLE -> throw new IllegalStateException("Freight is NOTAVAILABLE (already completed).");
        }
    }


    /**
     * Checks whether {@code lineNodeTo} is reachable from {@code lineNodeFrom} by performing
     * a depth-first search on {@link #mapGraph}.
     *
     * @param lineNodeFrom origin node
     * @param lineNodeTo   destination node
     * @return {@code true} if destination is reachable, {@code false} otherwise
     */
    public boolean checkIfNextNodeIsReachable(LineNode lineNodeFrom, LineNode lineNodeTo) {
        if (lineNodeFrom == null || lineNodeTo == null) return false;

        LinkedList<LineNode> reachable = Algorithms.DepthFirstSearch(mapGraph, lineNodeFrom);

        if (reachable == null) return false;

        for (LineNode n : reachable) {
            if (n.equals(lineNodeTo)) return true;
        }
        return false;
    }

    /**
     * Ensures that the next node is reachable from the last node in {@link #plannedRouteNodes}.
     * If the planned route is empty, the next node is always allowed.
     *
     * @param nextNode candidate next node
     * @throws IllegalArgumentException if nextNode is {@code null}
     * @throws IllegalStateException    if nextNode is not reachable from the last planned node
     */
    public void ensureReachableFromLast(LineNode nextNode) {
        if (nextNode == null) throw new IllegalArgumentException("Next node cannot be null");

        // If route is empty, any first node allowed (start node)
        if (plannedRouteNodes.isEmpty()) return;

        LineNode from = plannedRouteNodes.getLast();
        boolean reachable = checkIfNextNodeIsReachable(from, nextNode);

        if (!reachable) {
            throw new IllegalStateException(
                    "Next stop " + nextNode + " is not reachable from last stop " + from
            );
        }
    }

    /**
     * Returns the current list of route step DTOs.
     *
     * @return route step DTO list
     */
    public LinkedList<RouteStepDTO> getRouteSteps() {
        return routeStepDTOs;
    }

    /**
     * Builds a map of all freights to a user-facing action label indicating the current required action.
     * <p>
     * Labels are based on status:
     * <ul>
     *   <li>{@code TOPICKUP}: "Pick up at ..."</li>
     *   <li>{@code TODELIEVER}: "Drop off at ..."</li>
     *   <li>{@code NOTAVAILABLE}: "Not available"</li>
     * </ul>
     * </p>
     *
     * @return map of freight DTOs to action labels
     * @throws IllegalStateException if no freights exist in the status map
     */
    public Map<FreightDTO, String> getAvailableFreightActions() {

        Map<FreightDTO, String> actions = new HashMap<>();
        if (freightStatusMap.isEmpty()) {
            throw new IllegalStateException("No available freights for selection.");
        }

        for (Map.Entry<Freight, FreightStatus> entry : freightStatusMap.entrySet()) {

            Freight freight = entry.getKey();
            FreightDTO dto = new FreightDTO(freight);

            FreightStatus st = entry.getValue();

            if (st == FreightStatus.NOTAVAILABLE) {
                break;
            }

            if (freight.isAssignedToRoute()) {
                break;
            }

            String label = switch (st) {
                case TOPICKUP -> "Pick up at [" + freight.getLineNodeA().getName() + "]";
                case TODELIEVER -> "Drop off at [" + freight.getLineNodeB().getName() + "]";
                case NOTAVAILABLE -> "Not available";
            };
            actions.put(dto, label);
        }
        return actions;
    }

    /**
     * Finalizes and persists the planned route.
     * <p>
     * Validations performed:
     * <ul>
     *   <li>At least two route nodes must exist.</li>
     *   <li>At least one freight must be selected.</li>
     *   <li>No freight may remain in {@link FreightStatus#TODELIEVER} when finishing.</li>
     * </ul>
     * </p>
     *
     * @throws IllegalStateException if route validations fail
     * @throws NullPointerException  if no freights were selected (consider changing to IllegalStateException)
     */
    public void finishPlannedRoute() {

        if (plannedRouteNodes == null || plannedRouteNodes.isEmpty()) {
            throw new IllegalStateException("Planned route is empty, at least two lineNodes are required.");

        }

        // must include at least 1 freight
        if (plannedFreights == null || plannedFreights.isEmpty()) {
            throw new NullPointerException("No freights selected for route");
        }

        for (Map.Entry<Freight, FreightStatus> entry : freightStatusMap.entrySet()) {
            Freight freight = entry.getKey();
            FreightStatus status = entry.getValue();

            // rule: no picked-up freight can remain undelivered
            if (status == FreightStatus.TODELIEVER) {
                throw new IllegalStateException(
                        String.format("Freight %d must be delivered before finishing the planned route.",
                                freight.getFreightId())
                );
            }
        }

        PlannedRoute plannedRoute = new PlannedRoute(plannedRouteNodes, plannedFreights, routeStepDTOs);

        railwayRepo.savePlannedRoute(plannedRoute);
        for (Freight freight : plannedFreights) {
            freight.assignToRoute();
        }
    }

}
