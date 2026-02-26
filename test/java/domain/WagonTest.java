package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.util.List;
import java.util.Set;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link Wagon} class.
 * Tests all aspects of wagon creation, validation, and behavior including
 * constructor validation, getter methods, equals/hashCode contracts, and string representation.
 */
class WagonTest {
    private Wagon wagon;

    private Box createBox(String boxId) {
        return new Box(
            boxId,
            "SKU1",
            10,
            Optional.of(LocalDate.now().plusDays(10)),
            LocalDateTime.now()
        );
    }

    /**
     * Sets up test data before each test method execution.
     * Creates a standard wagon instance with expiry date for testing.
     */
    @BeforeEach
    void setUp() {
        wagon = new Wagon("W1");
    }

    /**
     * Tests the wagon constructor and all getter methods with valid data.
     * Verifies that all fields are correctly assigned and retrieved.
     */
    @Test
    void testConstructorAndGetters() {
        assertEquals("W1", wagon.getWagonId());
        assertTrue(wagon.getBoxes().isEmpty());
    }

    /**
     * Tests that providing a null wagon ID throws IllegalArgumentException.
     */
    @Test
    void testConstructorNullWagonId() {
        assertThrows(IllegalArgumentException.class, () -> new Wagon(null));
    }

    /**
     * Tests that providing empty or whitespace-only wagon ID throws IllegalArgumentException.
     */
    @Test
    void testConstructorEmptyWagonId() {
        assertThrows(IllegalArgumentException.class, () -> new Wagon(""));
        assertThrows(IllegalArgumentException.class, () -> new Wagon("   "));
    }

    /**
     * Tests that providing a null wagon ID throws IllegalArgumentException.
     */
    @Test
    void testConstructorTrimsWhitespace() {
        Wagon w = new Wagon("  W1  ");
        assertEquals("W1", w.getWagonId());
    }

    /**
     * Tests adding a box to the wagon.
     * Verifies that the box is added successfully and is retrievable.
     */
    @Test
    void testAddBox() {
        Box box = createBox("B1");
        assertTrue(wagon.addBox(box));
        assertTrue(wagon.getBoxes().contains(box));
    }

    /**
     * Tests that adding a null box throws IllegalArgumentException.
     */
    @Test
    void testAddBoxNull() {
        assertThrows(IllegalArgumentException.class, () -> wagon.addBox(null));
    }

    /**
     * Tests that the set of boxes is unmodifiable from outside the Wagon class.
     */
    @Test
    void testGetBoxesUnmodifiable() {
        Box box = createBox("B1");
        wagon.addBox(box);
        List<Box> boxes = wagon.getBoxes();
        assertThrows(UnsupportedOperationException.class, () -> boxes.add(createBox("B2")));
    }

    /**
     * Tests the equals and hashCode method implementation.
     * Verifies that wagons are equal based on wagon ID only.
     */
    @Test
    void testEqualsAndHashCode() {
        Wagon w1 = new Wagon("W1");
        Wagon w2 = new Wagon("W1");
        Wagon w3 = new Wagon("W3");

        assertEquals(w1, w2); // Same wagonId
        assertNotEquals(w1, w3); // Different wagonId
        assertEquals(w1.hashCode(), w2.hashCode()); // Same wagonId
        assertNotEquals(w1.hashCode(), w3.hashCode()); // Different wagonId
        assertEquals(wagon, w1); // Same wagonId
    }

    /**
     * Tests equals method with the same object reference.
     */
    @Test
    void testEqualsWithSameObject() {
        assertSame(wagon, wagon);
    }

    /**
     * Tests equals method with null parameter.
     */
    @Test
    void testEqualsWithNull() {
        assertNotEquals(null, wagon);
    }

    /**
     * Tests equals method with object of different class.
     */
    @Test
    void testEqualsWithDifferentClass() {
        assertNotEquals("not a wagon", wagon);
    }

    /**
     * Tests the toString method with a wagon.
     * Verifies that the wagon ID is included in the string representation.
     */
    @Test
    void testToString() {
        String s = wagon.toString();
        assertTrue(s.contains("W1"));
        assertTrue(s.contains("boxes"));
        assertTrue(s.startsWith("Wagon{"));
        assertTrue(s.endsWith("}"));
    }
}
