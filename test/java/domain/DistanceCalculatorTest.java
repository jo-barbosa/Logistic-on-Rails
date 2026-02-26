package domain;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Unit tests for the {@link DistanceCalculator} class.
 * <p>These tests verify the distance calculation rules used by the warehouse
 * picking system. They exercise same-aisle distances, distances between
 * different aisles, and a multi-stop total distance example taken from the
 * assignment specification.</p>
 */
public class DistanceCalculatorTest {

    /** DistanceCalculator instance used by the tests. */
    private final DistanceCalculator calc = new DistanceCalculator();

    /**
     * Verifies that two locations in the same aisle compute the distance as the
     * absolute difference of their positions along the aisle.
     * Example: (2,10) -> (2,3) should yield |10-3| = 7.
     */
    @Test
    public void sameAisleDistance() {
        // (2,10) -> (2,3) => |10-3| = 7
        assertEquals(7, calc.distance(2, 10, 2, 3));
    }

    /**
     * Verifies the distance calculation for locations in different aisles.
     * The expected distance includes: exit distance from first aisle to the
     * main corridor, lateral aisle-to-aisle travel, and entry distance into
     * the destination aisle. Example: (1,8) -> (2,2) => 8 + |1-2|*3 + 2 = 13.
     */
    @Test
    public void differentAislesDistance() {
        // (1,8) -> (2,2) => 8 + |1-2|*3 + 2 = 13
        assertEquals(13, calc.distance(1, 8, 2, 2));
    }

    /**
     * Verifies the total path distance when visiting a sequence of pick stops.
     * The test constructs a path: (1,8) -> (2,2) -> (3,4) and computes the
     * total distance starting from the origin (0,0). Expected segment
     * distances: (0,0)->(1,8)=11; (1,8)->(2,2)=13; (2,2)->(3,4)=9; Total=33.
     */
    @Test
    public void totalDistanceMatchesAssignmentExample() {
        // Path: (1,8) -> (2,2) -> (3,4) starting at (0,0)
        List<PickStop> path = Arrays.asList(
                new PickStop(null, 1, 8, 5),
                new PickStop(null, 2, 2, 2),
                new PickStop(null, 3, 4, 4)
        );
        int total = calc.totalDistance(calc.origin(), path);
        // (0,0)->(1,8)=11; (1,8)->(2,2)=13; (2,2)->(3,4)=9; Total=33
        assertEquals(33, total);
    }

    /**
     * Verifies the distance from the origin to the first stop.
     * This test checks the segment: (0,0) -> (1,8), expecting a distance of 11.
     */
    @Test
    public void originToFirstStopDistance() {
        List<PickStop> path = Arrays.asList(
                new PickStop(null, 1, 8, 5),
                new PickStop(null, 2, 2, 2),
                new PickStop(null, 3, 4, 4)
        );
        assertEquals(11, calc.distance(calc.origin(), path.get(0).coord()));
    }

    /**
     * Verifies the distance between the first and second stops.
     * This test checks the segment: (1,8) -> (2,2), expecting a distance of 13.
     */
    @Test
    public void firstToSecondStopDistance() {
        List<PickStop> path = Arrays.asList(
                new PickStop(null, 1, 8, 5),
                new PickStop(null, 2, 2, 2),
                new PickStop(null, 3, 4, 4)
        );
        assertEquals(13, calc.distance(path.get(0).coord(), path.get(1).coord()));
    }

    /**
     * Verifies the distance between the second and third stops.
     * This test checks the segment: (2,2) -> (3,4), expecting a distance of 9.
     */
    @Test
    public void secondToThirdStopDistance() {
        List<PickStop> path = Arrays.asList(
                new PickStop(null, 1, 8, 5),
                new PickStop(null, 2, 2, 2),
                new PickStop(null, 3, 4, 4)
        );
        assertEquals(9, calc.distance(path.get(1).coord(), path.get(2).coord()));
    }
}