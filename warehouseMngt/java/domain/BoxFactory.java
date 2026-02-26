package domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Factory class for creating Box objects with business logic validation.
 * Ensures all boxes meet business requirements and have unique box IDs.
 */
public class BoxFactory implements Factory<Box> {

    static int allocationCounter = 0;

    @Override
    public Box create(String[] boxData) {
        if (!validate(boxData)) {
            throw new IllegalArgumentException("Box data must contain exactly 5 elements: boxId, sku, quantity, Optional[expiryDate], receivedAt");
        }
        try {
            String boxId = boxData[0];
            String sku = boxData[1];
            int quantity = Integer.parseInt(boxData[2]);
            Optional<LocalDate> expiryDate = (boxData[3] == null || boxData[3].trim().isEmpty()) ?
                    Optional.empty() : Optional.of(LocalDate.parse(boxData[3].trim()));
            LocalDateTime receivedAt = LocalDateTime.parse(boxData[4]);

            return new Box(boxId, sku, quantity, expiryDate, receivedAt);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid quantity format: " + boxData[2]);
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new ArrayIndexOutOfBoundsException("Insufficient box data provided.");
        }catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format: " + e.getMessage());
        }catch (NullPointerException e) {
            throw new IllegalArgumentException("Invalid null value: " + e.getMessage());
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid data format: " + e.getMessage());
        }
    }

    /**
     * Validates the input data for creating a Box.
     *
     * @param data the string array containing box data
     * @return true if the data is valid, false otherwise
     */
    private boolean validate(String[] data) {
        return  data != null &&
                data.length == 5 &&
                data[0] != null && !data[0].trim().isEmpty() &&
                data[1] != null && !data[1].trim().isEmpty() &&
                data[2] != null && !data[2].trim().isEmpty() &&
                data[4] != null && !data[4].trim().isEmpty();
    }

    /**
     * Creates a restock box with a specific return ID.
     *
     * @param returnId the return ID for the restock box
     * @param SKU the Stock Keeping Unit identifier
     * @param quantity the quantity of items in the box
     * @param expiryDate the expiry date of the items (can be null or empty for non-perishable items)
     * @param receivedAt the date and time when the box was received
     * @return the created restock box
     */
    public Box createRestockBox(String returnId, String SKU, int quantity, String expiryDate, String receivedAt) {
        String[] data = {"RET-" + returnId, SKU, String.valueOf(quantity), expiryDate, receivedAt};
        return create(data);
    }

    /**
     * Creates a "allocation" {@link Box} that mirrors the given source box and
     * has a generated identifier intended to distinguish planned allocations from the
     * original inventory box.
     *
     * <p><strong>ID scheme:</strong> the new boxId is built as
     * {@code "ALLOC" + allocationCounter + "-" + box.getBoxId().substring(3)}.
     * After creation, {@code allocationCounter} is incremented.</p>
     *
     * <p>The returned box copies these attributes from the source {@code box}:
     * SKU, quantity, expiryDate, receivedAt, warehouseId, aisleId, and bayId.
     * The source {@code box} is <em>not</em> mutated.</p>
     *
     * @param box the source box to mirror; must not be {@code null}
     * @return a new {@link Box} instance representing the planned allocation for the source box
     *
     */
    public Box createAllocationBox(Box box, int pickQty) {
        String boxId = "ALLOC" + allocationCounter + "-" + box.getBoxId().substring(3);
        String SKU = box.getSKU();
        int quantity = pickQty;
        Optional<LocalDate> expiryDate = box.getExpiryDate();
        LocalDateTime receivedAt = box.getReceivedAt();
        String warehouseId = box.getWarehouseId();
        String aisleId = box.getAisleId();
        String bayId = box.getBayId();
        allocationCounter++;
        return new Box(boxId, SKU, quantity, expiryDate, receivedAt, warehouseId, aisleId, bayId);
    }
}
