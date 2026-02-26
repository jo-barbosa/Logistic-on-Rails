package usecases;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * AuditLogger is responsible for recording inventory-related actions to a log file.
 * It supports logging of restocked, discarded, and partially processed returns,
 * each entry timestamped and formatted for traceability.
 */
public class AuditLogger {

    /** Path to the audit log file. */
    private final String path;

    /** Formatter for timestamps in the log entries. */
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Constructs an AuditLogger with the specified file path.
     *
     * @param path the path to the audit log file
     */
    public AuditLogger(String path) {
        this.path = path;
    }

    /**
     * Logs a restocked return to the audit file.
     *
     * @param returnId the identifier of the return
     * @param sku the SKU of the returned item
     * @param qty the quantity restocked
     */
    public void logRestocked(String returnId, String sku, int qty) {
        String ts = LocalDateTime.now().format(fmt);
        String line = String.format("%s | returnId=%s | sku=%s | action=Restocked | qty=%d", ts, returnId, sku, qty);
        append(line);
    }

    /**
     * Logs a discarded return to the audit file.
     *
     * @param returnId the identifier of the return
     * @param sku the SKU of the discarded item
     */
    public void logDiscarded(String returnId, String sku) {
        String ts = LocalDateTime.now().format(fmt);
        String line = String.format("%s | returnId=%s | sku=%s | action=Discarded", ts, returnId, sku);
        append(line);
    }

    /**
     * Logs a partially processed return to the audit file,
     * indicating both restocked and discarded quantities.
     *
     * @param returnId the identifier of the return
     * @param sku the SKU of the item
     * @param qtyRestocked the quantity restocked
     * @param qtyDiscarded the quantity discarded
     */
    public void logPartial(String returnId, String sku, int qtyRestocked, int qtyDiscarded) {
        String ts = LocalDateTime.now().format(fmt);
        String line = String.format("%s | returnId=%s | sku=%s | action=Partial | qtyRestocked=%d | qtyDiscarded=%d",
                ts, returnId, sku, qtyRestocked, qtyDiscarded);
        append(line);
    }

    /**
     * Appends a formatted log entry to the audit file.
     * This method is synchronized to ensure thread-safe writes.
     *
     * @param line the formatted log entry to write
     */
    private synchronized void append(String line) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path, true))) {
            bw.write(line);
            bw.newLine();
        } catch (IOException e) {
            throw new RuntimeException("Failed to write audit log", e);
        }
    }
}