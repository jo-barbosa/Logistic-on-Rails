package dto;

import domain.AllocationStatus;

/**
 * Row DTO for a per-line eligibility summary.
 * <p>
 * Captures, for a single order line, the order id, line number, SKU, requested and
 * allocated quantities, and the computed allocation status.
 * </p>
 */

public class LineEligibilityDTO {
    public String orderId;
    public int lineNo;
    public String sku;
    public int requestedQty;
    public int allocatedQty;
    public String status;



    private static final String ROW_FMT =
            "| %-8s | lineNo %2d | %-7s | Requested %3d | allocated: %3d | Status: %-14s |";

    /**
     * Creates a DTO for line-level eligibility.
     *
     * @param orderId      non-null, non-blank order identifier
     * @param lineNo       line number (must be &ge; 1)
     * @param sku          non-null, non-blank SKU
     * @param requestedQty requested quantity (must be &ge; 0)
     * @param allocatedQty allocated quantity (must be &ge; 0)
     * @param status       non-null allocation status
     * @throws IllegalArgumentException if any argument violates the constraints above
     */

    public LineEligibilityDTO(String orderId, int lineNo, String sku,
                              int requestedQty, int allocatedQty, AllocationStatus status) {
        if (orderId == null) {
            throw new NullPointerException(("orderId cannot be null"));
        }

        if (lineNo < 0) {
            throw new IllegalArgumentException("lineNo cannot be negative");
        }

        if (sku == null) {
            throw new NullPointerException("sku cannot be null");
        }

        if (requestedQty < 0) {
            throw new IllegalArgumentException("requestedQty cannot be negative");
        }

        if (allocatedQty < 0) {
            throw new IllegalArgumentException("allocatedQty cannot be negative");
        }

        if (status == null) {
            throw new NullPointerException("status cannot be null");
        }

        this.orderId = orderId;
        this.lineNo = lineNo;
        this.sku = sku;
        this.requestedQty = requestedQty;
        this.allocatedQty = allocatedQty;
        this.status = status.toString();
    }


    @Override
    public String toString() {
        return String.format(ROW_FMT, orderId, lineNo, sku, requestedQty, allocatedQty, status);
    }
}
