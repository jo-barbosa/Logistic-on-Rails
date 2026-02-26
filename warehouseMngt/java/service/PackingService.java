package service;

import domain.*;
import repos.WMSRepository;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class responsible for implementing the Bin Packing algorithms (FF, FFD, BFD)
 * required for the Picking Plan generation (USEI03).
 * It acts as the Information Expert for capacity allocation logic and data preparation.
 */
public class PackingService {

    private final WMSRepository repository;

    /**
     * Constructs the PackingService and retrieves the singleton WMSRepository instance.
     */
    public PackingService() {
        this.repository = WMSRepository.getInstance();
        if (this.repository == null) {
            throw new IllegalStateException("WMSRepository instance could not be retrieved.");
        }
    }

    /**
     * Prepares the raw Pick Fragments for the packing process.
     * This involves:
     * 1. Flattening the Order -> OrderLine -> picks structure into a List<PickFragment>.
     * 2. Calculating the total weight for each fragment (using the Repository).
     * 3. Sorting the list based on the selected heuristic (FFD/BFD require descending weight).
     *
     * @param ordersMap The map of allocated orders for the warehouse (Map<String, Order>).
     * @param heuristic The selected heuristic, which dictates the sorting order.
     * @return The list of prepared PickFragments, weighted and sorted as needed.
     * @throws NullPointerException if ordersMap or heuristic is null.
     */
    public List<PickFragment> prepareFragments(Map<String, Order> ordersMap, PackingHeuristic heuristic) {

        Objects.requireNonNull(ordersMap, "Orders map cannot be null.");
        Objects.requireNonNull(heuristic, "Heuristic cannot be null.");

        // 1. Flatten Order -> OrderLine -> picks into PickFragment objects
        List<PickFragment> fragments = ordersMap.values().stream() // Stream over Orders
                .flatMap(order -> order.getOrderLines().stream()) // Stream over OrderLines within each Order
                .flatMap(orderLine -> orderLine.getPicks().entrySet().stream() // Stream over picks (Map.Entry<Box, Integer>) within each OrderLine
                        .map(pickEntry -> {
                            Box box = pickEntry.getKey();
                            int qty = pickEntry.getValue();

                            // Create the PickFragment domain object
                            PickFragment fragment = new PickFragment(
                                    orderLine.getOrderId(),
                                    orderLine.getLineNo(),
                                    orderLine.getSKU(),
                                    qty,
                                    box.getBoxId(),
                                    box.getAisleId(),
                                    box.getBayId()
                            );

                            // Calculate Weight for the fragment using Repository data
                            try {
                                double unitWeight = repository.getUnitWeight(fragment.getSku());
                                fragment.calculateWeight(unitWeight);
                            } catch (Exception e) {
                                // Handle cases where unit weight might be missing for an SKU
                                System.err.printf("Warning: Could not calculate weight for fragment %s (SKU: %s). Weight set to 0. Error: %s%n",
                                        fragment, fragment.getSku(), e.getMessage());
                                fragment.calculateWeight(0.0); // Set weight to 0 if lookup fails
                            }
                            return fragment;
                        })
                )
                .collect(Collectors.toList());

        // 3. Apply sorting based on the heuristic
        applySorting(fragments, heuristic);

        return fragments;
    }

    /**
     * Executes the main Bin Packing logic.
     * Assigns prepared fragments to capacity-bounded trolleys based on the selected heuristic.
     * Uses a LinkedList as a queue to process fragments, allowing efficient pollFirst and addFirst operations for handling remainders from splits.
     *
     * @param preparedFragments The list of PickFragments ready for packing (weighted and sorted).
     * @param capacity The maximum weight capacity of each trolley (C).
     * @param heuristic The packing heuristic selected (H).
     * @return A completed PickingPlan object containing all allocated trolleys.
     * @throws NullPointerException if preparedFragments or heuristic is null.
     * @throws IllegalArgumentException if capacity is not positive.
     */
    public PickingPlan pack(List<PickFragment> preparedFragments, double capacity, PackingHeuristic heuristic) {
        Objects.requireNonNull(preparedFragments, "Fragment list cannot be null.");
        Objects.requireNonNull(heuristic, "Heuristic cannot be null.");

        if (capacity <= 0) {
            throw new IllegalArgumentException("Trolley capacity must be a positive value.");
        }

        PickingPlan pickingPlan = new PickingPlan(heuristic);

        if (!preparedFragments.isEmpty() && pickingPlan.getTrolleys().isEmpty()) {
            pickingPlan.addTrolley(new Trolley(capacity));
        }

        // Apply sorting based on the heuristic
        applySorting(preparedFragments, heuristic);

        // Use LinkedList as a queue for efficient pollFirst (remove from front) and addFirst (add to front for priority processing of remainders)
        LinkedList<PickFragment> fragmentsToProcess = new LinkedList<>(preparedFragments);

        while (!fragmentsToProcess.isEmpty()) {
            PickFragment fragment = fragmentsToProcess.pollFirst(); // Remove and get the first fragment

            Trolley targetTrolley = findOrAddTrolley(pickingPlan, fragment, capacity, heuristic);
            if (targetTrolley == null) continue;

            if (targetTrolley.canFit(fragment)) {
                targetTrolley.addFragment(fragment);
            } else {
                PickFragment remainder = applyCapacityRule(targetTrolley, fragment, capacity, pickingPlan, heuristic);
                if (remainder != null) {
                    fragmentsToProcess.addFirst(remainder); // Add the remainder to the front for next processing
                }
            }
        }

        return pickingPlan;
    }

    // --- Helper Methods ---

    /**
     * Sorts the list of fragments based on the heuristic requirements (FFD/BFD need descending weight).
     * Uses Collections.sort with PickFragment's Comparable implementation for descending order.
     *
     * @param fragments The list of PickFragments to sort.
     * @param heuristic The selected heuristic.
     */
    private void applySorting(List<PickFragment> fragments, PackingHeuristic heuristic) {
        if (heuristic == PackingHeuristic.FIRST_FIT_DECREASING || heuristic == PackingHeuristic.BEST_FIT_DECREASING) {
            Collections.sort(fragments); // PickFragment implements Comparable for descending weight
        }
    }

    /**
     * Finds or creates a suitable trolley for the given fragment based on the selected heuristic.
     * Encapsulates the core logic differences between FF, FFD, and BFD placement strategies.
     * Uses a List<Trolley> from PickingPlan to iterate over existing trolleys.
     *
     * @param plan The current picking plan containing existing trolleys.
     * @param fragment The fragment to place.
     * @param capacity The maximum capacity of a trolley.
     * @param heuristic The heuristic being applied.
     * @return The target Trolley (either existing or newly created).
     */
    private Trolley findOrAddTrolley(PickingPlan plan, PickFragment fragment, double capacity, PackingHeuristic heuristic) {
        List<Trolley> trolleys = plan.getTrolleys();
        Trolley foundTrolley = null;

        switch (heuristic) {
            case FIRST_FIT:
            case FIRST_FIT_DECREASING:
                for (Trolley trolley : trolleys) {
                    if (trolley.canFitAtLeastOne(fragment)) {
                        foundTrolley = trolley;
                        break;
                    }
                }
                break;
            case BEST_FIT_DECREASING:
                double minRemainingCapacity = Double.MAX_VALUE;
                for (Trolley trolley : trolleys) {
                    double remaining = trolley.getCapacity() - trolley.getCurrentWeight();
                    double unitWeight = (fragment.getQty() > 0) ? fragment.getCalculatedWeight() / fragment.getQty() : 0;
                    if (remaining >= unitWeight - 1e-6 && remaining < minRemainingCapacity) {
                        minRemainingCapacity = remaining;
                        foundTrolley = trolley;
                    }
                }
                break;
        }

        if (foundTrolley == null) {
            double unitWeight = (fragment.getQty() > 0) ? fragment.getCalculatedWeight() / fragment.getQty() : 0;
            if (unitWeight > capacity) {
                System.err.printf("ERROR: Fragment %s (Weight: %.2f) exceeds maximum trolley capacity (%.2f). Item SKIPPED.%n",
                        fragment, fragment.getCalculatedWeight(), capacity);
                return null;
            }
            foundTrolley = new Trolley(capacity);
            plan.addTrolley(foundTrolley);
            System.out.println("Creating new trolley for fragment: " + fragment);
        }

        return foundTrolley;
    }

    /**
     * Handles the scenario where a fragment does not fit entirely into the chosen trolley.
     * Implements the SPLIT rule: If at least one unit fits (based on weight), a partial fragment is created and added to the current trolley.
     * The remaining units, if any, are returned as a new fragment for future assignment.
     * If not even one unit fits, the fragment is deferred entirely to a new trolley.
     * All weight calculations are based on unit weight multiplied by quantity.
     *
     * @param targetTrolley The trolley that was considered but failed to fit the fragment.
     * @param fragment The original fragment that needs handling.
     * @param capacity The maximum capacity of a trolley.
     * @param plan The overall picking plan.
     * @param heuristic The heuristic being used.
     * @return A new PickFragment representing the remainder, or null if no remainder or deferred.
     */
    private PickFragment applyCapacityRule(
            Trolley targetTrolley,
            PickFragment fragment,
            double capacity,
            PickingPlan plan,
            PackingHeuristic heuristic
    ) {
        double remainingCapacity = targetTrolley.getCapacity() - targetTrolley.getCurrentWeight();
        double unitWeight = (fragment.getQty() > 0) ? fragment.getCalculatedWeight() / fragment.getQty() : 0;

        if (unitWeight <= 0) {
            System.err.printf("Skipping fragment %s because unit weight is non-positive (%.2f).%n", fragment, unitWeight);
            return null;
        }

        // Calculate how many units can fit in the remaining capacity
        int fittingQuantity = (int) Math.floor(remainingCapacity / unitWeight);

        if (fittingQuantity >= 1) {
            // Place as many units as will fit in the current trolley
            int remainderQuantity = fragment.getQty() - fittingQuantity;
            PickFragment partialFragment = new PickFragment(
                    fragment.getOrderId(),
                    fragment.getLineNo(),
                    fragment.getSku(),
                    fittingQuantity,
                    fragment.getBoxId(),
                    fragment.getAisleId(),
                    fragment.getBayId()
            );
            partialFragment.calculateWeight(unitWeight);
            targetTrolley.addFragment(partialFragment);
            System.out.printf("Added partial fragment (%d units, %.2fkg) to trolley %d%n",
                    fittingQuantity, partialFragment.getCalculatedWeight(), targetTrolley.getId());
            System.out.printf("Trolley #%d now has %.2fkg of %.2fkg used.%n",
                    targetTrolley.getId(), targetTrolley.getCurrentWeight(), targetTrolley.getCapacity());

            // If there is a remainder, create and return it for further assignment
            if (remainderQuantity > 0) {
                PickFragment remainderFragment = new PickFragment(
                        fragment.getOrderId(),
                        fragment.getLineNo(),
                        fragment.getSku(),
                        remainderQuantity,
                        fragment.getBoxId(),
                        fragment.getAisleId(),
                        fragment.getBayId()
                );
                remainderFragment.calculateWeight(unitWeight);
                System.out.printf("Log: Remainder of %d units for fragment %s carried over.%n",
                        remainderQuantity, fragment.getOrderId());
                return remainderFragment;
            }
        } else {
            // Not even one unit fits; defer the fragment to a new trolley
            System.out.printf("Log: Fragment %s (Weight: %.2f) skipped due to capacity in Trolley #%d. Deferring entirely.%n",
                    fragment.getOrderId(), fragment.getCalculatedWeight(), targetTrolley.getId());
            deferFragment(fragment, capacity, plan, heuristic);
        }
        return null;
    }

    /**
     * Helper method to handle deferring a fragment to the next appropriate trolley.
     * This usually means creating a new trolley specifically for the deferred item.
     *
     * @param fragment The fragment to defer.
     * @param capacity The trolley capacity.
     * @param plan The overall picking plan.
     * @param heuristic The heuristic (needed if placement logic differs).
     */
    private void deferFragment(PickFragment fragment, double capacity, PickingPlan plan, PackingHeuristic heuristic) {
        // DEFER: Create a new trolley and add the fragment there.
        Trolley newTrolley = new Trolley(capacity);
        plan.addTrolley(newTrolley);

        if (newTrolley.canFit(fragment)) {
            newTrolley.addFragment(fragment);
        } else {
            // ERROR: Fragment exceeds the maximum trolley capacity itself.
            System.err.printf("ERROR: Deferred fragment %s (Weight: %.2f) exceeds maximum trolley capacity (%.2f). Item SKIPPED.%n",
                    fragment.getOrderId(), fragment.getCalculatedWeight(), capacity);
        }
    }
}