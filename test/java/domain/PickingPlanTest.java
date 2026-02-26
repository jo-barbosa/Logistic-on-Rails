package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class PickingPlanTest {

    private PickingPlan pickingPlan;
    private PackingHeuristic heuristic;

    @BeforeEach
    void setUp() {
        // Set up a valid PackingHeuristic and PickingPlan for the tests
        heuristic = PackingHeuristic.FIRST_FIT;
        pickingPlan = new PickingPlan(heuristic);
    }

    @Test
    void testConstructor_ValidHeuristic_InitializesCorrectly() {
        // Arrange: Already set up in @BeforeEach

        // Act: Access the initialized fields
        List<Trolley> trolleys = pickingPlan.getTrolleys();
        PackingHeuristic retrievedHeuristic = pickingPlan.getHeuristic();

        // Assert: Verify that the PickingPlan is initialized correctly
        assertNotNull(pickingPlan, "The PickingPlan must not be null.");
        assertEquals(heuristic, retrievedHeuristic, "The heuristic must match the one passed to the constructor.");
        assertNotNull(trolleys, "The trolleys list must not be null.");
        assertTrue(trolleys.isEmpty(), "The trolleys list must be empty initially.");
    }

    @Test
    void testConstructor_NullHeuristic_ThrowsNullPointerException() {
        // Arrange: Define a null heuristic
        PackingHeuristic nullHeuristic = null;

        // Act & Assert: Verify that a NullPointerException is thrown with the correct message
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> new PickingPlan(nullHeuristic),
                "Must throw NullPointerException when the heuristic is null.");
        assertEquals("Packing heuristic cannot be null.",
                exception.getMessage(),
                "The exception message must be the expected one.");
    }

    @Test
    void testAddTrolley_ValidTrolley_AddsToList() {
        // Arrange: Create a valid Trolley
        Trolley trolley = new Trolley(100.0);

        // Act: Add the trolley to the PickingPlan
        pickingPlan.addTrolley(trolley);

        // Assert: Verify that the trolley was added correctly
        List<Trolley> trolleys = pickingPlan.getTrolleys();
        assertEquals(1, trolleys.size(), "The trolleys list must contain one trolley.");
        assertEquals(trolley, trolleys.get(0), "The added trolley must be the same as the one passed.");
    }

    @Test
    void testAddTrolley_NullTrolley_ThrowsNullPointerException() {
        // Arrange: Define a null trolley
        Trolley nullTrolley = null;

        // Act & Assert: Verify that a NullPointerException is thrown with the correct message
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> pickingPlan.addTrolley(nullTrolley),
                "Must throw NullPointerException when the trolley is null.");
        assertEquals("Trolley to be added cannot be null.",
                exception.getMessage(),
                "The exception message must be the expected one.");
    }

    @Test
    void testRemoveLastTrolley_EmptyList_ReturnsFalse() {
        // Arrange: The pickingPlan is empty (set up in @BeforeEach)

        // Act: Attempt to remove the last trolley
        boolean result = pickingPlan.removeLastTrolley();

        // Assert: Verify that no trolley was removed and the list remains empty
        assertFalse(result, "removeLastTrolley must return false when the list is empty.");
        assertTrue(pickingPlan.getTrolleys().isEmpty(), "The trolleys list must remain empty.");
    }

    @Test
    void testRemoveLastTrolley_NonEmptyList_RemovesLastTrolley() {
        // Arrange: Add two trolleys to the pickingPlan
        Trolley trolley1 = new Trolley(100.0);
        Trolley trolley2 = new Trolley(100.0);
        pickingPlan.addTrolley(trolley1);
        pickingPlan.addTrolley(trolley2);

        // Act: Remove the last trolley
        boolean result = pickingPlan.removeLastTrolley();

        // Assert: Verify that the last trolley was removed
        assertTrue(result, "removeLastTrolley must return true when a trolley is removed.");
        List<Trolley> trolleys = pickingPlan.getTrolleys();
        assertEquals(1, trolleys.size(), "The trolleys list must contain one trolley after removal.");
        assertEquals(trolley1, trolleys.get(0), "The remaining trolley must be the first one added.");
    }

    @Test
    void testGetTrolleys_ReturnsUnmodifiableList() {
        // Arrange: Add a trolley to the pickingPlan
        Trolley trolley = new Trolley(100.0);
        pickingPlan.addTrolley(trolley);

        // Act: Get the trolleys list and attempt to modify it
        List<Trolley> trolleys = pickingPlan.getTrolleys();

        // Assert: Verify that the list is unmodifiable
        assertThrows(UnsupportedOperationException.class,
                () -> trolleys.add(new Trolley(200.0)),
                "The trolleys list must be unmodifiable.");
        assertEquals(1, trolleys.size(), "The trolleys list must contain the added trolley.");
        assertEquals(trolley, trolleys.get(0), "The trolley in the list must be the one added.");
    }

    @Test
    void testGetHeuristic_ReturnsCorrectHeuristic() {
        // Arrange: The pickingPlan is already set up with FIRST_FIT heuristic

        // Act: Call getHeuristic
        PackingHeuristic result = pickingPlan.getHeuristic();

        // Assert: Verify that the heuristic is correct
        assertEquals(heuristic, result, "The getHeuristic method must return the correct heuristic.");
    }

    @Test
    void testToString_EmptyPickingPlan_ReturnsCorrectString() {
        // Arrange: The pickingPlan is empty (set up in @BeforeEach)

        // Act: Call toString
        String result = pickingPlan.toString();

        // Assert: Verify the toString representation
        assertEquals("PickingPlan{heuristic=FIRST_FIT, numberOfTrolleys=0}",
                result,
                "The toString representation must reflect an empty PickingPlan.");
    }

    @Test
    void testToString_PickingPlanWithTrolleys_ReturnsCorrectString() {
        // Arrange: Add two trolleys to the pickingPlan
        pickingPlan.addTrolley(new Trolley(100.0));
        pickingPlan.addTrolley(new Trolley(100.0));

        // Act: Call toString
        String result = pickingPlan.toString();

        // Assert: Verify the toString representation
        assertEquals("PickingPlan{heuristic=FIRST_FIT, numberOfTrolleys=2}",
                result,
                "The toString representation must reflect the number of trolleys.");
    }
}