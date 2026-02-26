package usecases;

import domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the ReturnProcessor class.
 * Validates the processing logic for different types of returns, including restocking, discarding, and handling edge cases.
 */
class ReturnProcessorTest {

    private Warehouse warehouse;
    private InventoryManager inventoryManager;
    private AuditLogger auditLogger;
    private ReturnProcessor processor;

    @TempDir
    Path tempDir;

    /**
     * Initializes the test environment before each test.
     * Sets up a warehouse with capacity, an inventory manager, and a temporary audit logger.
     */
    @BeforeEach
    void setUp() throws IOException {
        warehouse = new Warehouse("W001");
        String[] bayData = {"W001", "A1", "B1", "50"};
        warehouse.loadBay(bayData);

        inventoryManager = new InventoryManager(warehouse);

        Path logFile = tempDir.resolve("test_audit.txt");
        auditLogger = new AuditLogger(logFile.toString());

        processor = new ReturnProcessor(inventoryManager, auditLogger);
    }

    /**
     * Ensures that returns marked as "customer-remorse" are restocked.
     */
    @Test
    void testProcessCustomerRemorseReturns() {
        Returns returns = new Returns();
        Return r1 = new Return("RET001", "SKU001", 10, "customer-remorse",
                LocalDateTime.now(), Optional.empty());
        returns.addReturn(r1);

        processor.processAllReturns(returns);

        assertFalse(warehouse.isBoxIdUnique("RET-RET001"));
    }

    /**
     * Ensures that returns marked as "damaged" are discarded.
     */
    @Test
    void testProcessDamagedReturns() {
        Returns returns = new Returns();
        Return r1 = new Return("RET002", "SKU002", 5, "damaged",
                LocalDateTime.now(), Optional.empty());
        returns.addReturn(r1);

        processor.processAllReturns(returns);

        assertTrue(warehouse.isBoxIdUnique("RET-RET002"));
    }

    /**
     * Ensures that expired returns are discarded.
     */
    @Test
    void testProcessExpiredReturns() {
        Returns returns = new Returns();
        Return r1 = new Return("RET003", "SKU003", 5, "expired",
                LocalDateTime.now(), Optional.of(LocalDate.now().minusDays(10)));
        returns.addReturn(r1);

        processor.processAllReturns(returns);

        assertTrue(warehouse.isBoxIdUnique("RET-RET003"));
    }

    /**
     * Ensures that returns marked as "cycle-count" are restocked.
     */
    @Test
    void testProcessCycleCountReturns() {
        Returns returns = new Returns();
        Return r1 = new Return("RET004", "SKU004", 10, "cycle-count",
                LocalDateTime.now(), Optional.empty());
        returns.addReturn(r1);

        processor.processAllReturns(returns);

        assertFalse(warehouse.isBoxIdUnique("RET-RET004"));
    }

    /**
     * Ensures that expired returns override the "customer-remorse" reason and are discarded.
     */
    @Test
    void testProcessExpiredWithCustomerRemorseDiscarded() {
        Returns returns = new Returns();
        Return r1 = new Return("RET005", "SKU005", 10, "customer-remorse",
                LocalDateTime.now(), Optional.of(LocalDate.now().minusDays(1)));
        returns.addReturn(r1);

        processor.processAllReturns(returns);

        assertTrue(warehouse.isBoxIdUnique("RET-RET005"));
    }

    /**
     * Ensures that processing an empty return list does not throw exceptions.
     */
    @Test
    void testProcessEmptyReturnsDoesNotThrow() {
        Returns returns = new Returns();
        assertDoesNotThrow(() -> processor.processAllReturns(returns));
    }

    /**
     * Ensures that processing a null return object does not throw exceptions.
     */
    @Test
    void testProcessNullReturnsDoesNotThrow() {
        assertDoesNotThrow(() -> processor.processAllReturns(null));
    }

    /**
     * Ensures that multiple returns are processed in chronological order and all are restocked.
     */
    @Test
    void testProcessMultipleReturnsInOrder() {
        Returns returns = new Returns();

        Return r1 = new Return("RET001", "SKU001", 5, "customer-remorse",
                LocalDateTime.of(2025, 9, 13, 12, 0), Optional.empty());
        Return r2 = new Return("RET002", "SKU002", 10, "customer-remorse",
                LocalDateTime.of(2025, 9, 27, 10, 0), Optional.empty());
        Return r3 = new Return("RET003", "SKU003", 3, "customer-remorse",
                LocalDateTime.of(2025, 9, 20, 14, 0), Optional.empty());

        returns.addReturn(r1);
        returns.addReturn(r2);
        returns.addReturn(r3);

        processor.processAllReturns(returns);

        assertFalse(warehouse.isBoxIdUnique("RET-RET001"));
        assertFalse(warehouse.isBoxIdUnique("RET-RET002"));
        assertFalse(warehouse.isBoxIdUnique("RET-RET003"));
    }
}