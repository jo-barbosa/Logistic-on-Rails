package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Warehouses class.
 * Tests warehouses collection functionality including warehouse management and retrieval operations.
 */
public class WarehousesTest {

    private Warehouses warehouses;

    @BeforeEach
    void setUp() {
        warehouses = new Warehouses();
    }

    /**
     * Test warehouses collection creation.
     */
    @Test
    void testWarehousesCreation() {
        assertNotNull(warehouses);
        assertNotNull(warehouses.getWarehouses());
        assertTrue(warehouses.getWarehouses().isEmpty());
    }

    /**
     * Test loading a bay into a warehouse through the warehouses collection.
     */
    @Test
    void testLoadBayThroughWarehouses() {
        String[] bayData = {"WH001", "1", "1", "10"};
        Warehouse warehouse = warehouses.getOrCreateWarehouse("WH001");
        warehouse.loadBay(bayData);

        assertEquals(1, warehouses.getWarehouses().size());
        assertTrue(warehouse.getAisleIds().contains("1"));
        assertEquals(1, warehouse.getBaysInAisle("1").size());
    }

    /**
     * Test loading multiple bays from different warehouses.
     */
    @Test
    void testLoadMultipleBaysFromDifferentWarehouses() {
        String[] bayData1 = {"WH001", "1", "1", "10"};
        String[] bayData2 = {"WH002", "1", "1", "15"};
        String[] bayData3 = {"WH001", "2", "1", "20"};

        Warehouse wh1 = warehouses.getOrCreateWarehouse("WH001");
        Warehouse wh2 = warehouses.getOrCreateWarehouse("WH002");

        wh1.loadBay(bayData1);
        wh2.loadBay(bayData2);
        wh1.loadBay(bayData3);

        assertEquals(2, warehouses.getWarehouses().size());
        assertEquals(2, wh1.getAisleIds().size());
        assertEquals(1, wh2.getAisleIds().size());
        assertEquals(2, wh1.getAllBays().size());
        assertEquals(1, wh2.getAllBays().size());
    }

    /**
     * Test that warehouse structure is properly maintained.
     */
    @Test
    void testWarehouseStructureMaintenance() {
        String[] bayData1 = {"WH001", "1", "1", "10"};
        String[] bayData2 = {"WH001", "1", "2", "15"};
        String[] bayData3 = {"WH001", "2", "1", "20"};

        Warehouse warehouse = warehouses.getOrCreateWarehouse("WH001");
        warehouse.loadBay(bayData1);
        warehouse.loadBay(bayData2);
        warehouse.loadBay(bayData3);

        assertEquals(2, warehouse.getAisleIds().size());
        assertEquals(2, warehouse.getBaysInAisle("1").size());
        assertEquals(1, warehouse.getBaysInAisle("2").size());
        assertEquals(3, warehouse.getAllBays().size());
    }

    /**
     * Test loading bays with same warehouse but different aisles.
     */
    @Test
    void testLoadBaysWithSameWarehouseDifferentAisles() {
        String[] bayDataA1 = {"WH001", "1", "1", "10"};
        String[] bayDataA2 = {"WH001", "2", "1", "15"};
        String[] bayDataB1 = {"WH001", "3", "1", "20"};

        Warehouse warehouse = warehouses.getOrCreateWarehouse("WH001");
        warehouse.loadBay(bayDataA1);
        warehouse.loadBay(bayDataA2);
        warehouse.loadBay(bayDataB1);

        assertEquals(3, warehouse.getAisleIds().size());
        assertTrue(warehouse.getAisleIds().contains("1"));
        assertTrue(warehouse.getAisleIds().contains("2"));
        assertTrue(warehouse.getAisleIds().contains("3"));
    }

    /**
     * Test warehouse creation and retrieval.
     */
    @Test
    void testGetOrCreateWarehouse() {
        Warehouse warehouse1 = warehouses.getOrCreateWarehouse("WH001");
        Warehouse warehouse2 = warehouses.getOrCreateWarehouse("WH001");
        Warehouse warehouse3 = warehouses.getOrCreateWarehouse("WH002");

        assertSame(warehouse1, warehouse2);
        assertNotSame(warehouse1, warehouse3);
        assertEquals("WH001", warehouse1.getWarehouseId());
        assertEquals("WH002", warehouse3.getWarehouseId());
    }
}
