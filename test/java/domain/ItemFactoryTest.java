package domain;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Unit tests for the ItemFactory class.
 * Tests all static methods including createItem and createItem.
 */
public class ItemFactoryTest {

    private String[] validItemData;
    private String[] invalidVolumeData;
    private String[] invalidWeightData;
    private String[] insufficientData;
    private ItemFactory itemFactory = new ItemFactory();

    /**
     * Sets up test data before each test method.
     * Initializes test data arrays and existing items collection.
     */
    @Before
    public void setUp() {
        validItemData = new String[]{"SKU001", "Apple", "Fruit", "kg", "1.5", "0.2"};
        invalidVolumeData = new String[]{"SKU001", "Apple", "Fruit", "kg", "invalid", "0.2"};
        invalidWeightData = new String[]{"SKU001", "Apple", "Fruit", "kg", "1.5", "invalid"};
        insufficientData = new String[]{"SKU001", "Apple", "Fruit"};
    }

    /**
     * Tests creating a valid item with correct data.
     */
    @Test
    public void testCreateItem_ValidData() {
        Item item = itemFactory.create(validItemData);

        assertNotNull(item);
        assertEquals("SKU001", item.getSKU());
        assertEquals("Apple", item.getItemName());
        assertEquals("Fruit", item.getCategory());
        assertEquals("kg", item.getUnit());
        assertEquals(1.5, item.getVolume(), 0.001);
        assertEquals(0.2, item.getUnitWeight(), 0.001);
    }

    /**
     * Tests that invalid volume format throws IllegalArgumentException.
     */
    @Test
    public void testCreateItem_InvalidVolumeFormat() {
        assertThrows(IllegalArgumentException.class, () -> {
            itemFactory.create(invalidVolumeData);
        });
    }

    /**
     * Tests that invalid weight format throws IllegalArgumentException.
     */
    @Test
    public void testCreateItem_InvalidWeightFormat() {
        assertThrows(IllegalArgumentException.class, () -> {
            itemFactory.create(invalidWeightData);
        });
    }

    /**
     * Tests that insufficient data throws IllegalArgumentException.
     */
    @Test
    public void testCreateItem_InsufficientData() {
        assertThrows(IllegalArgumentException.class, () -> {
            itemFactory.create(insufficientData);
        });
    }

    /**
     * Tests that null data throws IllegalArgumentException.
     */
    @Test
    public void testCreateItem_NullData() {
        assertThrows(IllegalArgumentException.class, () -> {
            itemFactory.create(null);
        });
    }

    /**
     * Tests that empty data array throws IllegalArgumentException.
     */
    @Test
    public void testCreateItem_EmptyData() {
        String[] emptyData = new String[]{};

        assertThrows(IllegalArgumentException.class, () -> {
            itemFactory.create(emptyData);
        });
    }

    /**
     * Tests edge case with zero values for volume and weight.
     */
    @Test
    public void testCreateItem_ZeroValues() {
        String[] zeroValuesData = new String[]{"SKU001", "Test", "Test", "kg", "0.0", "0.0"};

        assertThrows(IllegalArgumentException.class, () -> {
            itemFactory.create(zeroValuesData);
        });
    }

    /**
     * Tests edge case with negative values for volume and weight.
     */
    @Test
    public void testCreateItem_NegativeValues() {
        String[] negativeValuesData = new String[]{"SKU001", "Test", "Test", "kg", "-1.0", "-0.5"};

        assertThrows(IllegalArgumentException.class, () -> {
            itemFactory.create(negativeValuesData);
        });
    }

    /**
     * Tests that empty SKU throws IllegalArgumentException.
     */
    @Test
    public void testCreateItem_EmptySKU() {
        String[] emptySKUData = new String[]{"", "Apple", "Fruit", "kg", "1.5", "0.2"};

        assertThrows(IllegalArgumentException.class, () -> {
            itemFactory.create(emptySKUData);
        });
    }

    /**
     * Tests that null SKU throws IllegalArgumentException.
     */
    @Test
    public void testCreateItem_NullSKU() {
        String[] nullSKUData = new String[]{null, "Apple", "Fruit", "kg", "1.5", "0.2"};

        assertThrows(IllegalArgumentException.class, () -> {
            itemFactory.create(nullSKUData);
        });
    }

    /**
     * Tests that empty item name throws IllegalArgumentException.
     */
    @Test
    public void testCreateItem_EmptyItemName() {
        String[] emptyNameData = new String[]{"SKU001", "", "Fruit", "kg", "1.5", "0.2"};

        assertThrows(IllegalArgumentException.class, () -> {
            itemFactory.create(emptyNameData);
        });
    }

    /**
     * Tests that empty category throws IllegalArgumentException.
     */
    @Test
    public void testCreateItem_EmptyCategory() {
        String[] emptyCategoryData = new String[]{"SKU001", "Apple", "", "kg", "1.5", "0.2"};

        assertThrows(IllegalArgumentException.class, () -> {
            itemFactory.create(emptyCategoryData);
        });
    }

    /**
     * Tests that empty unit throws IllegalArgumentException.
     */
    @Test
    public void testCreateItem_EmptyUnit() {
        String[] emptyUnitData = new String[]{"SKU001", "Apple", "Fruit", "", "1.5", "0.2"};

        assertThrows(IllegalArgumentException.class, () -> {
            itemFactory.create(emptyUnitData);
        });
    }

    /**
     * Tests that too much data throws IllegalArgumentException.
     */
    @Test
    public void testCreateItem_TooMuchData() {
        String[] tooMuchData = new String[]{"SKU001", "Apple", "Fruit", "kg", "1.5", "0.2", "extra"};

        assertThrows(IllegalArgumentException.class, () -> {
            itemFactory.create(tooMuchData);
        });
    }
}