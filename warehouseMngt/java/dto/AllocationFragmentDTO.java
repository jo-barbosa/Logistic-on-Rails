package dto;

/**
 * Row DTO for a single allocation fragment (i.e., one picked box for a line).
 * <p>
 * Fields are validated on construction:
 * <ul>
 *   <li>{@code orderId}, {@code sku}, {@code boxId}, {@code aisle}, {@code bay} must be non-null and non-blank.</li>
 *   <li>{@code lineNo} must be &ge; 1.</li>
 *   <li>{@code qty} must be &gt; 0.</li>
 * </ul>
 * This DTO is intended for display; domain rules belong in domain classes.
 */

public class AllocationFragmentDTO {
    public String orderId;
    public int lineNo;
    public String sku;
    public int qty;
    public String boxId;
    public String aisle;
    public String bay;

    private static final String ROW_FMT =
            "| %-8s | lineNo %2d | %-7s | Qty %4d | BoxId: %-15s | Aisle: %-5s | Bay: %-4s |";


    /**
     * Creates a DTO for a single allocation fragment.
     *
     * @param orderId order identifier (non-null, non-blank)
     * @param lineNo  line number within the order (&ge; 1)
     * @param sku     product SKU (non-null, non-blank)
     * @param qty     picked quantity from the box (&gt; 0)
     * @param boxId   box identifier (non-null, non-blank)
     * @param aisle   aisle identifier (non-null, non-blank)
     * @param bay     bay identifier (non-null, non-blank)
     * @throws IllegalArgumentException if any argument violates the constraints above
     */

    public AllocationFragmentDTO(String orderId, int lineNo, String sku, int qty,
                                 String boxId, String aisle, String bay) {
        if (orderId == null) {
            throw new IllegalArgumentException("orderId is null");
        }

        if (lineNo < 0) {
            throw new IllegalArgumentException("lineNo is negative");
        }

        if (sku == null) {
            throw new IllegalArgumentException("sku is null");
        }

        if (qty < 0) {
            throw new IllegalArgumentException("qty is negative");
        }

        if (boxId == null) {
            throw new IllegalArgumentException("boxId is null");
        }

        if (sku.isEmpty() || sku.isEmpty()) {
            throw new IllegalArgumentException("sku are empty");
        }

        if (boxId.isEmpty() || bay.isEmpty()) {
            throw new IllegalArgumentException("boxId is empty");
        }

        if (bay == null || bay.isEmpty()) {
            throw new IllegalArgumentException("bay is empty");
        }

        if (aisle == null || aisle.isEmpty()) {
            throw new IllegalArgumentException("aisle is empty");
        }
        this.orderId = orderId;
        this.lineNo = lineNo;
        this.sku = sku;
        this.qty = qty;
        this.boxId = boxId;
        this.aisle = aisle;
        this.bay = bay;
    }

    @Override
    public String toString() {
        return String.format(ROW_FMT, orderId, lineNo, sku, qty, boxId, aisle, bay);
    }
}
