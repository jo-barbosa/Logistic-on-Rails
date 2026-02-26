package domain;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import java.util.List;

/**
 * Unit tests for the Items class.
 * Tests all public methods including constructor, getItems, loadItem, containsSKU,
 * and getItemBySKU.
 */
public class ItemsTest {

    private Items items;
    private String[] validItemData1;
    private String[] validItemData2;
    private String[] duplicateSKUData;
    private String[] identicalAttributesData;

    /**
     * Sets up test data before each test method.
     * Initializes Items instance and test data arrays.
     */
    @Before
    public void setUp() {
        items = new Items();
        validItemData1 = new String[]{"SKU001", "Apple", "Fruit", "kg", "1.5", "0.2"};
        validItemData2 = new String[]{"SKU002", "Orange", "Fruit", "kg", "2.0", "0.3"};
        duplicateSKUData = new String[]{"SKU001", "Banana", "Fruit", "kg", "1.0", "0.15"};
        identicalAttributesData = new String[]{"SKU003", "Apple", "Fruit", "kg", "1.5", "0.2"};
    }

    /**
     * Tests that the constructor creates an empty Items instance.
     */
    @Test
    public void testConstructor() {
        Items newItems = new Items();
        assertNotNull(newItems.getItems());
        assertTrue(newItems.getItems().isEmpty());
    }

    /**
     * Tests that getItems returns an empty list when no items are loaded.
     */
    @Test
    public void testGetItems_EmptyList() {
        List<Item> itemList = items.getItems();
        assertNotNull(itemList);
        assertTrue(itemList.isEmpty());
    }

    /**
     * Tests that getItems returns an unmodifiable list.
     */
    @Test
    public void testGetItems_UnmodifiableList() {
        items.loadItem(validItemData1);
        List<Item> itemList = items.getItems();
        assertThrows(UnsupportedOperationException.class, () -> {
            itemList.add(new Item("SKU999", "Test", "Test", "kg", 1.0, 1.0));
        });
    }

    /**
     * Tests loading a single valid item.
     */
    @Test
    public void testLoadItem_ValidItem() {
        items.loadItem(validItemData1);

        List<Item> itemList = items.getItems();
        assertEquals(1, itemList.size());

        Item loadedItem = itemList.get(0);
        assertEquals("SKU001", loadedItem.getSKU());
        assertEquals("Apple", loadedItem.getItemName());
        assertEquals("Fruit", loadedItem.getCategory());
        assertEquals("kg", loadedItem.getUnit());
        assertEquals(1.5, loadedItem.getVolume(), 0.001);
        assertEquals(0.2, loadedItem.getUnitWeight(), 0.001);
    }

    /**
     * Tests loading multiple valid items.
     */
    @Test
    public void testLoadItem_MultipleValidItems() {
        items.loadItem(validItemData1);
        items.loadItem(validItemData2);

        List<Item> itemList = items.getItems();
        assertEquals(2, itemList.size());
    }

    /**
     * Tests that loading an item with duplicate SKU throws IllegalArgumentException.
     */
    @Test
    public void testLoadItem_DuplicateSKU() {
        items.loadItem(validItemData1);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            items.loadItem(duplicateSKUData);
        });
        assertTrue(exception.getMessage().contains("already exists"));
    }

    /**
     * Tests that loading an item with identical attributes but different SKU throws IllegalArgumentException.
     */
    @Test
    public void testLoadItem_IdenticalAttributesDifferentSKU() {
        items.loadItem(validItemData1);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            items.loadItem(identicalAttributesData);
        });
        assertTrue(exception.getMessage().contains("identical attributes"));
    }

    /**
     * Tests that invalid volume format throws NumberFormatException.
     */
    @Test
    public void testLoadItem_InvalidVolumeFormat() {
        String[] invalidData = new String[]{"SKU001", "Apple", "Fruit", "kg", "invalid", "0.2"};

        assertThrows(IllegalArgumentException.class, () -> {
            items.loadItem(invalidData);
        });
    }

    /**
     * Tests that invalid weight format throws NumberFormatException.
     */
    @Test
    public void testLoadItem_InvalidWeightFormat() {
        String[] invalidData = new String[]{"SKU001", "Apple", "Fruit", "kg", "1.5", "invalid"};

        assertThrows(IllegalArgumentException.class, () -> {
            items.loadItem(invalidData);
        });
    }

    /**
     * Tests that insufficient data throws ArrayIndexOutOfBoundsException.
     */
    @Test
    public void testLoadItem_InsufficientData() {
        String[] insufficientData = new String[]{"SKU001", "Apple", "Fruit"};

        assertThrows(IllegalArgumentException.class, () -> {
            items.loadItem(insufficientData);
        });
    }

    /**
     * Tests containsSKU method with empty list.
     */
    @Test
    public void testContainsSKU_EmptyList() {
        assertFalse(items.containsSKU("SKU001"));
    }

    /**
     * Tests containsSKU method after loading items.
     */
    @Test
    public void testContainsSKU_AfterLoadingItems() {
        items.loadItem(validItemData1);
        items.loadItem(validItemData2);

        assertTrue(items.containsSKU("SKU001"));
        assertTrue(items.containsSKU("SKU002"));
        assertFalse(items.containsSKU("SKU999"));
    }

    /**
     * Tests getItemBySKU with existing SKU.
     */
    @Test
    public void testGetItemBySKU_ExistingSKU() {
        items.loadItem(validItemData1);
        items.loadItem(validItemData2);

        Item foundItem = items.getItemBySKU("SKU001");

        assertNotNull(foundItem);
        assertEquals("SKU001", foundItem.getSKU());
        assertEquals("Apple", foundItem.getItemName());
    }

    /**
     * Tests getItemBySKU with non-existing SKU.
     */
    @Test
    public void testGetItemBySKU_NonExistingSKU() {
        items.loadItem(validItemData1);

        Item foundItem = items.getItemBySKU("SKU999");

        assertNull(foundItem);
    }

    /**
     * Tests getItemBySKU with empty items collection.
     */
    @Test
    public void testGetItemBySKU_EmptyItems() {
        Item foundItem = items.getItemBySKU("SKU001");

        assertNull(foundItem);
    }

    /**
     * Tests getItemBySKU with null SKU.
     */
    @Test
    public void testGetItemBySKU_NullSKU() {
        assertThrows(IllegalArgumentException.class, () -> {
            items.getItemBySKU(null);
        });
    }

    /**
     * Tests containsSKU with null SKU.
     */
    @Test
    public void testContainsSKU_NullSKU() {
        items.loadItem(validItemData1);

        assertFalse(items.containsSKU(null));
    }

    /**
     * Tests containsSKU with empty string SKU.
     */
    @Test
    public void testContainsSKU_EmptyStringSKU() {
        items.loadItem(validItemData1);

        assertFalse(items.containsSKU(""));
    }

    /**
     * Tests loading items with edge case data.
     */
    @Test
    public void testLoadItem_EdgeCaseData() {
        String[] edgeCaseData = new String[]{"SKU001", "", "", "", "0.0", "0.0"};

        assertThrows(IllegalArgumentException.class, () -> {
            items.loadItem(edgeCaseData);
        });
    }
}
