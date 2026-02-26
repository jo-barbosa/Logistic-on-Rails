package dto;

public class WarehouseDTO {
    private final String warehouseId;

    public WarehouseDTO(String warehouseId) {
        if (warehouseId == null || warehouseId.isBlank()) {
            throw new IllegalArgumentException("warehouseId is required");
        }
        this.warehouseId = warehouseId;
    }
    public String getWarehouseId() {
        return warehouseId;
    }

    @Override public String toString() {
        return warehouseId;
    }
}
