package ui;

import controller.HubScoreController;
import dto.HubScoreDTO;

import java.util.List;
import java.util.Scanner;

/**
 * UI class for the Hub Score functionality (USEI13).
 */

public class HubScoreUI {
    /**
     * Controller instance to fetch data.
     */
    private final HubScoreController controller = new HubScoreController();
    /**
     * List of hubs ordered by their hub scores (descending).
     */
    private List<HubScoreDTO> hubs = controller.getOrderedHubs();

    /**
     * Helper method to read integer input.
     */
    private static int scanUserChoiceInt(Scanner scanner) {
        while (true) {
            try {
                // Read the entire line to consume the \n and try to convert
                int choice = Integer.parseInt(scanner.nextLine());
                System.out.println(); // Blank line for visual spacing
                return choice;
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number: ");
            }
        }
    }

    /**
     * Main loop of the functionality menu.
     */
    public void run(Scanner scanner) {
        boolean running = true;

        while (running) {
            System.out.println("=== RAILWAY HUB ANALYSIS (USEI13) ===");
            System.out.println("1. View Data (Sub-menu)");
            System.out.println("2. Export Results to CSV");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");

            int option = scanUserChoiceInt(scanner);

            switch (option) {
                case 1:
                    handleViewOptions(scanner);
                    break;
                case 2:
                    exportHubsData();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please try again.\n");
            }
        }
    }

    /**
     * Sub-menu for viewing options.
     */
    private void handleViewOptions(Scanner scanner) {
        if (hubs == null || hubs.isEmpty()) {
            System.out.println("[!] No data available to display.\n");
            return;
        }

        boolean viewing = true;
        while (viewing) {
            System.out.println("--- VIEW OPTIONS ---");
            System.out.println("1. View All Stations");
            System.out.println("2. View Specific Range (e.g., Top 10)");
            System.out.println("0. Go Back");
            System.out.print("Select an option: ");

            int option = scanUserChoiceInt(scanner);

            switch (option) {
                case 1:
                    printHubsTable(0, hubs.size(), scanner);
                    break;
                case 2:
                    promptForRange(scanner);
                    break;
                case 0:
                    viewing = false;
                    break;
                default:
                    System.out.println("Invalid option.\n");
            }
        }
    }

    /**
     * Prompts the user for the start and end of the range using the robust helper.
     */
    private void promptForRange(Scanner scanner) {
        System.out.println("Total Stations: " + hubs.size());

        System.out.print("Start Rank (1-" + hubs.size() + "): ");
        int startRank = scanUserChoiceInt(scanner);

        System.out.print("End Rank (" + startRank + "-" + hubs.size() + "): ");
        int endRank = scanUserChoiceInt(scanner);


        if (startRank < 1 || endRank > hubs.size() || startRank > endRank) {
            System.out.println("[!] Invalid range logic. Please ensure Start <= End and within bounds.\n");
        } else {

            printHubsTable(startRank - 1, endRank, scanner);
        }
    }

    /**
     * Prints the table for a subset of the list.
     */
    private void printHubsTable(int startIndex, int endIndex, Scanner scanner) {
        System.out.println("--- RAILWAY HUBS RANKING (" + (startIndex + 1) + " to " + endIndex + ") ---");
        System.out.println("Note: STR, CLOS, and BETW values are normalized");
        System.out.println("---------------------------------------------------------------------------------------------------------------------");
        System.out.printf("| %-6s | %-20s | %-4s | %-18s | %-18s | %-18s | %-8s |\n",
                "ID", "STATION NAME", "DEG", "STR", "CLOS", "BETW", "SCORE");
        System.out.println("---------------------------------------------------------------------------------------------------------------------");

        int count = 0;
        for (int i = startIndex; i < endIndex; i++) {
            System.out.println(hubs.get(i).toString());
            count++;

            // Pagination every 20 lines
            if (count % 20 == 0 && i < endIndex - 1) {
                System.out.println("... Press ENTER to continue reading ...");
                scanner.nextLine();
            }
        }
        System.out.println("----------------------------------------------------------------------------------");
        System.out.println();
    }

    /**
     * Exports the results to a CSV file in the 'output' folder
     */
    private void exportHubsData() {
        if (hubs == null || hubs.isEmpty()) {
            System.out.println("[!] No data available to export.\n");
            return;
        }


        java.io.File artifactFolder = new java.io.File("output");
        java.io.File file = new java.io.File(artifactFolder, "HubsScores.csv");

        System.out.println("Exporting to: " + file.getAbsolutePath());

        try {
            // Create directory if it doesn't exist
            if (!artifactFolder.exists()) {
                boolean created = artifactFolder.mkdirs();
                if (!created && !artifactFolder.exists()) {
                    throw new java.io.IOException("Could not create output directory.");
                }
            }

            // Write to the file
            try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(file))) {

                // CSV header
                writer.println("StationID,StationName,Degree,Strength,NormStrength,Closeness,NormCloseness,Betweenness,NormBetweenness,HubScore");

                // Data lines

                for (HubScoreDTO hub : hubs) {
                    writer.printf(java.util.Locale.US, "%s,%s,%d,%.2f,%.6f,%.6f,%.6f,%.2f,%.6f,%.6f%n",
                            hub.getStationId(),
                            formatName(hub.getStationName()), // Handles names that contain commas
                            hub.getDegree(),
                            hub.getStrength(),
                            hub.getNormalizedStrength(),
                            hub.getCloseness(),
                            hub.getNormalizedCloseness(),
                            hub.getBetweenness(),
                            hub.getNormalizedBetweenness(),
                            hub.getHubScore());
                }
            }
            System.out.println("[SUCCESS] Data exported successfully.\n");

        } catch (java.io.IOException e) {
            System.out.println("[ERROR] Failed to export CSV: " + e.getMessage() + "\n");
        }
    }

    /**
     * Helper to handle CSV fields that may contain commas or quotes.
     */
    private String formatName(String data) {
        if (data == null) return "";
        if (data.contains(",") || data.contains("\"") || data.contains("\n")) {
            return "\"" + data.replace("\"", "\"\"") + "\"";
        }
        return data;
    }
}