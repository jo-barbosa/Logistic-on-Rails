package domain;

import java.util.Objects;

/**
 * Represents a single, atomic unit of work for the picking process (a "pick fragment").
 * This domain object is created by the {@code PackingService} by flattening the
 * Order -> OrderLine -> picks data structure.
 *
 * <p>It contains all necessary information for one specific pick from one box to satisfy
 * part of an order line, including direct access to location details (Aisle, Bay, BoxId)
 * to reduce coupling. It also holds the calculated weight, essential for
 * the bin packing algorithms in USEI03.</p>
 *
 * <p>This class implements {@code Comparable} to allow for natural sorting by weight in
 * descending order, required for FFD and BFD heuristics.</p>
 */
public class PickFragment implements Comparable<PickFragment> {

    private final String orderId;
    private final int lineNo;
    private final String sku;
    private final int qty;

    // Direct attributes, no Box reference needed
    private final String boxId;
    private final String aisleId;
    private final String bayId;

    private double calculatedWeight;

    /**
     * Constructs a PickFragment directly from all required attributes.
     * This constructor is used by the PackingService during the flattening process.
     *
     * @param orderId The ID of the order.
     * @param lineNo The line number.
     * @param sku The SKU.
     * @param qty The quantity for this fragment.
     * @param boxId The ID of the original source box.
     * @param aisle The aisle of the original source box.
     * @param bay The bay of the original source box.
     */
    public PickFragment(String orderId, int lineNo, String sku, int qty, String boxId, String aisle, String bay) {
        // Validation
        Objects.requireNonNull(orderId, "Order ID cannot be null.");
        Objects.requireNonNull(sku, "SKU cannot be null.");
        Objects.requireNonNull(boxId, "Box ID cannot be null.");
        Objects.requireNonNull(aisle, "Aisle cannot be null.");
        Objects.requireNonNull(bay, "Bay cannot be null.");
        if (lineNo <= 0 || qty <= 0) {
            throw new IllegalArgumentException("Line number and quantity must be positive.");
        }

        this.orderId = orderId;
        this.lineNo = lineNo;
        this.sku = sku;
        this.qty = qty;

        // Assign directly
        this.boxId = boxId;
        this.aisleId = aisle;
        this.bayId = bay;

        this.calculatedWeight = 0.0; // Initial weight
    }


    /**
     * Calculates and sets the total weight of this fragment based on the item's unit weight.
     *
     * @param unitWeight The weight of a single unit of the SKU. Must be non-negative.
     */
    public void calculateWeight(double unitWeight) {
        if (unitWeight < 0) {
            throw new IllegalArgumentException("Unit weight cannot be negative.");
        }
        this.calculatedWeight = this.qty * unitWeight;
    }

    // --- Getters ---

    public String getOrderId() {
        return orderId;
    }

    public int getLineNo() {
        return lineNo;
    }

    public String getSku() {
        return sku;
    }

    public int getQty() {
        return qty;
    }

    /**
     * Returns the direct Aisle ID string.
     * @return The Aisle ID.
     */
    public String getAisleId() {
        return aisleId;
    }

    /**
     * Returns the direct Bay ID string.
     * @return The Bay ID.
     */
    public String getBayId() {
        return bayId;
    }

    /**
     * Returns the direct Box ID string.
     * @return The Box ID.
     */
    public String getBoxId() {
        return boxId;
    }

    public double getCalculatedWeight() {
        return calculatedWeight;
    }

    /**
     * Compares this PickFragment with another, based on their calculated weight (descending order).
     */
    @Override
    public int compareTo(PickFragment other) {
        // Sorts from largest to smallest weight
        return Double.compare(other.getCalculatedWeight(), this.getCalculatedWeight());
    }

    /**
     * Provides a string representation of the PickFragment.
     */
    @Override
    public String toString() {
        return String.format(
                "PickFragment{orderId='%s', lineNo=%d, sku='%s', qty=%d, boxId='%s', aisle='%s', bay='%s', weight=%.2f}",
                orderId, lineNo, sku, qty, boxId, aisleId, bayId, calculatedWeight
        );
    }

    // --- equals and hashCode ---
    // Based on unique identifiers derived during construction.

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PickFragment that = (PickFragment) o;
        // Equality based on order line, specific box, and quantity for this fragment instance
        return lineNo == that.lineNo &&
                qty == that.qty &&
                orderId.equals(that.orderId) &&
                boxId.equals(that.boxId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, lineNo, qty, boxId);
    }
}