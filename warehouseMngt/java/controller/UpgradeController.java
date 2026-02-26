package controller;

import graphs.Graph;
import graphs.GraphWeight;
import graphs.UpgradePlanner;
import graphs.UpgradePlanner.UpgradePlanResult;

/**
 * Controller class for the Directed Line Upgrade Plan (USEI11).
 * It bridges the UI and the topological sorting logic.
 */
public class UpgradeController<V, E extends GraphWeight> {

    private final Graph<V, E> networkGraph;

    /**
     * Initializes the controller with the railway network graph.
     * * @param networkGraph The directed graph containing station dependencies.
     */
    public UpgradeController(Graph<V, E> networkGraph) {
        this.networkGraph = networkGraph;
    }

    /**
     * Executes the upgrade planning logic.
     * * @return An UpgradePlanResult containing the schedule or cycle details.
     */
    public UpgradePlanResult<V, E> getUpgradeSchedule() {
        return UpgradePlanner.computeUpgradeSchedule(networkGraph);
    }
}