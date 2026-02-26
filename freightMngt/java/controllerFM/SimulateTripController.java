package controllerFM;

import dtoFM.ScheduleDTO;
import dtoFM.SimulatedTripDTO;
import domainFM.Schedule;
import reposFM.RailwayRepository;
import serviceFM.TrainDispatchService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Controller dedicated to USLP10: Simulation of Train Schedules.
 * <p>
*  It strictly focuses on:
 * 1. Listing existing schedules.
 * 2. Triggering the physics simulation for a selected schedule.
 * </p>
 */
public class SimulateTripController {

    private final TrainDispatchService dispatchService;
    private final RailwayRepository repository;

    /**
     * Initializes the controller and the required dispatch service.
     * Uses the singleton RailwayRepository.
     */
    public SimulateTripController() throws SQLException, IOException {
        this.repository = RailwayRepository.getInstance();
        // Injeta o repositório no serviço de despacho
        this.dispatchService = new TrainDispatchService(this.repository);
    }

    /**
     * Retrieves a list of all active schedules converted to DTOs for display.
     *
     * @return List of ScheduleDTO
     */
    public List<ScheduleDTO> getAvailableSchedules() {
        try {
            // Reload schedules from database to get latest data
            repository.reloadSchedules();
        } catch (SQLException e) {
            System.err.println("Error reloading schedules: " + e.getMessage());
            e.printStackTrace();
        }

        Map<Integer, Schedule> scheduleMap = repository.getActiveScheduleMap();
        List<ScheduleDTO> dtos = new ArrayList<>();

        if (scheduleMap != null) {
            for (Schedule s : scheduleMap.values()) {
                dtos.add(new ScheduleDTO(s));
            }
        }
        return dtos;
    }

    /**
     * Triggers the physics simulation for a specific schedule ID.
     *
     * @param scheduleId The ID of the schedule to simulate.
     * @return The simulation results (timestamps, speed estimates, etc.)
     * @throws IllegalArgumentException if the schedule ID does not exist.
     */
    public SimulatedTripDTO simulateTrip(int scheduleId) {
        // O serviço trata de ir buscar o Schedule e calcular a física
        return dispatchService.calculateTravelTimes(scheduleId);
    }
}