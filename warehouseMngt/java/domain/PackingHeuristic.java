package domain;

import java.util.List;

/**
 * PackingHeuristic defines the available strategies for bin packing in the warehouse picking plan.
 * <ul>
 *   <li>{@link #FIRST_FIT}: Places the item in the first available trolley where it fits. The scan order is the input order of the allocation rows.</li>
 *   <li>{@link #FIRST_FIT_DECREASING}: Sorts unpicked allocations by weight (largest to smallest) and places each item in the first available batch where it fits.</li>
 *   <li>{@link #BEST_FIT_DECREASING}: Sorts all unpicked allocations by weight (largest to smallest) and places each item into the batch that will result in the smallest amount of remaining unused capacity (tightest fit).</li>
 * </ul>
 */
public enum PackingHeuristic {
    /**
     * Places the item in the first available trolley where it fits. The scan order should be the input order of the allocation rows.
     */
    FIRST_FIT,
    /**
     * Sorts unpicked allocations by weight from largest to smallest and places the item in the first available batch where it fits.
     */
    FIRST_FIT_DECREASING,
    /**
     * Sorts all unpicked allocations by weight, from largest to smallest, and puts the item into the batch that will result in the smallest amount of remaining unused capacity (tightest fit).
     */
    BEST_FIT_DECREASING;

    /**
     * Provides a list of all available packing heuristics.
     * @return A List containing all enum values.
     */
    public static List<PackingHeuristic> getAvailableHeuristics() {
        return List.of(PackingHeuristic.values());
    }

}
