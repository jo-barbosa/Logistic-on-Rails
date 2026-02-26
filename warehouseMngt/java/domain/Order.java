package domain;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Objects;


/**
 * Represents a customer order with an identifier, due date, priority level,
 * and the number of order lines it contains.
 */

public class Order implements Comparable<Order> {
    private String orderId;
    private LocalDateTime dueDate;
    private int priority;
    private boolean processed = false;

    /** Minimum allowed priority value (inclusive). */
    final int MIN_PRIORITY = 0;

    private LinkedList<OrderLine> orderLines =  new LinkedList<>();


    /**
     * Constructs an {@code Order} object with the specified parameters.
     * @param orderId    the unique identifier of the order; must not be {@code null}, empty or duplicate
     * @param dueDate    the due date of the order; must not be {@code null} or in the past
     * @param priority   the priority level of the order; must be greater than or equal to 0
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Order(String orderId, LocalDateTime dueDate, int priority) {

        // validate orderId
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("orderId cannot be null or empty.");
        } // todo
        // if (orderId duplicate)



        // validate dueDate
        if (dueDate == null) {
            throw new IllegalArgumentException("dueDate cannot be null.");
        }

//        if (dueDate.isBefore(LocalDateTime.now())) {
//            throw new IllegalArgumentException("dueDate cannot be in the past.");
//        }

        // validate priority
        if (priority < MIN_PRIORITY) {
            throw new IllegalArgumentException("priority must be >= 1.");
        }

        this.orderId = orderId;
        this.dueDate = dueDate;
        this.priority = priority;
    }

    // getters

    /**
     * Gets the unique identifier of this order.
     *
     * @return the order ID
     */
    public String getOrderId() {
        return orderId;
    }

    /**
     * Gets the integer part of the unique identifier of this order.
     *
     * @return the integer part of the order ID
     */

    public int getOrderIdInteger() {
        int orderIdInt = Integer.parseInt(orderId.substring(3));
        return orderIdInt;
    }

    /**
     * Sets the unique identifier for this order.
     *
     * @param orderId the new order ID; must not be {@code null}, empty or duplicate
     * @throws IllegalArgumentException if {@code orderId} is null, empty or duplicate
     */
    public void setOrderId(String orderId) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("orderId cannot be null or empty.");
        }
        this.orderId = orderId;
    }

    /**
     * Gets the due date of this order.
     *
     * @return the due date
     */
    public LocalDateTime getDueDate() {
        return dueDate;
    }

    /**
     * Sets the due date for this order.
     *
     * @param dueDate the new due date; must not be {@code null} or in the past
     * @throws IllegalArgumentException if {@code dueDate} is null or in the past
     */
    public void setDueDate(LocalDateTime dueDate) {
        if (dueDate == null) {
            throw new IllegalArgumentException("dueDate cannot be null.");
        }
        LocalDateTime now = LocalDateTime.now();
        if (dueDate.isBefore(now)) {
            throw new IllegalArgumentException("dueDate cannot be in the past.");
        }
        this.dueDate = dueDate;
    }

    /**
     * Gets the priority level of this order.
     *
     * @return the priority level
     */
    public int getPriority() {
        return priority;
    }

    /**
     * Sets the priority level for this order.
     *
     * @param priority the new priority; must be greater than 0
     * @throws IllegalArgumentException if {@code priority} is less than 1
     */
    public void setPriority(int priority) {
        if (priority < MIN_PRIORITY) {
            throw new IllegalArgumentException("priority must be >= 0.");
        }
        this.priority = priority;
    }


    /**
     * Returns a hash code value for this order.
     * <p>
     * The hash code is based solely on the {@code orderId}, ensuring that
     * two {@code Order} objects with the same identifier produce the same hash code.
     * </p>
     *
     * @return the hash code value for this order
     */

    @Override
    public int hashCode() {
        return java.util.Objects.hash(orderId);
    }

    /**
     * Indicates whether some other object is "equal to" this one.
     * <p>
     * Two {@code Order} objects are considered equal if and only if:
     * </p>
     * <ul>
     *   <li>The other object is not {@code null} and is an instance of {@code Order}.</li>
     *   <li>Both objects have the same {@code orderId} value.</li>
     * </ul>
     *
     * <p>
     * This implementation is consistent with {@link #hashCode()}:
     * if two orders are equal according to {@code equals}, they will
     * produce the same hash code.
     * </p>
     *
     * @param obj the object to compare with this order
     * @return {@code true} if this order is equal to {@code obj}, otherwise {@code false}
     */
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Order)) {
            return false;
        } else {
            Order other = (Order) obj;
            return this.orderId.equals(other.orderId);

        }
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", dueDate=" + dueDate +
                ", priority=" + priority +
                '}';
    }

    /**
     * Compares this {@code Order} with another {@code Order} for sorting.
     * <p>
     * The ordering is defined as:
     * </p>
     * <ol>
     *   <li><strong>Priority (asccending)</strong> — smaller priority value orders come first.</li>
     *   <li><strong>Due date (descending)</strong> — if priorities are equal, earlier due dates come first. </li>
     *   <li><strong>Order ID (asccending)</strong> — lower numeric order IDs come first
     *       if both priority and due date are equal.</li>
     * </ol>
     *
     * <p>
     * The method returns:
     * </p>
     * <ul>
     *   <li>{@code <0} if this {@code Order} should come before other {@code Order},</li>
     *   <li>{@code >0}  if this {@code Order} should come after other {@code Order},</li>
     *   <li> {@code 0} if both orders are considered equal in ordering.</li>
     * </ul>
     *
     * @param other the other {@code Order} to compare to
     * @return a negative integer, zero, or a positive integer as this order is before than,
     *         equal to, or after than the specified order according to the defined business rules:
     */
    @Override
    public int compareTo(Order other) {
        int comparator;
        comparator = Integer.compare(this.priority, other.priority);
        if (comparator != 0) {
            return comparator;
        }
        comparator = this.dueDate.compareTo(other.dueDate);
        if (comparator != 0) {
            return comparator;
        }
        comparator = Integer.compare(this.getOrderIdInteger(), other.getOrderIdInteger());

        return comparator; //
    }



    /**
     * Checks whether a given {@link OrderLine} has a line number that already exists in the list.

     * @param orderLine the new line to validate
     * @return {@code false} if a line with the same number already exists; {@code true} otherwise,
     * adding the orderLine to the order
     */

    public boolean tryAddOrderLine(OrderLine orderLine) {

        int lineNo = orderLine.getLineNo();

        // Fast path: append if empty or >= last
        if (orderLines.isEmpty() || lineNo > orderLines.getLast().getLineNo()) {
            orderLines.addLast(orderLine);
            return true;
        }
        if (lineNo == orderLines.getLast().getLineNo()) {
            return false;
        }

        ListIterator<OrderLine> it = orderLines.listIterator();
        while (it.hasNext()) {
            OrderLine oldLine= it.next();
            if (lineNo == oldLine.getLineNo()) {
                return false;
            }

            if (lineNo < oldLine.getLineNo()) {
                it.previous();
                it.add(orderLine);
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the list of {@link OrderLine}s that belong to this order.
     *
     * @return the modifiable list of lines for this order
     */
    public LinkedList<OrderLine> getOrderLines() {
        return orderLines;
    }

    /**
     * Indicates whether this order has been marked as processed.
     * <p>Unless explicitly marked via {@link #markProcessed()}, this is {@code false}.</p>
     *
     * @return {@code true} if the order was marked processed; {@code false} otherwise
     */
    public boolean isProcessed() {
        return processed;
    }

    /**
     * Marks this order as processed.
     */
    public void markProcessed() {
        this.processed = true;
    }

    /**
     * Retrieves an {@link OrderLine} by its line number.
     *
     * @param lineNo 1-based line number to fetch
     * @return the matching {@link OrderLine}
     * @throws IllegalArgumentException if no lines exist, if {@code lineNo <= 0},
     *                                  or if there is no line with the given number
     */
    public OrderLine getOrderLineByLineNo(int lineNo) {
        if ((orderLines == null) || orderLines.isEmpty()) {
            throw new IllegalArgumentException("Order " + orderId + " has no order lines.");
        }

        if (lineNo <= 0) {
            throw new IllegalArgumentException("LineNo cannot be a negative integer.");
        }

        for (OrderLine orderLine : orderLines) {
            if (orderLine.getLineNo() == lineNo) {
                return orderLine;
            }
        }
        throw new IllegalArgumentException("Order " + orderId + " has no order line with index " + lineNo);
    }

    /**
     * Adds an {@link OrderLine} to this order without checking for duplicate line numbers.
     *
     * @param orderLine the order line to add
     */
    public void addOrderLine(OrderLine orderLine) {
        orderLines.add(orderLine);
    }

}