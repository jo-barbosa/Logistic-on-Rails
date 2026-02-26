package mapper;

import dto.PickingPlanDTO;
import domain.PackingHeuristic;
import domain.PickingPlan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PickingPlanMapperTest {

    private PickingPlan pickingPlan;

    /**
     * Sets up a valid PickingPlan for the tests.
     */
    @BeforeEach
    void setUp() {
        // Set up a valid PickingPlan for the tests
        pickingPlan = new PickingPlan(PackingHeuristic.FIRST_FIT);
    }

    /**
     * Tests the toDTO method with a valid PickingPlan, ensuring it returns a correct DTO.
     */
    @Test
    void testToDTO_ValidPickingPlan_ReturnsCorrectDTO() {
        // Arrange: The pickingPlan is already set up in @BeforeEach

        // Act: Call the toDTO method
        PickingPlanDTO result = PickingPlanMapper.toDTO(pickingPlan);

        // Assert: Verify that the DTO was created correctly
        assertNotNull(result, "The returned DTO must not be null.");
        assertEquals(pickingPlan, result.getPickingPlan(), "The PickingPlan encapsulated in the DTO must be the same as the one passed to toDTO.");
        assertEquals("PickingPlanDTO{heuristic=FIRST_FIT, numberOfTrolleys=0}",
                result.toString(), "The toString representation of the DTO must match the expected output.");
    }

    /**
     * Tests the toDTO method with a null PickingPlan, ensuring it throws a NullPointerException.
     */
    @Test
    void testToDTO_NullPickingPlan_ThrowsNullPointerException() {
        // Arrange: Define the pickingPlan as null
        PickingPlan nullPlan = null;

        // Act & Assert: Verify that a NullPointerException is thrown with the correct message
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> PickingPlanMapper.toDTO(nullPlan),
                "Must throw NullPointerException when the pickingPlan is null.");
        assertEquals("PickingPlan cannot be null when creating the DTO.",
                exception.getMessage(),
                "The exception message must be the expected one.");
    }

    /**
     * Tests the toDTO method with a PickingPlan containing trolleys, ensuring the DTO reflects the correct state.
     */
    @Test
    void testToDTO_PickingPlanWithTrolleys_ReturnsCorrectDTO() {
        // Arrange: Add trolleys to the pickingPlan to test a more complex scenario
        pickingPlan.addTrolley(new domain.Trolley(100.0));
        pickingPlan.addTrolley(new domain.Trolley(100.0));

        // Act: Call the toDTO method
        PickingPlanDTO result = PickingPlanMapper.toDTO(pickingPlan);

        // Assert: Verify that the DTO correctly reflects the PickingPlan with trolleys
        assertNotNull(result, "The returned DTO must not be null.");
        assertEquals(pickingPlan, result.getPickingPlan(), "The PickingPlan encapsulated in the DTO must be the same as the one passed to toDTO.");
        assertEquals(2, result.getPickingPlan().getTrolleys().size(), "The number of trolleys in the PickingPlan must be 2.");
        assertEquals("PickingPlanDTO{heuristic=FIRST_FIT, numberOfTrolleys=2}",
                result.toString(), "The toString representation of the DTO must reflect the number of trolleys.");
    }
}