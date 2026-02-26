package dto;

/**
 * Data Transfer Object for Bay entities.
 */
public class BayDTO {
    private String bayId;
    private String aisleId;
    private String warehouseId;
    private int capacity;
    private int currentLoad;

    /**
     * Default constructor.
     */
    public BayDTO() {
    }

    /**
     * Constructs a BayDTO with the specified details.
     * @param bayId the bay ID
     * @param aisleId the aisle ID
     * @param warehouseId the warehouse ID
     * @param capacity the capacity
     * @param currentLoad the current load
     */
    public BayDTO(String bayId, String aisleId, String warehouseId, int capacity, int currentLoad) {
        this.bayId = bayId;
        this.aisleId = aisleId;
        this.warehouseId = warehouseId;
        this.capacity = capacity;
        this.currentLoad = currentLoad;
    }

    /**
     * Gets the bay ID.
     * @return the bay ID
     */
    public String getBayId() {
        return bayId;
    }

    /**
     * Gets the aisle ID.
     * @return the aisle ID
     */
    public String getAisleId() {

        return aisleId;
    }

    /**
     * Gets the warehouse ID.
     * @return the warehouse ID
     */
    public String getWarehouseId() {
        return warehouseId;
    }

    /**
     * Gets the capacity.
     * @return the capacity
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Gets the current load.
     * @return the current load
     */
    public int getCurrentLoad() {
        return currentLoad;
    }

}
