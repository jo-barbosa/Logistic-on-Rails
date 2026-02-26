package domain;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a single order line within an order.
 * Each order line specifies the product (SKU), its quantity,
 * and identifies the parent order and its line number.
 *
 * <p>Validation rules:</p>
 * <ul>
 *   <li>{@code orderId} must not be null or blank.</li>
 *   <li>{@code lineNo} must be greater than zero.</li>
 *   <li>{@code SKU} must not be null or blank.</li>
 *   <li>{@code quantity} must be greater than zero.</li>
 * </ul>
 *
 * <p>Instances of this class are immutable once created.</p>
 */

public class OrderLine {

    private String orderId;
    private int lineNo;
    private String SKU;
    private final int requestedQty;
    private int remainingRequiredQty;
    private int allocatedQty;
    private Map<Box, Integer> picks = new LinkedHashMap<>();
    private AllocationStatus status;


    /**
     * Constructs a validated {@code OrderLine}.
     *
     * @param orderId  the unique identifier of the order this line belongs to (non-null, non-empty)
     * @param lineNo   the line number within the order (must be &gt; 0)
     * @param SKU      the product SKU code (non-null, non-empty)
     * @param quantity the quantity requested (must be &gt; 0)
     * @throws IllegalArgumentException if any parameter is invalid
     */

    public OrderLine(String orderId, int lineNo, String SKU, int quantity) {

        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("orderId cannot be null or empty.");
        }

        if (lineNo <= 0) {
            throw new IllegalArgumentException("lineNo must be greater than zero.");
        }

        this.orderId = orderId;
        this.lineNo = lineNo;

        if (SKU == null || SKU.trim().isEmpty()) {
            throw new IllegalArgumentException(orderId + ": LineNo" + lineNo + "SKU cannot be null or empty.");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(orderId + ": LineNo" + lineNo + "quantity must be greater than zero.");
        }

        this.SKU = SKU;
        this.requestedQty = quantity;
        this.remainingRequiredQty = quantity;
        this.allocatedQty = 0;
        status = AllocationStatus.UNPROCESSED;
    }

    /**
     * Returns the ID of the order this line belongs to.
     *
     * @return the order ID (never null or empty)
     */
    public String getOrderId() {
        return orderId;
    }

    /**
     * Returns the line number within the order.
     *
     * @return the line number (&gt; 0)
     */
    public int getLineNo() {
        return lineNo;
    }

    /**
     * Returns the product SKU of this line.
     *
     * @return the SKU (never null or empty)
     */
    public String getSKU() {
        return SKU;
    }

    /**
     * Returns the quantity requested for this SKU.
     *
     * @return the quantity (&gt; 0)
     */
    public int getRequestedQty() {

        return requestedQty;
    }

    /**
     * Total quantity allocated for this line.
     * <p>
     * This is the cumulative sum of all recorded pick quantities. It is always
     * in the range {@code 0..requestedQty}.
     *
     * @return the currently allocated quantity (never negative)
     */

    public int getAllocatedQty() {
        return allocatedQty;
    }

    /**
     * Current allocation status for this line.
     * <p>
     * Typically updated after planning via {@code setStatus()} or
     * {@code execute()}. Common values are
     * {@code UNPROCESSED}, {@code UNDISPATCHABLE}, {@code PARTIAL}, or {@code ELIGIBLE}.
     *
     * @return the current {@link AllocationStatus}
     */
    public AllocationStatus getStatus() {
        return status;
    }

    /**
     * Allocated picks for this {@link OrderLine}, keyed by {@link Box}, with the value
     * being the quantity allocated (inside the box).
     * @return a map of box → planned pick quantity
     */
    public Map<Box, Integer> getPicks() {
        return picks;
    }

    /**
     * String representation including orderId, lineNo, SKU and requested quantity.
     *
     * @return a concise debug-friendly description of this line
     */
    @Override
    public String toString() {
        return String.format("OrderLine{orderId='%s', lineNo=%d, SKU='%s', quantity=%d}",
                orderId, lineNo, SKU, requestedQty);
    }

    /**
     * Equality is based on case-insensitive {@code orderId} and exact {@code lineNo}.
     *
     * @param obj the other object
     * @return {@code true} if both represent the same order line; {@code false} otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof OrderLine) || obj == null) {
            return false;
        } else {
            OrderLine other = (OrderLine) obj;
            if (!this.getOrderId().equalsIgnoreCase(other.getOrderId())) {
                return false;
            } else {
                if (this.getLineNo() != other.getLineNo()) {
                    return false;
                } else {
                    return true;
                }
            }
        }
    }

    /**
     * Hash code consistent with {@link #equals(Object)}:
     * lower-cased {@code orderId} and {@code lineNo}.
     *
     * @return hash code
     */
    @Override
    public int hashCode() {
        return java.util.Objects.hash(orderId.toLowerCase(), lineNo);
    }



    /**
     * Computes and sets {@link #status} based solely on {@link #requestedQty} vs. {@link #allocatedQty}:
     * <ul>
     *   <li>{@code allocatedQty == 0} → {@link AllocationStatus#UNDISPATCHABLE}</li>
     *   <li>{@code 0 &lt; allocatedQty &lt; requestedQty} → {@link AllocationStatus#PARTIAL}</li>
     *   <li>{@code allocatedQty == requestedQty} → {@link AllocationStatus#ELIGIBLE}</li>
     * </ul>
     *
     */
    public void setStatus() {
        if (allocatedQty == 0) {
            status = AllocationStatus.UNDISPATCHABLE;
        } else if (allocatedQty < requestedQty) {
            status = AllocationStatus.PARTIAL;
        } else {
            status = AllocationStatus.ELIGIBLE;
        }
    }


    /**
     * Records a planned pick for the given {@link Box}.
     * <p>
     * Inserts an entry {@code box -> pickQuantity} into the internal {@link #picks} map.
     * and updates orderLines allocated and remaining required quantity attributes
     * @param box          the source box from which to pick (must not be {@code null})
     * @param pickQuantity the planned quantity to take from the box
     */
    public void allocate(Box box, int pickQuantity) {
        picks.put(box, pickQuantity);
        allocatedQty += pickQuantity;
        remainingRequiredQty -= pickQuantity;
    }

    /**
     * Returns the requested quantity for this SKU (alias for getRequestedQty).
     *
     * @return the quantity (> 0)
     */
    public int getQuantity() {
        return getRequestedQty();
    }

}
