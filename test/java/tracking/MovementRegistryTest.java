package tracking;

import static org.junit.Assert.*;
import org.junit.Test;
import java.util.List;

/**
 * Unit tests for MovementRegistry.
 */
public class MovementRegistryTest {

    /**
     * Tests recording a movement and retrieving all movements.
     */
    @Test
    public void testRecordAndGetAllMovements() {
        MovementRegistry registry = MovementRegistry.getInstance();
        int initialSize = registry.getAllMovements().size();
        registry.recordMovement(MovementRegistry.MovementType.DISPATCH, "B1", "SKU1", "Source", "Dest", "W1");
        List<Movement> movements = registry.getAllMovements();
        assertEquals(initialSize + 1, movements.size());
        Movement last = movements.get(movements.size() - 1);
        assertEquals(MovementRegistry.MovementType.DISPATCH, last.getType());
        assertEquals("B1", last.getBoxId());
        assertEquals("SKU1", last.getSku());
        assertEquals("Source", last.getSourceLocation());
        assertEquals("Dest", last.getDestinationLocation());
        assertEquals("W1", last.getWarehouseId());
    }

    /**
     * Tests getting movements by box ID.
     */
    @Test
    public void testGetMovementsByBox() {
        MovementRegistry registry = MovementRegistry.getInstance();
        registry.recordMovement(MovementRegistry.MovementType.RELOCATION, "B2", "SKU2", "Src", "Dst", "W2");
        List<Movement> movements = registry.getMovementsByBox("B2");
        assertFalse(movements.isEmpty());
        assertEquals("B2", movements.get(movements.size() - 1).getBoxId());
    }

    /**
     * Tests getting movements by SKU.
     */
    @Test
    public void testGetMovementsBySku() {
        MovementRegistry registry = MovementRegistry.getInstance();
        registry.recordMovement(MovementRegistry.MovementType.UNLOAD, "B3", "SKU3", "S", "D", "W3");
        List<Movement> movements = registry.getMovementsBySku("SKU3");
        assertFalse(movements.isEmpty());
        assertEquals("SKU3", movements.get(movements.size() - 1).getSku());
    }

    /**
     * Tests getting movements by type.
     */
    @Test
    public void testGetMovementsByType() {
        MovementRegistry registry = MovementRegistry.getInstance();
        registry.recordMovement(MovementRegistry.MovementType.TRANSFER, "B4", "SKU4", "So", "De", "W4");
        List<Movement> movements = registry.getMovementsByType(MovementRegistry.MovementType.TRANSFER);
        assertFalse(movements.isEmpty());
        assertEquals(MovementRegistry.MovementType.TRANSFER, movements.get(movements.size() - 1).getType());
    }

}