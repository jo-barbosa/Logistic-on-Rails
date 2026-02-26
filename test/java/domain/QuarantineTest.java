package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Quarantine class.
 * Validates quarantine behavior including initialization, item addition, LIFO ordering, and size management.
 */
class QuarantineTest {

    private Quarantine quarantine;

    /**
     * Initializes a new Quarantine instance before each test.
     */
    @BeforeEach
    void setUp() {
        quarantine = new Quarantine();
    }

    /**
     * Verifies that a newly created quarantine is empty.
     */
    @Test
    void testNewQuarantineIsEmpty() {
        assertTrue(quarantine.isEmpty());
        assertEquals(0, quarantine.size());
    }

    /**
     * Verifies that multiple returns can be added to quarantine and size reflects the additions.
     */
    @Test
    void testAddReturnsToQuarantine() {
        List<Return> returns = createTestReturns();

        quarantine.addAllToQuarantine(returns);

        assertEquals(3, quarantine.size());
        assertFalse(quarantine.isEmpty());
    }

    /**
     * Verifies that items are retrieved from quarantine in LIFO (Last-In, First-Out) order.
     */
    @Test
    void testLIFOOrder() {
        List<Return> returns = new ArrayList<>();
        returns.add(createReturn("RET003", LocalDateTime.of(2025, 9, 27, 10, 0))); // Most recent
        returns.add(createReturn("RET002", LocalDateTime.of(2025, 9, 20, 10, 0)));
        returns.add(createReturn("RET001", LocalDateTime.of(2025, 9, 13, 10, 0))); // Oldest

        quarantine.addAllToQuarantine(returns);

        Return first = quarantine.getNextForInspection();
        assertEquals("RET003", first.getReturnId());

        Return second = quarantine.getNextForInspection();
        assertEquals("RET002", second.getReturnId());

        Return third = quarantine.getNextForInspection();
        assertEquals("RET001", third.getReturnId());

        assertTrue(quarantine.isEmpty());
    }

    /**
     * Verifies that retrieving from an empty quarantine returns null.
     */
    @Test
    void testGetNextFromEmptyQuarantineReturnsNull() {
        Return r = quarantine.getNextForInspection();
        assertNull(r);
    }

    /**
     * Verifies that the quarantine size decreases after an item is removed.
     */
    @Test
    void testSizeDecreasesAfterRemoval() {
        quarantine.addAllToQuarantine(createTestReturns());
        assertEquals(3, quarantine.size());

        quarantine.getNextForInspection();

        assertEquals(2, quarantine.size());
    }

    /**
     * Helper method to generate a list of sample Return objects.
     */
    private List<Return> createTestReturns() {
        List<Return> returns = new ArrayList<>();
        returns.add(createReturn("RET001", LocalDateTime.now()));
        returns.add(createReturn("RET002", LocalDateTime.now()));
        returns.add(createReturn("RET003", LocalDateTime.now()));
        return returns;
    }

    /**
     * Helper method to create a single Return object with a given ID and timestamp.
     */
    private Return createReturn(String id, LocalDateTime timestamp) {
        return new Return(id, "SKU001", 10, "customer-remorse", timestamp, Optional.empty());
    }
}