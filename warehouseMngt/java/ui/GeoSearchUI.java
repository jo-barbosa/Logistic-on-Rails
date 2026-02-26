package ui;

import adapter.StationAccessImpl;
import controller.GeoSearchController;
import domain.*;
import repos.WMSRepository;
import trees.KDTree;

import java.util.*;
import java.util.function.Supplier;

/**
 * GeoSearchUI - Console UI for USEI08 (Search by Geographical Area).
 *
 * Responsibilities:
 *  - Obtains the already-built KD-tree (spatial index) from the repository.
 *  - Prompts the user for a geographic rectangle and optional filters.
 *  - Delegates to GeoSearchController (validation, KD-tree pruning, deterministic ordering).
 *  - Displays the matching stations in deterministic order: (lat ASC, lon ASC, name ASC).
 *
 * Usage:
 *  - Ensure WMSRepository is initialized (it loads data on first use).
 *  - Ensure Stations aggregate exposes its KDTree via getKDTree() / getKDTStation().
 */
public class GeoSearchUI {

    private Scanner in;

    private KDTree<Station> kd;
    private GeoSearchController<Station> controller;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        new GeoSearchUI().run(sc);
    }

    public void run(Scanner scanner) {
        in = scanner;
        // Obtain the KD-tree from the repository (already loaded with data)
        Stations stations = WMSRepository.getInstance().getStations();
        if (stations == null) {
            throw new IllegalStateException("Stations aggregate is null. Check DataLoader wiring.");
        }
        // If your Stations exposes getKDTree(), prefer that. Here we keep backward compatibility:
        this.kd = stations.getKDTStation(); // or: stations.getKDTree();

        // Wire the controller (wraps RectangleSearchService internally)
        this.controller = new GeoSearchController<>(kd, new StationAccessImpl());

        while (true) {
            System.out.println("\n=== USEI08 — GeoSearchUI (Search by Geographical Area) ===");
            System.out.println("1) Search by rectangle (manual input)");
            System.out.println("2) Quick test: North PT & Galicia (ALL)");
            System.out.println("3) Quick test: North PT & Galicia (country=PT)");
            System.out.println("4) Quick test: Around Porto (isCity=TRUE)");
            System.out.println("5) Quick test: Around Porto (isMainStation=TRUE)");
            System.out.println("6) Quick test: Around Lisbon (ALL)");
            System.out.println("7) KD diagnostics (nodes/height/bucket sizes)");
            System.out.println("0) Exit");
            System.out.print("> ");

            String op = in.nextLine().trim();
            try {
                switch (op) {
                    case "1" -> interactiveSearch();
                    case "2" -> quickSearch(
                            new GeoRect(38.5, 42.5, -8.9, -8.0),
                            new Filters(TriState.ANY, TriState.ANY, "ALL"));
                    case "3" -> quickSearch(
                            new GeoRect(38.5, 42.5, -8.9, -8.0),
                            new Filters(TriState.ANY, TriState.ANY, "PT"));
                    case "4" -> quickSearch(
                            new GeoRect(41.05, 41.25, -8.75, -8.45),
                            new Filters(TriState.TRUE, TriState.ANY, "PT"));
                    case "5" -> quickSearch(
                            new GeoRect(41.05, 41.25, -8.75, -8.45),
                            new Filters(TriState.ANY, TriState.TRUE, "PT"));
                    case "6" -> quickSearch(
                            new GeoRect(38.65, 38.80, -9.24, -9.00),
                            new Filters(TriState.ANY, TriState.ANY, "PT"));
                    case "7" -> printDiagnostics();
                    case "0" -> { System.out.println("Bye!"); return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (InvalidBoundsException e) {
                System.out.println("Invalid bounds: " + e.getMessage());
            } catch (InvalidFilterException e) {
                System.out.println("Invalid filter: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
                e.printStackTrace(System.out);
            }
        }
    }

    /** Free-form search: prompts rectangle and filters, then executes the query. */
    private void interactiveSearch() {
        GeoRect rect = promptRect();
        Filters filters = promptFilters();
        executeSearch(rect, filters);
    }

    /** Executes a pre-defined rectangle + filters, useful for quick demos. */
    private void quickSearch(GeoRect rect, Filters filters) {
        System.out.println("\n[Quick test] rect=" + rect + " | filters=" + filters);
        executeSearch(rect, filters);
    }


    /** Delegates to controller and prints results (already deterministically ordered by the service). */
    private void executeSearch(GeoRect rect, Filters filters) {
        long t0 = System.nanoTime();
        var results = controller.search(rect, filters);
        long t1 = System.nanoTime();

        if (results.isEmpty()) {
            System.out.println("No results for the given rectangle/filters.");
            return;
        }

        System.out.printf("%-40s %-4s %-6s %-9s %-19s%n",
                 "NAME", "CTRY", "CITY", "MAINST", "COORDS (lat,lon)");
        System.out.println("---------------------------------------------------------------------------");

        for (var s : results) {
            System.out.printf("%-40s %-4s %-6s %-9s (%.5f, %.5f)%n",
                    s.getName(),
                    nullToEmpty(s.getCountry()),
                    s.isCity() ? "true" : "false",
                    s.isMainStation() ? "true" : "false",
                    s.getLatitude(), s.getLongitude());
        }

        System.out.println("\nResults: " + results.size() + " | Time: " + ((t1 - t0) / 1e6) + " ms");
    }

    /** Prints KD-tree diagnostics via the controller. */
    private void printDiagnostics() {
        System.out.println("KD diagnostics — Nodes: " + controller.nodeCount()
                + " | Height: " + controller.height()
                + " | Distinct bucket sizes: " + controller.distinctBucketSizes()
                + " | Number of Stations in kd tree: " + controller.totalElementCount()
                + " | Number of Stations in repository: " + WMSRepository.getInstance().getStations().getStationList().size());
    }

    // ──────────────────────────────── Input helpers ────────────────────────────────

    /** Prompts inclusive rectangle bounds; normalization/validation is done by the service. */
    private GeoRect promptRect() {
        double latMin = askDouble("Latitude MIN [-90..90]: ", readDoubleInRange(-90, 90));
        double latMax = askDouble("Latitude MAX [-90..90]: ", readDoubleInRange(-90, 90));
        double lonMin = askDouble("Longitude MIN [-180..180]: ", readDoubleInRange(-180, 180));
        double lonMax = askDouble("Longitude MAX [-180..180]: ", readDoubleInRange(-180, 180));
        return new GeoRect(latMin, latMax, lonMin, lonMax);
    }

    /** Prompts optional filters: TriState (isCity, isMainStation) and country (PT/ES/ALL). */
    private Filters promptFilters() {
        TriState isCity = askTriState("isCity (ANY/TRUE/FALSE) [default ANY]: ", TriState.ANY);
        TriState isMainStation = askTriState("isMainStation (ANY/TRUE/FALSE) [default ANY]: ", TriState.ANY);
        String country = askCountry("country (PT/ES/ALL) [default ALL]: ", "ALL");
        return new Filters(isCity, isMainStation, country);
    }

    private TriState askTriState(String prompt, TriState dflt) {
        System.out.print(prompt);
        String s = in.nextLine().trim();
        if (s.isEmpty()) return dflt;
        try { return TriState.valueOf(s.toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException e) { System.out.println("Invalid value. Using " + dflt); return dflt; }
    }

    private String askCountry(String prompt, String dflt) {
        System.out.print(prompt);
        String s = in.nextLine().trim().toUpperCase(Locale.ROOT);
        return (s.isEmpty()) ? dflt : s;
    }

    private double askDouble(String prompt, Supplier<Double> reader) {
        while (true) {
            System.out.print(prompt);
            try { return reader.get(); }
            catch (Exception e) { System.out.println("Invalid number. Try again."); }
        }
    }

    private Supplier<Double> readDoubleInRange(double min, double max) {
        return () -> {
            String s = in.nextLine();
            double v = Double.parseDouble(s.trim());
            if (v < min || v > max) throw new IllegalArgumentException();
            return v;
        };
    }

    private static String nullToEmpty(String s) { return s == null ? "" : s; }
}