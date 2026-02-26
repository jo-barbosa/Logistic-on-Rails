package domain;

/**
 * Factory class for creating Bay objects from String array data.
 */
public class BayFactory implements Factory<Bay> {

    /**
     * Creates a Bay object from the provided data array.
     * Expected format: [warehouseId, aisleId, bayId, capacityBoxes]
     *
     * @param data String array containing bay data
     * @return Bay object created from the data
     * @throws IllegalArgumentException if the data is invalid
     */
    @Override
    public Bay create(String[] data) {
        if (!validate(data)) {
            throw new IllegalArgumentException("Invalid bay data provided");
        }

        try {
            String warehouseId = data[0].trim();
            String aisleId = data[1].trim();
            String bayId = data[2].trim();
            int capacityBoxes = Integer.parseInt(data[3].trim());

            return new Bay(warehouseId, aisleId, bayId, capacityBoxes);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number format for capacityBoxes: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw e; // Re-throw to preserve the original message
        } catch (Exception e) {
            throw new IllegalArgumentException("Error creating bay: " + e.getMessage(), e);
        }
    }

    /**
     * Validates if the provided data array is valid for creating a Bay.
     * Data must have 4 elements: warehouseId, aisleId, bayId, capacityBoxes
     *
     * @param data String array to validate
     * @return true if the data is valid, false otherwise
     */
    private boolean validate(String[] data) {
        return  data != null &&
                data.length == 4 &&
                data[0] != null && !data[0].trim().isEmpty() &&
                data[1] != null && !data[1].trim().isEmpty() &&
                data[2] != null && !data[2].trim().isEmpty() &&
                data[3] != null && !data[3].trim().isEmpty();
    }
}
