package controller;

import repos.WMSRepository;
import domain.Wagons;
import domain.Warehouse;
import domain.Warehouses;
import service.UnloadService;

import java.util.List;

/**
 * Controller for unloading wagons.
 * This class manages the unloading process by interacting with the repository,
 * warehouses, and the unload service.
 */
public class UnloadWagonsController {
    /** The warehouse where wagons are unloaded. */
    Warehouse warehouse = null;
    /** The wagons to be unloaded. */
    Wagons wagonsToUnload;
    /** The service responsible for unloading wagons. */
    UnloadService unloadService = null;
    /** The repository for accessing WMS data. */
    WMSRepository repository;
    Warehouses warehouses;
    /**
     * Constructs a new UnloadWagonsController.
     * Initializes the repository and retrieves the wagons to unload.
     */
    public UnloadWagonsController() {
        repository = WMSRepository.getInstance();
        this.wagonsToUnload = repository.getWagons();
        this.warehouses = repository.getWarehouses();
    }

    /**
     * Unloads the wagons using the unload service.
     * This method delegates the unloading operation to the UnloadService.
     */
    public boolean unloadWagons() {
        return unloadService.unloadWagons();
    }

    /**
     * Sets the warehouse for unloading based on the provided warehouse ID.
     * @param warehouseId the ID of the warehouse to set; cannot be null
     * @throws IllegalArgumentException if warehouseId is null or invalid
     */
    public void setWarehouse(String warehouseId) {
        if (warehouseId == null) {
            throw new IllegalArgumentException("warehouse cannot be null.");
        }
        this.warehouse = warehouses.getWarehouseById(warehouseId);
        if (this.warehouse == null) {
            throw new IllegalArgumentException("Invalid warehouse ID: " + warehouseId);
        }
        this.unloadService = new UnloadService(wagonsToUnload, warehouse);
    }

    /**
     * Retrieves an array of all warehouse IDs.
     * @return an array of warehouse IDs as strings
     */
    public List<String> getWarehouseIds() {
        return warehouses.getListWarehouseIds();
    }

}
