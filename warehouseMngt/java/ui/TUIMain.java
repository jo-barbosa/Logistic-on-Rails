package ui;

import ESINFQueries.USEI06Queries;
import repos.WMSRepository;
import uiFM.CalculateEstimatedTravelTimeUI;

import controller.NearestSearchController;
import service.NearestSearchService;
import uiFM.SchedulerConsoleUIOld;
import uiFM.SimulateTripUI;
import uiFM.MultiTrainDispatchUI;
import java.io.IOException;

import java.util.Scanner;

public class TUIMain {

    // USEI09 - UI para Nearest-N
    private static NearestSearchUI nearestSearchUI;

    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);
        WMSRepository.getInstance();
        // create delay to simulate data loading
        try {
            for (int i = 0; i < 1; i++) {
                Thread.sleep(500);
            }
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("Data loaded successfully.\n");

        // USEI09 – bootstrap NearestSearchUI
        bootstrapNearestSearch();

        System.out.println("\n".repeat(20) + "Welcome to the Warehouse Management System TUI");
        System.out.println("\n============================================\n");
        boolean mainRunning = true;
        while (mainRunning) {
            // Select actor
            System.out.println("Select your role :\n");
            System.out.println("1. Terminal Operator");
            System.out.println("2. Warehouse Planner");
            System.out.println("3. Quality Operator");
            System.out.println("4. Data Engineer");
            System.out.println("5. Operations Planner/Analyst");
            System.out.println("6. Maintenance Planner");
            System.out.println("7. Infrastructure Planner");
            System.out.println("8. Route Planner");
            System.out.println("0. Exit");
            System.out.print("\nEnter choice: ");
            int actorChoice = scanUserChoiceInt(scanner);
            switch (actorChoice) {
                case 1:
                    terminalOperator(scanner);
                    break;
                case 2:
                    handleWareHousePlanner(scanner);
                    break;
                case 3:
                    handleQualityOperator(scanner);
                    break;
                case 4:
                    handleDataEngineer(scanner);
                    break;
                case 5:
                    handleOperationsPlanner(scanner);
                    break;
                case 6:
                    handleMaintenancePlanner(scanner);
                    break;
                case 7:
                    handleInfrastructurePlanner(scanner);
                    break;
                case 8:
                    handleRoutePlanner(scanner);
                    break;
                case 0:
                    mainRunning = false;
                    System.out.println("Exiting. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.\n");
            }
        }
        scanner.close();
        return;
    }

    private static void handleMaintenancePlanner(Scanner scanner) {
        boolean running = true;

        while (running) {

            System.out.println("1. Calculate Hub Scores (USEI13)");
            System.out.println("0. Go back to actor selection");
            System.out.print("\nEnter choice: ");
            int userChoice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (userChoice) {
                case 1:
                    HubScoreUI hubScoreUI = new HubScoreUI();
                    hubScoreUI.run(scanner);
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Try again.\n");
            }
        }
    }

    // USEI09 – métod o para inicializar o NearestSearchUI
    private static void bootstrapNearestSearch() {
        try {
            NearestSearchService service = new NearestSearchService();
            NearestSearchController controller = new NearestSearchController(service);
            nearestSearchUI = new NearestSearchUI(controller);
        } catch (Exception e) {
            System.err.println("Error initializing Nearest Search (USEI09): " + e.getMessage());
            nearestSearchUI = null;
        }
    }

    private static int scanUserChoiceInt(Scanner scanner) {
        while (true) {
            try {
                int choice = Integer.parseInt(scanner.nextLine());
                System.out.println();
                return choice;
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number: ");
            }
        }
    }

    private static void terminalOperator(Scanner scanner) {
        boolean running = true;
        while (running) {
            System.out.println("Available User Stories for Terminal Operator:\n");
            System.out.println("1. Unload Wagons");
            System.out.println("2. Dispatch Order");
            System.out.println("3. Relocate Box");
            System.out.println("0. Go back to actor selection");
            System.out.print("\nEnter choice: ");
            int userChoice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (userChoice) {
                case 1:
                    UnloadWagonsUI ui1 = new UnloadWagonsUI();
                    ui1.run(scanner);
                    break;
                case 2:
                    DispatchUI ui2 = new DispatchUI();
                    ui2.run(scanner);
                    break;
                case 3:
                    RelocateBoxesUI ui3 = new RelocateBoxesUI();
                    ui3.run(scanner);
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Try again.\n");
            }
        }
    }

    private static void handleWareHousePlanner(Scanner scanner) {
        boolean running = true;

        SelectWarehouseUI selUI = new SelectWarehouseUI();
        String warehouseId = selUI.run(scanner);

        if (warehouseId == null) {
            System.out.println("Returning to actor selection...");
            return;
        }
        while (running) {
            System.out.println("Available User Stories for Warehouse Planner:\n");
            System.out.println("[WAREHOUSE SELECTED: " + warehouseId + "]");
            System.out.println("1. Allocate Orders");
            System.out.println("2. Create Picking Plan");
            System.out.println("3. Sequence Pick Path ");
            System.out.println("0. Go back to actor selection");
            System.out.print("\nEnter choice: ");
            int userChoice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (userChoice) {
                case 1:
                    AllocateOrdersUI ui = new AllocateOrdersUI(warehouseId);
                    ui.run(scanner);
                    break;
                case 2:
                    PickingPlanUI pickingUI = new PickingPlanUI(warehouseId);
                    pickingUI.run(scanner);
                    break;
                case 3:
                    PickPathSequencingUI pickPathUI = new PickPathSequencingUI();
                    pickPathUI.run(warehouseId);
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Try again.\n");
            }
        }
    }

    private static void handleTrafficDispatcher(Scanner scanner) throws IOException {
        boolean running = true;
        while (running) {
            System.out.println("Available User Stories for Traffic Dispatcher:\n");
            System.out.println("1. Estimate travel time");
            System.out.println("0. Go back to actor selection");
            System.out.print("\nEnter choice: ");
            int userChoice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (userChoice) {
                case 1:
                    CalculateEstimatedTravelTimeUI travelUi = new CalculateEstimatedTravelTimeUI();
                    travelUi.run(scanner);
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Try again.\n");
            }
        }
    }

    private static void handleQualityOperator(Scanner scanner) throws IOException {
        boolean running = true;
        SelectWarehouseUI selUI = new SelectWarehouseUI();
        String warehouseId = selUI.run(scanner);

        if (warehouseId == null) {
            System.out.println("Returning to actor selection...");
            return;
        }
        System.out.println();
        System.out.println();

        while (running) {
            System.out.println("[WAREHOUSE SELECTED: " + warehouseId + "]");
            System.out.println("1. Process Returns");
            System.out.println("0. Go back to actor selection");
            System.out.print("\nEnter choice: ");
            int userChoice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (userChoice) {
                case 1:
                    ProcessReturnsUI processReturnsUI = new ProcessReturnsUI(warehouseId);
                    processReturnsUI.run();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Try again.\n");
            }
        }
    }

    private static void handleDataEngineer(Scanner scanner) throws IOException {
        boolean running = true;

        while (running) {

            System.out.println("1. Run Queries (USEI06)");
            System.out.println("2. Inspect balanced 2D-Tree on Latitude/Longitude data");
            System.out.println("0. Go back to actor selection");
            System.out.print("\nEnter choice: ");
            int userChoice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (userChoice) {

                case 1:
                    USEI06Queries.main(new String[]{});
                    break;
                case 2:
                    TwoDTreeDataUI twoDTreeDataUI = new TwoDTreeDataUI();
                    twoDTreeDataUI.run(scanner);
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Try again.\n");
            }
        }
    }


    private static void handleOperationsPlanner(Scanner scanner) throws IOException {
        boolean running = true;

        while (running) {
            System.out.println("==== Operations Planner / Analyst ====");
            System.out.println("1. Search for stations by Geographical Area");
            System.out.println("2. Search for stations by Radius of a target location with country/city summary");
            System.out.println("3. Find the nearest stations to a given location");
            System.out.println("4. Compute Maximum Throughput between stations");
            System.out.println("0. Go back to actor selection");
            System.out.print("\nEnter choice: ");
            int userChoice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (userChoice) {
                case 1:
                    GeoSearchUI geoSearchUI = new GeoSearchUI();
                    geoSearchUI.run(scanner);
                    break;
                case 2:
                    RadiusSearchUI radiusSearchUI = new RadiusSearchUI();
                    radiusSearchUI.run(scanner);
                    break;
                case 3:
                    if (nearestSearchUI != null) {
                        nearestSearchUI.runNearestSearch();
                    } else {
                        System.out.println("NearestSearchUI not initialized.");
                    }
                    break;
                case 4:
                    ComputeMaxThroughputUI maxThroughputUI = new ComputeMaxThroughputUI();
                    maxThroughputUI.run(scanner);
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Try again.\n");
            }
        }
    }

    private static void handleFreightManager(Scanner scanner) throws IOException {
        boolean running = true;

        while (running) {

            System.out.println("1. Dispatch Trains");
            System.out.println("2. Simulate Single Train Trip");
            System.out.println("3. Multi-Train Dispatch");
            System.out.println("0. Go back to actor selection");
            System.out.print("\nEnter choice: ");
            int userChoice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (userChoice) {
                case 1:
                    SchedulerConsoleUIOld.main(new String[]{});
                    break;
                case 2:
                    new SimulateTripUI().run();
                    break;
                case 3:
                    new MultiTrainDispatchUI().run();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Try again.\n");
            }
        }
    }

    private static void handleInfrastructurePlanner(Scanner scanner) throws IOException {
        boolean running = true;
        while (running) {
            System.out.println("1. Compute an ordering of Belgian stations based on the directed track dependencies");
            System.out.println("2. Compute Minimal Backbone Network");
            System.out.println("0. Go back to actor selection");
            System.out.print("\nEnter choice: ");
            int userChoice = scanner.nextInt();
            scanner.nextLine();
            switch (userChoice) {
                case 1:
                    UpgradeUI.main(new String[]{});
                    System.out.println();
                    break;
                case 2:
                    ComputeMinimalBackboneNetworkUI computeMinimalBackboneNetworkUI = new ComputeMinimalBackboneNetworkUI();
                    computeMinimalBackboneNetworkUI.run(scanner);
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Try again.\n");
            }
        }
    }

    private static void handleRoutePlanner(Scanner scanner) {
        boolean running = true;

        while (running) {
            System.out.println("1. Calculate Risk-Aware Shortest Path");
            System.out.println("0. Go back to actor selection");
            System.out.print("\nEnter choice: ");

            int userChoice = -1;
            try {
                String input = scanner.nextLine();
                if (input.trim().isEmpty()) continue;
                userChoice = Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            switch (userChoice) {
                case 1:
                    new ui.RiskAwarePathUI().run(scanner);
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Try again.\n");
            }
        }
    }

}