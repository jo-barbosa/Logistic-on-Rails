package service;

import domain.PickPath;
import domain.PickStop;
import repos.WMSRepository;
import domain.*;

import java.util.*;

/**
 * Orchestrates USEI04:
 *  - Merge duplicate bays into stops
 *  - Sequence with Strategy A and B
 *  - Compute total distance (no return leg)
 */
public class PickingPlanService {

    /**
     * Distance calculator used to compute total path distances.
     */
    private final DistanceCalculator calc;

    /**
     * Deterministic (sweep) sequencing strategy.
     */
    private final SequencingStrategy sweep;

    /**
     * Nearest-neighbour sequencing strategy.
     */
    private final SequencingStrategy nearest;

    private WMSRepository repo;

    /**
     * Create a new PickingPlanService.
     *
     * @param calc    distance calculator used to compute totals
     * @param sweep   deterministic sequencing strategy (sweep)
     * @param nearest nearest-neighbour sequencing strategy
     */
    public PickingPlanService(DistanceCalculator calc,
                              SequencingStrategy sweep,
                              SequencingStrategy nearest) {
        repo = WMSRepository.getInstance();
        this.calc = calc;
        this.sweep = sweep;
        this.nearest = nearest;
    }

    /**
     * Lightweight allocation view used by tests/adapters.
     *
     * @param warehouseId warehouse identifier; may be {@code null}
     * @param aisle       aisle number
     * @param bay         bay number
     * @param qty         allocated quantity for this location
     */
    public record AllocationInput(String warehouseId, int aisle, int bay, int qty) {}

    /**
     * Merge duplicate allocations into pick stops.
     *
     * <p>Duplicates are determined by the tuple (warehouseId, aisle, bay). Quantities for
     * matching keys are summed. The insertion order of the first occurrence of each unique
     * key is preserved in the returned list (implementation uses a {@link LinkedHashMap}).
     *
     * <p>Warehouse id values are treated as {@code null} when an empty string key is encountered.
     *
     * @return list of {@link PickStop} objects representing merged allocations
     */
    public List<PickStop> buildStopsFromAllocations() {
        List<AllocationInput> allocations = buildAllocationInputList();
        Map<String, Integer> acc = new LinkedHashMap<>();
        for (var a : allocations) {
            String key = (a.warehouseId() == null ? "" : a.warehouseId()) + "|" + a.aisle() + "|" + a.bay();
            acc.merge(key, a.qty(), Integer::sum);
        }
        List<PickStop> out = new ArrayList<>(acc.size());
        for (var e : acc.entrySet()) {
            String[] parts = e.getKey().split("\\|", -1);
            try {
                String wh = parts[0].isEmpty() ? null : parts[0];
                int aisle = Integer.parseInt(parts[1]);
                int bay   = Integer.parseInt(parts[2]);
                out.add(new PickStop(wh, aisle, bay, e.getValue()));
            } catch (ArrayIndexOutOfBoundsException | NumberFormatException ex) {
                throw new IllegalStateException("Invalid internal key format while building PickStop: " + e.getKey(), ex);
            }
        }
        return out;
    }

    /**
     * Build a list of allocation inputs from the repository's pick path bays.
     *
     * @return list of {@link AllocationInput} objects
     */
    private List<AllocationInput> buildAllocationInputList() {
        List<Pair<Bay,Integer>> bays = repo.getPickPathBays();
        List<AllocationInput> allocations = new ArrayList<>();
        for (var pair : bays) {
            Bay bay = pair.getKey();
            Integer qty = pair.getValue();
            allocations.add(new AllocationInput(bay.getWarehouseId(), Integer.parseInt(bay.getAisleId()), Integer.parseInt(bay.getBayId()), qty));
        }

        return allocations;
    }

    /**
     * Sequence stops using the deterministic (sweep) strategy and compute total distance.
     *
     * <p>The returned {@link PickPath} contains the ordered stops and the total distance as
     * computed by the configured {@link DistanceCalculator}. The distance does not include a return leg.
     *
     * @param stops list of stops to sequence
     * @return a {@link PickPath} with ordered stops and total distance
     */
    public PickPath sequenceDeterministic(List<PickStop> stops) {
        Objects.requireNonNull(stops, "stops must not be null");
        try {
            var ordered = sweep.sequence(stops, calc);
            int total = calc.totalDistance(calc.origin(), ordered);
            return new PickPath(ordered, total);
        } catch (RuntimeException ex) {
            throw new IllegalStateException("Failed to sequence deterministically", ex);
        }
    }

    /**
     * Sequence stops using the nearest-neighbour strategy and compute total distance.
     *
     * <p>The returned {@link PickPath} contains the ordered stops and the total distance as
     * computed by the configured {@link DistanceCalculator}. The distance does not include a return leg.
     *
     * @param stops list of stops to sequence
     * @return a {@link PickPath} with ordered stops and total distance
     */
    public PickPath sequenceNearestNeighbour(List<PickStop> stops) {
        Objects.requireNonNull(stops, "stops must not be null");
        try {
            var ordered = nearest.sequence(stops, calc);
            int total = calc.totalDistance(calc.origin(), ordered);
            return new PickPath(ordered, total);
        } catch (RuntimeException ex) {
            throw new IllegalStateException("Failed to sequence using nearest-neighbour", ex);
        }
    }
}