package dtoFM;

import domainFM.Freight;
import domainFM.LineNode;
import domainFM.PlannedRoute;

import java.util.LinkedList;
import java.util.Set;

/**
 * Data Transfer Object (DTO) for exposing a {@link PlannedRoute} to the UI/API layers.
 *
 * <p>This DTO is a read-only projection of a domain {@code PlannedRoute}, containing:</p>
 * <ul>
 *   <li>{@link #plannedRouteId}: unique identifier of the planned route</li>
 *   <li>{@link #plannedRouteNodes}: ordered list of stations/stops along the route</li>
 *   <li>{@link #plannedFreights}: set of freights assigned to the route</li>
 *   <li>{@link #routeSteps}: ordered list of route steps (e.g., load/unload actions)</li>
 * </ul>
 *
 * <p>Note: although fields are {@code final}, the collections themselves are mutable
 * ({@link LinkedList}, {@link Set}). If you want stronger immutability, consider
 * copying and/or wrapping collections with {@code Collections.unmodifiableList/set()}.</p>
 */
public class PlannedRouteDTO {

    /** Unique identifier for this planned route instance. */
    private final int plannedRouteId;

    /** Ordered list of route nodes/stops in the planned route. */
    private final LinkedList<StationDTO> plannedRouteNodes;

    /** Freights that are part of this planned route. */
    private final Set<FreightDTO> plannedFreights;

    /** Ordered list of route steps (e.g., load/unload actions) associated with the route. */
    private LinkedList<RouteStepDTO> routeSteps;

    /**
     * Builds a {@code PlannedRouteDTO} from a domain {@link PlannedRoute}.
     *
     * @param pRoute the domain planned route to map into a DTO
     * @throws NullPointerException if {@code pRoute} is {@code null}
     */
    public PlannedRouteDTO(PlannedRoute pRoute) {
        this.plannedRouteId = pRoute.getPlannedRouteId();
        this.plannedRouteNodes = pRoute.getStationDTOList();
        this.plannedFreights = pRoute.getFreightDTOList();
        this.routeSteps = pRoute.getRouteSteps();
    }

    /** @return the planned route identifier */
    public int getPlannedRouteId() {
        return plannedRouteId;
    }

    /** @return ordered list of stations in the planned route */
    public LinkedList<StationDTO> getPlannedRouteNodes() {
        return plannedRouteNodes;
    }

    /** @return set of freights assigned to the planned route */
    public Set<FreightDTO> getPlannedFreights() {
        return plannedFreights;
    }

    /** @return ordered list of route steps (load/unload/move actions) */
    public LinkedList<RouteStepDTO> getRouteSteps() {
        return routeSteps;
    }

    /**
     * @return a compact string representation for logging/debugging
     */
    @Override
    public String toString() {
        return "PlannedRoute [" + plannedRouteId + "]";
    }
}
