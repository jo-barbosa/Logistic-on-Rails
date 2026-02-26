package domain;

import java.util.*;

/**
 * Manages a collection of warehouses in the warehouse management system.
 * This class provides methods to create, retrieve, and check the existence of warehouses.
 */
public class Warehouses {
    /** Map storing warehouses keyed by their IDs. */
    private Map<String, Warehouse> warehouses;

    /**
     * Constructs a new Warehouses instance.
     * Initializes an empty map for storing warehouses.
     */
    public Warehouses() {
        this.warehouses = new HashMap<>();
    }

    /**
     * Creates a new warehouse if it does not exist, or returns the existing one.
     * @param warehouseId the ID of the warehouse to create or retrieve
     * @return the warehouse instance associated with the given ID
     */
    public Warehouse getOrCreateWarehouse(String warehouseId) {
        return warehouses.computeIfAbsent(warehouseId, Warehouse::new);
    }

    /**
     * Retrieves all warehouses.
     * @return a collection of all warehouse instances
     */
    public Collection<Warehouse> getWarehouses() {
        return warehouses.values();
    }

    /**
     * Checks if a warehouse with the given ID exists.
     * @param warehouseId the ID of the warehouse to check
     * @return true if the warehouse exists, false otherwise
     */
    public boolean checkWarehouseExists(String warehouseId) {
        return warehouses.containsKey(warehouseId);
    }

    /**
     * Retrieves a warehouse by its ID.
     * @param warehouseId the ID of the warehouse to retrieve
     * @return the warehouse instance, or null if not found
     */
    public Warehouse getWarehouseById(String warehouseId) {
        return warehouses.get(warehouseId);
    }

    public List<Bay> getAllBays() {
        List<Bay> bays = new ArrayList<>();
        for (Warehouse warehouse : warehouses.values()) {
            bays.addAll(warehouse.getAllBays());
        }
        return bays;
    }

    public List<String> getListWarehouseIds() {
        return new ArrayList<>(warehouses.keySet());
    }
}