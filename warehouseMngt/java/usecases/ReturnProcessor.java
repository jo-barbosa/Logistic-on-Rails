package usecases;

import domain.Quarantine;
import domain.Return;
import domain.Returns;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * ReturnProcessor handles the inspection and classification of returned items.
 * It coordinates quarantine intake, restocking decisions, and audit logging based on return metadata.
 * This class encapsulates the use case logic for processing returns in a warehouse context.
 */
public class ReturnProcessor {

    /** Inventory manager responsible for restocking operations. */
    private final InventoryManager inventoryManager;

    /** Audit logger used to record restocking and discard actions. */
    private final AuditLogger auditLogger;

    /** Internal quarantine queue for staged inspection of returns. */
    private final Quarantine quarantine;

    /**
     * Constructs a ReturnProcessor with the required dependencies.
     *
     * @param inventoryManager the inventory manager to handle restocking
     * @param auditLogger the audit logger to record actions
     */
    public ReturnProcessor(InventoryManager inventoryManager, AuditLogger auditLogger) {
        this.inventoryManager = inventoryManager;
        this.auditLogger = auditLogger;
        this.quarantine = new Quarantine();
    }

    /**
     * Processes all returns provided in the Returns object.
     * Returns are sorted, quarantined, and inspected recursively.
     *
     * @param returns the collection of returns to process
     */
    public void processAllReturns(Returns returns) {
        if (returns == null || returns.getReturns().isEmpty()) {
            System.out.println("No returns to process.");
            return;
        }

        System.out.println("\n=== Returns & Quarantine Processing ===\n");

        // Sort returns by timestamp descending, then returnId ascending
        List<Return> sortedReturns = new ArrayList<>(returns.getReturns());
        sortedReturns.sort(Comparator
                .comparing(Return::getTimeStamp).reversed()
                .thenComparing(Return::getReturnId));

        // Add sorted returns to quarantine
        quarantine.addAllToQuarantine(sortedReturns);

        System.out.printf("Processing %d returns...\n\n", quarantine.size());

        // Begin recursive inspection
        inspectQuarantineRecursive();

        System.out.println("\n=== Processing Complete ===\n");
    }

    /**
     * Recursively inspects and processes each return in quarantine.
     * Terminates when quarantine is empty.
     */
    private void inspectQuarantineRecursive() {
        if (quarantine.isEmpty()) {
            return;
        }

        Return currentReturn = quarantine.getNextForInspection();
        processReturn(currentReturn);

        inspectQuarantineRecursive();
    }

    /**
     * Processes a single return item based on its reason and expiry status.
     * Determines whether to restock, partially restock, or discard the item.
     * Logs the outcome via the audit logger.
     *
     * @param returnItem the return to inspect and process
     */
    private void processReturn(Return returnItem) {
        String returnId = returnItem.getReturnId();
        String sku = returnItem.getSKU();
        int qty = returnItem.getQuantity();
        String reason = returnItem.getReason();

        System.out.printf("Inspecting: returnId=%s | sku=%s | qty=%d | reason=%s\n",
                returnId, sku, qty, reason);

        try {
            if (shouldRestock(reason)) {
                // Check expiry date if present
                if (returnItem.getExpiryDate().isPresent()) {
                    LocalDate expiryDate = returnItem.getExpiryDate().get();
                    LocalDate today = LocalDate.now();

                    if (expiryDate.isBefore(today)) {
                        auditLogger.logDiscarded(returnId, sku);
                        System.out.printf("Discarded: reason=expired\n");
                        return;
                    }
                }

                // Attempt restocking
                int qtyRestocked = inventoryManager.restockReturn(returnId, sku, qty,
                        LocalDateTime.now(), returnItem.getExpiryDate());

                if (qtyRestocked == qty) {
                    auditLogger.logRestocked(returnId, sku, qty);
                    System.out.printf("Restocked: boxId=RET-%s\n", returnId);
                } else if (qtyRestocked > 0) {
                    int qtyDiscarded = qty - qtyRestocked;
                    auditLogger.logPartial(returnId, sku, qtyRestocked, qtyDiscarded);
                    System.out.printf("Partially restocked: %d units, discarded: %d units\n", qtyRestocked, qtyDiscarded);
                } else {
                    auditLogger.logDiscarded(returnId, sku);
                    System.out.printf("Discarded: reason=no capacity\n");
                }
            } else {
                auditLogger.logDiscarded(returnId, sku);
                System.out.printf("Discarded: reason=%s\n", reason);
            }
        } catch (Exception e) {
            System.err.printf("  ERROR: %s\n", e.getMessage());
            auditLogger.logDiscarded(returnId, sku);
            System.out.printf("Discarded: validation failed\n");
        }
    }

    /**
     * Determines whether a return is eligible for restocking based on its reason.
     * Accepts reasons containing "remorse" or "cycle".
     *
     * @param reason the reason string to evaluate
     * @return true if restocking is allowed; false otherwise
     */
    private boolean shouldRestock(String reason) {
        if (reason == null) return false;

        String r = reason.trim().toLowerCase();
        return r.contains("remorse") || r.contains("cycle");
    }
}