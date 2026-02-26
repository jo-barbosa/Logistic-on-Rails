package domain;

import java.util.Objects;

/**
 * Represents an item in the warehouse.
 * Each item has a SKU, name, category, unit, volume, and unit weight.
 */
public class Item {
    private String SKU;
    private String itemName;
    private String category;
    private String unit;
    private double volume;
    private double unitWeight;

    /**
     * Constructs a new Item with the specified parameters.
     *
     * @param SKU the Stock Keeping Unit identifier (cannot be null or empty)
     * @param itemName the name of the item (cannot be null or empty)
     * @param category the category of the item (cannot be null or empty)
     * @param unit the unit of measurement (cannot be null or empty)
     * @param volume the volume of the item (must be positive)
     * @param unitWeight the weight per unit (must be positive)
     * @throws IllegalArgumentException if any validation rules are violated
     */
    public Item(String SKU, String itemName, String category, String unit, double volume, double unitWeight) {
        // Validate SKU
        if (SKU == null || SKU.trim().isEmpty()) {
            throw new IllegalArgumentException("SKU cannot be null or empty");
        }

        // Validate itemName
        if (itemName == null || itemName.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name cannot be null or empty");
        }

        // Validate category
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be null or empty");
        }

        // Validate unit
        if (unit == null || unit.trim().isEmpty()) {
            throw new IllegalArgumentException("Unit cannot be null or empty");
        }

        // Validate volume
        if (volume <= 0) {
            throw new IllegalArgumentException("Volume cannot be negative" + " >> " + volume);
        }

        // Validate unitWeight
        if (unitWeight <= 0) {
            throw new IllegalArgumentException("Unit weight cannot be negative" + " >> " + unitWeight);
        }

        this.SKU = SKU.trim();
        this.itemName = itemName.trim();
        this.category = category.trim();
        this.unit = unit.trim();
        this.volume = volume;
        this.unitWeight = unitWeight;
    }

    /**
     * Returns the SKU of the item.
     *
     * @return the SKU
     */
    public String getSKU() {
        return SKU;
    }

    /**
     * Returns the name of the item.
     *
     * @return the item name
     */
    public String getItemName() {
        return itemName;
    }

    /**
     * Returns the category of the item.
     *
     * @return the category
     */
    public String getCategory() {
        return category;
    }

    /**
     * Returns the unit of measurement for the item.
     *
     * @return the unit
     */
    public String getUnit() {
        return unit;
    }

    /**
     * Returns the volume of the item.
     *
     * @return the volume
     */
    public double getVolume() {
        return volume;
    }

    /**
     * Returns the unit weight of the item.
     *
     * @return the unit weight
     */
    public double getUnitWeight() {
        return unitWeight;
    }

    /**
     * Checks if this item is equal to another object based on SKU.
     *
     * @param obj the object to compare
     * @return true if the SKUs are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Item item = (Item) obj;
        return SKU.equals(item.SKU);
    }

    /**
     * Returns the hash code for this item based on SKU.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return SKU.hashCode();
    }

    /**
     * Returns a string representation of the item.
     *
     * @return a string describing the item
     */
    @Override
    public String toString() {
        return "Item{" +
                "SKU='" + SKU + '\'' +
                ", itemName='" + itemName + '\'' +
                ", category='" + category + '\'' +
                ", unit='" + unit + '\'' +
                ", volume=" + volume +
                ", unitWeight=" + unitWeight +
                '}';
    }

    /**
     * Compares this item to another item, excluding the SKU.
     *
     * @param newItem the item to compare
     * @return true if all fields except SKU are equal, false otherwise
     */
    public boolean equalsExcludingSKU(Item newItem) {
        return this.itemName.equals(newItem.itemName) &&
                this.category.equals(newItem.category) &&
                this.unit.equals(newItem.unit) &&
                Double.compare(this.volume, newItem.volume) == 0 &&
                Double.compare(this.unitWeight, newItem.unitWeight) == 0;
    }
}
