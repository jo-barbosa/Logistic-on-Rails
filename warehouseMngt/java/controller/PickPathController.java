package controller;

import service.PickingPlanService;
import service.PickingPlanService.AllocationInput;
import domain.DistanceCalculator;
import domain.PickPath;
import domain.PickStop;
import domain.DeterministicSweep;
import domain.SequencingStrategy;
import domain.NearestNeighbour;

import java.util.List;
import java.util.Objects;

/**
 * Controller for USEI04 – Pick Path Sequencing (MVC Controller).
 *
 * Responsibilities:
 *  - Accept input allocations (from USEI03 output),
 *  - Merge duplicate bays into unique stops,
 *  - Execute Strategy A (Deterministic sweep) and Strategy B (Nearest neighbour),
 *  - Return a composite Result for the View (no console printing here).
 *
 * Notes:
 *  - The distance D is implemented inside DistanceCalculator and used inside the service.
 *  - No return leg is counted; totals are forward-only from origin (0,0).
 */
public class PickPathController {

    /**
     * Immutable DTO to return to the View layer containing merged stops and
     * the two computed pick paths (one per sequencing strategy).
     */
    public static final class Result {
        private final List<PickStop> mergedStops;
        private final PickPath strategyA;
        private final PickPath strategyB;

        /**
         * Construct a Result.
         *
         * @param mergedStops merged/unique pick stops produced from allocations
         * @param strategyA pick path computed by Strategy A (deterministic sweep)
         * @param strategyB pick path computed by Strategy B (nearest neighbour)
         * @throws NullPointerException if any argument is null
         */
        public Result(List<PickStop> mergedStops, PickPath strategyA, PickPath strategyB) {
            this.mergedStops = Objects.requireNonNull(mergedStops, "mergedStops");
            this.strategyA = Objects.requireNonNull(strategyA, "strategyA");
            this.strategyB = Objects.requireNonNull(strategyB, "strategyB");
        }

        /**
         * @return the merged pick stops (may be empty but never null)
         */
        public List<PickStop> mergedStops() { return mergedStops; }

        /**
         * @return the computed pick path for Strategy A
         */
        public PickPath strategyA() { return strategyA; }

        /**
         * @return the computed pick path for Strategy B
         */
        public PickPath strategyB() { return strategyB; }

        @Override public String toString() {
            return "Result{" +
                    "mergedStops=" + mergedStops +
                    ", strategyA=" + strategyA +
                    ", strategyB=" + strategyB +
                    '}';
        }

        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Result that)) return false;
            return Objects.equals(mergedStops, that.mergedStops) &&
                    Objects.equals(strategyA, that.strategyA) &&
                    Objects.equals(strategyB, that.strategyB);
        }

        @Override public int hashCode() {
            return Objects.hash(mergedStops, strategyA, strategyB);
        }
    }

    private final PickingPlanService service;

    /**
     * Default wiring (no DI framework): creates a distance calculator and two
     * sequencing strategies, then constructs the underlying service.
     */
    public PickPathController() {
        DistanceCalculator calc = new DistanceCalculator();
        SequencingStrategy sweep = new DeterministicSweep();   // rename if your class is DeterministicSweep
        SequencingStrategy nearest = new NearestNeighbour();   // rename if your class is nearestNeighbour
        this.service = new PickingPlanService(calc, sweep, nearest);
    }

    /**
     * Constructor injection - useful for unit tests or integrating with a DI container.
     *
     * @param service the PickingPlanService to use (must not be null)
     * @throws NullPointerException if service is null
     */
    public PickPathController(PickingPlanService service) {
        this.service = Objects.requireNonNull(service, "service");
    }

    /**
     * Execute pick path sequencing for the provided allocations.
     *
     * This method will:
     *  - convert allocations into merged pick stops using the service,
     *  - compute a pick path using the deterministic sweep strategy (Strategy A),
     *  - compute a pick path using the nearest-neighbour strategy (Strategy B),
     *  - return a {@link Result} containing the merged stops and both paths.
     *
     * @param warehouseId optional warehouse identifier (may be null)
     * @param allocations list of allocation inputs (must not be null)
     * @return a Result containing merged stops and both computed paths
     * @throws NullPointerException if allocations is null
     */
    public Result run(String warehouseId, List<AllocationInput> allocations) {
        Objects.requireNonNull(allocations, "allocations");
        // warehouseId is currently unused but kept for API compatibility / future use
        if (warehouseId != null) { /* intentionally referenced to avoid unused parameter warning */ }
        List<PickStop> stops = service.buildStopsFromAllocations();
        PickPath pathA = service.sequenceDeterministic(stops);
        PickPath pathB = service.sequenceNearestNeighbour(stops);
        return new Result(stops, pathA, pathB);
    }


}