package domain;

import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * JUnit 4 tests for PickPath.
 *
 * Assumes:
 *  - orderedStops() returns the list provided at construction
 *  - totalDistance() stores the computed distance (no auto-computation inside PickPath)
 *  - equals/hashCode are value-based
 */
public class PickPathTest {

    /**
     * Verifies that the constructor stores the provided list of stops and the
     * provided total distance. This test used to assert both properties; they
     * are split into two focused tests below.
     */
    @Test
    public void constructor_keepsListReference() {
        List<PickStop> stops = Arrays.asList(
                new PickStop("W1", 1, 8, 5),
                new PickStop("W1", 2, 2, 2)
        );
        PickPath path = new PickPath(stops, 21);

        assertSame("Should keep reference or an equal list", stops, path.orderedStops());
    }

    @Test
    public void constructor_setsTotalDistance() {
        List<PickStop> stops = Arrays.asList(
                new PickStop("W1", 1, 8, 5),
                new PickStop("W1", 2, 2, 2)
        );
        PickPath path = new PickPath(stops, 21);

        assertEquals(21, path.totalDistance());
    }

    /**
     * Confirms equals() and hashCode() are value-based: two instances built
     * from equivalent stop lists and the same total distance should be equal
     * and have the same hash code. Changing the total distance should break
     * equality.
     */
    @Test
    public void equals_valueBased() {
        List<PickStop> s1 = Arrays.asList(
                new PickStop("W1", 1, 8, 5),
                new PickStop("W1", 2, 2, 2)
        );
        List<PickStop> s2 = Arrays.asList(
                new PickStop("W1", 1, 8, 5),
                new PickStop("W1", 2, 2, 2)
        );
        PickPath a = new PickPath(s1, 21);
        PickPath b = new PickPath(s2, 21);

        assertEquals(a, b);
    }

    @Test
    public void hashCode_valueBased() {
        List<PickStop> s1 = Arrays.asList(
                new PickStop("W1", 1, 8, 5),
                new PickStop("W1", 2, 2, 2)
        );
        List<PickStop> s2 = Arrays.asList(
                new PickStop("W1", 1, 8, 5),
                new PickStop("W1", 2, 2, 2)
        );
        PickPath a = new PickPath(s1, 21);
        PickPath b = new PickPath(s2, 21);

        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void notEquals_whenTotalDistanceDiffers() {
        List<PickStop> s1 = Arrays.asList(
                new PickStop("W1", 1, 8, 5),
                new PickStop("W1", 2, 2, 2)
        );
        List<PickStop> s2 = Arrays.asList(
                new PickStop("W1", 1, 8, 5),
                new PickStop("W1", 2, 2, 2)
        );
        PickPath a = new PickPath(s1, 21);
        PickPath c = new PickPath(s2, 22); // different total

        assertNotEquals(a, c);
    }

    /**
     * Ensures an empty path is allowed: the orderedStops list may be empty and
     * totalDistance may be zero.
     */
    @Test
    public void emptyPath_hasEmptyStops() {
        PickPath empty = new PickPath(Collections.emptyList(), 0);
        assertTrue(empty.orderedStops().isEmpty());
    }

    @Test
    public void emptyPath_zeroTotalDistance() {
        PickPath empty = new PickPath(Collections.emptyList(), 0);
        assertEquals(0, empty.totalDistance());
    }

    /**
     * Verifies totalDistance stored in PickPath matches the value computed by
     * DistanceCalculator for a small example route. This documents the
     * expectation that PickPath does not recompute distances itself.
     */
    @Test
    public void totalDistance_consistentWithDistanceCalculator() {
        // Assignment example: (0,0)->(1,8)->(2,2)->(3,4) => 11 + 13 + 9 = 33
        List<PickStop> ordered = Arrays.asList(
                new PickStop(null, 1, 8, 5),
                new PickStop(null, 2, 2, 2),
                new PickStop(null, 3, 4, 4)
        );

        DistanceCalculator calc = new DistanceCalculator();
        int computed = calc.totalDistance(calc.origin(), ordered);

        PickPath path = new PickPath(ordered, computed);
        assertEquals(33, path.totalDistance());
    }

    /**
     * Asserts that the order of stops is significant for equality: two paths
     * with the same stops in a different order should not be equal.
     */
    @Test
    public void orderOfStops_mattersForEquality() {
        List<PickStop> sA = Arrays.asList(
                new PickStop(null, 1, 8, 5),
                new PickStop(null, 2, 2, 2)
        );
        List<PickStop> sB = Arrays.asList(
                new PickStop(null, 2, 2, 2),
                new PickStop(null, 1, 8, 5)
        );

        PickPath p1 = new PickPath(sA, 10);
        PickPath p2 = new PickPath(sB, 10);

        assertNotEquals("Different order should not be equal", p1, p2);
    }

    /**
     * Documents current mutability behavior: PickPath currently retains the
     * same list instance (no defensive copy). This test verifies that changes
     * to the original list may be visible through orderedStops(). If you
     * change the implementation to defensively copy, update this test.
     */
    @Test
    public void listIdentity_noteOnMutability() {
        // This test documents current behavior (no defensive copy).
        // If you later make PickPath defensively copy the list, adjust this test accordingly.
        List<PickStop> base = new ArrayList<>();
        base.add(new PickStop("W1", 1, 1, 1));
        PickPath path = new PickPath(base, 0);

        base.add(new PickStop("W1", 1, 2, 1));
        // Depending on your implementation, this may reflect in path.orderedStops()
        assertEquals(2, path.orderedStops().size());
    }
}