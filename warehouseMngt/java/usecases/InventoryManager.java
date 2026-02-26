package usecases;

import domain.Box;
import domain.Bay;
import domain.Warehouse;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * InventoryManager is responsible for coordinating inventory operations within a warehouse.
 * It provides functionality to restock returned items into available bays using a first-fit strategy.
 */
public class InventoryManager {

    /** Reference to the warehouse where inventory is managed. */
    private final Warehouse warehouse;

    /**
     * Constructs an InventoryManager for the specified warehouse.
     *
     * @param warehouse the warehouse instance to manage
     */
    public InventoryManager(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    /**
     * Attempts to restock a returned item into the first available bay with capacity.
     * If successful, the box is registered and stored; otherwise, no action is taken.
     *
     * @param returnId the identifier of the return
     * @param sku the SKU of the returned item
     * @param qty the quantity to restock
     * @param receivedAt the timestamp when the return was received
     * @param expiryDate optional expiry date of the item
     * @return the quantity successfully restocked (either full or zero)
     */
    public int restockReturn(String returnId, String sku, int qty, LocalDateTime receivedAt, Optional<LocalDate> expiryDate) {
        String boxId = "RET-" + returnId;

        List<Bay> bays = warehouse.getAllBays();
        for (Bay bay : bays) {
            if (bay.hasCapacity()) {
                Box b = new Box(boxId, sku, qty, expiryDate, receivedAt);
                bay.addBox(b);
                warehouse.registerBoxId(boxId);
                return qty;
            }
        }

        return 0;
    }
}
