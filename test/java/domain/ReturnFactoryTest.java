package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the ReturnFactory class.
 * Tests return factory functionality including creation and validation of returns from data arrays.
 */
public class ReturnFactoryTest {

    private ReturnFactory returnFactory;

    @BeforeEach
    void setUp() {
        returnFactory = new ReturnFactory();
    }

    /**
     * Test creating a return with valid data.
     */
    @Test
    void testCreateReturnWithValidData() {
        String[] validData = {"RET001", "SKU123", "5", "Damaged", "2025-10-08T14:30:00", "2025-12-31"};
        Return returnItem = returnFactory.create(validData);

        assertNotNull(returnItem);
        assertEquals("RET001", returnItem.getReturnId());
        assertEquals("SKU123", returnItem.getSKU());
        assertEquals(5, returnItem.getQuantity());
        assertEquals("Damaged", returnItem.getReason());
        assertEquals(LocalDateTime.of(2025, 10, 8, 14, 30), returnItem.getTimeStamp());
        assertEquals(LocalDate.of(2025, 12, 31), returnItem.getExpiryDate().get());
    }

    /**
     * Test creating return with different reasons.
     */
    @Test
    void testCreateReturnWithDifferentReasons() {
        String[] expiredData = {"RET002", "SKU456", "3", "Expired", "2025-10-08T14:30:00", "2025-12-31"};
        String[] defectiveData = {"RET003", "SKU789", "10", "Defective", "2025-10-08T14:30:00", "2025-12-31"};

        Return expiredReturn = returnFactory.create(expiredData);
        Return defectiveReturn = returnFactory.create(defectiveData);

        assertEquals("Expired", expiredReturn.getReason());
        assertEquals("Defective", defectiveReturn.getReason());
    }

    /**
     * Test creating return with null data throws exception.
     */
    @Test
    void testCreateReturnWithNullData() {
        assertThrows(IllegalArgumentException.class, () -> returnFactory.create(null));
    }

    /**
     * Test creating return with insufficient data throws exception.
     */
    @Test
    void testCreateReturnWithInsufficientData() {
        String[] insufficientData = {"RET001", "SKU123", "5", "Damaged"}; // Missing timestamps
        assertThrows(IllegalArgumentException.class, () -> returnFactory.create(insufficientData));
    }

    /**
     * Test creating return with empty data array throws exception.
     */
    @Test
    void testCreateReturnWithEmptyData() {
        String[] emptyData = {};
        assertThrows(IllegalArgumentException.class, () -> returnFactory.create(emptyData));
    }

    /**
     * Test creating return with invalid quantity throws exception.
     */
    @Test
    void testCreateReturnWithInvalidQuantity() {
        String[] invalidQuantityData = {"RET001", "SKU123", "invalid", "Damaged", "2025-10-08T14:30:00", "2025-12-31T23:59:00"};
        assertThrows(IllegalArgumentException.class, () -> returnFactory.create(invalidQuantityData));
    }

    /**
     * Test creating return with invalid timestamp format throws exception.
     */
    @Test
    void testCreateReturnWithInvalidTimestamp() {
        String[] invalidTimestampData = {"RET001", "SKU123", "5", "Damaged", "invalid-timestamp", "2025-12-31T23:59:00"};
        assertThrows(IllegalArgumentException.class, () -> returnFactory.create(invalidTimestampData));
    }

    /**
     * Test creating return with invalid expiry date format throws exception.
     */
    @Test
    void testCreateReturnWithInvalidExpiryDate() {
        String[] invalidExpiryData = {"RET001", "SKU123", "5", "Damaged", "2025-10-08T14:30:00", "invalid-expiry"};
        assertThrows(IllegalArgumentException.class, () -> returnFactory.create(invalidExpiryData));
    }

    /**
     * Test that creating return with valid data works correctly.
     * Verifies that properly formatted data is accepted by testing successful creation.
     */
    @Test
    void testCreateWithValidData() {
        String[] validData = {"RET001", "SKU123", "5", "Damaged", "2025-10-08T14:30:00", "2025-12-31"};
        assertDoesNotThrow(() -> returnFactory.create(validData));
    }

    /**
     * Test that creating return with null data throws IllegalArgumentException.
     * Verifies that null input is properly rejected.
     */
    @Test
    void testCreateWithNullDataThrows() {
        assertThrows(IllegalArgumentException.class, () -> returnFactory.create(null));
    }

    /**
     * Test that creating return with insufficient data throws IllegalArgumentException.
     * Verifies that incomplete data arrays are rejected.
     */
    @Test
    void testCreateWithInsufficientDataThrows() {
        String[] insufficientData = {"RET001", "SKU123", "5", "Damaged"};
        assertThrows(IllegalArgumentException.class, () -> returnFactory.create(insufficientData));
    }

    /**
     * Test that creating return with invalid quantity throws IllegalArgumentException.
     * Verifies that non-numeric quantities are rejected.
     */
    @Test
    void testCreateWithInvalidQuantityThrows() {
        String[] invalidQuantityData = {"RET001", "SKU123", "invalid", "Damaged", "2025-10-08T14:30:00", "2025-12-31T23:59:00"};
        assertThrows(IllegalArgumentException.class, () -> returnFactory.create(invalidQuantityData));
    }

    /**
     * Test that creating return with empty returnId throws IllegalArgumentException.
     * Verifies that empty return IDs are rejected.
     */
    @Test
    void testCreateWithEmptyReturnIdThrows() {
        String[] emptyReturnIdData = {"", "SKU123", "5", "Damaged", "2025-10-08T14:30:00", "2025-12-31T23:59:00"};
        assertThrows(IllegalArgumentException.class, () -> returnFactory.create(emptyReturnIdData));
    }

    /**
     * Test that creating return with null returnId throws IllegalArgumentException.
     * Verifies that null return IDs are rejected.
     */
    @Test
    void testCreateWithNullReturnIdThrows() {
        String[] nullReturnIdData = {null, "SKU123", "5", "Damaged", "2025-10-08T14:30:00", "2025-12-31T23:59:00"};
        assertThrows(IllegalArgumentException.class, () -> returnFactory.create(nullReturnIdData));
    }

    /**
     * Test that creating return with empty SKU throws IllegalArgumentException.
     * Verifies that empty SKUs are rejected.
     */
    @Test
    void testCreateWithEmptySKUThrows() {
        String[] emptySKUData = {"RET001", "", "5", "Damaged", "2025-10-08T14:30:00", "2025-12-31T23:59:00"};
        assertThrows(IllegalArgumentException.class, () -> returnFactory.create(emptySKUData));
    }

    /**
     * Test that creating return with invalid timestamp format throws IllegalArgumentException.
     * Verifies that malformed timestamps are rejected.
     */
    @Test
    void testCreateWithInvalidTimestampThrows() {
        String[] invalidTimestampData = {"RET001", "SKU123", "5", "Damaged", "invalid-timestamp", "2025-12-31T23:59:00"};
        assertThrows(IllegalArgumentException.class, () -> returnFactory.create(invalidTimestampData));
    }

    /**
     * Test that creating return with invalid expiry date format throws IllegalArgumentException.
     * Verifies that malformed expiry dates are rejected.
     */
    @Test
    void testCreateWithInvalidExpiryDateThrows() {
        String[] invalidExpiryData = {"RET001", "SKU123", "5", "Damaged", "2025-10-08T14:30:00", "invalid-expiry"};
        assertThrows(IllegalArgumentException.class, () -> returnFactory.create(invalidExpiryData));
    }
}
