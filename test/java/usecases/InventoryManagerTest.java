package usecases;

import domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the InventoryManager class.
 * Validates inventory restocking behavior, capacity constraints, box ID formatting, and bay allocation strategy.
 */
class InventoryManagerTest {

    private Warehouse warehouse;
    private InventoryManager inventoryManager;

    /**
     * Initializes the warehouse and inventory manager before each test.
     * Loads two bays with predefined capacities.
     */
    @BeforeEach
    void setUp() {
        warehouse = new Warehouse("W001");

        // Add bays with capacity
        String[] bay1Data = {"W001", "1", "1", "10"};
        String[] bay2Data = {"W001", "1", "2", "5"};
        warehouse.loadBay(bay1Data);
        warehouse.loadBay(bay2Data);

        inventoryManager = new InventoryManager(warehouse);
    }

    /**
     * Verifies that a return is successfully restocked when capacity is available.
     * Also checks that the box ID is registered in the warehouse.
     */
    @Test
    void testRestockReturnSuccessfully() {
        String returnId = "RET00001";
        String sku = "SKU0009";
        int qty = 10;
        LocalDateTime receivedAt = LocalDateTime.now();
        Optional<LocalDate> expiryDate = Optional.of(LocalDate.now().plusDays(30));

        int qtyRestocked = inventoryManager.restockReturn(returnId, sku, qty, receivedAt, expiryDate);

        assertEquals(qty, qtyRestocked);
        assertFalse(warehouse.isBoxIdUnique("RET-" + returnId)); // BoxId was registered
    }

    /**
     * Verifies that a return without an expiry date is restocked correctly.
     */
    @Test
    void testRestockReturnWithoutExpiryDate() {
        String returnId = "RET00002";
        String sku = "SKU0010";
        int qty = 5;
        LocalDateTime receivedAt = LocalDateTime.now();
        Optional<LocalDate> expiryDate = Optional.empty();

        int qtyRestocked = inventoryManager.restockReturn(returnId, sku, qty, receivedAt, expiryDate);

        assertEquals(qty, qtyRestocked);
    }

    /**
     * Verifies that when all bays are full, no items are restocked and zero is returned.
     */
    @Test
    void testRestockWhenNoCapacityReturnsZero() {
        for (int i = 0; i < 15; i++) { // 10 + 5 = 15 total capacity
            inventoryManager.restockReturn("RET" + i, "SKU001", 1, LocalDateTime.now(), Optional.empty());
        }

        int qtyRestocked = inventoryManager.restockReturn("RET999", "SKU001", 1, LocalDateTime.now(), Optional.empty());

        assertEquals(0, qtyRestocked);
    }

    /**
     * Verifies that the box ID format follows the expected convention: "RET-{returnId}".
     */
    @Test
    void testBoxIdFormat() {
        String returnId = "RET00123";

        inventoryManager.restockReturn(returnId, "SKU001", 5, LocalDateTime.now(), Optional.empty());

        assertFalse(warehouse.isBoxIdUnique("RET-RET00123")); // BoxId should be registered
    }

    /**
     * Verifies that the restocking algorithm uses a first-fit strategy,
     * placing the box in the first bay with available capacity.
     */
    @Test
    void testRestockUsesFirstFitStrategy() {
        int qtyRestocked = inventoryManager.restockReturn("RET001", "SKU001", 1, LocalDateTime.now(), Optional.empty());

        assertEquals(1, qtyRestocked);

        Bay firstBay = warehouse.getAllBays().get(0);
        assertEquals(1, firstBay.getBoxCount());
    }
}