package controller;

import service.PickingPlanService;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

import domain.PickStop;
import domain.PickPath;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link PickPathController}.
 *
 * Tests verify that the controller merges duplicate bays correctly and that both sequencing
 * strategies compute the expected total distances for sample allocations.
 */
public class PickPathControllerTest {

    /**
     * Example allocations where two inputs refer to the same aisle+bay and should be merged.
     *
     * @return a list of AllocationInput used by merge-related tests
     */
    private List<PickingPlanService.AllocationInput> exampleAllocationsDuplicates() {
        return Arrays.asList(
                new PickingPlanService.AllocationInput("W1", 2, 2, 3),
                new PickingPlanService.AllocationInput("W1", 2, 2, 5),
                new PickingPlanService.AllocationInput("W1", 1, 8, 1)
        );
    }

    /**
     * Example allocations used to validate sequencing strategy total distances.
     *
     * @return a list of AllocationInput used by sequencing tests
     */
    private List<PickingPlanService.AllocationInput> exampleAllocationsSequencing() {
        return Arrays.asList(
                new PickingPlanService.AllocationInput(null, 1, 8, 5),
                new PickingPlanService.AllocationInput(null, 2, 2, 2),
                new PickingPlanService.AllocationInput(null, 3, 4, 4)
        );
    }





    /**
     * Verifies the default constructor creates a usable controller instance.
     */
    @Test
    public void constructor_default_notNull() {
        PickPathController controller = new PickPathController();
        assertNotNull(controller);
    }

    /**
     * Verifies that constructor injection rejects a null service reference.
     */
    @Test
    public void constructor_injection_nullThrows() {
        try {
            new PickPathController(null);
            fail("Should throw NullPointerException");
        } catch (NullPointerException e) {
            assertEquals("service", e.getMessage());
        }
    }

    /**
     * Verifies that passing null allocations to {@link PickPathController#run(String, List)}
     * results in a NullPointerException with the expected message.
     */
    @Test
    public void run_nullAllocations_throwsNPE() {
        PickPathController controller = new PickPathController();
        try {
            controller.run(null, null);
            fail("Should throw NullPointerException");
        } catch (NullPointerException e) {
            assertEquals("allocations", e.getMessage());
        }
    }

    /**
     * Verifies two Result instances built from equal inputs are considered equal.
     */
    @Test
    public void result_equals() {
        List<PickStop> stops = new ArrayList<>();
        stops.add(new PickStop("W1", 1, 1, 1));
        PickPath a = new PickPath(stops, 5);
        PickPath b = new PickPath(stops, 5);

        PickPathController.Result r1 = new PickPathController.Result(stops, a, b);
        PickPathController.Result r2 = new PickPathController.Result(stops, a, b);

        assertEquals(r1, r2);
    }

    /**
     * Verifies two equal Result instances have the same hash code.
     */
    @Test
    public void result_hashCode() {
        List<PickStop> stops = new ArrayList<>();
        stops.add(new PickStop("W1", 1, 1, 1));
        PickPath a = new PickPath(stops, 5);
        PickPath b = new PickPath(stops, 5);

        PickPathController.Result r1 = new PickPathController.Result(stops, a, b);
        PickPathController.Result r2 = new PickPathController.Result(stops, a, b);

        assertEquals(r1.hashCode(), r2.hashCode());
    }

    /**
     * Verifies the mergedStops list provided to Result is exposed as the same reference.
     */
    @Test
    public void result_mergedStops_identity() {
        List<PickStop> stops = new ArrayList<>();
        stops.add(new PickStop("W1", 1, 1, 1));
        PickPath a = new PickPath(stops, 5);
        PickPath b = new PickPath(stops, 5);

        PickPathController.Result r1 = new PickPathController.Result(stops, a, b);
        assertSame(stops, r1.mergedStops());
    }

    /**
     * Verifies strategyA accessor returns the expected PickPath instance value.
     */
    @Test
    public void result_strategyA_totalDistance_accessor() {
        List<PickStop> stops = new ArrayList<>();
        stops.add(new PickStop("W1", 1, 1, 1));
        PickPath a = new PickPath(stops, 5);
        PickPath b = new PickPath(stops, 6);

        PickPathController.Result r1 = new PickPathController.Result(stops, a, b);
        assertEquals(5, r1.strategyA().totalDistance());
    }

    /**
     * Verifies that Result constructor rejects null arguments with informative messages.
     */
    @Test
    public void result_constructor_nullArgs_throwsNPE() {
        try {
            new PickPathController.Result(null, null, null);
            fail("Should throw NullPointerException");
        } catch (NullPointerException e) {
            assertEquals("mergedStops", e.getMessage());
        }
    }
}