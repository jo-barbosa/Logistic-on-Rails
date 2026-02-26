package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Return class.
 * Tests return functionality including creation, validation, and attribute access.
 */
public class ReturnTest {

    private Return returnItem;
    private LocalDateTime timeStamp;
    private Optional<LocalDate> expiryDate;

    @BeforeEach
    void setUp() {
        timeStamp = LocalDateTime.of(2025, 10, 8, 14, 30);
        expiryDate = Optional.of(LocalDate.of(2025, 12, 31));
        returnItem = new Return("RET001", "SKU123", 5, "Damaged", timeStamp, expiryDate);
    }

    /**
     * Test return creation with valid parameters.
     */
    @Test
    void testReturnCreation() {
        assertEquals("RET001", returnItem.getReturnId());
        assertEquals("SKU123", returnItem.getSKU());
        assertEquals(5, returnItem.getQuantity());
        assertEquals("Damaged", returnItem.getReason());
        assertEquals(timeStamp, returnItem.getTimeStamp());
        assertEquals(expiryDate, returnItem.getExpiryDate());
        assertTrue(returnItem.getExpiryDate().isPresent());
        assertEquals(LocalDate.of(2025, 12, 31), returnItem.getExpiryDate().get());
    }

    /**
     * Test return creation with different reasons.
     */
    @Test
    void testReturnCreationWithDifferentReasons() {
        Return expiredReturn = new Return("RET002", "SKU456", 3, "Expired", timeStamp, expiryDate);
        Return defectiveReturn = new Return("RET003", "SKU789", 10, "Defective", timeStamp, expiryDate);

        assertEquals("Expired", expiredReturn.getReason());
        assertEquals("Defective", defectiveReturn.getReason());
    }

    /**
     * Test return creation without expiry date.
     */
    @Test
    void testReturnCreationWithoutExpiryDate() {
        Return nonPerishableReturn = new Return("RET004", "SKU999", 7, "Customer Request", timeStamp, Optional.empty());
        assertEquals("Customer Request", nonPerishableReturn.getReason());
        assertTrue(nonPerishableReturn.getExpiryDate().isEmpty());
    }

    /**
     * Test return creation with null return ID throws exception.
     */
    @Test
    void testReturnWithNullReturnId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Return(null, "SKU123", 5, "Damaged", timeStamp, expiryDate);
        });
    }

    /**
     * Test return creation with empty return ID throws exception.
     */
    @Test
    void testReturnWithEmptyReturnId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Return("", "SKU123", 5, "Damaged", timeStamp, expiryDate);
        });
    }

    /**
     * Test return creation with whitespace return ID throws exception.
     */
    @Test
    void testReturnWithWhitespaceReturnId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Return("   ", "SKU123", 5, "Damaged", timeStamp, expiryDate);
        });
    }

    /**
     * Test return creation with null SKU throws exception.
     */
    @Test
    void testReturnWithNullSKU() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Return("RET005", null, 5, "Damaged", timeStamp, expiryDate);
        });
    }

    /**
     * Test return creation with empty SKU throws exception.
     */
    @Test
    void testReturnWithEmptySKU() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Return("RET006", "", 5, "Damaged", timeStamp, expiryDate);
        });
    }

    /**
     * Test return creation with whitespace SKU throws exception.
     */
    @Test
    void testReturnWithWhitespaceSKU() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Return("RET007", "   ", 5, "Damaged", timeStamp, expiryDate);
        });
    }

    /**
     * Test return creation with zero quantity throws exception.
     */
    @Test
    void testReturnWithZeroQuantity() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Return("RET008", "SKU999", 0, "Customer Request", timeStamp, expiryDate);
        });
    }

    /**
     * Test return creation with negative quantity throws exception.
     */
    @Test
    void testReturnWithNegativeQuantity() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Return("RET009", "SKU888", -2, "Error", timeStamp, expiryDate);
        });
    }

    /**
     * Test return creation with null reason throws exception.
     */
    @Test
    void testReturnWithNullReason() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Return("RET010", "SKU111", 5, null, timeStamp, expiryDate);
        });
    }

    /**
     * Test return creation with empty reason throws exception.
     */
    @Test
    void testReturnWithEmptyReason() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Return("RET011", "SKU222", 3, "", timeStamp, expiryDate);
        });
    }

    /**
     * Test return creation with whitespace reason throws exception.
     */
    @Test
    void testReturnWithWhitespaceReason() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Return("RET012", "SKU333", 3, "   ", timeStamp, expiryDate);
        });
    }

    /**
     * Test return creation with null timestamp throws exception.
     */
    @Test
    void testReturnWithNullTimestamp() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Return("RET013", "SKU444", 5, "Damaged", null, expiryDate);
        });
    }

    /**
     * Test return getters return correct values.
     */
    @Test
    void testGetters() {
        assertNotNull(returnItem.getReturnId());
        assertNotNull(returnItem.getSKU());
        assertNotNull(returnItem.getReason());
        assertNotNull(returnItem.getTimeStamp());
        assertNotNull(returnItem.getExpiryDate());
        assertTrue(returnItem.getQuantity() > 0);
        assertEquals("RET001", returnItem.getReturnId());
        assertEquals("SKU123", returnItem.getSKU());
        assertEquals("Damaged", returnItem.getReason());
        assertEquals(5, returnItem.getQuantity());
    }

    /**
     * Test return with future timestamps.
     */
    @Test
    void testReturnWithFutureTimestamp() {
        LocalDateTime futureTime = LocalDateTime.of(2026, 1, 1, 0, 0);
        Return futureReturn = new Return("RET014", "SKU111", 7, "Future Return", futureTime, expiryDate);
        assertEquals(futureTime, futureReturn.getTimeStamp());
    }

    /**
     * Test return with past timestamps.
     */
    @Test
    void testReturnWithPastTimestamp() {
        LocalDateTime pastTime = LocalDateTime.of(2024, 1, 1, 12, 0);
        Return pastReturn = new Return("RET015", "SKU222", 3, "Past Return", pastTime, Optional.empty());
        assertEquals(pastTime, pastReturn.getTimeStamp());
    }

    /**
     * Test return with large quantity.
     */
    @Test
    void testReturnWithLargeQuantity() {
        Return largeReturn = new Return("RET016", "SKU555", 1000000, "Bulk Return", timeStamp, Optional.empty());
        assertEquals(1000000, largeReturn.getQuantity());
    }

    /**
     * Test return ID trimming.
     */
    @Test
    void testReturnIdTrimming() {
        Return trimmedReturn = new Return("  RET017  ", "  SKU666  ", 5, "  Damaged  ", timeStamp, expiryDate);
        assertEquals("RET017", trimmedReturn.getReturnId());
        assertEquals("SKU666", trimmedReturn.getSKU());
        assertEquals("Damaged", trimmedReturn.getReason());
    }

    /**
     * Test return with different expiry dates.
     */
    @Test
    void testReturnWithDifferentExpiryDates() {
        Optional<LocalDate> nearExpiry = Optional.of(LocalDate.of(2025, 10, 15));
        Optional<LocalDate> farExpiry = Optional.of(LocalDate.of(2026, 6, 30));

        Return nearExpiryReturn = new Return("RET018", "SKU777", 2, "Near Expiry", timeStamp, nearExpiry);
        Return farExpiryReturn = new Return("RET019", "SKU888", 8, "Far Expiry", timeStamp, farExpiry);

        assertEquals(LocalDate.of(2025, 10, 15), nearExpiryReturn.getExpiryDate().get());
        assertEquals(LocalDate.of(2026, 6, 30), farExpiryReturn.getExpiryDate().get());
    }
}
