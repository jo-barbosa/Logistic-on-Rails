package domain;

import java.util.*;

/**
 * Manages a collection of items and their associated boxes.
 * Uses FEFO/FIFO ordering for boxes based on expiry dates for each SKU.
 * Maintains both an item catalog and a mapping of items to their boxes.
 */
public class Items {
    private Map<String, Item> itemCatalog;
    private final ItemFactory itemFactory = new ItemFactory();

    /**
     * Constructs a new Items instance with empty collections.
     */
    public Items() {
        this.itemCatalog = new HashMap<>();
    }

    /**
     * Returns an unmodifiable list of all items in the catalog.
     *
     * @return an unmodifiable list containing all items
     */
    public List<Item> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(itemCatalog.values()));
    }

    /**
     * Loads a new item from the provided data array.
     * Validates that the SKU is unique and that no item with identical
     * attributes but different SKU already exists.
     *
     * @param itemData array containing item data in the following order:
     *                 [SKU, itemName, category, unit, volume, unitWeight]
     * @throws IllegalArgumentException       if SKU already exists or if an item
     *                                        with identical attributes but different SKU is found
     * @throws NumberFormatException          if volume or unitWeight cannot be parsed as double
     * @throws ArrayIndexOutOfBoundsException if itemData array has insufficient elements
     */
    public void loadItem(String[] itemData) {
        Item newItem = itemFactory.create(itemData);
        if (containsSKU(newItem.getSKU())) {
            throw new IllegalArgumentException("Item with SKU " + newItem.getSKU() + " already exists.");
        }
        if (!validateUniqueItem(newItem)) {
            throw new IllegalArgumentException("An item with identical attributes but different SKU already exists.");
        }
        itemCatalog.put(newItem.getSKU(), newItem);
    }

    /**
     * Checks if an item with the specified SKU exists in the collection.
     *
     * @param sku the SKU to search for
     * @return true if an item with the specified SKU exists, false otherwise
     */
    public boolean containsSKU(String sku) {
        if (sku == null) {
            return false;
        }
        return itemCatalog.containsKey(sku);
    }

    /**
     * Retrieves an item by its SKU.
     *
     * @param sku the SKU of the item to retrieve
     * @return the item with the specified SKU, or null if not found
     */
    public Item getItemBySKU(String sku) {
        if (sku == null || sku.trim().isEmpty()) {
            throw new IllegalArgumentException("SKU cannot be null or empty");
        }
        return itemCatalog.get(sku);
    }

    /**
     * Validates that no item with identical attributes but different SKU exists.
     *
     * @param newItem the item to validate
     * @return true if the item is unique, false otherwise
     */
    private boolean validateUniqueItem(Item newItem) {
        for (Item existingItem : itemCatalog.values()) {
            if (existingItem.equalsExcludingSKU(newItem)) {
                return false;
            }
        }
        return true;
    }
}