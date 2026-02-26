package dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Box entities.
 */
public class BoxDTO {
    private String boxId;
    private String sku;
    private int quantity;
    private LocalDate expiryDate;
    private LocalDateTime receivedAt;
    private String warehouseId;
    private String aisleId;
    private String bayId;
    private boolean isPerishable;

    /**
     * Default constructor.
     */
    public BoxDTO() {
    }

    /**
     * Constructs a BoxDTO with the specified details.
     * @param boxId the box ID
     * @param sku the SKU
     * @param quantity the quantity
     * @param expiryDate the expiry date
     * @param receivedAt the received date and time
     * @param warehouseId the warehouse ID
     * @param aisleId the aisle ID
     * @param bayId the bay ID
     * @param isPerishable whether the box is perishable
     */
    public BoxDTO(String boxId, String sku, int quantity, LocalDate expiryDate,
                  LocalDateTime receivedAt, String warehouseId, String aisleId,
                  String bayId, boolean isPerishable) {
        this.boxId = boxId;
        this.sku = sku;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.receivedAt = receivedAt;
        this.warehouseId = warehouseId;
        this.aisleId = aisleId;
        this.bayId = bayId;
        this.isPerishable = isPerishable;
    }

    /**
     * Gets the box ID.
     * @return the box ID
     */
    public String getBoxId() {
        return boxId;
    }

    /**
     * Sets the box ID.
     * @param boxId the box ID
     */
    public void setBoxId(String boxId) {
        this.boxId = boxId;
    }

    /**
     * Gets the SKU.
     * @return the SKU
     */
    public String getSku() {
        return sku;
    }

    /**
     * Sets the SKU.
     * @param sku the SKU
     */
    public void setSku(String sku) {
        this.sku = sku;
    }

    /**
     * Gets the quantity.
     * @return the quantity
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Gets the expiry date.
     * @return the expiry date
     */
    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    /**
     * Gets the received date and time.
     * @return the received date and time
     */
    public LocalDateTime getReceivedAt() {
        return receivedAt;
    }

    /**
     * Gets the warehouse ID.
     * @return the warehouse ID
     */
    public String getWarehouseId() {
        return warehouseId;
    }

    /**
     * Gets the aisle ID.
     * @return the aisle ID
     */
    public String getAisleId() {
        return aisleId;
    }

    /**
     * Gets the bay ID.
     * @return the bay ID
     */
    public String getBayId() {
        return bayId;
    }

    /**
     * Checks if the box is perishable.
     * @return true if perishable, false otherwise
     */
    public boolean isPerishable() {
        return isPerishable;
    }

}
