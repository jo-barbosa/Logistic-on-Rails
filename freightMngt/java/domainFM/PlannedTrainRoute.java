package domainFM;

import java.util.HashSet;
import java.util.Set;

/**
 * Represents a concrete execution plan that binds a previously computed {@link PlannedRoute}
 * to a specific {@link Train}, along with the chosen {@link Locomotive}(s) and {@link FreightWagon}(s).
 */
public class PlannedTrainRoute {

    /** Next route id to assign (in-memory incremental counter). */
    private static int NEXT_ID = 1;

    /** Unique identifier for this planned train route instance. */
    private final int plannedTrainRouteId;

    /** The planned route (sequence of nodes/lines) this train will follow. */
    private PlannedRoute plannedRoute;

    /** The train assigned to execute the route. */
    private Train train;

    /** Locomotives assigned to the train for this route (no duplicates). */
    private Set<Locomotive> locomotives = new HashSet<>();

    /** Freight wagons assigned to be transported on this route (no duplicates). */
    private Set<FreightWagon> freightWagons = new HashSet<>();

    private Boolean isScheduled = false;


    /**
     * Creates a PlannedTrainRoute by binding a route, a train, the wagons to carry, and locomotives to use.
     *
     * @param selectedPlannedRoute the route that will be executed
     * @param selectedTrain the train assigned to the route
     * @param plannedFreightWagons the freight wagons to transport on this route
     * @param plannedLocomotives the locomotives assigned to power/operate the train on this route
     */
    public PlannedTrainRoute (PlannedRoute selectedPlannedRoute,
                              Train selectedTrain,
                              Set<FreightWagon> plannedFreightWagons,
                              Set<Locomotive> plannedLocomotives) {
        this.plannedTrainRouteId = NEXT_ID++;
        this.plannedRoute = selectedPlannedRoute;
        this.train = selectedTrain;
        this.locomotives = plannedLocomotives;
        this.freightWagons = plannedFreightWagons;
    }

    /**
     * @return the planned route that this train route will execute
     */
    public PlannedRoute getPlannedRoute() {
        return plannedRoute;
    }

    /**
     * @return the train assigned to execute this route
     */
    public Train getTrain() {
        return train;
    }

    /**
     * @return the set of locomotives assigned to this planned train route
     */
    public Set<Locomotive> getLocomotives() {
        return locomotives;
    }

    /**
     * @return the set of freight wagons assigned to this planned train route
     */
    public Set<FreightWagon> getFreightWagons() {
        return freightWagons;
    }

    /**
     * @return this plannedTrainRoute id (unique identifier)
     */
    public int getPlannedTrainRouteId() {
        return plannedTrainRouteId;
    }

    public boolean isScheduled() {
        return isScheduled;
    }

    public void setScheduled() {
        this.isScheduled = true;
    }


}
