package uiFM;

import controllerFM.ScheduleAndDispatchController;
import dtoFM.PlannedTrainRouteDTO;
import dtoFM.ScheduleDTO;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import java.util.Scanner;

/**
 * Simple terminal UI to test scheduling/dispatch features.
 * - Lists planned train routes
 * - Lets user schedule one automatically
 * - Lists active schedules
 */
public class ScheduleUI implements Runnable {

    private final ScheduleAndDispatchController controller;
    private final Scanner sc = new Scanner(System.in);

    public ScheduleUI() throws SQLException, IOException {
        this.controller = new ScheduleAndDispatchController();
    }

    @Override
    public void run() {
        try {
            new PlanARouteTUI().run();
            new AssembleAndAssignTrainToRouteUI().run();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        while (true) {
            printMenu();
            int option = readInt("Option: ");

            try {
                switch (option) {
                    case 1 -> listPlannedTrainRoutes();
                    case 2 -> schedulePlannedTrainRouteAutomatically();
                    case 3 -> schedulePlannedTrainRouteManually();
                    case 4 -> listSchedules();
                    case 0 -> {
                        System.out.println("Bye.");
                        return;
                    }
                    default -> System.out.println("[ERROR] Invalid option.");
                }
            } catch (SQLException e) {
                System.out.println("[SQL ERROR] " + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\n==============================");
        System.out.println(" Schedule & Dispatch - Terminal");
        System.out.println("==============================");
        System.out.println("1) List planned train routes");
        System.out.println("2) Automatic schedule planned train route");
        System.out.println("3) Manual schedule planned train route (build path)");
        System.out.println("4) List active schedules");
        System.out.println("0) Exit");
    }

    private void listPlannedTrainRoutes() {
        Map<Integer, PlannedTrainRouteDTO> routes = controller.getPlannedTrainRoutesForDisplay();
        if (routes == null || routes.isEmpty()) {
            System.out.println("No planned train routes found.");
            return;
        }

        System.out.println("\n--- Planned Train Routes ---");
        for (Map.Entry<Integer, PlannedTrainRouteDTO> e : routes.entrySet()) {
            Integer id = e.getKey();
            PlannedTrainRouteDTO dto = e.getValue();
            System.out.println("ID: " + id + " | " + dto);
        }
    }

    private void schedulePlannedTrainRouteAutomatically() throws SQLException {
        // show list first to help user
        listPlannedTrainRoutes();

        int id = readInt("\nEnter planned train route ID to schedule automatically: ");
        controller.automaticScheduleTrainRoute(id);
        System.out.println("[OK] Planned train route " + id + " scheduled successfully.");

        // show schedules after scheduling
        listSchedules();
    }

    private void listSchedules() {
        Map<Integer, ScheduleDTO> schedules = controller.getSchedulesForDisplay();
        if (schedules == null || schedules.isEmpty()) {
            System.out.println("No active schedules found.");
            return;
        }

        System.out.println("\n--- Active Schedules ---");
        for (Map.Entry<Integer, ScheduleDTO> e : schedules.entrySet()) {
            Integer id = e.getKey();
            ScheduleDTO dto = e.getValue();
            System.out.println("ScheduleID: " + id + " | " + dto);
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException ex) {
                System.out.println("[ERROR] Please enter a valid integer.");
            }
        }
    }

    private void schedulePlannedTrainRouteManually() throws SQLException {
        // Show list first
        listPlannedTrainRoutes();

        int ptrId = readInt("\nEnter planned train route ID to schedule manually: ");
        controller.manualScheduleTrainRoute(ptrId);

        System.out.println("\nManual path mode started.");
        System.out.println("At each step, pick the NEXT station (must be adjacent).");
        System.out.println("When you're done building the path, choose Finish.\n");

        while (true) {
            Map<Integer, dtoFM.StationDTO> options = controller.getStationsForManualPath();
            if (options == null || options.isEmpty()) {
                throw new IllegalStateException("No adjacent stations available from current node.");
            }

            System.out.println("--- Adjacent stations ---");
            for (Map.Entry<Integer, dtoFM.StationDTO> e : options.entrySet()) {
                System.out.println("  " + e.getKey() + " -> " + e.getValue());
            }

            System.out.println("\n1) Add next station");
            System.out.println("2) Finish and save manual path");
            System.out.println("0) Cancel");

            int op = readInt("Option: ");
            if (op == 0) {
                System.out.println("[CANCEL] Manual scheduling aborted.");
                return;
            }
            if (op == 2) {
                controller.saveManualPathInDB();
                System.out.println("[OK] Manual route saved and schedule created.");
                listSchedules();
                return;
            }
            if (op != 1) {
                System.out.println("[ERROR] Invalid option.");
                continue;
            }

            int nextStationId = readInt("Next stationId: ");

            // Optional: validate that user picked an offered node
            if (!options.containsKey(nextStationId)) {
                System.out.println("[ERROR] That station is not an adjacent option. Choose one from the list.");
                continue;
            }

            controller.selectStationForManualPath(nextStationId);
            System.out.println("[OK] Added station " + nextStationId + " to manual path.");
        }
    }


    // quick runner for testing
    public static void main(String[] args) {
        try {
            new ScheduleUI().run();
        } catch (Exception e) {
            System.out.println("[FATAL] " + e.getMessage());
            e.printStackTrace();
        }
    }
}
