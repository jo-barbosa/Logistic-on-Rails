package controllerFM;


import dtoFM.FreightDTO;
import dtoFM.RouteStepDTO;
import serviceFM.PlanARouteService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

/**
 * Controller responsible for orchestrating the "Plan a Route" use case.
 * <p>
 * This controller acts as a thin layer between the UI and {@link PlanARouteService},
 * exposing methods to:
 * <ul>
 *   <li>List the available freight actions the user can select (pickup/dropoff).</li>
 *   <li>Register a freight selection and update the planned route state.</li>
 *   <li>Retrieve route steps and a textual action timeline for UI display.</li>
 *   <li>Finalize and persist a planned route.</li>
 * </ul>
 * </p>
 * <p>
 * Business rule validations and route reachability checks are performed by the service.
 * This controller captures runtime exceptions thrown by the service and converts them
 * into {@code boolean} outcomes for UI convenience.
 * </p>
 */
public class PlanARouteController {

    /** Service that contains the business logic for planning a route. */
    private PlanARouteService service;

    /**
     * Constructs a new controller and initializes its underlying service.
     *
     * @throws SQLException if repository/database access fails during service initialization
     * @throws IOException  if configuration/resources cannot be loaded during service initialization
     */
    public PlanARouteController() throws SQLException, IOException {
        this.service = new PlanARouteService();
    }

    /**
     * Returns a map of available freight actions that can be selected by the user.
     * <p>
     * Each entry contains:
     * <ul>
     *   <li>A {@link FreightDTO} representing the freight.</li>
     *   <li>A user-facing label describing the action (e.g., "Pick up at ...", "Drop off at ...").</li>
     * </ul>
     * </p>
     *
     * @return map of freight DTOs to their current action label
     * @throws IllegalStateException if no freights are available for selection (as defined by the service)
     */
    public Map<FreightDTO, String> getAvailableFreightActions() {
        return service.getAvailableFreightActions();
    }

    /**
     * Selects the given freight in the planning workflow.
     * <p>
     * The underlying service will:
     * <ul>
     *   <li>Determine whether the freight requires pickup or dropoff next.</li>
     *   <li>Validate that the next stop is reachable from the last planned stop.</li>
     *   <li>Append the stop to the planned route, record timeline/steps, and advance freight status.</li>
     * </ul>
     * </p>
     *
     * @param freightDTO the freight selected by the user
     * @return {@code true} if the selection was processed successfully; {@code false} if the service rejected
     *         the selection due to validation or business rule violations
     */
    public void selectFreight(FreightDTO freightDTO) {
        service.selectFreight(freightDTO);
    }

    /**
     * Returns the current list of structured route steps produced by freight selections.
     *
     * @return ordered list of {@link RouteStepDTO} representing route actions (load/unload)
     */
    public LinkedList<RouteStepDTO> getRouteSteps() {
        return service.getRouteSteps();
    }

    /**
     * Returns the current human-readable action timeline produced by freight selections.
     *
     * @return ordered list of action strings (e.g., "Pick up freight ... at ...")
     */
    public LinkedList<String> getActionTimeLine() {
        return service.getActionTimeLine();
    }

    /**
     * Finalizes and persists the planned route.
     * <p>
     * The service typically validates:
     * <ul>
     *   <li>Route contains a minimum number of nodes.</li>
     *   <li>At least one freight was selected.</li>
     *   <li>No selected freight remains undelivered.</li>
     * </ul>
     * </p>
     *
     * @return {@code true} if the route was successfully finalized and saved; {@code false} otherwise
     */
    public void planRoute() {
        service.finishPlannedRoute();
    }

}
