package usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the AuditLogger class.
 * Verifies logging behavior for restocked, discarded, and partial return actions,
 * ensuring correct formatting, timestamping, and file persistence.
 */
class AuditLoggerTest {

    @TempDir
    Path tempDir;

    private AuditLogger auditLogger;
    private Path logFile;

    /**
     * Initializes a temporary log file and AuditLogger instance before each test.
     */
    @BeforeEach
    void setUp() throws IOException {
        logFile = tempDir.resolve("test_audit.txt");
        auditLogger = new AuditLogger(logFile.toString());
    }

    /**
     * Verifies that logging a restocked item creates the log file.
     */
    @Test
    void testLogRestockedCreatesFile() throws IOException {
        auditLogger.logRestocked("RET001", "SKU001", 10);
        assertTrue(Files.exists(logFile));
    }

    /**
     * Checks that the restocked log entry contains the correct format and fields.
     */
    @Test
    void testLogRestockedFormat() throws IOException {
        auditLogger.logRestocked("RET001", "SKU001", 10);
        List<String> lines = Files.readAllLines(logFile);
        assertEquals(1, lines.size());

        String line = lines.get(0);
        assertTrue(line.contains("returnId=RET001"));
        assertTrue(line.contains("sku=SKU001"));
        assertTrue(line.contains("action=Restocked"));
        assertTrue(line.contains("qty=10"));
    }

    /**
     * Checks that the discarded log entry omits the quantity field and includes correct metadata.
     */
    @Test
    void testLogDiscardedFormat() throws IOException {
        auditLogger.logDiscarded("RET002", "SKU002");
        List<String> lines = Files.readAllLines(logFile);
        String line = lines.get(0);

        assertTrue(line.contains("returnId=RET002"));
        assertTrue(line.contains("sku=SKU002"));
        assertTrue(line.contains("action=Discarded"));
        assertFalse(line.contains("qty=")); // Discarded não tem qty
    }

    /**
     * Validates that a partial log entry includes both restocked and discarded quantities.
     */
    @Test
    void testLogPartialFormat() throws IOException {
        auditLogger.logPartial("RET003", "SKU003", 7, 3);
        List<String> lines = Files.readAllLines(logFile);
        String line = lines.get(0);

        assertTrue(line.contains("returnId=RET003"));
        assertTrue(line.contains("sku=SKU003"));
        assertTrue(line.contains("action=Partial"));
        assertTrue(line.contains("qtyRestocked=7"));
        assertTrue(line.contains("qtyDiscarded=3"));
    }

    /**
     * Ensures that multiple log entries are appended correctly to the same file.
     */
    @Test
    void testMultipleLogsAppend() throws IOException {
        auditLogger.logRestocked("RET001", "SKU001", 10);
        auditLogger.logDiscarded("RET002", "SKU002");
        auditLogger.logPartial("RET003", "SKU003", 5, 5);

        List<String> lines = Files.readAllLines(logFile);
        assertEquals(3, lines.size());
    }

    /**
     * Verifies that each log entry starts with a timestamp in the expected format.
     */
    @Test
    void testTimestampFormat() throws IOException {
        auditLogger.logRestocked("RET001", "SKU001", 10);
        List<String> lines = Files.readAllLines(logFile);
        String line = lines.get(0);

        // Timestamp format: yyyy-MM-dd HH:mm:ss
        assertTrue(line.matches("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2} \\|.*"));
    }

    /**
     * Confirms that multiple AuditLogger instances writing to the same file preserve previous entries.
     */
    @Test
    void testAppendMode() throws IOException {
        auditLogger.logRestocked("RET001", "SKU001", 10);

        AuditLogger auditLogger2 = new AuditLogger(logFile.toString());
        auditLogger2.logRestocked("RET002", "SKU002", 5);

        List<String> lines = Files.readAllLines(logFile);
        assertEquals(2, lines.size());
    }
}