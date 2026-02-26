package domainFM;

import dtoFM.FreightDTO;
import dtoFM.RouteStepDTO;
import dtoFM.StationDTO;

import java.util.*;

/**
 * Domain entity representing a route planned by a user.
 * <p>
 * A planned route contains:
 * <ul>
 *   <li>A unique identifier assigned at creation time.</li>
 *   <li>An ordered list of {@link LineNode} stops (the route path).</li>
 *   <li>The set of {@link Freight} items included in the route.</li>
 *   <li>An ordered list of {@link RouteStepDTO} describing load/unload actions along the route.</li>
 * </ul>
 * </p>
 * <p>
 * The identifier is generated using a simple in-memory counter ({@code NEXT_ID}).
 * This means IDs reset when the application restarts and are not safe for
 * multi-threaded environments unless additional synchronization is added.
 * </p>
 */
public class PlannedRoute {
    /** Next route id to assign (in-memory incremental counter). */
    private static int NEXT_ID = 1;
    /** Unique identifier for this planned route instance. */
    private final int plannedRouteId;
    /** Ordered list of route nodes/stops in the planned route. */
    private final LinkedList<LineNode> plannedRouteNodes;
    /** Freights that are part of this planned route. */
    private final Set<Freight> plannedFreights;
    /** Ordered list of route steps (e.g., load/unload actions) associated with the route. */
    private LinkedList<RouteStepDTO> routeSteps;

    private boolean isSelected = false;

    private LinkedList<LineNode> fullVertexPath = new LinkedList<>();
    private LinkedList<RailLine> fullRailLinePath = new LinkedList<>();
    private List<Boolean> directions;

    /**
     * Creates a new {@code PlannedRoute} and assigns it a new identifier.
     *
     * @param plannedRouteNodes ordered list of {@link LineNode} stops for the route
     * @param plannedFreights   set of {@link Freight} items included in the route
     * @param routeSteps        ordered list of {@link RouteStepDTO} actions (load/unload) in the route
     *
     * @throws IllegalArgumentException if {@code plannedRouteNodes} or {@code plannedFreights} is {@code null}
     */
    public PlannedRoute(LinkedList<LineNode> plannedRouteNodes, Set<Freight> plannedFreights, LinkedList<RouteStepDTO> routeSteps) {
        this.plannedRouteId = NEXT_ID++;
        this.plannedRouteNodes = plannedRouteNodes;
        this.plannedFreights = plannedFreights;
        this.routeSteps = routeSteps;
    }

    /**
     * Returns this route's unique identifier.
     *
     * @return planned route id
     */
    public int getPlannedRouteId() {
        return plannedRouteId;
    }

    /**
     * Returns the ordered list of nodes/stops for this route.
     *
     * @return planned route nodes
     */
    public LinkedList<LineNode> getPlannedRouteNodes() {
        return plannedRouteNodes;
    }

    /**
     * Returns the set of freights included in this route.
     *
     * @return planned freights
     */
    public Set<Freight> getPlannedFreights() {
        return plannedFreights;
    }

    /**
     * Returns the ordered list of route steps (load/unload actions).
     *
     * @return route steps
     */
    public LinkedList<RouteStepDTO> getRouteSteps() {
        return routeSteps;
    }

    /**
     * Sets the ordered list of route steps for this route.
     *
     * @param routeSteps ordered list of {@link RouteStepDTO} actions
     */
    public void setRouteSteps(LinkedList<RouteStepDTO> routeSteps) {
        this.routeSteps = routeSteps;
    }

    public LineNode getStartNode() {
        return plannedRouteNodes.getFirst();
    }

    public void selectRoute(){
        this.isSelected = true;
    }

    public LinkedList<StationDTO> getStationDTOList () {
        LinkedList<StationDTO> stationDTOs = new LinkedList<>();
        for (LineNode node : plannedRouteNodes) {
            StationDTO dto = new StationDTO(node);
            stationDTOs.add(dto);
        }

        return stationDTOs;
    }

    public Set<FreightDTO> getFreightDTOList () {
        Set<FreightDTO> freightDTOs = new LinkedHashSet<>();
        for (Freight freight : plannedFreights) {
            FreightDTO dto = new FreightDTO(freight);
            freightDTOs.add(dto);
        }

        return freightDTOs;
    }

    public void setFullVertexPath(LinkedList<LineNode> fullVertexPath) {
        this.fullVertexPath = fullVertexPath;
    }

    public void setFullRailLinePath(LinkedList<RailLine> fullRailLinePath) {
        this.fullRailLinePath = fullRailLinePath;
    }

    public LinkedList<LineNode> getFullVertexPath() {
        return fullVertexPath;
    }

    public LinkedList<RailLine> getFullRailLinePath() {
        return fullRailLinePath;
    }

    public List<Boolean> getRailLineDirections() {
        return directions;
    }

    public void setDirections(List<Boolean> directions) {
        this.directions = directions;
    }

    public boolean isSelected() {
        return isSelected;
    }
}
