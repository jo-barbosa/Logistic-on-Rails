package controller;

import domain.*;
import service.PackingService;
import repos.WMSRepository;
import dto.PickingPlanDTO;
import mapper.PickingPlanMapper;

import java.util.*;

/**
 * Controller for the Picking Plan use case (USEI03).
 * <p>
 * Acts as the coordinator (GRASP Controller) between the presentation layer
 * (e.g. PickingPlanUI) and the business/data layers (PackingService, WMSRepository).
 */
public class PickingPlanController {

    private final WMSRepository repository;
    private final PackingService packingService;
    private final String warehouseId;

    /**
     * Create a new controller for the specified warehouse.
     *
     * @param warehouseId identifier of the warehouse context; must not be null or blank
     * @throws IllegalArgumentException if {@code warehouseId} is null or blank
     */
    public PickingPlanController(String warehouseId) {
        // Validate warehouseId parameter
        if (warehouseId == null || warehouseId.trim().isEmpty()) {
            throw new IllegalArgumentException("Warehouse ID cannot be null or empty.");
        }
        this.warehouseId = warehouseId;
        this.repository = WMSRepository.getInstance();
        this.packingService = new PackingService();
    }

    /**
     * Return all available packing heuristics supported by the system.
     *
     * @return list of available {@link PackingHeuristic} values
     */
    public List<PackingHeuristic> getAvailableHeuristics() {
        return PackingHeuristic.getAvailableHeuristics();
    }

    /**
     * Retrieves the list of allocated orders for the warehouse, for UI display and selection.
     *
     * @return a list of Order objects, or empty list if none found
     */
    public List<Order> getAllocatedOrders() {
        Map<String, Order> ordersMap = repository.getOrdersMapForWarehouse(warehouseId);
        if (ordersMap == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(ordersMap.values());
    }

    /**
     * Creates a partial order by selecting specific order lines from the original order.
     *
     * @param originalOrder the original order to partialize
     * @param selectedLineIndices the 0-based indices of order lines to include
     * @return a new Order object with the selected order lines
     * @throws IllegalArgumentException if the indices are invalid or out of range
     */
    public Order createPartialOrder(Order originalOrder, List<Integer> selectedLineIndices) {
        // Validate input
        if (originalOrder == null) {
            throw new IllegalArgumentException("Original order cannot be null.");
        }
        if (selectedLineIndices == null || selectedLineIndices.isEmpty()) {
            throw new IllegalArgumentException("No line indices provided for partial order.");
        }

        // Create partial order with original order's details
        Order partialOrder = new Order(originalOrder.getOrderId(), originalOrder.getDueDate(), originalOrder.getPriority());
        List<OrderLine> originalLines = originalOrder.getOrderLines();

        for (Integer index : selectedLineIndices) {
            if (index < 0 || index >= originalLines.size()) {
                throw new IllegalArgumentException("Invalid line index: " + (index + 1));
            }
            partialOrder.addOrderLine(originalLines.get(index));
        }

        return partialOrder;
    }

    /**
     * Generates a picking plan using the provided trolley capacity and packing heuristic.
     * <p>
     * The method validates inputs, checks for selected orders, prepares pick fragments,
     * runs the packing algorithm, maps the result to a DTO, and extracts bays for USEI04.
     *
     * @param capacity  maximum trolley weight capacity (must be > 0)
     * @param heuristic packing heuristic to use (must not be null)
     * @param selectedOrders a map of selected orders (full or partial) to include in the plan
     * @return a {@link PickingPlanDTO} containing the generated picking plan
     * @throws NullPointerException     if {@code heuristic} is null
     * @throws IllegalArgumentException if {@code capacity} is not positive, or if no selected orders are provided
     */
    public PickingPlanDTO generatePickingPlan(double capacity, PackingHeuristic heuristic, Map<String, Order> selectedOrders) {
        // Validate inputs
        Objects.requireNonNull(heuristic, "Heuristic cannot be null.");
        if (capacity <= 0) {
            throw new IllegalArgumentException("Trolley capacity must be a positive value.");
        }

        // Check for selected orders as a precondition
        if (selectedOrders == null || selectedOrders.isEmpty()) {
            throw new IllegalArgumentException("No selected orders provided to generate a picking plan.");
        }

        // Prepare pick fragments according to the selected heuristic
        List<PickFragment> preparedFragments = packingService.prepareFragments(selectedOrders, heuristic);

        // Run the packing algorithm using prepared fragments and the trolley capacity
        PickingPlan pickingPlan = packingService.pack(preparedFragments, capacity, heuristic);


        handleCreationOfBayListOnRepository(selectedOrders);

        // Convert domain object to DTO for presentation and return directly
        return PickingPlanMapper.toDTO(pickingPlan);
    }

  private void handleCreationOfBayListOnRepository(Map<String, Order> ordersMap) {
      List<Pair<Bay, Integer>> bays = new ArrayList<>();
      for (var order : ordersMap.values()) {
          for (var line : order.getOrderLines()) {
              for (var entry : line.getPicks().entrySet()) {
                  Box box = entry.getKey();
                  Integer quantity = entry.getValue();
                  String bayId = box.getBayId();
                  String warehouseId = box.getWarehouseId();
                  String aisleId = box.getAisleId();
                  var bay = repository.getWarehouse(warehouseId).getBayByData(bayId, aisleId);
                  if (bay != null) {
                      bays.add(new Pair<>(bay, quantity));
                  }
              }
          }
      }
      repository.setPickPathBays(bays);
  }

}