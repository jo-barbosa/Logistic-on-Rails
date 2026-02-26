package domain;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the PackingHeuristic enumeration, ensuring its structure and
 * the functionality of the static helper method used by the Controller.
 */
public class PackingHeuristicTest {

    /**
     * Tests whether all required enum constants exist and verifies the total count.
     */
    @Test
    public void testEnumConstantsExistenceAndCount() {
        // Assert that the enum has exactly 3 heuristic constants.
        assertEquals(3, PackingHeuristic.values().length,
                "The enum must contain exactly 3 heuristic types (FF, FFD, BFD).");

        // Assert that each required constant is defined.
        assertNotNull(PackingHeuristic.valueOf("FIRST_FIT"), "FIRST_FIT must be defined.");
        assertNotNull(PackingHeuristic.valueOf("FIRST_FIT_DECREASING"), "FIRST_FIT_DECREASING must be defined.");
        assertNotNull(PackingHeuristic.valueOf("BEST_FIT_DECREASING"), "BEST_FIT_DECREASING must be defined.");
    }

    /**
     * Tests the static method getAvailableHeuristics() to ensure it correctly returns
     * all available options to the UI/Controller.
     */
    @Test
    public void testGetAvailableHeuristicsContentAndSize() {
        // Action: Retrieve the list via the static method
        List<PackingHeuristic> heuristics = PackingHeuristic.getAvailableHeuristics();

        // 1. Assert size and non-null
        assertNotNull(heuristics, "The returned list of heuristics should not be null.");
        assertEquals(3, heuristics.size(), "The list size must match the total number of enum constants (3).");

        // 2. Assert all required heuristics are present in the list
        assertTrue(heuristics.contains(PackingHeuristic.FIRST_FIT), "List must contain FIRST_FIT.");
        assertTrue(heuristics.contains(PackingHeuristic.FIRST_FIT_DECREASING), "List must contain FIRST_FIT_DECREASING.");
        assertTrue(heuristics.contains(PackingHeuristic.BEST_FIT_DECREASING), "List must contain BEST_FIT_DECREASING.");
    }

    /**
     * Tests the immutability of the list returned by getAvailableHeuristics().
     * This is a good practice test for static utility methods.
     */
    @Test
    public void testReturnedListIsUnmodifiable() {
        List<PackingHeuristic> heuristics = PackingHeuristic.getAvailableHeuristics();

        // Attempt to add a new element to the returned list, which should throw an exception
        assertThrows(UnsupportedOperationException.class, () -> {
            heuristics.add(PackingHeuristic.FIRST_FIT);
        }, "The returned list should be unmodifiable/immutable to protect the system's defined options.");
    }
}