package domain;

/**
 * Factory class for creating Item objects with validation.
 */
public class ItemFactory implements Factory<Item> {

    /**
     * Creates an Item from the provided string array data.
     *
     * @param data the string array containing item data: SKU, itemName, category, unit, volume, unitWeight
     * @return the created Item
     * @throws IllegalArgumentException if the data is invalid or insufficient
     */
    @Override
    public Item create(String[] data) {
        if (!validate(data)) {
            throw new IllegalArgumentException("Item data must contain exactly 6 elements: SKU, itemName, category, unit, volume, unitWeight");
        }

        try {
            String SKU = data[0];
            String itemName = data[1];
            String category = data[2];
            String unit = data[3];
            double volume = Double.parseDouble(data[4]);
            double unitWeight = Double.parseDouble(data[5]);

            return new Item(SKU, itemName, category, unit, volume, unitWeight);

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid numeric format for volume or unitWeight: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(data[1] + ": "+ e.getMessage(), e);
        }
        catch (Exception e) {
            throw new IllegalArgumentException("Error creating item: " + e.getMessage(), e);
        }
    }

    /**
     * Validates the input data for creating an Item.
     *
     * @param data the string array to validate
     * @return true if the data is valid, false otherwise
     */
    private boolean validate(String[] data) {
        return  data != null &&
                data.length == 6 &&
                data[0] != null && !data[0].trim().isEmpty() &&
                data[1] != null && !data[1].trim().isEmpty() &&
                data[2] != null && !data[2].trim().isEmpty() &&
                data[3] != null && !data[3].trim().isEmpty() &&
                data[4] != null && !data[4].trim().isEmpty() &&
                data[5] != null && !data[5].trim().isEmpty();
    }
}