package repos;

import domain.*;
import dataLoader.*;

import java.util.*;

/**
 * {@code WMSRepository} is an initialized singleton that centralizes access
 * to the Warehouse Management System (WMS) domain, aggregating loaded data from CSV files.
 *
 * <p>On the first call to {@link #getInstance()}, a {@link DataLoader} is created and
 * {@link DataLoader#loadDataFromCSV()} is invoked to populate:</p>
 * <ul>
 *   <li>{@link Wagons}</li>
 *   <li>{@link Items}</li>
 *   <li>{@link Orders}</li>
 *   <li>{@link Returns}</li>
 *   <li>{@link Warehouses}</li>
 * </ul>
 */

public class WMSRepository {

    /** Singleton instance of the repository. */
    private static WMSRepository instance;

    /** All wagons loaded from the data source. */
    private Wagons wagons = null;

    /** Items/stock catalog loaded from the data source. */
    private Items items = null;

    /** Orders loaded from the data source. */
    private Orders orders = null;

    /** Returns loaded from the data source. */
    private Returns returns = null;

    /** Warehouses and related metadata loaded from the data source. */
    private Warehouses warehouses = null;

    /** Stations and related metadata loaded from the data source. */
    private Stations stations = null;

    private static boolean testMode = false;

    /** Map with warehouseId with its allocation list
     *
     */
    private Map<String, Map<String, Order>> allocations = new HashMap<>();

    /** Set of unique bay IDs for pick path sequencing (USEI04) */
    private List<Pair<Bay, Integer>> pickPathBays = new ArrayList<>();

    /**
     * Private constructor to enforce the singleton pattern.
     * <p>Creates a {@link DataLoader}, loads CSV data, and wires the aggregates.</p>
     */
    private WMSRepository() {
        if (!testMode) {
            loadData();
        }
    }
    /**
     * Enables test mode for the repository, preventing automatic data loading.
     */
    public static void enableTestMode() {
        testMode = true;
    }
    /**
     * Disables test mode for the repository, allowing automatic data loading.
     */
    public static void disableTestMode() {
        testMode = false;
    }
    /**
     * Loads data from CSV files using the DataLoader and populates the aggregates.
     */
    public void loadData(){
        DataLoader loader = new DataLoader();
        loader.loadDataFromCSV();
        this.wagons = loader.getWagons();
        this.items = loader.getItems();
        this.orders = loader.getOrders();
        this.returns = loader.getReturns();
        this.warehouses = loader.getWarehouses();
        this.stations = loader.getStations();

    }

    /**
     * Returns the initialized singleton instance.
     *
     * @return the unique {@code WMSRepository} instance
     */
    public static WMSRepository getInstance() {
        if (testMode) {
            instance = new WMSRepository();
            return instance;
        }
        if (instance == null) {
            instance = new WMSRepository();
        }
        return instance;

//        if (instance == null) {
//            instance = new WMSRepository();
//        }
//        return instance;
    }

    /** @return the wagons aggregate */
    public Wagons getWagons() {return wagons;}

    /** @return the items/stock aggregate */
    public Items getItems() {return items;}

    /** @return the orders aggregate */
    public Orders getOrders() {return orders;}

    /** @return the returns aggregate */
    public Returns getReturns() {return returns;}

    /** @return the warehouses aggregate */
    public Warehouses getWarehouses() {return warehouses;}

    /** @return the warehouses aggregate */
    public Warehouse getWarehouse(String warehouseId) {
        return warehouses.getWarehouseById(warehouseId);
    }

    /** @return the stations aggregate */
    public Stations getStations() {return stations;}

    /** Saves allocation outcome for other US utilization
     *
     * @param warehouseId - unique warehouse identifier
     * @param orders - orders state after allocation process
     */
    public void saveAllocations(String warehouseId, Orders orders) {
        this.allocations.put(warehouseId, orders.getOrders());
    }
    /** @return the allocations map */
    public Map<String, Map<String, Order>> getAllocations() {
        return allocations;
    }

    /**
     * Sets the wagons aggregate.
     * @param wagons the wagons to set
     */
    public void setWagons (Wagons wagons) {
        this.wagons = wagons;
    }

    /**
     * Sets the items aggregate.
     * @param items the items to set
     */
    public void setItems (Items items) {
        this.items = items;
    }

    /**
     * Sets the orders aggregate.
     * @param orders the orders to set
     */
    public void setOrders (Orders orders) {
        this.orders = orders;
    }

    /**
     * Sets the returns aggregate.
     * @param returns the returns to set
     */
    public void setReturns (Returns returns) {
        this.returns = returns;
    }

    /**
     * Sets the warehouses aggregate.
     * @param warehouses the warehouses to set
     */
    public void setWarehouses (Warehouses warehouses) {
        this.warehouses = warehouses;
    }

    /**
     * Removes the dispatch allocation for the given order ID from all warehouses.
     * @param orderId the order ID to remove
     */
    public void removeDispatchAllocation(String orderId) {
        for (var warehouseAllocations : allocations.values()) {
            if (warehouseAllocations.containsKey(orderId)) {
                warehouseAllocations.remove(orderId);
                break;
            }
        }

    }


    /**
     * Retrieves the map of Orders associated with a specific warehouse ID from the stored allocations.
     * This provides a direct way to access the allocation data for a single warehouse.
     *
     * @param warehouseId The unique identifier of the warehouse.
     * @return The Map<String, Order> for the specified warehouse, or null if the warehouseId is not found in the allocations.
     */
    public Map<String, Order> getOrdersMapForWarehouse(String warehouseId) {
        return allocations.get(warehouseId);
    }

    /**
     * Retrieves the unit weight (in kg) for a specific item SKU.
     * This method delegates the retrieval to the {@code Items} aggregate (Information Expert for catalog data).
     *
     * @param sku The Stock Keeping Unit to look up. Cannot be null or empty.
     * @return The unit weight (double) of the item.
     * @throws IllegalArgumentException if the SKU is null/empty or if the Item is not found.
     */
    public double getUnitWeight(String sku) {
        if (sku == null || sku.trim().isEmpty()) {
            throw new IllegalArgumentException("SKU cannot be null or empty.");
        }

        // Delegation: Access the Items aggregate using the existing getItems() method
        Item item = this.items.getItemBySKU(sku);

        if (item == null) {
            // Failure-mode for weight calculation: item not in catalog
            throw new IllegalArgumentException("Item not found in catalog for SKU: " + sku);
        }

        // Return the weight using the Item's getter
        return item.getUnitWeight();
    }

    /**
     * Sets the list of bays for pick path sequencing, preserving duplicates.
     * @param bays a list of bay IDs extracted from the picking plan
     */
    public void setPickPathBays(List<Pair<Bay, Integer>> bays) {
        this.pickPathBays = bays;
    }

    /**
     * Retrieves the list of bays for pick path sequencing, preserving duplicates.
     * @return a list of bay IDs
     */
    public List<Pair<Bay,Integer>> getPickPathBays() {
        return pickPathBays;
    }

    /**
     * Define o agregado de Estações manualmente.
     * Útil para injetar dados de teste (Mocks) sem carregar do CSV.
     * * @param stations o agregado de estações a ser definido
     */
    public void setStations(Stations stations) {
        this.stations = stations;
    }

    /**
     * Reinicia o Singleton.
     * NECESSÁRIO para testes unitários (@AfterEach), para garantir que
     * cada teste começa limpo.
     */
    public static void resetInstance() {
        instance = null;
    }

}
