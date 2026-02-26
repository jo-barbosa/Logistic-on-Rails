package service;

import repos.WMSRepository;
import domain.AllocationStatus;
import domain.Order;
import domain.Wagons;
import tracking.MovementRegistry;

import java.util.List;
import java.util.Map;

/**
 * Service class responsible for dispatching orders in the Warehouse Management System (WMS).
 * It handles retrieving orders ready for dispatch and performing the dispatch operation.
 */
public class DispatchService {

    private WMSRepository repository;
    private Wagons wagons;
    private MovementRegistry movementRegistry;
    private Map<String, Map<String, Order>> allocations;

    /**
     * Default constructor that initializes the service with singleton instances of WMSRepository and MovementRegistry.
     */
    public DispatchService() {
        this(WMSRepository.getInstance(), MovementRegistry.getInstance());
    }

    /**
     * Constructor for testing purposes, allowing dependency injection.
     * @param repository the WMS repository instance
     * @param movementRegistry the movement registry instance
     */
    public DispatchService(WMSRepository repository, MovementRegistry movementRegistry) {
        this.repository = repository;
        this.movementRegistry = movementRegistry;
        this.allocations = repository.getAllocations();
        this.wagons = repository.getWagons();
    }


    /**
     * Retrieves a list of order IDs that are ready for dispatch.
     * An order is considered ready if it is processed.
     * @return a list of order IDs ready for dispatch
     */
    public List<String> getListOfOrdersIdsReadyForDispatch() {
        //percorrer todas as orders alocadas e verificar quais estao processadas
        //complexidade O(n)
        List<String> orders = allocations.values().stream()
                .flatMap(map -> map.values().stream())
                .filter(Order::isProcessed)
                .map(Order::getOrderId)
                .toList();
        return orders;
    }

    /**
     * Dispatches the specified order by assigning its boxes to an available wagon and recording movements.
     * @param orderId the ID of the order to dispatch
     * @throws IllegalArgumentException if the order does not exist
     * @throws IllegalStateException if the order is not processed or no wagons are available
     */
    public void dispatchOrder(String orderId) {
        var order = repository.getOrders().getOrderById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order with ID " + orderId + " does not exist.");
        }
        if (!order.isProcessed()) {
            throw new IllegalStateException("Order with ID " + orderId + " is not ready for dispatch.");
        }
        var wagon = wagons.getFirstEmptyWagon();
        if (wagon == null) {
            throw new IllegalStateException("No empty wagons available for dispatch.");
        }
        for (var orderLine : order.getOrderLines()) {
            if (orderLine.getStatus() == AllocationStatus.ELIGIBLE || orderLine.getStatus() == AllocationStatus.PARTIAL) {
                var boxes = orderLine.getPicks().keySet();
                for (var box : boxes) {
                    wagons.carryBoxToWagon(box, wagon);
                    movementRegistry.recordMovement(MovementRegistry.MovementType.DISPATCH, box.getBoxId(), box.getSKU(), "Aisle: " + box.getAisleId() + "; Bay: " + box.getBayId(), "Wagon: " + wagon.getWagonId(), box.getWarehouseId());
                }
            }
        }
        repository.removeDispatchAllocation(orderId);
    }
}
