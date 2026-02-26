package domain;

import java.util.*;

/**
 * Represents a bay in a warehouse that can store boxes.
 * A bay is identified by warehouse ID, aisle ID, and bay ID.
 */
public class Bay {
    private String warehouseId;
    private String aisleId;
    private String bayId;
    private int capacityBoxes;
    private Set<Box> boxes = new HashSet<>();

    /**
     * Constructs a new Bay with the specified parameters.
     * This constructor provides full initialization for backward compatibility.
     *
     * @param warehouseId the warehouse identifier
     * @param aisleId the aisle identifier within the warehouse
     * @param bayId the bay identifier within the aisle
     * @param capacityBoxes the maximum number of boxes this bay can hold
     */
    public Bay(String warehouseId, String aisleId, String bayId, int capacityBoxes) {
        if (warehouseId == null || warehouseId.trim().isEmpty()) {
            throw new IllegalArgumentException("warehouseId cannot be null or empty");
        }
        if (aisleId == null || aisleId.trim().isEmpty()) {
            throw new IllegalArgumentException("aisleId cannot be null or empty");
        }
        if (bayId == null || bayId.trim().isEmpty()) {
            throw new IllegalArgumentException("bayId cannot be null or empty");
        }
        if (capacityBoxes <= 0) {
            throw new IllegalArgumentException("capacityBoxes must be greater than zero");
        }

        this.warehouseId = warehouseId;
        this.aisleId = aisleId;
        this.bayId = bayId;
        this.capacityBoxes = capacityBoxes;
    }

    /**
     * Gets the bay ID.
     *
     * @return the bay identifier
     */
    public String getBayId() {
        return bayId;
    }

    /**
     * Gets the capacity of boxes this bay can hold.
     *
     * @return the maximum number of boxes
     */
    public int getCapacityBoxes() {
        return capacityBoxes;
    }

    /**
     * Gets the warehouse ID.
     *
     * @return the warehouse identifier
     */
    public String getWarehouseId() {
        return warehouseId;
    }

    /**
     * Gets the aisle ID.
     *
     * @return the aisle identifier
     */
    public String getAisleId() {
        return aisleId;
    }

    /**
     * Adds a box to the bay, maintaining FEFO order for perishable items.
     * Updates the box's location information.
     *
     * @param box the box to add to the bay
     * @throws IllegalArgumentException if the bay is at capacity or box is null
     */
    public void addBox(Box box) {
        if (box == null) {
            throw new IllegalArgumentException("Box cannot be null");
        }
        if (boxes.size() >= capacityBoxes) {
            throw new IllegalArgumentException("Bay is at max capacity");
        }
        // Update the box location
        box.setWarehouseId(this.warehouseId);
        box.setAisleId(this.aisleId);
        box.setBayId(this.bayId);
        boxes.add(box);
    }

    /**
     * Removes a box from the bay.
     *
     * @param box the box to remove
     * @return true if the box was removed, false if it wasn't in this bay
     */
    public boolean removeBox(Box box) {
        return boxes.remove(box);
    }

    /**
     * Gets the current number of boxes in the bay.
     *
     * @return the number of boxes
     */
    public int getBoxCount() {
        return boxes.size();
    }

    /**
     * Checks if the bay has capacity for more boxes.
     *
     * @return true if the bay can hold more boxes
     */
    public boolean hasCapacity() {
        return boxes.size() < capacityBoxes;
    }

    /**
     * Gets an unmodifiable list of all boxes in the bay.
     *
     * @return list of boxes in FEFO order
     */
    public Set<Box> getBoxes() {
        return Collections.unmodifiableSet(boxes);
    }

    /**
     * Relocates a box from this bay to another bay.
     * Updates the box's location information and removes it from the current bay.
     *
     * @param box the box to relocate
     * @param fromBay the target bay to which the box will be relocated
     * @throws IllegalArgumentException if the target bay is at capacity
     */
    public void relocateBox(Box box, Bay fromBay) {
        if (boxes.size() >= capacityBoxes) {
            throw new IllegalArgumentException("Bay is at capacity");
        }
        // Update location
        box.setWarehouseId(this.warehouseId);
        box.setAisleId(this.aisleId);
        box.setBayId(this.bayId);
        boxes.add(box);
        fromBay.removeBox(box);

    }

    @Override
    public int hashCode() {
        return Objects.hash(warehouseId, aisleId, bayId);
    }
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Bay other = (Bay) obj;
        return Objects.equals(warehouseId, other.warehouseId) &&
               Objects.equals(aisleId, other.aisleId) &&
               Objects.equals(bayId, other.bayId);
    }

    @Override
    public String toString() {
        return "Bay{" +
                "warehouseId='" + warehouseId + '\'' +
                ", aisleId='" + aisleId + '\'' +
                ", bayId='" + bayId + '\'' +
                ", capacityBoxes=" + capacityBoxes +
                ", currentBoxCount=" + boxes.size() +
                '}';
    }

    public Box getBoxById(String boxId) {
        for (Box box : boxes) {
            if (box.getBoxId().equals(boxId)) {
                return box;
            }
        }
        return null; // Box not found
    }


}
