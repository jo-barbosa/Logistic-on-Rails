package ui;

import controller.UpgradeController;
import graphs.Edge;
import graphs.GraphWeight;
import graphs.UpgradePlanner.UpgradePlanResult;

/**
 * Console-based UI for the Directed Line Upgrade Plan (USEI11).
 * Displays the upgrade sequence or dependency errors.
 */
public class UpgradeUI<V, E extends GraphWeight> {

    private final UpgradeController<V, E> controller;

    /**
     * Constructs the UI with a specific controller.
     * * @param controller The controller to handle the upgrade logic.
     */
    public UpgradeUI(UpgradeController<V, E> controller) {
        this.controller = controller;
    }

    /**
     * Starts the UI process for planning station upgrades.
     */
    public void run() {
        System.out.println("\n=== Directed Line Upgrade Plan (USEI11) ===");
        System.out.println("Analyzing Belgian station dependencies...");

        UpgradePlanResult<V, E> result = controller.getUpgradeSchedule();

        if (!result.hasCycles) {
            displayUpgradeOrder(result);
        } else {
            displayCycleError(result);
        }
    }

    /**
     * Displays the successful upgrade order.
     * Required by US requirement for "order of all vertices".
     */
    private void displayUpgradeOrder(UpgradePlanResult<V, E> result) {
        System.out.println("\n[SUCCESS] No cycles detected.");
        System.out.println("Recommended Upgrade Sequence:");

        int step = 1;
        for (V station : result.upgradeOrder) {
            System.out.printf("%d. %s\n", step++, station.toString());
        }
    }

    /**
     * Displays information about cycles in the network.
     * Required by US requirement for stations and links in cycles.
     */
    private void displayCycleError(UpgradePlanResult<V, E> result) {
        System.out.println("\n[ERROR] Circular dependencies detected!");
        System.out.println("Upgrades cannot proceed until the following cycles are resolved:");

        System.out.println("\nStations involved in cycles:");
        for (V station : result.stationsInCycles) {
            System.out.println(" - " + station.toString());
        }

        System.out.println("\nLinks (edges) creating circularity:");
        for (Edge<V, E> link : result.cycleLinks) {
            System.out.printf(" - From: %s -> To: %s\n", link.getVOrig(), link.getVDest());
        }
    }

    /**
     * Main method to run the Upgrade UI.
     * Uses all stations from the railway network graph and displays the upgrade schedule.
     */
    public static void main(String[] args) {
        System.out.println("=== USEI11: Directed Line Upgrade Plan ===");
        System.out.println("Loading railway network data...\n");

        try {
            repos.WMSRepository repository = repos.WMSRepository.getInstance();
            domain.Stations stations = repository.getStations();
            graphs.Graph<domain.StationVertex, graphs.EdgeWeights> graph = stations.getMapGraph();

            System.out.println("Found " + graph.numVertices() + " stations.");
            System.out.println("Found " + graph.numEdges() + " connections between stations.\n");

            // Create controller and UI
            UpgradeController<domain.StationVertex, graphs.EdgeWeights> controller =
                new UpgradeController<>(graph);
            UpgradeUI<domain.StationVertex, graphs.EdgeWeights> ui = new UpgradeUI<>(controller);

            // Run the UI
            ui.run();

        } catch (Exception e) {
            System.err.println("Error running upgrade planner: " + e.getMessage());
            e.printStackTrace();
        }
    }
}