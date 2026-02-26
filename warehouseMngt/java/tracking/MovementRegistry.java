package tracking;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Singleton registry for tracking movements of boxes within the warehouse management system.
 * This class records and retrieves various types of movements such as unload, relocation, transfer, and dispatch.
 */
public class MovementRegistry {
    /**
     * Enum representing the types of movements that can be recorded.
     */
    public enum MovementType {
        UNLOAD,
        RELOCATION,
        TRANSFER,
        DISPATCH
    }

    /** The singleton instance of the MovementRegistry. */
    private static MovementRegistry instance;

    /** List of all recorded movements. */
    private final List<Movement> movements;

    /** Counter for generating unique movement IDs. */
    private int nextMovementId;

    /**
     * Private constructor to enforce the singleton pattern.
     */
    private MovementRegistry() {
        this.movements = new ArrayList<>();
        this.nextMovementId = 1;
    }

    /**
     * Gets the singleton instance of the MovementRegistry.
     *
     * @return the singleton instance
     */
    public static MovementRegistry getInstance() {
        if (instance == null) {
            instance = new MovementRegistry();
        }
        return instance;
    }

    /**
     * Records a new movement in the registry.
     *
     * @param type the type of movement
     * @param boxId the ID of the box being moved
     * @param sku the SKU of the box
     * @param sourceLocation the source location of the movement
     * @param destinationLocation the destination location of the movement
     * @param warehouseId the ID of the warehouse where the movement occurred
     */
    public void recordMovement(MovementType type, String boxId, String sku,
                               String sourceLocation, String destinationLocation,
                               String warehouseId) {
        String movementId = String.format("MOV%05d", nextMovementId++);
        Movement movement = new Movement(movementId, type, boxId, sku,
                sourceLocation, destinationLocation, warehouseId);
        movements.add(movement);
        System.out.println("Recorded movement:    " + movement);
    }

    /**
     * Gets all recorded movements.
     *
     * @return a list of all movements
     */
    public List<Movement> getAllMovements() {
        return new ArrayList<>(movements);
    }

    /**
     * Gets all movements for a specific box.
     *
     * @param boxId the ID of the box
     * @return a list of movements for the specified box
     */
    public List<Movement> getMovementsByBox(String boxId) {
        return movements.stream()
                .filter(m -> m.getBoxId().equals(boxId))
                .collect(Collectors.toList());
    }

    /**
     * Gets all movements for a specific SKU.
     *
     * @param sku the SKU of the box
     * @return a list of movements for the specified SKU
     */
    public List<Movement> getMovementsBySku(String sku) {
        return movements.stream()
                .filter(m -> m.getSku().equals(sku))
                .collect(Collectors.toList());
    }

    /**
     * Gets all movements of a specific type.
     *
     * @param type the type of movement
     * @return a list of movements of the specified type
     */
    public List<Movement> getMovementsByType(MovementType type) {
        return movements.stream()
                .filter(m -> m.getType() == type)
                .collect(Collectors.toList());
    }
}