package domain;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Unit tests for the BoxFactory class.
 * Tests the factory's ability to create Box instances from string data arrays
 * and validates proper exception handling for invalid inputs.
 */
public class BoxFactoryTest {
        private BoxFactory boxFactory;
        private String[] box1Data;
        private String[] box2Data;

        /**
         * Sets up test data and initializes the BoxFactory instance before each test.
         * Creates valid test data arrays for box creation testing.
         */
        @Before
        public void setUp() {
            boxFactory = new BoxFactory();
            box1Data = new String[]{"BOX001", "SKU001", "100", "2026-12-31", "2024-01-01T10:00:00"};
            box2Data = new String[]{"BOX002", "SKU002", "200", "2026-06-30", "2024-02-15T15:30:00"};
        }

        /**
         * Tests successful creation of Box instances with valid data.
         * Verifies that the factory can create boxes from properly formatted string arrays.
         */
        @Test
        public void testCreateBox_ValidData_Success() {  
            assertNotNull(boxFactory.create(box1Data));  
            assertNotNull(boxFactory.create(box2Data));
        }

        /**
         * Tests that the factory throws an exception when box ID is null.
         * Ensures proper validation of required box ID parameter.
         */
        @Test
        public void testCreateBox_NullBoxId_ThrowsException() {  
            String[] boxNoId = {null, "SKU001", "100", "2024-12-31", "2024-01-01T10:00:00"};
            assertThrows(IllegalArgumentException.class, () -> {
                boxFactory.create(boxNoId);
            });
        }

        /**
         * Tests that the factory throws an exception when box ID is empty.
         * Validates that empty strings are not accepted as valid box IDs.
         */
        @Test
        public void testCreateBox_EmptyBoxId_ThrowsException() {  
            String[] boxEmptyId = {"", "SKU001", "100", "2024-12-31", "2024-01-01T10:00:00"};
            assertThrows(IllegalArgumentException.class, () -> {
                boxFactory.create(boxEmptyId);
            });
        }

        /**
         * Tests that the factory throws an exception when SKU is null.
         * Ensures proper validation of required SKU parameter.
         */
        @Test
        public void testCreateBox_NullSku_ThrowsException() {  
            String[] boxNoSku = {"BOX001", null, "100", "2024-12-31", "2024-01-01T10:00:00"};
            assertThrows(IllegalArgumentException.class, () -> {
                boxFactory.create(boxNoSku);
            });
        }

        /**
         * Tests that the factory throws an exception when quantity is too low.
         * Validates business rule that quantity must be greater than zero.
         */
        @Test
        public void testCreateBox_QuantityTooLow_ThrowsException() {  
            String[] boxLowQty = {"BOX001", "SKU001", "0", "2024-12-31", "2024-01-01T10:00:00"};
            assertThrows(IllegalArgumentException.class, () -> {
                boxFactory.create(boxLowQty);
            });
        }

        /**
         * Tests that the factory throws an exception when the data array has insufficient elements.
         * Ensures that all required parameters are provided in the input array.
         */
        @Test
        public void testCreateBoxFromData_InvalidArrayLength_ThrowsException() {  
            String[] boxData = {"BOX001", "SKU001", "100"};
            assertThrows(IllegalArgumentException.class, () -> {
                boxFactory.create(boxData);
            });
        }

        /**
         * Tests that the factory throws an exception when quantity cannot be parsed as a number.
         * Validates proper handling of non-numeric quantity values.
         */
        @Test
        public void testCreateBoxFromData_InvalidQuantity_ThrowsException() {  
            String[] boxData = {"BOX001", "SKU001", "invalid_quantity", "2024-12-31", "2024-01-01T10:00:00"};
            assertThrows(IllegalArgumentException.class, () -> {
                boxFactory.create(boxData);
            });
        }

        /**
         * Tests that the factory throws an exception when expiry date format is invalid.
         * Validates proper handling of malformed date strings.
         */
        @Test
        public void testCreateBoxFromData_InvalidExpiryDate_ThrowsException() {
            String[] boxData = {"BOX001", "SKU001", "100", "invalid-date", "2024-01-01T10:00:00"};
            assertThrows(IllegalArgumentException.class, () -> {
                boxFactory.create(boxData);
            });
        }

        /**
         * Tests that the factory throws an exception when received date format is invalid.
         * Validates proper handling of malformed datetime strings.
         */
        @Test
        public void testCreateBoxFromData_InvalidReceivedDate_ThrowsException() {
            String[] boxData = {"BOX001", "SKU001", "100", "2024-12-31", "invalid-datetime"};
            assertThrows(IllegalArgumentException.class, () -> {
                boxFactory.create(boxData);
            });
        }

        /**
         * Tests that the factory throws an exception when data array is null.
         * Validates proper handling of null input.
         */
        @Test
        public void testCreateBoxFromData_NullArray_ThrowsException() {
            assertThrows(IllegalArgumentException.class, () -> {
                boxFactory.create(null);
            });
        }

        @Test
        public void testCreateAllocationBox() {
            String[] boxData = {"BOX00001", "SKU0022", "7", "2025-07-05T15:42:00"};
            Box original = boxFactory.create(box1Data);
            original.setWarehouseId("W1");
            original.setAisleId("1");
            original.setBayId("5");
            Box alloc = boxFactory.createAllocationBox(original, 2);

            assertEquals("ALLOC0", alloc.getBoxId().substring(0, 6));
            assertEquals(original.getSKU(), alloc.getSKU());
            assertEquals(2, alloc.getQuantity());
            assertNotEquals(original.getQuantity(), alloc.getQuantity());
            assertEquals(original.getExpiryDate(), alloc.getExpiryDate());
            assertEquals(original.getReceivedAt(), alloc.getReceivedAt());
            assertEquals(original.getWarehouseId(), alloc.getWarehouseId());
            assertEquals(original.getAisleId(), alloc.getAisleId());
            assertEquals(original.getBayId(), alloc.getBayId());

            assertEquals("BOX001", original.getBoxId());
        }

        @Test
        public void testAllocationCounterIncrement() {

            String[] boxData = {"BOX00001", "SKU0022", "7", "2025-07-05T15:42:00"};
            Box original = boxFactory.create(box1Data);
            original.setWarehouseId("W1");
            original.setAisleId("1");
            original.setBayId("5");
            Box alloc1 = boxFactory.createAllocationBox(original, 3);
            Box alloc2 = boxFactory.createAllocationBox(original, 2);

            assertEquals("ALLOC1", alloc1.getBoxId().substring(0, 6));
            assertEquals(3, alloc1.getQuantity());

            assertEquals("ALLOC2", alloc2.getBoxId().substring(0, 6));
            assertEquals(2, alloc2.getQuantity());

        }
    }