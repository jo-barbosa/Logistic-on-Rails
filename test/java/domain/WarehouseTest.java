package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Warehouse class.
 * Tests warehouse functionality including bay management and box ID uniqueness validation.
 */
public class WarehouseTest {

    private Warehouse warehouse;

    @BeforeEach
    void setUp() {
        warehouse = new Warehouse("WH001");
    }

    /**
     * Test warehouse creation with valid ID.
     */
    @Test
    void testWarehouseCreation() {
        assertEquals("WH001", warehouse.getWarehouseId());
        assertNotNull(warehouse.getAisleIds());
        assertTrue(warehouse.getAisleIds().isEmpty());
    }

    /**
     * Test loading a bay to the warehouse using bay data array.
     */
    @Test
    void testLoadBay() {
        String[] bayData = {"WH001", "A1", "B1", "10"};
        warehouse.loadBay(bayData);

        assertTrue(warehouse.getAisleIds().contains("A1"));
        assertEquals(1, warehouse.getBaysInAisle("A1").size());
        assertEquals(1, warehouse.getAllBays().size());
    }

    /**
     * Test loading multiple bays to same aisle.
     */
    @Test
    void testLoadMultipleBaysToSameAisle() {
        String[] bayData1 = {"WH001", "1", "1", "10"};
        String[] bayData2 = {"WH001", "1", "2", "15"};

        warehouse.loadBay(bayData1);
        warehouse.loadBay(bayData2);

        assertEquals(1, warehouse.getAisleIds().size());
        assertEquals(2, warehouse.getBaysInAisle("1").size());
        assertEquals(2, warehouse.getAllBays().size());
    }

    /**
     * Test loading bays to different aisles.
     */
    @Test
    void testLoadBaysToDifferentAisles() {
        String[] bayData1 = {"WH001", "1", "1", "10"};
        String[] bayData2 = {"WH001", "2", "1", "15"};
        String[] bayData3 = {"WH001", "3", "1", "20"};

        warehouse.loadBay(bayData1);
        warehouse.loadBay(bayData2);
        warehouse.loadBay(bayData3);

        assertEquals(3, warehouse.getAisleIds().size());
        assertTrue(warehouse.getAisleIds().contains("1"));
        assertTrue(warehouse.getAisleIds().contains("2"));
        assertTrue(warehouse.getAisleIds().contains("3"));
        assertEquals(3, warehouse.getAllBays().size());
    }

    /**
     * Test box ID uniqueness validation.
     */
    @Test
    void testBoxIdUniqueness() {
        assertTrue(warehouse.isBoxIdUnique("BOX001"));
        warehouse.registerBoxId("BOX001");
        assertFalse(warehouse.isBoxIdUnique("BOX001"));
        assertTrue(warehouse.isBoxIdUnique("BOX002"));
    }

    /**
     * Test box ID uniqueness with multiple IDs.
     */
    @Test
    void testMultipleBoxIdUniqueness() {
        assertTrue(warehouse.isBoxIdUnique("BOX001"));
        assertTrue(warehouse.isBoxIdUnique("BOX002"));
        assertTrue(warehouse.isBoxIdUnique("BOX003"));

        // Register some IDs
        warehouse.registerBoxId("BOX001");
        warehouse.registerBoxId("BOX002");

        // Check uniqueness after registration
        assertFalse(warehouse.isBoxIdUnique("BOX001"));
        assertFalse(warehouse.isBoxIdUnique("BOX002"));
        assertTrue(warehouse.isBoxIdUnique("BOX003"));
    }

    /**
     * Test getting bays from non-existent aisle.
     */
    @Test
    void testGetBaysFromNonExistentAisle() {
        assertTrue(warehouse.getBaysInAisle("NonExistent").isEmpty());
    }

    /**
     * Test loading null bay data throws exception.
     */
    @Test
    void testLoadNullBayData() {
        assertThrows(IllegalArgumentException.class, () -> warehouse.loadBay(null));
    }

    @Test
    void testRemoveEmptyBox() {
        Warehouse wh = new Warehouse("W1");
        LocalDateTime now = LocalDateTime.of(2025, 1, 1, 10, 0);
        Box b1_skuA = new Box("B1", "SKU-A", 5, Optional.empty(), now, "W1", "A1", "B01");
        Box b2_skuA = new Box("B2", "SKU-A", 8, Optional.empty(), now, "W1", "A1", "B02");
        Box b3_skuB = new Box("B3", "SKU-B", 3, Optional.empty(), now, "W1", "A2", "B03");
        String[] bayData = {"W1", "1", "1", "50"};
        wh.loadBay(bayData);
        wh.storeBox(b1_skuA);
        wh.storeBox(b2_skuA);
        wh.storeBox(b3_skuB);
        LinkedList<Box> aBoxes = wh.getBoxesBySKU("SKU-A");
        assertEquals(2, aBoxes.size());
        assertTrue(aBoxes.contains(b1_skuA));
        assertTrue(aBoxes.contains(b2_skuA));
        wh.removeEmptyBox(b1_skuA);
        assertEquals(1, aBoxes.size());
        assertEquals(2, wh.getTotalBoxesStored());
        wh.removeEmptyBox(b3_skuB);
        assertEquals(1, wh.getTotalBoxesStored());
        assertFalse(aBoxes.contains(b1_skuA));
    }

    @Test
    void getBoxesBySKU() {
        Warehouse wh = new Warehouse("W1");
        LocalDateTime now = LocalDateTime.of(2025, 1, 1, 10, 0);

        Box b1_skuA = new Box("B1", "SKU-A", 5, Optional.empty(), now, "W1", "A1", "B01");
        Box b2_skuA = new Box("B2", "SKU-A", 8, Optional.empty(), now, "W1", "A1", "B02");
        Box b3_skuB = new Box("B3", "SKU-B", 3, Optional.empty(), now, "W1", "A2", "B03");

        String[] bayData = {"W1", "1", "1", "50"};
        wh.loadBay(bayData);

        wh.storeBox(b1_skuA);
        wh.storeBox(b2_skuA);
        wh.storeBox(b3_skuB);

        LinkedList<Box> boxes = wh.getBoxesBySKU("UNKNOWN");
        assertNull(boxes);

        LinkedList<Box> aBoxes = wh.getBoxesBySKU("SKU-A");
        assertEquals(2, aBoxes.size());
        assertTrue(aBoxes.contains(b1_skuA));
        assertTrue(aBoxes.contains(b2_skuA));

        LinkedList<Box> bBoxes = wh.getBoxesBySKU("SKU-B");
        assertEquals(1, bBoxes.size());
        assertTrue(bBoxes.contains(b3_skuB));

        assertThrows(IllegalArgumentException.class, () -> wh.getBoxesBySKU(null));
        assertThrows(IllegalArgumentException.class, () -> wh.getBoxesBySKU("   "));

    }
}
