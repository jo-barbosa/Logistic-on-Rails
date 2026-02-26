package service;

import domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.PackingService;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the PackingService packing algorithm and heuristics using hardcoded PickFragments.
 * No dependencies on Order, OrderLine, Box, or allocation logic.
 */
public class PackingServiceTest {

    private PackingService packingService;

    /**
     * Helper method to create a PickFragment for 'pack' tests.
     * The SKU, box, aisle, and bay fields are arbitrary and not used by the algorithm.
     */
    private PickFragment createFragment(String fragmentId, double weight, int qty) {
        if (qty <= 0) qty = 1;
        double unitWeight = (weight > 0) ? weight / qty : 0.0;
        PickFragment fragment = new PickFragment(fragmentId, 1, "SKU_TEST", qty, "B001", "A-01", "B-01");
        fragment.calculateWeight(unitWeight);
        return fragment;
    }

    @BeforeEach
    void setUp() {
        packingService = new PackingService();
    }

    /**
     * Tests that the pack method throws the correct exceptions for invalid inputs.
     */
    @Test
    void pack_InvalidInputs_ShouldThrowExceptions() {
        // Arrange: Use an empty fragment list for input
        List<PickFragment> emptyList = new ArrayList<>();

        // Act & Assert: Null fragment list should throw NullPointerException
        assertThrows(NullPointerException.class, () -> {
            packingService.pack(null, 100.0, PackingHeuristic.FIRST_FIT);
        }, "Null fragment list should throw NullPointerException.");

        // Act & Assert: Null heuristic should throw NullPointerException
        assertThrows(NullPointerException.class, () -> {
            packingService.pack(emptyList, 100.0, null);
        }, "Null heuristic should throw NullPointerException.");

        // Act & Assert: Zero capacity should throw IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> {
            packingService.pack(emptyList, 0.0, PackingHeuristic.FIRST_FIT);
        }, "Zero capacity should throw IllegalArgumentException.");

        // Act & Assert: Negative capacity should throw IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> {
            packingService.pack(emptyList, -10.0, PackingHeuristic.FIRST_FIT);
        }, "Negative capacity should throw IllegalArgumentException.");
    }

    /**
     * Tests that pack correctly packs fragments into a single trolley when their combined weight fits within the trolley's capacity.
     * <p>
     * Steps:
     * <ul>
     *     <li>Creates two fragments whose combined weight is less than the trolley capacity</li>
     *     <li>Calls pack with FIRST_FIT heuristic</li>
     *     <li>Asserts that only one trolley is used and both fragments are packed</li>
     * </ul>
     */
    @Test
    void pack_SimpleFit_First_Fit() {
        // Arrange: Create two fragments that together fit in one trolley
        List<PickFragment> fragments = List.of(
                createFragment("F1", 40.0, 1),
                createFragment("F2", 50.0, 1)
        );

        // Act: Pack fragments with FIRST_FIT heuristic
        PickingPlan plan = packingService.pack(fragments, 100.0, PackingHeuristic.FIRST_FIT);

        // Assert: Only one trolley should be used, with both fragments
        assertEquals(1, plan.getTrolleys().size(), "Should only use 1 trolley.");
        assertEquals(90.0, plan.getTrolleys().get(0).getCurrentWeight(), 0.001);
        assertEquals(2, plan.getTrolleys().get(0).getFragments().size());
    }

    /**
     * Tests that pack creates multiple trolleys when fragments cannot all fit into a single trolley.
     * <p>
     * Steps:
     * <ul>
     *     <li>Creates three fragments, two of which cannot fit together in one trolley</li>
     *     <li>Calls pack with FIRST_FIT heuristic</li>
     *     <li>Asserts that two trolleys are used and fragment allocation matches expected logic</li>
     * </ul>
     */
    @Test
    void pack_MultiTrolley_First_Fit() {
        // Arrange: Three fragments, two of which can't fit together
        List<PickFragment> fragments = List.of(
                createFragment("F1", 60.0, 1),
                createFragment("F2", 60.0, 1), // Doesn't fit in the first
                createFragment("F3", 30.0, 1)  // Fits in the first
        );

        // Act: Pack fragments with FIRST_FIT heuristic
        PickingPlan plan = packingService.pack(fragments, 100.0, PackingHeuristic.FIRST_FIT);

        // Assert: Two trolleys should be used; check fragment allocation
        assertEquals(2, plan.getTrolleys().size(), "Should use 2 trolleys.");

        Trolley t1 = plan.getTrolleys().get(0);
        Trolley t2 = plan.getTrolleys().get(1);

        // F1 (60) goes to T1. T1 rem 40.
        // F2 (60) doesn't fit in T1. Goes to T2. T2 rem 40.
        // F3 (30) fits in T1. Goes to T1. T1 rem 10.
        assertEquals(90.0, t1.getCurrentWeight(), 0.001, "T1 should have F1 (60) + F3 (30)");
        assertEquals(60.0, t2.getCurrentWeight(), 0.001, "T2 should have F2 (60)");
    }

    /**
     * Tests the logic of the BEST_FIT_DECREASING heuristic in the pack method.
     * <p>
     * Steps:
     * <ul>
     *     <li>Creates three fragments of different sizes</li>
     *     <li>Sorts fragments in descending order to simulate prepareFragments</li>
     *     <li>Calls pack with BEST_FIT_DECREASING</li>
     *     <li>Asserts that the fragments are distributed according to best-fit logic</li>
     * </ul>
     */
    @Test
    void pack_Best_Fit_Decreasing_Logic() {
        // Arrange: Three fragments, sorted descending for BFD
        List<PickFragment> fragments = new ArrayList<>(List.of(
                createFragment("F_Large", 60.0, 1),
                createFragment("F_Medium", 50.0, 1),
                createFragment("F_Small", 40.0, 1)
        ));

        // Sort manually to simulate prepareFragments for BFD
        Collections.sort(fragments); // Sorts by weight: [60, 50, 40]

        // Act: Pack fragments using BEST_FIT_DECREASING
        PickingPlan plan = packingService.pack(fragments, 100.0, PackingHeuristic.BEST_FIT_DECREASING);

        // Assert: Two trolleys should be created, fragments distributed by best-fit
        assertEquals(2, plan.getTrolleys().size());

        Trolley t1 = plan.getTrolleys().get(0);
        Trolley t2 = plan.getTrolleys().get(1);

        // BFD Flow (sorted list [60, 50, 40]):
        // 1. Add 60. T1 (new) has 60. (T1 rem 40).
        // 2. Add 50. Doesn't fit in T1. T2 (new) has 50. (T1 rem 40, T2 rem 50).
        // 3. Add 40. Fits in T1 (rem 0) and T2 (rem 10).
        //    Best fit (least waste) is T1 (rem 0).

        assertEquals(100.0, t1.getCurrentWeight(), 0.001, "T1 should have 60 + 40 (Best Fit)");
        assertEquals(50.0, t2.getCurrentWeight(), 0.001, "T2 should have 50");
    }

    /**
     * Tests that fragments exceeding the trolley capacity are skipped and not packed.
     * <p>
     * Steps:
     * <ul>
     *     <li>Creates one fragment that is too large and one that fits</li>
     *     <li>Calls pack with FIRST_FIT heuristic</li>
     *     <li>Asserts that only the fitting fragment is packed and the over-sized one is skipped</li>
     * </ul>
     */
    @Test
    void pack_FragmentExceedsTrolleyCapacity_ShouldBeSkipped() {
        // Arrange: One fragment too large, one that fits
        List<PickFragment> fragments = List.of(
                createFragment("F_Too_Large", 120.0, 1), // Too large
                createFragment("F_OK", 50.0, 1)
        );

        // Act: Pack fragments with FIRST_FIT heuristic
        PickingPlan plan = packingService.pack(fragments, 100.0, PackingHeuristic.FIRST_FIT);

        // Assert: Only the fitting fragment is packed
        assertEquals(1, plan.getTrolleys().size(), "Only 1 trolley should be created for F_OK.");
        Trolley t1 = plan.getTrolleys().get(0);
        assertEquals(50.0, t1.getCurrentWeight(), 0.001);
        assertEquals(1, t1.getFragments().size());
        assertEquals("F_OK", t1.getFragments().get(0).getOrderId(), "Only F_OK should be in the trolley.");
    }

    /**
     * Tests that when a fragment does not fit at all (not even partially) in the current trolley,
     * it is deferred and packed into a new trolley.
     * <p>
     * Steps:
     * <ul>
     *     <li>Creates a large fragment that nearly fills a trolley and another that does not fit at all</li>
     *     <li>Calls pack with FIRST_FIT heuristic</li>
     *     <li>Asserts that the second fragment is deferred and packed in a separate trolley</li>
     * </ul>
     */
    @Test
    void pack_DeferLogic_FragmentDoesNotFitPartially() {
        // Arrange: Large fragment fills trolley, next fragment does not fit at all
        List<PickFragment> fragments = new ArrayList<>(List.of(
                createFragment("F1_Large", 98.0, 1),
                createFragment("F2_Defer", 30.0, 10) // UnitWeight = 3.0
        ));

        // Act: Pack fragments with FIRST_FIT heuristic
        PickingPlan plan = packingService.pack(fragments, 100.0, PackingHeuristic.FIRST_FIT);

        // Assert: Should use two trolleys, second fragment deferred to new trolley
        assertEquals(2, plan.getTrolleys().size(), "Should use 2 trolleys.");

        Trolley t1 = plan.getTrolleys().get(0);
        Trolley t2 = plan.getTrolleys().get(1);

        // Flow:
        // 1. Add F1 (98) to T1. (T1 rem 2).
        // 2. Try F2 (30). Doesn't fit.
        // 3. applyCapacityRule: unitWeight=3.0. remainingCap=2.
        //    fittingQty = floor(2 / 3) = 0.
        // 4. Fragment is DEFERRED.
        // 5. deferFragment creates T2 and adds F2 (30) to T2.

        assertEquals(98.0, t1.getCurrentWeight(), 0.001);
        assertEquals(1, t1.getFragments().size());

        assertEquals(30.0, t2.getCurrentWeight(), 0.001);
        assertEquals(1, t2.getFragments().size());
        assertEquals("F2_Defer", t2.getFragments().get(0).getOrderId());
    }

    /**
     * Tests the split logic in the pack method: when a fragment can be partially packed in the current trolley,
     * it is split and the remainder is packed in a new trolley.
     * <p>
     * Steps:
     * <ul>
     *     <li>Creates a large fragment and another that needs to be split between two trolleys</li>
     *     <li>Calls pack with FIRST_FIT heuristic</li>
     *     <li>Asserts that the split is performed correctly and quantities/weights are as expected</li>
     * </ul>
     */
    @Test
    void testPack_SplitLogic_ShouldSplitFragmentCorrectly() {
        // Arrange: Large fragment fills most of trolley, next fragment should be split
        List<PickFragment> fragments = new ArrayList<>(List.of(
                createFragment("F1_Large", 80.0, 1),
                createFragment("F2_Split", 30.0, 10) // UnitWeight = 3.0
        ));

        // Act: Pack fragments with FIRST_FIT heuristic
        PickingPlan plan = packingService.pack(fragments, 100.0, PackingHeuristic.FIRST_FIT);

        // Assert: Should use two trolleys, split fragment correctly
        assertEquals(2, plan.getTrolleys().size(), "Should use 2 trolleys.");

        Trolley t1 = plan.getTrolleys().get(0);
        Trolley t2 = plan.getTrolleys().get(1);

        // Expected flow (correct behavior):
        // 1. Add F1 (80) to T1. (T1 rem 20).
        // 2. Try F2 (30). Doesn't fit.
        // 3. applyCapacityRule: unitWeight=3.0. remainingCap=20.
        //    fittingQty = floor(20 / 3) = 6.
        //    remainderQty = 10 - 6 = 4.
        // 4. T1 receives partialFragment (Qty 6, Weight 18).
        // 5. remainderFragment (Qty 4, Weight 12) is returned and added to queue.
        // 6. Loop continues, T2 is created, remainderFragment (12) is added to T2.

        assertEquals(98.0, t1.getCurrentWeight(), 0.001, "T1 (80) + Partial (18) = 98kg");
        assertEquals(2, t1.getFragments().size(), "T1 should have F1 and the partial fragment");
        assertEquals(6, t1.getFragments().get(1).getQty(), "The partial fragment in T1 should have Qty 6.");

        assertEquals(12.0, t2.getCurrentWeight(), 0.001, "T2 should have the remainder (12kg)");
        assertEquals(1, t2.getFragments().size(), "T2 should have 1 fragment (the remainder)");
        assertEquals(4, t2.getFragments().get(0).getQty(), "The remainder fragment in T2 should have Qty 4.");
    }

    /**
     * Tests the FIRST_FIT_DECREASING heuristic in the pack method.
     * <p>
     * Steps:
     * <ul>
     *     <li>Creates three fragments with varying weights</li>
     *     <li>Sorts fragments descending by weight</li>
     *     <li>Calls pack with FIRST_FIT_DECREASING</li>
     *     <li>Asserts the logic is as expected</li>
     * </ul>
     */
    @Test
    void pack_First_Fit_Decreasing_Heuristic() {
        // Arrange: Fragments will be sorted by PackingService.applySorting
        List<PickFragment> fragments = new ArrayList<>(List.of(
                createFragment("F1", 60.0, 1),
                createFragment("F2", 40.0, 1),
                createFragment("F3", 50.0, 1)
        ));
        // Act: Pack with FIRST_FIT_DECREASING (sorting handled internally)
        PickingPlan plan = packingService.pack(fragments, 100.0, PackingHeuristic.FIRST_FIT_DECREASING);
        // Assert: Two trolleys, first gets 60+40, second gets 50
        assertEquals(2, plan.getTrolleys().size());
        Trolley t1 = plan.getTrolleys().get(0);
        Trolley t2 = plan.getTrolleys().get(1);
        assertEquals(100.0, t1.getCurrentWeight(), 0.001); // 60 + 40
        assertEquals(50.0, t2.getCurrentWeight(), 0.001);  // 50
    }
}
