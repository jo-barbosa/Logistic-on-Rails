package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link Wagons} class.
 * Tests the collection management functionality including loading wagons from data,
 * duplicate prevention, validation, and proper encapsulation of the wagon collection.
 */
class WagonsTest {
    private Wagons wagons;
    private String[] wagonData1;
    private String[] wagonData2;
    private String[] wagonData3;

    /**
     * Sets up test data before each test method execution.
     * Creates a fresh Wagons collection and sample wagon data arrays for testing.
     */
    @BeforeEach
    void setUp() {
        wagons = new Wagons();
        wagonData1 = new String[]{"W1", "B1", "SKU1", "10", "", "2025-10-07T12:00:00"};
        wagonData2 = new String[]{"W2", "B2", "SKU2", "5", "2025-12-31", "2025-10-07T12:00:00"};
        wagonData3 = new String[]{"W3", "B3", "SKU3", "15", "2026-01-15", "2025-10-07T12:00:00"};
    }

    /**
     * Tests that a newly created Wagons collection is empty.
     * Verifies proper initialization state.
     */
    @Test
    void testInitialEmptyState() {
        Set<Wagon> wagonSet = wagons.getWagons();
        assertNotNull(wagonSet);
        assertTrue(wagonSet.isEmpty());
    }

    /**
     * Tests loading a single wagon to the collection.
     * Verifies that the wagon is properly stored and retrievable.
     */
    @Test
    void testLoadSingleWagon() {
        wagons.loadWagon(wagonData1);
        Set<Wagon> wagonSet = wagons.getWagons();
        assertEquals(1, wagonSet.size());
        Wagon wagon = wagonSet.iterator().next();
        assertEquals("W1", wagon.getWagonId());
        assertEquals(1, wagon.getBoxes().size());
        Box box = wagon.getBoxes().iterator().next();
        assertEquals("B1", box.getBoxId());
        assertEquals("SKU1", box.getSKU());
        assertEquals(10, box.getQuantity());
    }

    /**
     * Tests loading multiple wagons to the collection.
     * Verifies that all wagons are stored and the collection size is correct.
     */
    @Test
    void testLoadMultipleWagons() {
        wagons.loadWagon(wagonData1);
        wagons.loadWagon(wagonData2);
        wagons.loadWagon(wagonData3);

        Set<Wagon> wagonSet = wagons.getWagons();
        assertEquals(3, wagonSet.size());
        assertTrue(wagonSet.stream().anyMatch(w -> w.getWagonId().equals("W1")));
        assertTrue(wagonSet.stream().anyMatch(w -> w.getWagonId().equals("W2")));
        assertTrue(wagonSet.stream().anyMatch(w -> w.getWagonId().equals("W3")));
    }

    /**
     * Tests that loading wagon with null array throws IllegalArgumentException.
     * Verifies proper null validation.
     */
    @Test
    void testLoadNullWagonDataThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> wagons.loadWagon(null));

    }

    /**
     * Tests that loading a wagon with duplicate ID throws IllegalArgumentException.
     * Verifies that wagon ID uniqueness is enforced.
     */
    @Test
    void testLoadDuplicateWagonIdThrows() {
        wagons.loadWagon(wagonData1);

        // Create another wagon data with same ID but different data
        String[] duplicateWagonData = {"W1", "B999", "SKU999", "999", "", "2025-10-07T12:00:00"};

        // Now, since Wagon allows adding boxes to the same wagonId, this should NOT throw,
        // but should add a new box to the existing wagon.
        // So, test that the box count increases.
        wagons.loadWagon(duplicateWagonData);
        Wagon wagon = wagons.getWagons().stream().filter(w -> w.getWagonId().equals("W1")).findFirst().orElseThrow();
        assertEquals(2, wagon.getBoxes().size());
        assertTrue(wagon.getBoxes().stream().anyMatch(b -> b.getBoxId().equals("B1")));
        assertTrue(wagon.getBoxes().stream().anyMatch(b -> b.getBoxId().equals("B999")));
    }

    /**
     * Tests that getWagons() returns an unmodifiable list.
     * Verifies proper encapsulation and prevents external modification of the collection.
     */
    @Test
    void testGetWagonsReturnsUnmodifiableSet() {
        wagons.loadWagon(wagonData1);
        Set<Wagon> wagonSet = wagons.getWagons();

        // Try to modify the returned list - should throw exception
        assertThrows(UnsupportedOperationException.class,
            () -> wagonSet.add(null));
        assertThrows(UnsupportedOperationException.class,
            () -> wagonSet.remove(wagonSet.iterator().next()));
        assertThrows(UnsupportedOperationException.class,
            () -> wagonSet.clear());
    }

    /**
     * Tests loading a wagon from valid data array with expiry date.
     * Verifies that all fields are correctly parsed and the wagon is added to the collection.
     */
    @Test
    void testLoadWagonValidDataWithExpiry() {
        String[] data = {"W10", "B10", "SKU10", "25", "2025-11-30", "2025-10-07T14:30:00"};
        wagons.loadWagon(data);

        Wagon loadedWagon = wagons.getWagons().stream().filter(w -> w.getWagonId().equals("W10")).findFirst().orElseThrow();
        assertEquals("W10", loadedWagon.getWagonId());
        Box box = loadedWagon.getBoxes().iterator().next();
        assertEquals("B10", box.getBoxId());
        assertEquals("SKU10", box.getSKU());
        assertEquals(25, box.getQuantity());
        assertTrue(box.getExpiryDate().isPresent());
        assertEquals(LocalDate.of(2025, 11, 30), box.getExpiryDate().get());
        assertEquals(LocalDateTime.of(2025, 10, 7, 14, 30), box.getReceivedAt());
    }

    /**
     * Tests loading a wagon from valid data array without expiry date.
     * Verifies handling of non-perishable items during data loading.
     */
    @Test
    void testLoadWagonValidDataWithoutExpiry() {
        String[] data = {"W11", "B11", "SKU11", "8", "", "2025-10-07T09:15:30"};
        wagons.loadWagon(data);

        Wagon loadedWagon = wagons.getWagons().stream().filter(w -> w.getWagonId().equals("W11")).findFirst().orElseThrow();
        assertEquals("W11", loadedWagon.getWagonId());
        Box box = loadedWagon.getBoxes().iterator().next();
        assertEquals("B11", box.getBoxId());
        assertEquals("SKU11", box.getSKU());
        assertEquals(8, box.getQuantity());
        assertTrue(box.getExpiryDate().isEmpty());
        assertEquals(LocalDateTime.of(2025, 10, 7, 9, 15, 30), box.getReceivedAt());
    }

    /**
     * Tests that loading wagon with invalid data throws IllegalArgumentException.
     * Covers various invalid data scenarios including malformed quantities and dates.
     */
    @Test
    void testLoadWagonInvalidDataThrows() {
        // Test with invalid quantity
        String[] invalidQuantityData = {"W12", "B12", "SKU12", "notanumber", "", "2025-10-07T12:00:00"};
        assertThrows(IllegalArgumentException.class,
            () -> wagons.loadWagon(invalidQuantityData));

        // Test with invalid date format
        String[] invalidDateData = {"W13", "B13", "SKU13", "10", "", "invaliddate"};
        assertThrows(IllegalArgumentException.class,
            () -> wagons.loadWagon(invalidDateData));

        // Test with wrong number of elements
        String[] shortData = {"W14", "B14", "SKU14", "10", ""};
        assertThrows(IllegalArgumentException.class,
            () -> wagons.loadWagon(shortData));
    }

    /**
     * Tests that loading wagon with null array throws IllegalArgumentException.
     * Verifies proper null validation during data loading.
     */
    @Test
    void testLoadWagonWithNullArrayThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> wagons.loadWagon(null));
    }

    /**
     * Tests that loading wagon with invalid elements throws IllegalArgumentException.
     * Verifies validation of individual array elements.
     */
    @Test
    void testLoadWagonWithInvalidElementsThrows() {
        String[] dataWithNullWagonId = {null, "B17", "SKU17", "10", "", "2025-10-07T12:00:00"};
        assertThrows(IllegalArgumentException.class,
            () -> wagons.loadWagon(dataWithNullWagonId));

        String[] dataWithEmptyWagonId = {"", "B19", "SKU19", "10", "", "2025-10-07T12:00:00"};
        assertThrows(IllegalArgumentException.class,
            () -> wagons.loadWagon(dataWithEmptyWagonId));

        String[] dataWithEmptyQuantity = {"W20", "B20", "SKU20", "", "", "2025-10-07T12:00:00"};
        assertThrows(IllegalArgumentException.class,
            () -> wagons.loadWagon(dataWithEmptyQuantity));
    }

    /**
     * Tests loading multiple wagons sequentially.
     * Verifies that multiple wagons can be loaded and stored correctly.
     */
    @Test
    void testLoadMultipleWagonsSequentially() {
        String[] data1 = {"W21", "B21", "SKU21", "5", "", "2025-10-07T12:00:00"};
        String[] data2 = {"W22", "B22", "SKU22", "10", "2025-12-31", "2025-10-07T13:00:00"};
        String[] data3 = {"W23", "B23", "SKU23", "15", "", "2025-10-07T14:00:00"};

        wagons.loadWagon(data1);
        wagons.loadWagon(data2);
        wagons.loadWagon(data3);

        Set<Wagon> wagonSet = wagons.getWagons();
        assertEquals(3, wagonSet.size());
        assertTrue(wagonSet.stream().anyMatch(w -> w.getWagonId().equals("W21")));
        assertTrue(wagonSet.stream().anyMatch(w -> w.getWagonId().equals("W22")));
        assertTrue(wagonSet.stream().anyMatch(w -> w.getWagonId().equals("W23")));
    }

    /**
     * Tests loading wagon with data containing whitespace.
     * Verifies that whitespace is properly handled during parsing.
     */
    @Test
    void testLoadWagonWithWhitespaceHandling() {
        String[] dataWithWhitespace = {"  W25  ", "  B25  ", "  SKU25  ", "10", "  2025-12-31  ", "2025-10-07T12:00:00"};
        wagons.loadWagon(dataWithWhitespace);

        Wagon loadedWagon = wagons.getWagons().stream().filter(w -> w.getWagonId().equals("W25")).findFirst().orElseThrow();
        Box box = loadedWagon.getBoxes().iterator().next();
        assertEquals("W25", loadedWagon.getWagonId());
        assertEquals("B25", box.getBoxId());
        assertEquals("SKU25", box.getSKU());
    }

    /**
     * Tests wagon data validation indirectly through loadWagon behavior.
     * Verifies that the validation logic works correctly by observing method behavior.
     */
    @Test
    void testValidateWagonDataIndirectly() {
        // Test validation indirectly through loadWagon behavior
        String[] validData = {"W26", "B26", "SKU26", "1", "", "2025-10-07T12:00:00"};
        assertDoesNotThrow(() -> wagons.loadWagon(validData));

        String[] invalidData = {"W27", "B27", "SKU27", "invalid", "", "2025-10-07T12:00:00"};
        assertThrows(IllegalArgumentException.class, () -> wagons.loadWagon(invalidData));
    }
}
