package ui;

import controller.RiskAwarePathController;
import dto.RiskAwarePathDTO;

import java.util.Map;
import java.util.Scanner;

/**
 * User Interface for the Risk-Aware Shortest Path functionality (US EI15).
 * <p>
 * This class handles user interactions in a linear flow:
 * <ol>
 * <li>Displays available stations (once).</li>
 * <li>Requests Source and Destination IDs (validated via Controller).</li>
 * <li>Asks for confirmation.</li>
 * <li>Displays the calculation results using the DTO.</li>
 * </ol>
 * </p>
 */
public class RiskAwarePathUI {

    private final RiskAwarePathController controller;

    public RiskAwarePathUI() {
        this.controller = new RiskAwarePathController();
    }

    /**
     * Executes the UI logic.
     *
     * @param scanner The scanner instance for reading user input.
     */
    public void run(Scanner scanner) {
        System.out.println("\n--- Risk-Aware Shortest Path ---");

        // 1. Display Station List (Only once at the beginning)
        printStationsList();

        while (true) {
            System.out.println("\n--- New Path Calculation ---");

            // 2. Select Source Station
            String sourceId = readValidStationId(scanner, "SOURCE");
            if (sourceId == null) return; // User cancelled

            // 3. Select Destination Station
            String destId = readValidStationId(scanner, "DESTINATION");
            if (destId == null) return; // User cancelled

            // 4. Confirmation Step
            String sourceName = controller.getStationName(sourceId);
            String destName = controller.getStationName(destId);

            System.out.println("\n-----------------------------------");
            System.out.println("Please confirm the selected route:");
            System.out.println("   FROM: [" + sourceName + "] (ID: " + sourceId + ")");
            System.out.println("     TO: [" + destName + "] (ID: " + destId + ")");
            System.out.println("-----------------------------------");

            if (!confirmAction(scanner, "Do you want to proceed with the computation? (y/n): ")) {
                System.out.println("Operation cancelled. Returning to main menu...");
                return;
            }

            // 5. Compute and Display Results
            computePath(sourceId, destId);

            // 6. Option to repeat loop
            if (!confirmAction(scanner, "\nDo you want to calculate another path? (y/n): ")) {
                break;
            }
        }
    }

    /**
     * Prints the list of available stations fetched from the controller.
     */
    private void printStationsList() {
        Map<String, String> stations = controller.getStationsList();

        System.out.println("\nAvailable Stations:");
        System.out.printf("%-6s | %-20s%n", "ID", "Station Name");
        System.out.println("-------|---------------------");

        if (stations.isEmpty()) {
            System.out.println("[WARNING] No stations found in the system.");
        } else {
            for (Map.Entry<String, String> entry : stations.entrySet()) {
                System.out.printf("%-6s | %s%n", entry.getKey(), entry.getValue());
            }
        }
        System.out.println("-----------------------");
    }

    /**
     * Reads a station ID from input and validates it using the controller.
     *
     * @param scanner The input scanner.
     * @param label   Label ("SOURCE" or "DESTINATION") for the prompt.
     * @return The valid station ID, or null if the user chose to cancel/exit.
     */
    private String readValidStationId(Scanner scanner, String label) {
        while (true) {
            System.out.print("Enter " + label + " Station ID (or '0' to exit/cancel): ");
            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                return null;
            }

            if (input.isEmpty()) {
                continue;
            }

            if (controller.stationExists(input)) {
                System.out.println("   -> Selected: " + controller.getStationName(input));
                return input;
            } else {
                System.out.println("[ERROR] Station ID '" + input + "' not found. Please try again.");
            }
        }
    }

    /**
     * Request path calculation from controller and print the result.
     */
    private void computePath(String sourceId, String destId) {
        System.out.println("\nCalculating path...");
        try {
            RiskAwarePathDTO result = controller.getRiskAwarePath(sourceId, destId);

            if (result == null) {
                System.out.println("[ERROR] Calculation failed (Stations might be invalid).");
            } else {
                // The UI relies on the DTO's toString() for formatting the output
                System.out.println(result.toString());
            }

        } catch (Exception e) {
            System.out.println("[ERROR] An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Helper to ask for yes/no confirmation.
     */
    private boolean confirmAction(Scanner scanner, String message) {
        System.out.print(message);
        String input = scanner.nextLine().trim().toLowerCase();
        return input.equals("y") || input.equals("yes");
    }
}