package service;

import repos.WMSRepository;
import domain.*;

import java.util.*;

/**
 * Application service that performs allocation orchestration.
 */
public class AllocationService {
    private WMSRepository repository = WMSRepository.getInstance();
    private final Warehouse warehouse;
    private final Orders orders;
    private final List<OrderLine> result = new LinkedList<>();
    private Map<String, AllocationMode> modeByOrderIdMap = new HashMap<>();
    private Map<Box, Integer> pickBoxesMap = new HashMap<>();

    /**
     * Constructs a dispatch service with explicit collaborators and mode.
     */
    public AllocationService(Warehouse warehouse, Orders orders, Map<String, AllocationMode> modeByOrderIdMap) {
        if (warehouse == null) throw new IllegalArgumentException("Warehouse must be selected and cannot be null");
        if (orders == null) throw new IllegalArgumentException("Orders might not be loaded into program memory and cannot be null");
        if (modeByOrderIdMap == null) throw new IllegalArgumentException("An allocation mode for each order must be chosen and cannot be null");

        this.warehouse = warehouse;
        this.orders = orders;
        this.modeByOrderIdMap = modeByOrderIdMap;
    }


    /**
     * Allocates each {@link Order} according to business rules
     * updates boxes when allocated
     *
     * @return a list of {@link OrderLine} allocated
     */
    public List<OrderLine> allocate() {
        //Map<String, Order> orderMap = orders.getOrders();
        PriorityQueue<Order> pendingOrders = orders.getPendingOrders();
        if (pendingOrders.isEmpty()) {
            throw new IllegalStateException("There are no pending orders to allocate.");
        }
        while (!pendingOrders.isEmpty()) {
            Order order = pendingOrders.poll();
            AllocationMode mode = modeByOrderIdMap.get(order.getOrderId());
            List<OrderLine> orderLines = order.getOrderLines();
            for (OrderLine orderLine : orderLines) {
                String SKU = orderLine.getSKU();
                int requiredQty = orderLine.getRequestedQty();
                LinkedList<Box> listBoxes = warehouse.getBoxesBySKU(SKU);
                if (listBoxes == null) {
                    orderLine.setStatus();
                }

                int remainingRequiredQty = tryAllocate(listBoxes, requiredQty);
                execute(orderLine, remainingRequiredQty, mode);
                pickBoxesMap.clear();
            }
            order.markProcessed();
        }
        repository.saveAllocations(warehouse.getWarehouseId(), orders);
        return result;
    }

    public int tryAllocate(LinkedList<Box> listBoxes, int requiredQty) {
        if (requiredQty <= 0) {
            throw new IllegalArgumentException("Required quantity must be greater than 0");
        }
        int remainingRequiredQty = requiredQty;
        if (listBoxes == null || listBoxes.isEmpty()) {
            return remainingRequiredQty;
        }

        for (Box box : listBoxes) {
            int availableQty = box.getQuantity();
            int pickQty = calculatePickQty(remainingRequiredQty, availableQty);
            if (pickQty > 0) {
                pickBoxesMap.put(box, pickQty);
                remainingRequiredQty -= pickQty;
            }
            if (remainingRequiredQty == 0) {
                break;
            }
        }
        return remainingRequiredQty;
    }

    public int calculatePickQty(int remainingRequiredQty, int availableQty) {
        if (remainingRequiredQty > 0) {
            return Math.min(remainingRequiredQty, availableQty);
        }
        return 0;
    }


    public boolean execute(OrderLine orderLine, int remainingRequiredQty, AllocationMode mode) {
        if (mode == AllocationMode.STRICT && remainingRequiredQty != 0) {
            orderLine.setStatus();
            result.add(orderLine);
            return false;
        } else if (remainingRequiredQty == orderLine.getRequestedQty()) {
            orderLine.setStatus();
            result.add(orderLine);
            return false;

        } else {
            if (pickBoxesMap != null || pickBoxesMap.isEmpty()) {
                for (Map.Entry<Box, Integer> entry : pickBoxesMap.entrySet()) {
                    Box box = entry.getKey();
                    int pickQty = entry.getValue();
                    int availableQty = box.getQuantity();
                    if (pickQty < availableQty) {
                        BoxFactory factory = new BoxFactory();
                        Box allocationBox = factory.createAllocationBox(box, pickQty);
                        box.pick(pickQty);
                        orderLine.allocate(allocationBox, pickQty);

                    } else {
                        warehouse.removeEmptyBox(box);
                        orderLine.allocate(box, pickQty);
                    }
                    orderLine.setStatus();
                }
            }
            result.add(orderLine);
            return true;
        }
    }

    /**
     * Returns pickBoxesMap : allocated Box and its pick quantity
     * for testing purposes
     * @return a Map {@link Box} - {@link Integer}
     */
    public Map<Box, Integer> getPickBoxesMap() {
        return pickBoxesMap;
    }

    /**
     * Returns a list with all orderLines allocated
     * for testing purposes
     * @return a List {@link OrderLine}
     */
    public List<OrderLine> getAllocatedOrderLines() {
        return result;
    }

}