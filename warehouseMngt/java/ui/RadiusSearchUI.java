package ui;

import controller.RadiusSearchController;
import dto.DensitySummaryDTO;
import dto.RadiusSearchResultDTO;
import dto.StationDistDTO;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Console UI for USEI10.
 */
public class RadiusSearchUI {

    private final RadiusSearchController controller;
    private Scanner scanner;

    public RadiusSearchUI() {
        this.controller = new RadiusSearchController();
    }

    public void run(Scanner sc) {
        scanner = sc;
        System.out.println("\n--- Perform Station Radius Search (USEI10) ---");
        try {
            double lat = readDouble("Enter Target Latitude:");
            double lon = readDouble("Enter Target Longitude:");
            double radiusKm = readDouble("Enter Search Radius (km):");

            System.out.printf("Search with (Lat: %.6f, Lon: %.6f, Radius: %.2f km)? (y/n)\n", lat, lon, radiusKm);
            String confirm = scanner.nextLine().trim();
            if (!confirm.equalsIgnoreCase("y")) {
                System.out.println("Search cancelled.");
                return;
            }

            RadiusSearchResultDTO result = controller.radiusSearch(lat, lon, radiusKm);
            List<StationDistDTO> displayList = controller.getDisplayableStations(result);
            displayResults(displayList, result.getSummary());

        } catch (InputMismatchException e) {
            System.err.println("Error: Invalid input. Please enter a valid number.");
            scanner.nextLine();
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
        }
    }

    private void displayResults(List<StationDistDTO> stations, DensitySummaryDTO summary) {
        System.out.println("\n--- Search Results ---");
        if (stations.isEmpty()) {
            System.out.println("No stations found within the specified radius.");
        } else {
            for (StationDistDTO dto : stations) {
                System.out.printf(" - %-40s (Dist: %7.2f km | Country: %s | IsCity: %b)\n",
                        dto.getName(), dto.getDistanceKm(), dto.getCountry(), dto.isCity());
            }
        }

        System.out.println("\n--- Density Summary ---");
        System.out.println("By Country:");
        for (Map.Entry<String, Integer> entry : summary.getCountryCounts().entrySet()) {
            System.out.printf(" - %-10s: %d stations\n", entry.getKey(), entry.getValue());
        }

        System.out.println("\nBy Type:");
        for (Map.Entry<String, Integer> entry : summary.getTypeCounts().entrySet()) {
            System.out.printf(" - %-10s: %d stations\n", entry.getKey(), entry.getValue());
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt + " ");
                double val = scanner.nextDouble();
                scanner.nextLine();
                return val;
            } catch (InputMismatchException e) {
                System.err.println("Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }
    }

    public static void main(String[] args) {
        RadiusSearchUI ui = new RadiusSearchUI();
        Scanner sc = new Scanner(System.in);
        ui.run(sc);
    }
}