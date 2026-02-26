package domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Represents a wagon containing items with specific quantities and dates.
 * A wagon is identified by its wagonId and contains a box with a specific SKU,
 * quantity, and optional expiry date.
 */
public class Wagon {
    private final String wagonId;
    private final List<Box> boxes;


    /**
     * Constructs a new Wagon with the specified parameters.
     *
     * @param wagonId      the unique identifier for the wagon
     * @throws IllegalArgumentException if any required parameter is null, empty, or invalid
     */
    public Wagon(String wagonId) {

        if (wagonId == null || wagonId.trim().isEmpty()) {
            throw new IllegalArgumentException("Wagon ID cannot be null or empty");
        }

        this.wagonId = wagonId.trim();
        this.boxes = new ArrayList<>();

    }

    /**
     * Returns the wagon identifier.
     *
     * @return the wagon ID
     */
    public String getWagonId() {
        return wagonId;
    }

    /**
     * Adds a box to the wagon.
     *
     * @param box the box to add
     * @throws IllegalArgumentException if the box is null
     */
    public boolean addBox(Box box) {
        if (box == null) {
            throw new IllegalArgumentException("Box cannot be null");
        }
        return boxes.add(box);
    }
    /**
     * Returns an unmodifiable set of boxes in the wagon.
     *
     * @return an unmodifiable set of boxes
     */
    public List<Box> getBoxes() {
        return List.copyOf(boxes);
    }

    public boolean removeUnloadedBox(Box box) {
        return boxes.remove(box);
    }

    /**
     * Checks if this wagon is equal to another object.
     * Two wagons are considered equal if they have the same wagonId.
     *
     * @param obj the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Wagon wagon = (Wagon) obj;
        return Objects.equals(wagonId, wagon.wagonId);
    }

    /**
     * Returns the hash code for this wagon based on its wagonId.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(wagonId);
    }

    /**
     * Returns a string representation of the wagon.
     *
     * @return a string containing all wagon details
     */
    @Override
    public String toString() {
        return "Wagon{" +
                "wagonId='" + wagonId + '\'' +
                ", boxes=" + boxes +
                '}';
    }

    public boolean isEmpty() {
        return boxes.isEmpty();
    }
}
