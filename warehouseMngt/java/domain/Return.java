package domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Represents a return in the warehouse management system.
 * Each return has details about returned items including reason and timestamps.
 */
public class Return {
    private final String returnId;
    private final String SKU;
    private int quantity;
    private final String reason;
    private final LocalDateTime timeStamp;
    private final Optional<LocalDate> expiryDate;

    /**
     * Constructs a new Return with the specified parameters.
     *
     * @param returnId the unique identifier for the return
     * @param SKU the Stock Keeping Unit identifier
     * @param quantity the quantity of items being returned
     * @param reason the reason for the return
     * @param timeStamp the timestamp when the return was created
     * @param expiryDate the expiry date of the returned items
     */
    public Return(String returnId, String SKU, int quantity, String reason, LocalDateTime timeStamp, Optional<LocalDate> expiryDate) {
        if (returnId == null || returnId.trim().isEmpty()) {
            throw new IllegalArgumentException("Return ID cannot be null or empty");
        }
        if (SKU == null || SKU.trim().isEmpty()) {
            throw new IllegalArgumentException("SKU cannot be null or empty");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Reason cannot be null or empty");
        }
        if (timeStamp == null) {
            throw new IllegalArgumentException("Timestamp cannot be null");
        }
        if (expiryDate == null) {
            this.expiryDate = Optional.empty();
        } else {
            this.expiryDate = expiryDate;
        }

        this.returnId = returnId.trim();
        this.SKU = SKU.trim();
        this.quantity = quantity;
        this.reason = reason.trim();
        this.timeStamp = timeStamp;
    }

    /**
     * Gets the return ID.
     *
     * @return the return identifier
     */
    public String getReturnId() {
        return returnId;
    }

    /**
     * Gets the SKU.
     *
     * @return the Stock Keeping Unit identifier
     */
    public String getSKU() {
        return SKU;
    }

    /**
     * Gets the quantity.
     *
     * @return the quantity of items being returned
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Gets the reason for the return.
     *
     * @return the return reason
     */
    public String getReason() {
        return reason;
    }

    /**
     * Gets the timestamp.
     *
     * @return the timestamp when the return was created
     */
    public LocalDateTime getTimeStamp() {
        return timeStamp;
    }

    /**
     * Gets the expiry date.
     *
     * @return the expiry date of the returned items
     */
    public Optional<LocalDate> getExpiryDate() {
        return expiryDate;
    }
}
