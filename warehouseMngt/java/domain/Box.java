package domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Represents a box containing items in the warehouse management system.
 * Each box has a unique identifier, contains items of a specific SKU,
 * and may have an expiry date for perishable items.
 * <p>
 * Boxes are comparable based on their expiry dates (FIFO for perishable items)
 * or entry dates (for non-perishable items).
 */
public class Box implements Comparable<Box> {
    private final String boxId;
    private final String SKU;
    private int quantity;
    private final Optional<LocalDate> expiryDate;
    private final LocalDateTime receivedAt;
    private String warehouseId;
    private String aisleId;
    private String bayId;

    /**
     * Constructs a new Box with the specified parameters.
     *
     * @param boxId      the unique identifier for the box (cannot be null or empty)
     * @param SKU        the Stock Keeping Unit identifier (cannot be null or empty)
     * @param quantity   the number of items in the box (must be greater than zero)
     * @param expiryDate the expiry date for perishable items (can be null for non-perishable)
     * @param receivedAt the date and time when the box entered the warehouse (cannot be null)
     * @throws IllegalArgumentException if any validation rules are violated
     */
    public Box(String boxId, String SKU, int quantity, Optional<LocalDate> expiryDate, LocalDateTime receivedAt) {
        if (boxId == null || boxId.trim().isEmpty()) {
            throw new IllegalArgumentException("Box ID cannot be null or empty");
        }
        if (SKU == null || SKU.trim().isEmpty()) {
            throw new IllegalArgumentException("SKU cannot be null or empty");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        if (receivedAt == null) {
            throw new IllegalArgumentException("Entry date cannot be null");
        }
        if (expiryDate != null && expiryDate.isPresent() && expiryDate.get().isBefore(receivedAt.toLocalDate())) {
            throw new IllegalArgumentException("Expiry date cannot be before the entry date");
        }
        if (expiryDate == null) {
            this.expiryDate = Optional.empty();
        } else {
            this.expiryDate = expiryDate;
        }

        this.boxId = boxId.trim();
        this.SKU = SKU.trim();
        this.quantity = quantity;
        this.receivedAt = receivedAt;
        this.warehouseId = null;
        this.aisleId = null;
        this.bayId = null;
    }

    /**
     * Constructs a new {@code Box} including its warehouse location.
     *
     * <p>This overload accepts the same attributes as
     * {@link #Box(String, String, int, Optional, LocalDateTime)} and additionally
     * captures the storage location ({@code warehouseId}, {@code aisleId}, {@code bayId}).</p>
     *
     * <h3>Validation</h3>
     * <ul>
     *   <li>{@code boxId} must be non-null/non-blank.</li>
     *   <li>{@code SKU} must be non-null/non-blank.</li>
     *   <li>{@code quantity} must be &gt; 0.</li>
     *   <li>{@code receivedAt} must be non-null.</li>
     *   <li>If {@code expiryDate} is present, it must not precede {@code receivedAt} (by date).</li>
     *   <li>{@code warehouseId}, {@code aisleId}, and {@code bayId} must be non-null/non-blank.</li>
     * </ul>
     *
     * To
     * construct a non-perishable box, pass {@code null} or {@link Optional#empty()}
     * for {@code expiryDate}.</p>
     *
     * @param boxId       unique identifier for the box (non-null/non-blank)
     * @param SKU         stock keeping unit (non-null/non-blank)
     * @param quantity    on-hand quantity (must be &gt; 0)
     * @param expiryDate  optional expiry date; may be {@code null} or empty for non-perishables;
     *                    if present, must be on or after {@code receivedAt.toLocalDate()}
     * @param receivedAt  timestamp when the box was received (non-null)
     * @param warehouseId warehouse identifier (non-null/non-blank)
     * @param aisleId     aisle identifier within the warehouse (non-null/non-blank)
     * @param bayId       bay identifier within the aisle (non-null/non-blank)
     * @throws IllegalArgumentException if any validation rule is violated
     */
    public Box(String boxId, String SKU, int quantity, Optional<LocalDate> expiryDate, LocalDateTime receivedAt,
               String warehouseId, String aisleId, String bayId) {
        if (boxId == null || boxId.trim().isEmpty()) {
            throw new IllegalArgumentException("Box ID cannot be null or empty");
        }
        this.boxId = boxId.trim();
        if (SKU == null || SKU.trim().isEmpty()) {
            throw new IllegalArgumentException("SKU cannot be null or empty");
        }
        this.SKU = SKU.trim();
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        this.quantity = quantity;
        if (receivedAt == null) {
            throw new IllegalArgumentException("Entry date cannot be null");
        }
        this.receivedAt = receivedAt;
        if (expiryDate != null && expiryDate.isPresent() && expiryDate.get().isBefore(receivedAt.toLocalDate())) {
            throw new IllegalArgumentException("Expiry date cannot be before the entry date");
        }
        if (warehouseId == null || warehouseId.trim().isEmpty()) {
            throw new IllegalArgumentException("Warehouse ID cannot be null or empty");
        }

        if (aisleId == null || aisleId.trim().isEmpty()) {
            throw new IllegalArgumentException("Aisle ID cannot be null or empty");
        }

        if (bayId == null || bayId.trim().isEmpty()) {
            throw new IllegalArgumentException("Bay ID cannot be null or empty");
        }

        if (expiryDate == null) {
            this.expiryDate = Optional.empty();
        } else {
            this.expiryDate = expiryDate;
        }

        this.warehouseId = warehouseId;
        this.aisleId = aisleId;
        this.bayId = bayId;
    }

    /**
     * Returns the unique identifier of this box.
     *
     * @return the box ID
     */
    public String getBoxId() {
        return boxId;
    }

    /**
     * Returns the quantity of items in this box.
     *
     * @return the quantity of items
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Returns the expiry date of items in this box, if applicable.
     *
     * @return an Optional containing the expiry date, or empty if non-perishable
     */
    public Optional<LocalDate> getExpiryDate() {
        return expiryDate;
    }

    /**
     * Returns the date and time when this box entered the warehouse.
     *
     * @return the entry date and time
     */
    public LocalDateTime getReceivedAt() {
        return receivedAt;
    }

    /**
     * Determines if this box contains perishable items.
     *
     * @return true if the box has an expiry date, false otherwise
     */
    public boolean isPerishable() {
        if (expiryDate == null) {
            return false;
        }
        return expiryDate.isPresent();
    }

    /**
     * Determines if this box is a restock box based on its ID.
     * Restock boxes have IDs that start with "RET-".
     *
     * @return true if this is a restock box, false otherwise
     */
    public boolean isRestockBox() {
        return boxId.startsWith("RET-");
    }

    /**
     * Compares this box with another box for ordering.
     * For boxes with expiry dates, comparison is based on expiry date (FIFO).
     * For boxes without expiry dates, comparison is based on entry date.
     *
     * @param other the box to compare with
     * @return a negative integer, zero, or positive integer as this box
     * should be processed before, at the same time, or after the other box
     */
    @Override
    public int compareTo(Box other) {
        // Se ambas são perecíveis, compara por data de validade
        if (this.isPerishable() && other.isPerishable()) {
            int expiryComparison = this.expiryDate.get().compareTo(other.expiryDate.get());
            if (expiryComparison != 0) {
                return expiryComparison;
            }
            // Se datas iguais, compara por data de entrada
            int entryComparison = this.receivedAt.compareTo(other.receivedAt);
            if (entryComparison != 0) {
                return entryComparison;
            }
            return this.boxId.compareTo(other.boxId);
        }

        // Se só esta é perecível, vem primeiro (prioridade)
        if (this.isPerishable()) {
            return -1;
        }

        // Se só a outra é perecível, esta vem depois
        if (other.isPerishable()) {
            return 1;
        }

        // Se nenhuma é perecível, compara por data de entrada
        int entryComparison = this.receivedAt.compareTo(other.receivedAt);
        if (entryComparison != 0) {
            return entryComparison;
        }
        return this.boxId.compareTo(other.boxId);
    }

    /**
     * Returns the Stock Keeping Unit (SKU) identifier for items in this box.
     *
     * @return the SKU identifier
     */
    public String getSKU() {
        return this.SKU;
    }

    /**
     * Returns a string representation of this box including all relevant information.
     * Format varies based on whether the box contains perishable items.
     *
     * @return a formatted string describing the box
     */
    @Override
    public String toString() {
        if (this.isPerishable()) {
            return String.format("Box ID: %s, SKU: %s, Quantity: %d, Expiry Date: %s, Entry Date: %s",
                    boxId, SKU, quantity, expiryDate.get().toString(), receivedAt.toString());
        } else {
            return String.format("Box ID: %s, SKU: %s, Quantity: %d, Non-Perishable, Entry Date: %s",
                    boxId, SKU, quantity, receivedAt.toString());
        }
    }

    /**
     * Indicates whether some other object is "equal to" this box.
     * Boxes are considered equal if they have the same box ID.
     *
     * @param obj the reference object with which to compare
     * @return true if this box has the same ID as the obj argument; false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Box other = (Box) obj;
        return boxId.equals(other.boxId);
    }

    /**
     * Returns a hash code value for this box based on its box ID.
     *
     * @return a hash code value for this box
     */
    @Override
    public int hashCode() {
        return boxId.hashCode();
    }

    /**
     * Returns the ID of the warehouse where this box is stored.
     *
     * @return the warehouse ID, or null if not assigned
     */
    public String getWarehouseId() {
        return warehouseId;
    }

    /**
     * Sets the ID of the warehouse where this box is stored.
     *
     * @param warehouseId the warehouse ID to set
     */
    public void setWarehouseId(String warehouseId) {
        this.warehouseId = warehouseId;
    }

    /**
     * Returns the ID of the aisle where this box is stored.
     *
     * @return the aisle ID, or null if not assigned
     */
    public String getAisleId() {
        return aisleId;
    }

    /**
     * Sets the ID of the aisle where this box is stored.
     *
     * @param aisleId the aisle ID to set
     */
    public void setAisleId(String aisleId) {
        this.aisleId = aisleId;
    }

    /**
     * Returns the ID of the bay where this box is stored.
     *
     * @return the bay ID, or null if not assigned
     */
    public String getBayId() {
        return bayId;
    }

    /**
     * Sets the ID of the bay where this box is stored.
     *
     * @param bayId the bay ID to set
     */
    public void setBayId(String bayId) {
        this.bayId = bayId;
    }


    /**
     * Sets the internal on-hand quantity for this box.
     *
     * @param quantity the new on-hand quantity; must be {@code >= 0}
     * @throws IllegalArgumentException if {@code quantity} is negative
     */
    private void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("quantity must be >= 0");
        }
        this.quantity = quantity;
    }


    /**
     * Commits a pick from this box by reducing its on-hand quantity.
     *
     * @param pickQuantity number of units to remove; must be &ge; 0 and &le; current quantity
     * @throws IllegalArgumentException if {@code pickQuantity} is negative or exceeds current quantity
     */
    public void pick(int pickQuantity) {
        if (pickQuantity < 0) {
            throw new IllegalArgumentException("pickQuantity must be >= 0");
        }
        if (pickQuantity > quantity) {
            throw new IllegalArgumentException(
                    "pickQuantity (" + pickQuantity + ") exceeds available (" + quantity + ")"
            );
        }
        setQuantity(quantity - pickQuantity);
    }
}