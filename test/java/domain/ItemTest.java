package domain;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ItemTest {

    private Item item1;
    private Item item2;
    private Item item3;

    @BeforeEach
    void setUp() {
        item1 = new Item("SKU001", "Apple", "Fruit", "kg", 0.5, 0.2);
        item2 = new Item("SKU001", "Orange", "Fruit", "kg", 0.6, 0.25); // Same SKU, different attributes
        item3 = new Item("SKU002", "Apple", "Fruit", "kg", 0.5, 0.2); // Different SKU, same attributes
    }

    @Test
    void getSKU() {
        assertEquals("SKU001", item1.getSKU());
        assertEquals("SKU002", item3.getSKU());
    }

    @Test
    void getItemName() {
        assertEquals("Apple", item1.getItemName());
        assertEquals("Orange", item2.getItemName());
        assertEquals("Apple", item3.getItemName());
    }

    @Test
    void getCategory() {
        assertEquals("Fruit", item1.getCategory());
        assertEquals("Fruit", item2.getCategory());
        assertEquals("Fruit", item3.getCategory());
    }

    @Test
    void getUnit() {
        assertEquals("kg", item1.getUnit());
        assertEquals("kg", item2.getUnit());
        assertEquals("kg", item3.getUnit());
    }

    @Test
    void getVolume() {
        assertEquals(0.5, item1.getVolume(), 0.001);
        assertEquals(0.6, item2.getVolume(), 0.001);
        assertEquals(0.5, item3.getVolume(), 0.001);
    }

    @Test
    void getUnitWeight() {
        assertEquals(0.2, item1.getUnitWeight(), 0.001);
        assertEquals(0.25, item2.getUnitWeight(), 0.001);
        assertEquals(0.2, item3.getUnitWeight(), 0.001);
    }

    @Test
    void testEquals_SameSKU_ShouldBeEqual() {
        // Items with same SKU should be equal, regardless of other attributes
        assertTrue(item1.equals(item2));
        assertTrue(item2.equals(item1));
    }

    @Test
    void testEquals_DifferentSKU_ShouldNotBeEqual() {
        // Items with different SKU should not be equal, even if other attributes are same
        assertFalse(item1.equals(item3));
        assertFalse(item3.equals(item1));
    }

    @Test
    void testEquals_SameObject_ShouldBeEqual() {
        assertTrue(item1.equals(item1));
    }

    @Test
    void testEquals_NullObject_ShouldNotBeEqual() {
        assertFalse(item1.equals(null));
    }

    @Test
    void testEquals_DifferentClass_ShouldNotBeEqual() {
        assertFalse(item1.equals("Not an Item"));
    }

    @Test
    void testHashCode_SameSKU_ShouldHaveSameHashCode() {
        // Items with same SKU should have same hash code
        assertEquals(item1.hashCode(), item2.hashCode());
    }

    @Test
    void testHashCode_DifferentSKU_ShouldHaveDifferentHashCode() {
        // Items with different SKU should have different hash codes
        assertNotEquals(item1.hashCode(), item3.hashCode());
    }

    @Test
    void testConstructor_ValidValues_ShouldCreateItem() {
        Item item = new Item("TEST001", "Test Item", "Test Category", "pcs", 1.0, 0.5);

        assertNotNull(item);
        assertEquals("TEST001", item.getSKU());
        assertEquals("Test Item", item.getItemName());
        assertEquals("Test Category", item.getCategory());
        assertEquals("pcs", item.getUnit());
        assertEquals(1.0, item.getVolume(), 0.001);
        assertEquals(0.5, item.getUnitWeight(), 0.001);
    }

    @Test
    void testConstructor_ZeroVolume_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("TEST002", "Zero Volume Item", "Test", "pcs", 0.0, 0.1);
        });
    }

    @Test
    void testConstructor_ZeroWeight_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("TEST003", "Zero Weight Item", "Test", "pcs", 0.1, 0.0);
        });
    }

    @Test
    void testConstructor_NegativeVolume_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("TEST004", "Invalid Item", "Test", "pcs", -1.0, 0.1);
        });
    }

    @Test
    void testConstructor_NegativeWeight_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("TEST005", "Invalid Item", "Test", "pcs", 0.1, -1.0);
        });
    }

    @Test
    void testConstructor_NullSKU_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item(null, "Invalid Item", "Test", "pcs", 0.1, 0.1);
        });
    }

    @Test
    void testConstructor_EmptySKU_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("", "Invalid Item", "Test", "pcs", 0.1, 0.1);
        });
    }

    @Test
    void testConstructor_WhitespaceSKU_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("   ", "Invalid Item", "Test", "pcs", 0.1, 0.1);
        });
    }

    @Test
    void testConstructor_NullItemName_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("TEST006", null, "Test", "pcs", 0.1, 0.1);
        });
    }

    @Test
    void testConstructor_EmptyItemName_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("TEST007", "", "Test", "pcs", 0.1, 0.1);
        });
    }

    @Test
    void testConstructor_WhitespaceItemName_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("TEST008", "   ", "Test", "pcs", 0.1, 0.1);
        });
    }

    @Test
    void testConstructor_NullCategory_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("TEST009", "Valid Item", null, "pcs", 0.1, 0.1);
        });
    }

    @Test
    void testConstructor_EmptyCategory_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("TEST010", "Valid Item", "", "pcs", 0.1, 0.1);
        });
    }

    @Test
    void testConstructor_WhitespaceCategory_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("TEST011", "Valid Item", "   ", "pcs", 0.1, 0.1);
        });
    }

    @Test
    void testConstructor_NullUnit_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("TEST012", "Valid Item", "Test", null, 0.1, 0.1);
        });
    }

    @Test
    void testConstructor_EmptyUnit_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("TEST013", "Valid Item", "Test", "", 0.1, 0.1);
        });
    }

    @Test
    void testConstructor_WhitespaceUnit_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("TEST014", "Valid Item", "Test", "   ", 0.1, 0.1);
        });
    }
}