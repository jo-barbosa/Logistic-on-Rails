package dto;

import domain.PackingHeuristic;
import domain.PickingPlan;
import domain.Trolley;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PickingPlanDTOTest {

    private PickingPlan pickingPlan;

    @BeforeEach
    void setUp() {
        // Set up a valid PickingPlan for the tests
        pickingPlan = new PickingPlan(PackingHeuristic.FIRST_FIT);
    }

    @Test
    void testConstructor_ValidPickingPlan_InitializesCorrectly() {
        // Arrange: The pickingPlan is already set up in @BeforeEach

        // Act: Create a new PickingPlanDTO
        PickingPlanDTO dto = new PickingPlanDTO(pickingPlan);

        // Assert: Verify that the DTO was initialized correctly
        assertNotNull(dto, "The DTO must not be null.");
        assertEquals(pickingPlan, dto.getPickingPlan(), "The encapsulated PickingPlan must be the same as the one passed to the constructor.");
    }

    @Test
    void testConstructor_NullPickingPlan_ThrowsNullPointerException() {
        // Arrange: Define the pickingPlan as null
        PickingPlan nullPlan = null;

        // Act & Assert: Verify that a NullPointerException is thrown with the correct message
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> new PickingPlanDTO(nullPlan),
                "Must throw NullPointerException when the pickingPlan is null.");
        assertEquals("PickingPlan cannot be null.",
                exception.getMessage(),
                "The exception message must be the expected one.");
    }

    @Test
    void testGetPickingPlan_ReturnsCorrectPickingPlan() {
        // Arrange: Create a DTO with the pickingPlan
        PickingPlanDTO dto = new PickingPlanDTO(pickingPlan);

        // Act: Call getPickingPlan
        PickingPlan result = dto.getPickingPlan();

        // Assert: Verify that the returned PickingPlan is the same as the one passed
        assertEquals(pickingPlan, result, "The getPickingPlan method must return the encapsulated PickingPlan.");
    }

    @Test
    void testToString_EmptyPickingPlan_ReturnsCorrectString() {
        // Arrange: Create a DTO with an empty PickingPlan
        PickingPlanDTO dto = new PickingPlanDTO(pickingPlan);

        // Act: Call toString
        String result = dto.toString();

        // Assert: Verify the toString representation
        assertEquals("PickingPlanDTO{heuristic=FIRST_FIT, numberOfTrolleys=0}",
                result,
                "The toString representation must reflect an empty PickingPlan.");
    }

    @Test
    void testToString_PickingPlanWithTrolleys_ReturnsCorrectString() {
        // Arrange: Add trolleys to the pickingPlan
        pickingPlan.addTrolley(new Trolley(100.0));
        pickingPlan.addTrolley(new Trolley(100.0));
        PickingPlanDTO dto = new PickingPlanDTO(pickingPlan);

        // Act: Call toString
        String result = dto.toString();

        // Assert: Verify the toString representation
        assertEquals("PickingPlanDTO{heuristic=FIRST_FIT, numberOfTrolleys=2}",
                result,
                "The toString representation must reflect the number of trolleys.");
    }

    @Test
    void testToString_NullTrolleyList_ReturnsErrorString() {
        // Arrange: Create a PickingPlan with a null trolley list (simulating an edge case)
        PickingPlan invalidPlan = new PickingPlan(PackingHeuristic.FIRST_FIT) {
            @Override
            public java.util.List<Trolley> getTrolleys() {
                return null; // Simulate a null trolley list
            }
        };
        PickingPlanDTO dto = new PickingPlanDTO(invalidPlan);

        // Act: Call toString
        String result = dto.toString();

        // Assert: Verify the toString representation for null trolley list
        assertEquals("PickingPlanDTO{pickingPlan or trolleys=null}",
                result,
                "The toString representation must handle a null trolley list correctly.");
    }
}