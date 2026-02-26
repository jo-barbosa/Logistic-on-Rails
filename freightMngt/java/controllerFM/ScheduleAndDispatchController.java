package controllerFM;

import dtoFM.PlannedTrainRouteDTO;
import dtoFM.ScheduleDTO;
import dtoFM.StationDTO;
import serviceFM.ScheduleService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * Controller for the Schedule & Dispatch use case.
 *
 * <p>This controller acts as a thin layer between the UI and the
 * {@link ScheduleService}. It exposes operations to:</p>
 * <ul>
 *   <li>List available planned train routes (for scheduling)</li>
 *   <li>Trigger automatic scheduling/dispatch of a planned train route</li>
 *   <li>List active schedules for display</li>
 * </ul>
 *
 * <p>The controller does not implement business logic; it delegates all work
 * to the service layer.</p>
 */
public class ScheduleAndDispatchController {
    /** Service containing the scheduling and dispatch business logic. */
    private ScheduleService service;

    /**
     * Builds the controller and initializes the underlying service.
     *
     * @throws SQLException if repository/service DB access fails during initialization
     * @throws IOException if configuration loading fails (e.g., repository initialization)
     */
    public ScheduleAndDispatchController() throws SQLException, IOException {
        this.service = new ScheduleService();
    }

    /**
     * Retrieves planned train routes in DTO form, suitable for UI listing.
     *
     * @return map of plannedTrainRouteId to {@link PlannedTrainRouteDTO}
     */
    public Map<Integer, PlannedTrainRouteDTO> getPlannedTrainRoutesForDisplay() {
        return service.getPlannedTrainRoutesForDisplay();
    }

    /**
     * Automatically schedules and dispatches a planned train route.
     *
     * <p>This delegates to the service which typically:</p>
     * <ul>
     *   <li>Computes the route path (shortest path between stops)</li>
     *   <li>Persists route and route segments in the database</li>
     *   <li>Associates freights and locomotives to the train</li>
     *   <li>Creates an active schedule entry</li>
     * </ul>
     *
     * @param plannedTrainRouteId identifier of the planned train route to schedule
     * @throws SQLException if any database operation fails during scheduling
     * @throws IllegalArgumentException if the id does not correspond to any planned train route
     */
    public void automaticScheduleTrainRoute(int plannedTrainRouteId) throws SQLException {
        service.automaticScheduleTrainRoute(plannedTrainRouteId);
    }

    public void manualScheduleTrainRoute(int plannedTrainRouteId) throws SQLException {
        service.manualScheduleTrainRoute(plannedTrainRouteId);
    }

    /**
     * Retrieves active schedules in DTO form, suitable for UI listing.
     *
     * @return map of scheduleId to {@link ScheduleDTO}
     */
    public Map<Integer, ScheduleDTO> getSchedulesForDisplay() {
        return service.getSchedulesForDisplay();
    }


    public Map<Integer, StationDTO> getStationsForManualPath() throws SQLException {
        return service.getStationsForManualPath();
    }

    public void selectStationForManualPath(int stationId) throws SQLException {
        service.selectStationForManualPath(stationId);
    }

    public void saveManualPathInDB() throws SQLException {
        service.saveManualPathInDB();
    }



}
