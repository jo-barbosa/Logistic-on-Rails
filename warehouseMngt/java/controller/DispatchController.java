package controller;

import service.DispatchService;

import java.util.List;

/**
 * Controller for dispatching orders.
 */
public class DispatchController {

    /**
     * The service for dispatching orders.
     */
    private DispatchService dispatchService = new DispatchService();

    /**
     * Retrieves the list of order IDs ready for dispatch.
     * @return the list of order IDs
     */
    public List<String> getListOfOrdersIdsReadyForDispatch() {
        return dispatchService.getListOfOrdersIdsReadyForDispatch();
    }

    /**
     * Dispatches the specified order.
     * @param orderId the ID of the order to dispatch
     */
    public void dispatchOrder(String orderId) {
        dispatchService.dispatchOrder(orderId);
    }
}
