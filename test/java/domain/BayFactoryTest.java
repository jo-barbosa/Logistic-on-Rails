package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the BayFactory class.
 * Tests bay factory functionality including creation and validation of bays from data arrays.
 */
public class BayFactoryTest {

    private BayFactory bayFactory;

    @BeforeEach
    void setUp() {
        bayFactory = new BayFactory();
    }

    /**
     * Test creating a bay with valid data.
     */
    @Test
    void testCreateBayWithValidData() {
        String[] validData = {"WH001", "A1", "B1", "10"};
        Bay bay = bayFactory.create(validData);

        assertNotNull(bay);
        assertEquals("WH001", bay.getWarehouseId());
        assertEquals("A1", bay.getAisleId());
        assertEquals("B1", bay.getBayId());
        assertEquals(10, bay.getCapacityBoxes());
    }

    /**
     * Test creating bay with different capacity values.
     */
    @Test
    void testCreateBayWithDifferentCapacities() {
        String[] smallCapacityData = {"WH002", "A2", "B2", "5"};
        String[] largeCapacityData = {"WH003", "A3", "B3", "100"};

        Bay smallBay = bayFactory.create(smallCapacityData);
        Bay largeBay = bayFactory.create(largeCapacityData);

        assertEquals(5, smallBay.getCapacityBoxes());
        assertEquals(100, largeBay.getCapacityBoxes());
    }

    /**
     * Test creating bay with zero capacity.
     */
@Test
void testCreateBayWithZeroCapacity() {
    String[] zeroCapacityData = {"WH004", "A4", "B4", "0"};
    assertThrows(IllegalArgumentException.class, () -> bayFactory.create(zeroCapacityData));
}

    /**
     * Test creating bay with null data throws exception.
     */
    @Test
    void testCreateBayWithNullData() {
        assertThrows(IllegalArgumentException.class, () -> bayFactory.create(null));
    }

    /**
     * Test creating bay with insufficient data throws exception.
     */
    @Test
    void testCreateBayWithInsufficientData() {
        String[] insufficientData = {"WH001", "A1", "B1"}; // Missing capacity
        assertThrows(IllegalArgumentException.class, () -> bayFactory.create(insufficientData));
    }

    /**
     * Test creating bay with empty data array throws exception.
     */
    @Test
    void testCreateBayWithEmptyData() {
        String[] emptyData = {};
        assertThrows(IllegalArgumentException.class, () -> bayFactory.create(emptyData));
    }

    /**
     * Test creating bay with invalid capacity format throws exception.
     */
    @Test
    void testCreateBayWithInvalidCapacityFormat() {
        String[] invalidCapacityData = {"WH001", "A1", "B1", "invalid"};
        assertThrows(IllegalArgumentException.class, () -> bayFactory.create(invalidCapacityData));
    }

    /**
     * Test creating bay with negative capacity.
     */
@Test
void testCreateBayWithNegativeCapacity() {
    String[] negativeCapacityData = {"WH005", "A5", "B5", "-10"};
    assertThrows(IllegalArgumentException.class, () -> bayFactory.create(negativeCapacityData));
}

    /**
     * Test that creating bay with valid data works correctly.
     * Verifies that properly formatted data is accepted by testing successful creation.
     */
    @Test
    void testCreateWithValidDataSucceeds() {
        String[] validData = {"WH001", "A1", "B1", "10"};
        assertDoesNotThrow(() -> bayFactory.create(validData));
    }

    /**
     * Test that creating bay with null data throws IllegalArgumentException.
     * Verifies that null input is properly rejected.
     */
    @Test
    void testCreateWithNullDataThrows() {
        assertThrows(IllegalArgumentException.class, () -> bayFactory.create(null));
    }

    /**
     * Test that creating bay with insufficient data throws IllegalArgumentException.
     * Verifies that incomplete data arrays are rejected.
     */
    @Test
    void testCreateWithInsufficientDataThrows() {
        String[] insufficientData = {"WH001", "A1", "B1"};
        assertThrows(IllegalArgumentException.class, () -> bayFactory.create(insufficientData));
    }

    /**
     * Test that creating bay with too much data throws IllegalArgumentException.
     * Verifies that oversized data arrays are rejected.
     */
    @Test
    void testCreateWithTooMuchDataThrows() {
        String[] tooMuchData = {"WH001", "A1", "B1", "10", "extra"};
        assertThrows(IllegalArgumentException.class, () -> bayFactory.create(tooMuchData));
    }

    /**
     * Test that creating bay with empty warehouseId throws IllegalArgumentException.
     * Verifies that empty warehouse IDs are rejected.
     */
    @Test
    void testCreateWithEmptyWarehouseIdThrows() {
        String[] emptyWarehouseIdData = {"", "A1", "B1", "10"};
        assertThrows(IllegalArgumentException.class, () -> bayFactory.create(emptyWarehouseIdData));
    }

    /**
     * Test that creating bay with null warehouseId throws IllegalArgumentException.
     * Verifies that null warehouse IDs are rejected.
     */
    @Test
    void testCreateWithNullWarehouseIdThrows() {
        String[] nullWarehouseIdData = {null, "A1", "B1", "10"};
        assertThrows(IllegalArgumentException.class, () -> bayFactory.create(nullWarehouseIdData));
    }

    /**
     * Test that creating bay with empty aisleId throws IllegalArgumentException.
     * Verifies that empty aisle IDs are rejected.
     */
    @Test
    void testCreateWithEmptyAisleIdThrows() {
        String[] emptyAisleIdData = {"WH001", "", "B1", "10"};
        assertThrows(IllegalArgumentException.class, () -> bayFactory.create(emptyAisleIdData));
    }

    /**
     * Test that creating bay with empty bayId throws IllegalArgumentException.
     * Verifies that empty bay IDs are rejected.
     */
    @Test
    void testCreateWithEmptyBayIdThrows() {
        String[] emptyBayIdData = {"WH001", "A1", "", "10"};
        assertThrows(IllegalArgumentException.class, () -> bayFactory.create(emptyBayIdData));
    }

    /**
     * Test that creating bay with empty capacity throws IllegalArgumentException.
     * Verifies that empty capacity values are rejected.
     */
    @Test
    void testCreateWithEmptyCapacityThrows() {
        String[] emptyCapacityData = {"WH001", "A1", "B1", ""};
        assertThrows(IllegalArgumentException.class, () -> bayFactory.create(emptyCapacityData));
    }

    /**
     * Test that creating bay with whitespace-only values throws IllegalArgumentException.
     * Verifies that whitespace-only strings are rejected.
     */
    @Test
    void testCreateWithWhitespaceValuesThrows() {
        String[] whitespaceData = {"   ", "A1", "B1", "10"};
        assertThrows(IllegalArgumentException.class, () -> bayFactory.create(whitespaceData));
    }
}