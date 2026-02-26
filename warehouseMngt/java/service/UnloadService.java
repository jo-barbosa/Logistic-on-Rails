package service;

import domain.*;
import tracking.MovementRegistry;

/**
 * Service responsible for unloading boxes from wagons and storing them in a warehouse.
 *
 * This service processes all wagons, retrieves their boxes, and attempts to store
 * each box in the warehouse. It also records the unloading events in the MovementRegistry.
 */
public class UnloadService {
    /**
     * The collection of wagons to be unloaded.
     */
    Wagons wagons;

    /**
     * The warehouse where the boxes will be stored.
     */
    Warehouse warehouse;

    /**
     * Registry for tracking box movements.
     */
    MovementRegistry movementRegistry = MovementRegistry.getInstance();

    /**
     * Constructs a new UnloadService with the specified wagons and warehouse.
     *
     * @param wagons the collection of wagons to unload
     * @param warehouse the warehouse where the boxes will be stored
     * @throws IllegalArgumentException if wagons or warehouse is null
     */
    public UnloadService(Wagons wagons, Warehouse warehouse) {
        if (wagons == null) {
            throw new IllegalArgumentException("wagons cannot be null.");
        }
        if (warehouse == null) {
            throw new IllegalArgumentException("warehouse cannot be null.");
        }
        this.wagons = wagons;
        this.warehouse = warehouse;
    }

    /**
     * Unloads all boxes from the wagons and stores them in the warehouse.
     *
     * For each wagon, the method retrieves its boxes and attempts to store each box
     * in the warehouse. If a box cannot be stored due to an error, the error is logged,
     * and the process continues with the next box. Unloading events are recorded in
     * the MovementRegistry.
     *
     * @throws IllegalArgumentException if the wagons data is invalid or empty
     */
    public boolean unloadWagons() {
        if (wagons.getWagons() == null || wagons.getWagons().isEmpty()) {
            throw new IllegalArgumentException("Invalid wagons data.");
        }
        boolean allUnloaded = true;
        for (Wagon wagon : wagons.getWagons()) {
            if (wagon.getBoxes() == null || wagon.getBoxes().isEmpty()) {
                System.out.printf("Wagon %s has no boxes to unload.%n%n", wagon.getWagonId());
                continue; // Skip empty wagons
            } else {
                allUnloaded = false;
                for (Box box : wagon.getBoxes()) {
                    try {
                        warehouse.storeBox(box);
                        wagon.removeUnloadedBox(box);
                        movementRegistry.recordMovement(
                            MovementRegistry.MovementType.UNLOAD,
                            box.getBoxId(),
                            box.getSKU(),
                            wagon.getWagonId(),
                            "Warehouse Storage: ",
                            warehouse.getWarehouseId() + "; Aisle:" + box.getAisleId() + " Bay:" + box.getBayId()
                        );
                    } catch (IllegalArgumentException | IllegalStateException e) {
                        System.out.printf("Failed to unload box %s from wagon %s: %s%n", box.getBoxId(), wagon.getWagonId(), e.getMessage());
                    } catch (Exception e) {
                        System.out.printf("Unexpected error unloading box %s from wagon %s: %s%n", box.getBoxId(), wagon.getWagonId(), e.getMessage());
                    }
                }
            }
        }
        return !allUnloaded;
    }
}
