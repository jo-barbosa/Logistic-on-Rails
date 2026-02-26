package domain;

import java.util.*;

/**
 * Manages a collection of {@link Order} objects and their associated {@link OrderLine} items.
 * <p>
 * Orders are stored in a map where the key is the {@link Order} itself, and the value is a
 * {@link LinkedList} containing all {@link OrderLine}s belonging to that order.
 * </p>
 */
public class Orders {

    private PriorityQueue<Order> pendingOrders;
    private Map<String, Order> orders;

    /**
     * Creates an empty {@code Orders} manager with no loaded orders.
     */
    public Orders() {
        this.pendingOrders = new PriorityQueue<>();
        this.orders = new LinkedHashMap<>();

    }

    /**
     * Loads a new {@link Order} from raw CSV data.
     * <p>
     * This method creates the {@code Order} using an {@link OrderFactory}, validates its uniqueness,
     * and adds it to the internal map.
     * </p>
     *
     * @param orderData an array of order attributes (orderId, dueDate, priority)
     * @throws IllegalArgumentException if the order ID already exists
     */
    public void loadOrder(String[] orderData) {
        Order newOrder = new OrderFactory().create(orderData);

        if (isDuplicateOrderId(newOrder.getOrderId())) {
            throw new IllegalArgumentException("Order duplicate, orderId " + newOrder.getOrderId() + " already exists.");
        }

        pendingOrders.add(newOrder);
        orders.put(newOrder.getOrderId().toUpperCase(), newOrder);

    }

    /**
     * Loads a new {@link OrderLine} from raw CSV data and associates it with its parent order.
     * <p>
     * The method verifies that the referenced {@code orderId} exists and that the line number
     * is unique within that order. If validation passes, the new line is added to the order’s list.
     * </p>
     *
     * @param orderLineData an array of order line attributes (orderId, lineNo, SKU, quantity)
     * @throws IllegalArgumentException if the order ID is unknown or if the line number is duplicated
     */
    public void loadOrderLine(String[] orderLineData) {

        OrderLine newOrderLine = new OrderLineFactory().create(orderLineData);

        String orderId = newOrderLine.getOrderId();

        Order found = getOrderById(orderId);
        if (found == null) {
            throw new IllegalArgumentException("Order not found, orderId " + orderId);
        }

        if (!(found.tryAddOrderLine(newOrderLine))) {
            throw new IllegalArgumentException("Duplicate lineNo " + newOrderLine.getLineNo() + " for orderId " + found.getOrderId());
        }
    }


    /**
     * Retrieves an {@link Order} by its ID.
     *
     * @param orderId the ID of the order to look up
     * @return the {@link Order} instance matching the ID
     * @throws IllegalArgumentException if the order ID is not found
     */
    public Order getOrderById(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("orderId is null or blank.");
        }
        Order order = orders.get(orderId.toUpperCase());

        if (order == null) {
            throw new IllegalArgumentException("OrderId " + orderId + " not found or invalid.");
        }
        return order;
    }


    /**
     * Checks whether an order ID already exists in the system.
     *
     * @param newOrderId the order ID to check
     * @return {@code true} if the order ID already exists; {@code false} otherwise
     */
    public boolean isDuplicateOrderId(String newOrderId) {
        if (newOrderId == null || newOrderId.isBlank()) {
            throw new NullPointerException("orderId is null or blank.");
        }
        if (orders.containsKey(newOrderId.toUpperCase())) {
            return true;
        } else {
            return false;
        }

    }

    /**
     * Returns all {@link OrderLine}s belonging to a specific order.
     *
     * @param orderId the ID of the order
     * @return {@link OrderLine} list for the order
     * @throws IllegalArgumentException if the order ID is null/blank or does not exist
     */
    public LinkedList<OrderLine> getOrderLines(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("orderId is null or blank.");
        }
        Order order = getOrderById(orderId);

        return order.getOrderLines();
    }


    /**
     * Returns the internal map of all orders.
     * <p>
     * The key is the orderId, and the value is {@link Order} instance..
     * </p>
     *
     * @return a modifiable map of orderIds and orders
     */
    public Map<String, Order> getOrders() {
        return orders;
    }

    public PriorityQueue<Order> getPendingOrders() {
        return pendingOrders;
    }




    /**
     * Removes a dispatch order from the internal collection.
     *
     * <p>This method removes the order identified by {@code orderId} from the internal map of orders.
     * If the provided {@code orderId} does not exist in the map, no action is performed.</p>
     *
     * @param orderId the identifier of the order to remove; may be {@code null} (in which case no order is removed)
     */
    public void removeDispatchOrder(String orderId) {
        orders.remove(orderId);
    }

    /**
     * Returns a list of order IDs that are ready for dispatch.
     *
     * <p>An order is considered "ready for dispatch" when its {@link Order#isProcessed()} method returns {@code true}.
     * The returned list is a snapshot (modifiable) containing the matching order IDs as stored in the internal map.</p>
     *
     * @return a {@link List} of order IDs whose corresponding {@link Order} instances are processed
     */
    public List<String> getListOfOrderIdsReadyForDispatch() {
        List<String> readyOrderIds = new ArrayList<>();
        for (var orderId : orders.keySet()) {
            var order = orders.get(orderId);
            if (order.isProcessed()) {
                readyOrderIds.add(orderId);
            }
        }
        return readyOrderIds;
    }
}
