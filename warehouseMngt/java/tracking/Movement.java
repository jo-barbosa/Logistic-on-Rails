package tracking;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a movement of a box within the warehouse management system.
 * Each movement includes details such as type, box ID, SKU, locations, timestamp, and warehouse ID.
 */
public class Movement {
    /** Unique identifier for the movement. */
    private final String movementId;
    /** The type of movement. */
    private final MovementRegistry.MovementType type;
    /** The ID of the box being moved. */
    private final String boxId;
    /** The SKU of the box. */
    private final String sku;
    /** The source location of the movement (e.g., wagons, bay). */
    private final String sourceLocation;
    /** The destination location of the movement. */
    private final String destinationLocation;
    /** The timestamp when the movement was recorded. */
    private final LocalDateTime timestamp;
    /** The ID of the warehouse where the movement occurred. */
    private final String warehouseId;

    /**
     * Constructs a new Movement with the specified details.
     * @param movementId the unique ID of the movement
     * @param type the type of movement
     * @param boxId the ID of the box
     * @param sku the SKU of the box
     * @param sourceLocation the source location
     * @param destinationLocation the destination location
     * @param warehouseId the warehouse ID
     */
    public Movement(String movementId, MovementRegistry.MovementType type, String boxId, String sku,
                    String sourceLocation, String destinationLocation, String warehouseId) {
        this.movementId = movementId;
        this.type = type;
        this.boxId = boxId;
        this.sku = sku;
        this.sourceLocation = sourceLocation;
        this.destinationLocation = destinationLocation;
        this.timestamp = LocalDateTime.now();
        this.warehouseId = warehouseId;
    }

    /**
     * Gets the movement ID.
     * @return the movement ID
     */
    public String getMovementId() { return movementId; }
    /**
     * Gets the movement type.
     * @return the movement type
     */
    public MovementRegistry.MovementType getType() { return type; }
    /**
     * Gets the box ID.
     * @return the box ID
     */
    public String getBoxId() { return boxId; }
    /**
     * Gets the SKU.
     * @return the SKU
     */
    public String getSku() { return sku; }
    /**
     * Gets the source location.
     * @return the source location
     */
    public String getSourceLocation() { return sourceLocation; }
    /**
     * Gets the destination location.
     * @return the destination location
     */
    public String getDestinationLocation() { return destinationLocation; }
    /**
     * Gets the timestamp of the movement.
     * @return the timestamp
     */
    public LocalDateTime getTimestamp() { return timestamp; }
    /**
     * Gets the warehouse ID.
     * @return the warehouse ID
     */
    public String getWarehouseId() { return warehouseId; }

    /**
     * Returns a string representation of the movement.
     * @return a formatted string with movement details
     */
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format("[%s] %s - Box %s (SKU: %s) moved from %s to %s%s\n",
                timestamp.format(formatter), type, boxId, sku, sourceLocation, destinationLocation, warehouseId);
    }
}