package controllerFM;

import domain.Pair;
import domainFM.FreightWagon;
import dtoFM.*;
import serviceFM.AssembleAndAssignTrainToRouteService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Controller for the "Assemble and Assign Train to Route" use case.
 *
 * <p>This controller is a thin layer between the UI and the service layer
 * ({@link AssembleAndAssignTrainToRouteService}). Its responsibilities are:</p>
 * <ul>
 *   <li>Expose read operations needed by the UI (available trains, routes, locomotives, wagons)</li>
 *   <li>Forward user selections (train/route/locomotives) to the service</li>
 *   <li>Trigger persistence of the assembled {@code PlannedTrainRoute}</li>
 * </ul>
 *
 * <p>The controller does not contain business rules; it delegates validation and
 * domain logic to the service.</p>
 */
public class AssembleAndAssignTrainToRouteController {
    /** Service that implements the business logic for assembling and assigning a train to a route. */
    private AssembleAndAssignTrainToRouteService service;

    /**
     * Creates a new controller and initializes its underlying service.
     *
     * @throws SQLException if the service/repository initialization hits database errors
     * @throws IOException if the service/repository cannot load required configuration/resources
     */
    public AssembleAndAssignTrainToRouteController() throws SQLException, IOException {
        this.service = new AssembleAndAssignTrainToRouteService();

    }

    /**
     * Returns all currently free trains available to be assigned to a planned route.
     *
     * @return map of trainId -> {@link TrainDTO}
     * @throws SQLException kept for compatibility with upstream signatures
     */
    public Map<Integer, TrainDTO> getAvailableTrains() throws SQLException {
        return service.getAvailableTrainsForDisplay();
    }


    /**
     * Returns freight wagons that are currently in transit, mapped to their destination station.
     *
     * @return map of {@link FreightWagonDTO} -> {@link StationDTO} (destination station)
     * @throws SQLException if underlying data access fails (depending on service/repository behavior)
     */
    public Map<FreightWagonDTO, StationDTO> getInTransitFreightWagons() throws SQLException {
        return service.getInTransitFreightWagonsForDisplay();
    }

    /**
     * Returns the freight wagons required for the currently selected planned route,
     * enriched with the wagon's parked station and distance from the route start node.
     *
     * <p>Each entry is:</p>
     * <ul>
     *   <li>Key: {@link FreightWagonDTO}</li>
     *   <li>Value: {@link Pair} of ( {@link StationDTO} parkedStation, {@code Double} distance )</li>
     * </ul>
     *
     * <p>The returned list is typically sorted by ascending distance in the service.</p>
     *
     * @return list of entries mapping wagons to (station, distance)
     * @throws SQLException if underlying data access fails (depending on service/repository behavior)
     */
    public List<Map.Entry<FreightWagonDTO, Pair<StationDTO, Double>>> getRequiredFreightWagons() throws SQLException {
        return service.getRequiredWagonsForDisplay();
    }

    /**
     * Returns locomotives currently in transit, mapped to their destination station.
     *
     * @return map of {@link LocomotiveDTO} -> {@link StationDTO} (destination station)
     */
    public Map<LocomotiveDTO, StationDTO> getInTransitLocomotives() {
        return service.getInTransitLocomotivesForDisplay();
    }

    /**
     * Returns locomotives that are currently free (available) for selection.
     *
     * @return map of locomotiveId -> {@link LocomotiveDTO}
     */
    public Map<Integer, LocomotiveDTO> getFreeLocomotives(){
        return service.getFreeLocomotivesForDisplay();
    }

    /**
     * Returns planned routes available to assign a train to.
     *
     * @return map of plannedRouteId -> {@link PlannedRouteDTO}
     * @throws SQLException kept for compatibility with upstream signatures
     */
    public Map<Integer, PlannedRouteDTO> getAvailablePlannedRoutes() throws SQLException {
        return service.getAvailablePlannedRoutesForDisplay();
    }

    /**
     * Selects a train for the planned train route being assembled.
     *
     * @param trainDTO train selected by the UI
     * @throws SQLException kept for compatibility with upstream signatures
     * @throws IllegalArgumentException if the service rejects the selection (e.g., null train or not found)
     */
    public void selectTrain(TrainDTO trainDTO) throws SQLException {
        service.selectTrain(trainDTO);
    }

    /**
     * Selects a locomotive to be included in the planned train route being assembled.
     *
     * @param locomotiveDTO locomotive selected by the UI
     * @throws IllegalArgumentException if the service rejects the selection (e.g., null locomotive)
     */
    public void selectLocomotive(LocomotiveDTO locomotiveDTO) {
        service.selectLocomotive(locomotiveDTO);
    }

    /**
     * Selects the planned route that the train will be assigned to.
     *
     * @param plannedRouteDTO planned route selected by the UI
     */
    public void selectPlannedRoute(PlannedRouteDTO plannedRouteDTO) {
        service.selectPlannedRoute(plannedRouteDTO);
    }

    /**
     * Returns the locomotives selected so far by the user (for UI display).
     *
     * @return set of selected locomotives as DTOs
     */
    public Set<LocomotiveDTO> getSelectedLocomotives() {
        return service.getSelectedLocomotivesForDisplay();
    }

    /**
     * Persists the assembled planned train route.
     *
     * <p>Validation (selected planned route, selected train, selected locomotives) is performed
     * in the service layer.</p>
     *
     * @throws IllegalArgumentException if required selections are missing
     */
    public void savePlannedTrainRoute(){
        service.savePlannedTrainRoute();
    }

}
