package ui;

import controller.ComputeMaxThroughputController;
import dto.StationVertexDTO;

import java.util.Map;
import java.util.Scanner;

public class ComputeMaxThroughputUI {
    private ComputeMaxThroughputController controller;
    private Map<Integer, StationVertexDTO> stationDTOMap;


    ComputeMaxThroughputUI() {
        this.controller = new ComputeMaxThroughputController();
        this.stationDTOMap = controller.getStationVerticesDTOMap();
    }

    public void run(Scanner scanner) {
        Integer sourceId = null;
        Integer sinkId = null;


        while (true) {

            System.out.println("\n=== Compute Maximum Throughput Between Station ===");

            System.out.println("1. Select SOURCE - Selected: ["
                    + (sourceId == null ? "none" : stationDTOMap.get(sourceId).getStationName())
                    + "] "
            );

            System.out.println("2. Select SINK   - Selected: ["
                    + (sinkId == null ? "none" : stationDTOMap.get(sinkId).getStationName())
                    + "] "
            );

            System.out.println("3. Compute NOW");

            System.out.println("0. Go Back");

            System.out.print("Choose an option: ");
            String option = scanner.nextLine().trim();

            switch (option) {

                case "0":
                    return;

                case "1": // Select source
                    sourceId = selectStation(scanner, "SOURCE");
                    break;

                case "2": // Select sink
                    sinkId = selectStation(scanner, "SINK");
                    break;

                case "3": // Compute
                    if (sourceId == null || sinkId == null) {
                        System.out.println("You must select both SOURCE and SINK stations first.");
                        break;
                    }
                    computeMaxThroughput(sourceId, sinkId);

                    System.out.print("Enter 0 to go back: ");
                    String input = scanner.nextLine().trim();

                    try {
                        int choice = Integer.parseInt(input);
                        if (choice == 0) {
                            continue; // return internal index
                        }
                    } catch (Exception e) {
                        System.out.println("Invalid selection. Enter 0 to go back.");
                    }
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private Integer selectStation(Scanner scanner, String label) {
        System.out.println("\nSelect " + label + " station:");
        printStationVerteces();
        System.out.println("-----------------------");
        System.out.println("   0 | Cancel selection");

        while (true) {
            System.out.print("Enter station id to select it as " + label +" , 0 to cancel: ");
            int selectedId;
            String input = scanner.nextLine().trim();

            try {
                selectedId = Integer.parseInt(input);
                if (selectedId == 0) {
                    return null;
                } else {
                    if (stationDTOMap.containsKey(selectedId)) {
                        System.out.println("Station [" + stationDTOMap.get(selectedId).getStationName() + "] selected for " + label);
                        return selectedId;
                    }
                } System.out.println("Station id " + selectedId + " not found, please enter a valid id or 0 to go back.");
            } catch (Exception e) {
                System.out.println("Invalid selection. Enter a valid station id or 0 to cancel.");
            }

        }
    }

    private void computeMaxThroughput(int sourceId, int sinkId) {
        try {
            int result =
                    controller.computeMaxThroughput(sourceId, sinkId);

            System.out.println("\n=== COMPUTED RESULT ===");
            System.out.println("Source Station: " + stationDTOMap.get(sourceId).getStationName());
            System.out.println("Sink Station: " + stationDTOMap.get(sinkId).getStationName());
            System.out.println("Max Flow: " + result);

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

    }

    public void printStationVerteces() {
        System.out.println("ID   | Station Name");
        for (StationVertexDTO v : stationDTOMap.values()) {
            System.out.println(v);
        }
    }
}
