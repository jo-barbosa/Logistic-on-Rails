package tracking;

import static org.junit.Assert.*;
import org.junit.Test;

/**
 * Unit tests for Movement.
 */
public class MovementTest {

    /**
     * Tests the constructor and getters of Movement.
     */
    @Test
    public void testConstructorAndGetters() {
        Movement movement = new Movement("M1", MovementRegistry.MovementType.DISPATCH, "B1", "SKU1", "Source", "Dest", "W1");
        assertEquals("M1", movement.getMovementId());
        assertEquals(MovementRegistry.MovementType.DISPATCH, movement.getType());
        assertEquals("B1", movement.getBoxId());
        assertEquals("SKU1", movement.getSku());
        assertEquals("Source", movement.getSourceLocation());
        assertEquals("Dest", movement.getDestinationLocation());
        assertEquals("W1", movement.getWarehouseId());
        assertNotNull(movement.getTimestamp());
    }

    /**
     * Tests the toString method of Movement.
     */
    @Test
    public void testToString() {
        Movement movement = new Movement("M1", MovementRegistry.MovementType.DISPATCH, "B1", "SKU1", "Source", "Dest", "W1");
        String str = movement.toString();
        assertTrue(str.contains("DISPATCH"));
        assertTrue(str.contains("B1"));
        assertTrue(str.contains("SKU1"));
        assertTrue(str.contains("Source"));
        assertTrue(str.contains("Dest"));
        assertTrue(str.contains("W1"));
    }

}