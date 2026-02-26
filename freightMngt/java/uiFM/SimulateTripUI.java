package uiFM;

import controllerFM.SimulateTripController;
import dtoFM.*;

import java.util.List;
import java.util.Scanner;

/**
 * Console-based standalone User Interface for the USLP10 Train Simulation module.
 * <p>
 * This UI allows users to list available train schedules and perform physics-based
 * trip simulations by interacting with the SimulateTripController.
 * It supports selection of schedules and displays detailed simulation results,
 * including timeline steps and physics parameters, in a structured format.
 */
public class SimulateTripUI implements Runnable {

    private final SimulateTripController controller;
    private final Scanner sc;

    /**
     * Initializes the SimulateTripUI by setting up the input scanner and
     * instantiating the SimulateTripController.
     * <p>
     * If the controller initialization fails, a RuntimeException is thrown
     * to indicate the failure during UI setup.
     */
    public SimulateTripUI() {
        this.sc = new Scanner(System.in);
        try {
            this.controller = new SimulateTripController();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize SimulateTripController: " + e.getMessage(), e);
        }
    }

    /**
     * Main execution loop of the UI.
     * <p>
     * Presents a menu to the user to list schedules, simulate a trip, or exit.
     * Handles user input and dispatches to appropriate functions.
     */
    @Override
    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n========================================");
            System.out.println("       TRAIN DISPATCH SIMULATION        ");
            System.out.println("========================================");
            System.out.println("1. List Available Schedules");
            System.out.println("2. Simulate a Trip (Calculate Times)");
            System.out.println("0. Back / Exit");
            System.out.print("Option: ");

            String input = sc.nextLine();
            switch (input) {
                case "1" -> listSchedules();
                case "2" -> simulateSchedule();
                case "0" -> running = false;
                default -> System.out.println("[ERROR] Invalid option.");
            }
        }
    }

    /**
     * Lists all active schedules currently available in the system.
     * <p>
     * Retrieves schedules from the controller and displays their IDs and information.
     * If no schedules are found, informs the user accordingly.
     */
    private void listSchedules() {
        System.out.println("\n--- Active Schedules ---");
        List<ScheduleDTO> schedules = controller.getAvailableSchedules();

        if (schedules.isEmpty()) {
            System.out.println("No schedules found in the system.");
        } else {
            for (ScheduleDTO dto : schedules) {
                System.out.println("ID: " + dto.getScheduleId() + " | " + dto.getScheduleInfo());
            }
        }
    }

    /**
     * Prompts the user to select a schedule ID for simulation and performs the trip simulation.
     * <p>
     * First displays the list of schedules to assist the user in choosing a valid ID.
     * Then attempts to parse the input and invokes the controller to simulate the trip.
     * Handles invalid input formats and simulation errors gracefully.
     */
    private void simulateSchedule() {
        listSchedules();
        System.out.print("\nEnter Schedule ID to simulate: ");

        try {
            int id = Integer.parseInt(sc.nextLine().trim());

            System.out.println("Calculating physics... please wait...");
            SimulatedTripDTO result = controller.simulateTrip(id);

            displaySimulationResults(result);

        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Invalid ID format.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("[ERROR] Simulation failed: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[CRITICAL] Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Displays the detailed simulation results in a structured format.
     * Updated to include the 'Dwell (min)' column.
     */
    private void displaySimulationResults(SimulatedTripDTO result) {
        System.out.println("\n==========================================================================================");
        System.out.println("                               SIMULATION REPORT (USLP10)                                 ");
        System.out.println("==========================================================================================");

        List<SimulationTimelineStepDTO> timeline = result.timelineSteps();
        if (timeline.isEmpty()) { System.out.println("No data."); return; }

        System.out.printf(" Train ID: %-5d | Route ID: %-5d\n", result.schedule().getTrainId(), result.schedule().getRouteId());
        System.out.printf(" Departure: %-20s\n", timeline.get(0).departureTime());
        System.out.printf(" Arrival:   %-20s\n", timeline.get(timeline.size() - 1).arrivalTime());
        System.out.println("------------------------------------------------------------------------------------------");

        System.out.println("\n>>> TIMELINE");

        System.out.printf("%-6s | %-8s | %-12s | %-12s | %-15s\n",
                "Seq", "Line", "Start", "End", "Status");
        System.out.println("-------+----------+--------------+--------------+----------------");

        for (SimulationTimelineStepDTO step : timeline) {
            // Com Dwell time
            // System.out.printf("   %-3d | Ln %-5d | %-12s | %-12s | %-12d | %s\n",
            // Sem dwell time
            System.out.printf("   %-3d | Ln %-5d | %-12s | %-12s | %s\n",
                    step.sequenceId(),
                    step.lineId(),
                    step.departureTime().toLocalTime(),
                    step.arrivalTime().toLocalTime(),
                    //step.scheduledDwellTime(),
                    step.getStatus());
        }

        System.out.println("\n>>> PHYSICS");
        System.out.printf("%-4s | %-8s | %-8s | %-8s | %-8s | %-10s | %-8s\n",
                "Seq", "Length", "Infra", "Tr.Max", "Tr.Ops", "Achieved", "Time");
        System.out.println("-----+----------+----------+----------+----------+------------+----------");

        for (SegmentSimulationResultDTO seg : result.simulationResults()) {
            System.out.printf(" %-3d | %5.0f m  | %3.0f km/h | %3.0f km/h | %3.0f km/h | %5.1f km/h | %6.1fs\n",
                    seg.sequenceId(),
                    seg.lengthMeters(),
                    seg.infraSpeedLimitKmH(),
                    seg.trainMaxSpeedKmH(),
                    seg.trainOperationalSpeedKmH(),
                    seg.achievedSpeedKmH(),
                    seg.travelTimeSeconds()
            );
        }
        System.out.println("==========================================================================================\n");
    }
}