package ui;

import controller.NearestSearchController;
import dto.StationDistDTO;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * TUI para USEI09 - Proximity Search (Nearest-N with Filters).
 */
public class NearestSearchUI {

    private final NearestSearchController controller;

    public NearestSearchUI(NearestSearchController controller) {
        this.controller = controller;
    }

    public void runNearestSearch() {
        Scanner sc = new Scanner(System.in).useLocale(Locale.US);

        System.out.println("=== USEI09 - Nearest-N Stations Search ===");

        System.out.print("Enter latitude (degrees): ");
        double lat = sc.nextDouble();

        System.out.print("Enter longitude (degrees): ");
        double lon = sc.nextDouble();

        System.out.print("Enter N (number of nearest stations): ");
        int n = sc.nextInt();
        sc.nextLine(); // consumir newline

        System.out.print("Enter time zone filter (or leave blank for none): ");
        String tz = sc.nextLine().trim();
        if (tz.isEmpty()) {
            tz = null;
        }

        List<StationDistDTO> neighbours = controller.nearestSearch(lat, lon, n, tz);

        System.out.println();
        System.out.println("Nearest stations:");
        if (neighbours.isEmpty()) {
            System.out.println("  No stations found for the given criteria.");
        } else {
            int i = 1;
            for (StationDistDTO dto : neighbours) {
                System.out.printf(
                        Locale.US,
                        "  %d) %-30s  %8.3f km  %-10s  isCity=%s%n",
                        i++,
                        dto.getName(),
                        dto.getDistanceKm(),
                        dto.getCountry(),
                        dto.isCity()
                );
            }
        }

    }
}