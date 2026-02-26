package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Unit tests for the Bay class.
 * Tests bay functionality including creation, capacity management, and validation.
 */
public class BayTest {

    private Bay bay;
    private Bay bay2;

    @BeforeEach
    void setUp() {
        bay = new Bay("WH001", "A1", "B1", 10);
        bay2 = new Bay("WH001", "A1", "B2", 15);
    }

    /**
     * Test bay creation with valid parameters.
     */
    @Test
    void testBayCreationWithValidParameters() {
        assertEquals("WH001", bay.getWarehouseId());
        assertEquals("A1", bay.getAisleId());
        assertEquals("B1", bay.getBayId());
        assertEquals(10, bay.getCapacityBoxes());
    }

    /**
     * Test bay creation with another set of valid parameters.
     */
    @Test
    void testBayCreationWithDifferentValidParameters() {
        Bay anotherBay = new Bay("WH002", "A2", "B2", 15);
        assertEquals("WH002", anotherBay.getWarehouseId());
        assertEquals("A2", anotherBay.getAisleId());
        assertEquals("B2", anotherBay.getBayId());
        assertEquals(15, anotherBay.getCapacityBoxes());
    }

    /**
     * Test bay creation with null warehouse ID throws exception.
     */
    @Test
    void testBayCreationWithNullWarehouseId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Bay(null, "A1", "B1", 10);
        });
    }

    /**
     * Test bay creation with empty warehouse ID throws exception.
     */
    @Test
    void testBayCreationWithEmptyWarehouseId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Bay("", "A1", "B1", 10);
        });
    }

    /**
     * Test bay creation with whitespace warehouse ID throws exception.
     */
    @Test
    void testBayCreationWithWhitespaceWarehouseId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Bay("   ", "A1", "B1", 10);
        });
    }

    /**
     * Test bay creation with null aisle ID throws exception.
     */
    @Test
    void testBayCreationWithNullAisleId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Bay("WH001", null, "B1", 10);
        });
    }

    /**
     * Test bay creation with empty aisle ID throws exception.
     */
    @Test
    void testBayCreationWithEmptyAisleId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Bay("WH001", "", "B1", 10);
        });
    }

    /**
     * Test bay creation with whitespace aisle ID throws exception.
     */
    @Test
    void testBayCreationWithWhitespaceAisleId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Bay("WH001", "   ", "B1", 10);
        });
    }

    /**
     * Test bay creation with null bay ID throws exception.
     */
    @Test
    void testBayCreationWithNullBayId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Bay("WH001", "A1", null, 10);
        });
    }

    /**
     * Test bay creation with empty bay ID throws exception.
     */
    @Test
    void testBayCreationWithEmptyBayId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Bay("WH001", "A1", "", 10);
        });
    }

    /**
     * Test bay creation with whitespace bay ID throws exception.
     */
    @Test
    void testBayCreationWithWhitespaceBayId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Bay("WH001", "A1", "   ", 10);
        });
    }

    /**
     * Test bay creation with zero capacity throws exception.
     */
    @Test
    void testBayCreationWithZeroCapacity() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Bay("WH001", "A1", "B1", 0);
        });
    }

    /**
     * Test bay creation with negative capacity throws exception.
     */
    @Test
    void testBayCreationWithNegativeCapacity() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Bay("WH001", "A1", "B1", -5);
        });
    }

    /**
     * Test bay getters return correct values.
     */
    @Test
    void testGetters() {
        assertEquals("B1", bay.getBayId());
        assertEquals(10, bay.getCapacityBoxes());
        assertEquals("WH001", bay.getWarehouseId());
        assertEquals("A1", bay.getAisleId());
    }

    /**
     * Test bay creation with large capacity.
     */
    @Test
    void testBayCreationWithLargeCapacity() {
        Bay largeBay = new Bay("WH999", "A999", "B999", 1000000);
        assertEquals(1000000, largeBay.getCapacityBoxes());
    }

    /**
     * Test adding a box to an empty bay.
     */
    @Test
    void testAddBoxToEmptyBay() {
        Box box = new Box("B001", "SKU001", 10, Optional.of(LocalDate.of(2025, 12, 31)), LocalDateTime.now());
        bay.addBox(box);

        assertEquals(1, bay.getBoxCount());
        assertTrue(bay.getBoxes().contains(box));
        assertEquals("WH001", box.getWarehouseId());
        assertEquals("A1", box.getAisleId());
        assertEquals("B1", box.getBayId());
    }

    /**
     * Test adding null box throws exception.
     */
    @Test
    void testAddNullBoxThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            bay.addBox(null);
        });
    }

    /**
     * Test adding box when bay is at capacity throws exception.
     */
    @Test
    void testAddBoxWhenAtCapacityThrowsException() {
        Bay smallBay = new Bay("WH001", "A1", "B1", 1);
        Box box1 = new Box("B001", "SKU001", 10, Optional.of(LocalDate.of(2025, 12, 31)), LocalDateTime.now());
        Box box2 = new Box("B002", "SKU002", 10, Optional.of(LocalDate.of(2025, 12, 30)), LocalDateTime.now());

        smallBay.addBox(box1);
        assertThrows(IllegalArgumentException.class, () -> {
            smallBay.addBox(box2);
        });
    }

    /**
     * Test removing a box from the bay.
     */
    @Test
    void testRemoveBox() {
        Box box1 = new Box("B001", "SKU001", 10, Optional.of(LocalDate.of(2025, 12, 31)), LocalDateTime.now());
        Box box2 = new Box("B002", "SKU002", 10, Optional.of(LocalDate.of(2025, 12, 30)), LocalDateTime.now());

        bay.addBox(box1);
        bay.addBox(box2);

        assertEquals(2, bay.getBoxCount());
        assertTrue(bay.removeBox(box1));
        assertEquals(1, bay.getBoxCount());
        assertFalse(bay.getBoxes().contains(box1));
        assertTrue(bay.getBoxes().contains(box2));
    }

    /**
     * Test removing a box that doesn't exist returns false.
     */
    @Test
    void testRemoveNonExistentBox() {
        Box box = new Box("B001", "SKU001", 10, Optional.of(LocalDate.of(2025, 12, 31)), LocalDateTime.now());
        assertFalse(bay.removeBox(box));
    }

    /**
     * Test getBoxCount returns correct count.
     */
    @Test
    void testGetBoxCount() {
        assertEquals(0, bay.getBoxCount());

        Box box1 = new Box("B001", "SKU001", 10, Optional.of(LocalDate.of(2025, 12, 31)), LocalDateTime.now());
        Box box2 = new Box("B002", "SKU002", 10, Optional.of(LocalDate.of(2025, 12, 30)), LocalDateTime.now());

        bay.addBox(box1);
        assertEquals(1, bay.getBoxCount());

        bay.addBox(box2);
        assertEquals(2, bay.getBoxCount());

        bay.removeBox(box1);
        assertEquals(1, bay.getBoxCount());
    }

    /**
     * Test hasCapacity returns true when bay has space.
     */
    @Test
    void testHasCapacity() {
        Bay smallBay = new Bay("WH001", "A1", "B1", 2);
        assertTrue(smallBay.hasCapacity());

        Box box1 = new Box("B001", "SKU001", 10, Optional.of(LocalDate.of(2025, 12, 31)), LocalDateTime.now());
        smallBay.addBox(box1);
        assertTrue(smallBay.hasCapacity());

        Box box2 = new Box("B002", "SKU002", 10, Optional.of(LocalDate.of(2025, 12, 30)), LocalDateTime.now());
        smallBay.addBox(box2);
        assertFalse(smallBay.hasCapacity());
    }

    /**
     * Test getBoxes returns unmodifiable list.
     */
    @Test
    void testGetBoxesReturnsUnmodifiableList() {
        Box box = new Box("B001", "SKU001", 10, Optional.of(LocalDate.of(2025, 12, 31)), LocalDateTime.now());
        bay.addBox(box);

        Set<Box> boxes = bay.getBoxes();
        assertThrows(UnsupportedOperationException.class, () -> {
            boxes.add(new Box("B002", "SKU002", 10, Optional.of(LocalDate.of(2025, 12, 30)), LocalDateTime.now()));
        });
    }

    /**
     * Test relocating a box to the bay.
     */
    @Test
    void testRelocateBox() {
        Box box = new Box("B001", "SKU001", 10, Optional.of(LocalDate.of(2025, 12, 31)), LocalDateTime.now());
        // Initially box has no location
        assertNull(box.getWarehouseId());
        assertNull(box.getAisleId());
        assertNull(box.getBayId());

        bay.addBox(box);
        // After adding to bay, box should have bay's location

        assertEquals(1, bay.getBoxCount());
        assertTrue(bay.getBoxes().contains(box));
        assertEquals("WH001", box.getWarehouseId());
        assertEquals("A1", box.getAisleId());
        assertEquals("B1", box.getBayId());
        //relocate to another bay
        bay2.relocateBox(box, bay);
        assertEquals("WH001", box.getWarehouseId());
        assertEquals("A1", box.getAisleId());
        assertEquals("B2", box.getBayId());
        assertEquals(0, bay.getBoxCount());
        assertEquals(1, bay2.getBoxCount());
        assertFalse(bay.getBoxes().contains(box));
        assertTrue(bay2.getBoxes().contains(box));
    }

    /**
     * Test relocating box when bay is at capacity throws exception.
     */
    @Test
    void testAddWhenAtCapacityThrowsException() {
        Bay smallBay = new Bay("WH001", "A1", "B1", 1);
        Box box1 = new Box("B001", "SKU001", 10, Optional.of(LocalDate.of(2025, 12, 31)), LocalDateTime.now());
        Box box2 = new Box("B002", "SKU002", 10, Optional.of(LocalDate.of(2025, 12, 30)), LocalDateTime.now());

        smallBay.addBox(box1);
        assertThrows(IllegalArgumentException.class, () -> {
            smallBay.addBox(box2);
        });
    }

}