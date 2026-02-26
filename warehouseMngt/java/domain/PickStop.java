package domain;

/**
 * A merged stop for a specific warehouse location with summed quantity.
 *
 * <p>Represents a pick stop identified by warehouse id, aisle and bay with the total quantity
 * to pick.
 *
 * @param warehouseId the identifier of the warehouse
 * @param aisle the aisle number within the warehouse
 * @param bay the bay number within the aisle
 * @param totalQty the summed quantity for this stop
 */
public record PickStop(String warehouseId, int aisle, int bay, int totalQty) {
    /**
     * Returns the coordinate (aisle, bay) for this pick stop.
     *
     * @return a {@link Coordinate} representing the aisle and bay of this stop
     */
    public Coordinate coord() {
        return new Coordinate(aisle, bay); }
}