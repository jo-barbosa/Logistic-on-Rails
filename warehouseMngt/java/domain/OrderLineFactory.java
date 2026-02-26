package domain;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/**
 * Factory for {@link OrderLine} instances.
 * <p>
 * Expects exactly 4 fields in the input array:
 * <pre>[ orderId, lineNo, SKU, qty ]</pre>
 * Performs basic validation and type conversion before constructing the domain object.
 * </p>
 */
public class OrderLineFactory implements Factory<OrderLine> {

    /**
     * Creates an {@link OrderLine} from a string array with the shape:
     * <pre>[ orderId, lineNo, SKU, qty ]</pre>
     *
     * <p><strong>Validations:</strong></p>
     * <ul>
     *   <li>Array must be non-null, length 4, and each element non-blank.</li>
     *   <li>{@code lineNo} must parse as an integer.</li>
     *   <li>{@code qty} must parse as an integer.</li>
     * </ul>
     *
     * @param data the raw fields for an order line
     * @return a new {@link OrderLine}
     * @throws IllegalArgumentException if the array shape/content is invalid, parsing fails,
     *                                  or the {@code OrderLine} constructor rejects the values
     */
    @Override
    public OrderLine create(String[] data) {
        if (!validate(data)) {
            throw new IllegalArgumentException("OrderLine data must contain exactly 4 elements: orderId, lineNo, SKU, qty.");
        }

        final String orderId = data[0].trim();
        final String lineNoStr = data[1].trim();
        final String SKUStr = data[2].trim();
        final String qtyStr = data[3].trim();

        int lineNo;

        try {
            lineNo = Integer.parseInt(lineNoStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid lineNo format. Expected Integer, got: " + lineNoStr, e);
        }

        final int qty;
        try {
            qty = Integer.parseInt(qtyStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid quantity. Expected an integer, got: " + qtyStr, e);
        }

        try {
            return new OrderLine(orderId, lineNo, SKUStr, qty);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error creating OrderLine: " + e.getMessage(), e);
        }
    }


    /**
     * Validates the raw input array for shape and non-blank fields.
     *
     * @param data array to validate
     * @return {@code true} if the array is non-null, length 4, and all elements are non-blank
     */
    public boolean validate(String[] data) {
        return data!=null &&
                data.length == 4 &&
                data[0] != null && !data[0].trim().isEmpty() &&
                data[1] != null && !data[1].trim().isEmpty() &&
                data[2] != null && !data[2].trim().isEmpty() &&
                data[3] != null && !data[3].trim().isEmpty();
    }
}
