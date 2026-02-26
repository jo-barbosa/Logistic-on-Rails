package domain;

import static org.junit.Assert.*;
import org.junit.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

public class BoxTest {

    /**
     * Test creating a valid box with entry date
     */
    @Test
    public void testCreateValidBoxWithreceivedAt() {
        Box box = new Box("BOX001", "SKU001", 100, Optional.of(LocalDate.of(2026, 12, 31)), LocalDateTime.of(2024, 1, 1, 10, 0, 0));

        assertEquals("BOX001", box.getBoxId());
        assertEquals("SKU001", box.getSKU());
        assertEquals(100, box.getQuantity());
        assertEquals(LocalDate.of(2026, 12, 31), box.getExpiryDate().get());
        assertEquals(LocalDateTime.of(2024, 1, 1, 10, 0, 0), box.getReceivedAt());
    }

    /**
     * Test creating a valid box without entry date (should use current date/time)
     */
    @Test
    public void testCreateValidBoxWithoutreceivedAt() {
        Box box = new Box("BOX002", "SKU002", 200,null, LocalDateTime.now());

        assertEquals("BOX002", box.getBoxId());
        assertEquals("SKU002", box.getSKU());
        assertEquals(200, box.getQuantity());
        assertEquals(Optional.empty(), box.getExpiryDate());
        assertNotNull(box.getReceivedAt());
    }

    /**
     * Test creating box with invalid entry date format
     */
    @Test
    public void testCreateBoxWithInvalidreceivedAt() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Box("BOX003", "SKU003", 150, Optional.of(LocalDate.of(2026, 11, 15)), null);
        });
    }

    /**
     * Test creating box with empty box ID
     */
    @Test
    public void testCreateBoxWithEmptyId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Box("", "SKU004", 50, Optional.of(LocalDate.of(2026, 1, 1)), LocalDateTime.of(2024, 3, 3, 12, 0, 0));
        });
    }

    /**
     * Test creating box with negative quantity
     */
    @Test
    public void testCreateBoxWithNegativeQuantity() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Box("BOX005", "SKU005", -10, Optional.of(LocalDate.of(2026, 5, 5)), LocalDateTime.of(2024, 4, 4, 14, 0, 0));
        });
    }

    /**
     * Test creating box with null SKU
     */
    @Test
    public void testCreateBoxWithNullSku() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Box("BOX006", null, 100, Optional.of(LocalDate.of(2026, 1, 1)), LocalDateTime.of(2024, 5, 5, 16, 0, 0));
        });
    }

    /**
     * Test creating box with past expiry date
     */
    @Test
    public void testCreateBoxWithPastExpiryDate() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Box("BOX007", "SKU007", 100, Optional.of(LocalDate.of(2020, 1, 1)), LocalDateTime.of(2024, 6, 6, 18, 0, 0));
        });
    }

    /**
     * Test creating box with null box ID
     */
    @Test
    public void testCreateBoxWithNullBoxId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Box(null, "SKU008", 100, Optional.of(LocalDate.of(2026, 12, 31)), LocalDateTime.of(2024, 7, 7, 20, 0, 0));
        });
    }

    /**
     * Test creating box with null expiry date
     */
    @Test
    public void testCreateBoxWithNullExpiryDate() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Box("BOX009", "SKU009", 100, null, null);
        });
    }

    /**
     * Test box equality based on box ID
     */
    @Test
    public void testBoxEquality() {
        Box box1 = new Box("BOX001", "SKU001", 100, null , LocalDateTime.of(2024, 1, 1, 10, 0, 0));
        Box box2 = new Box("BOX001", "SKU001", 100, null, LocalDateTime.of(2024, 1, 1, 10, 0, 0));

        assertEquals(box1, box2);
        assertEquals(box1.hashCode(), box2.hashCode());
    }

    /**
     * Test box toString method
     */
    @Test
    public void testBoxToString() {
        Box box = new Box("BOX001", "SKU001", 100, null, LocalDateTime.now());
        String toString = box.toString();
        assertTrue(toString.contains("BOX001"));
        assertTrue(toString.contains("SKU001"));
        assertTrue(toString.contains("100"));
    }

    /**
     * Test that box is initialized with null location values
     */
    @Test
    public void testBoxInitializedWithNullLocation() {
        Box box = new Box("BOX001", "SKU001", 100, Optional.of(LocalDate.of(2026, 12, 31)), LocalDateTime.now());

        assertNull(box.getWarehouseId());
        assertNull(box.getAisleId());
        assertNull(box.getBayId());
    }

    /**
     * Test setting and getting warehouse ID
     */
    @Test
    public void testSetAndGetWarehouseId() {
        Box box = new Box("BOX001", "SKU001", 100, Optional.of(LocalDate.of(2026, 12, 31)), LocalDateTime.now());

        assertNull(box.getWarehouseId());

        box.setWarehouseId("WH001");
        assertEquals("WH001", box.getWarehouseId());

        box.setWarehouseId("WH002");
        assertEquals("WH002", box.getWarehouseId());
    }

    /**
     * Test setting and getting aisle ID
     */
    @Test
    public void testSetAndGetAisleId() {
        Box box = new Box("BOX001", "SKU001", 100, Optional.of(LocalDate.of(2026, 12, 31)), LocalDateTime.now());

        assertNull(box.getAisleId());

        box.setAisleId("A1");
        assertEquals("A1", box.getAisleId());

        box.setAisleId("A2");
        assertEquals("A2", box.getAisleId());
    }

    /**
     * Test setting and getting bay ID
     */
    @Test
    public void testSetAndGetBayId() {
        Box box = new Box("BOX001", "SKU001", 100, Optional.of(LocalDate.of(2026, 12, 31)), LocalDateTime.now());

        assertNull(box.getBayId());

        box.setBayId("B1");
        assertEquals("B1", box.getBayId());

        box.setBayId("B2");
        assertEquals("B2", box.getBayId());
    }

    /**
     * Test setting complete location information
     */
    @Test
    public void testSetCompleteLocation() {
        Box box = new Box("BOX001", "SKU001", 100, Optional.of(LocalDate.of(2026, 12, 31)), LocalDateTime.now());

        // Initially null
        assertNull(box.getWarehouseId());
        assertNull(box.getAisleId());
        assertNull(box.getBayId());

        // Set complete location
        box.setWarehouseId("WH001");
        box.setAisleId("A1");
        box.setBayId("B1");

        assertEquals("WH001", box.getWarehouseId());
        assertEquals("A1", box.getAisleId());
        assertEquals("B1", box.getBayId());

        // Update location
        box.setWarehouseId("WH002");
        box.setAisleId("A2");
        box.setBayId("B2");

        assertEquals("WH002", box.getWarehouseId());
        assertEquals("A2", box.getAisleId());
        assertEquals("B2", box.getBayId());
    }

    /**
     * Test setting null values for location (should be allowed)
     */
    @Test
    public void testSetNullLocationValues() {
        Box box = new Box("BOX001", "SKU001", 100, Optional.of(LocalDate.of(2026, 12, 31)), LocalDateTime.now());

        // Set some values first
        box.setWarehouseId("WH001");
        box.setAisleId("A1");
        box.setBayId("B1");

        assertEquals("WH001", box.getWarehouseId());
        assertEquals("A1", box.getAisleId());
        assertEquals("B1", box.getBayId());

        // Set null values (should be allowed)
        box.setWarehouseId(null);
        box.setAisleId(null);
        box.setBayId(null);

        assertNull(box.getWarehouseId());
        assertNull(box.getAisleId());
        assertNull(box.getBayId());
    }

    @Test
    public void testCompleteConstructor() {
        LocalDateTime now = LocalDateTime.of(2025, 1, 1, 10, 30);
        LocalDate expiry = now.toLocalDate().plusDays(5);
        Box b = new Box(" BX ", " SKU ", 10,
                Optional.of(expiry), now,
                "W1", "A1", "B01");

        assertEquals("BX", b.getBoxId());
        assertEquals("SKU", b.getSKU());
        assertEquals(10, b.getQuantity());
        assertTrue(b.getExpiryDate().isPresent());
        assertEquals(expiry, b.getExpiryDate().get());
        assertEquals(now, b.getReceivedAt());
        assertEquals("W1", b.getWarehouseId());
        assertEquals("A1", b.getAisleId());
        assertEquals("B01", b.getBayId());

        Box c = new Box("B1", "SKU1", 5,
                null, now, "W", "A", "B");
        assertTrue(c.getExpiryDate().isEmpty());

        assertThrows(IllegalArgumentException.class, () ->
                new Box(null, "SKU", 1, Optional.empty(), now, "W", "A", "B"));
        assertThrows(IllegalArgumentException.class, () ->
                new Box("   ", "SKU", 1, Optional.empty(), now, "W", "A", "B"));
        assertThrows(IllegalArgumentException.class, () ->
                new Box("B", null, 1, Optional.empty(), now, "W", "A", "B"));
        assertThrows(IllegalArgumentException.class, () ->
                new Box("B", "   ", 1, Optional.empty(), now, "W", "A", "B"));
        assertThrows(IllegalArgumentException.class, () ->
                new Box("B", "SKU", -1, Optional.empty(), now, "W", "A", "B"));

        assertThrows(IllegalArgumentException.class, () ->
                new Box("B", "SKU", 1, Optional.empty(), null, "W", "A", "B"));
    }


    @Test
    public void testPick() {
        Box box = new Box("BOX001", "SKU001", 100, Optional.empty(), LocalDateTime.now());
        assertEquals(100, box.getQuantity());
        box.pick(20);
        assertEquals(80, box.getQuantity());
        box.pick(40);
        assertEquals(40, box.getQuantity());
        assertThrows(IllegalArgumentException.class, () -> box.pick(-1));
        assertThrows(IllegalArgumentException.class, () -> box.pick(300));


    }

}