package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the OrderLineFactory class.
 * Tests order line factory functionality including creation and validation from data arrays.
 */
public class OrderLineFactoryTest {

    private OrderLineFactory factory;

    @BeforeEach
    void setUp() {
        factory = new OrderLineFactory();
    }

    /**
     * Test creating an order line with valid data.
     */
    @Test
    void testCreateOrderLineWithValidData() {
        String[] data = {"ORD001", "1", "SKU101", "3"};
        OrderLine ol = factory.create(data);

        assertNotNull(ol);
        assertEquals("ORD001", ol.getOrderId());
        assertEquals(1, ol.getLineNo());
        assertEquals("SKU101", ol.getSKU());
        assertEquals(3, ol.getRequestedQty());
    }

    /**
     * Trimming: fields with surrounding spaces are accepted.
     */
    @Test
    void testCreateOrderLineTrimsFields() {
        String[] data = {"  ORD001  ", "  2 ", "  SKU-XYZ  ", "  5 "};
        OrderLine ol = factory.create(data);

        assertEquals("ORD001", ol.getOrderId());
        assertEquals(2, ol.getLineNo());
        assertEquals("SKU-XYZ", ol.getSKU());
        assertEquals(5, ol.getRequestedQty());
    }

    /**
     * Non-integer lineNo should throw.
     */
    @Test
    void testCreateOrderLineWithInvalidLineNoFormat() {
        String[] badLineNo = {"ORD001", "not-an-int", "SKU101", "3"};
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> factory.create(badLineNo));
        assertTrue(ex.getMessage().toLowerCase().contains("lineno"));
    }

    /**
     * Non-integer qty should throw.
     */
    @Test
    void testCreateOrderLineWithInvalidQtyFormat() {
        String[] badQty = {"ORD001", "1", "SKU101", "three"};
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> factory.create(badQty));
        assertTrue(ex.getMessage().toLowerCase().contains("expected an integer"));
    }

    /**
     * Zero or negative values are rejected by OrderLine creator (wrapped by factory).
     */
    @Test
    void testCreateOrderLineWithNonPositiveLineNo() {
        String[] zeroLineNo = {"ORD001", "0", "SKU101", "3"};
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> factory.create(zeroLineNo));
        assertTrue(ex.getMessage().toLowerCase().contains("lineno"));
    }

    @Test
    void testCreateOrderLineWithNonPositiveQty() {
        String[] zeroQty = {"ORD001", "1", "SKU101", "0"};
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> factory.create(zeroQty));
        assertTrue(ex.getMessage().toLowerCase().contains("quantity"));
    }

    /**
     * Empty/blank orderId or SKU are rejected by OrderLine ctor (wrapped by factory).
     */
    @Test
    void testCreateOrderLineWithEmptyOrderId() {
        String[] emptyOrderId = {"", "1", "SKU101", "3"};
        assertThrows(IllegalArgumentException.class, () -> factory.create(emptyOrderId));
    }

    @Test
    void testCreateOrderLineWithWhitespaceOrderId() {
        String[] wsOrderId = {"   ", "1", "SKU101", "3"};
        assertThrows(IllegalArgumentException.class, () -> factory.create(wsOrderId));
    }

    @Test
    void testCreateOrderLineWithEmptySKU() {
        String[] emptySku = {"ORD001", "1", "", "3"};
        assertThrows(IllegalArgumentException.class, () -> factory.create(emptySku));
    }

    @Test
    void testCreateOrderLineWithWhitespaceSKU() {
        String[] wsSku = {"ORD001", "1", "   ", "3"};
        assertThrows(IllegalArgumentException.class, () -> factory.create(wsSku));
    }

    /**
     * Null/insufficient arrays should throw (factory-level validation).
     */
    @Test
    void testCreateOrderLineWithNullData() {
        assertThrows(IllegalArgumentException.class, () -> factory.create(null));
    }

    @Test
    void testCreateOrderLineWithInsufficientData() {
        String[] insufficient = {"ORD001", "1", "SKU101"}; // missing qty
        assertThrows(IllegalArgumentException.class, () -> factory.create(insufficient));
    }

    @Test
    void testCreateOrderLineWithEmptyArray() {
        String[] empty = {};
        assertThrows(IllegalArgumentException.class, () -> factory.create(empty));
    }

    @Test
    void testValidateWithValidData() {
        String[] valid = {"ORD001", "1", "SKU101", "3"};
        assertTrue(factory.validate(valid));
    }

    @Test
    void testValidateWithNullData() {
        assertFalse(factory.validate(null));
    }

    @Test
    void testValidateWithInsufficientData() {
        String[] insufficient = {"ORD001", "1", "SKU101"};
        assertFalse(factory.validate(insufficient));
    }

    @Test
    void testValidateWithEmptyOrderId() {
        String[] data = {"", "1", "SKU101", "3"};
        assertFalse(factory.validate(data));
    }

    @Test
    void testValidateWithNullOrderId() {
        String[] data = {null, "1", "SKU101", "3"};
        assertFalse(factory.validate(data));
    }

    @Test
    void testValidateWithEmptyLineNo() {
        String[] data = {"ORD001", "", "SKU101", "3"};
        assertFalse(factory.validate(data));
    }

    @Test
    void testValidateWithEmptySKU() {
        String[] data = {"ORD001", "1", "", "3"};
        assertFalse(factory.validate(data));
    }

    @Test
    void testValidateWithEmptyQty() {
        String[] data = {"ORD001", "1", "SKU101", ""};
        assertFalse(factory.validate(data));
    }

    @Test
    void testValidateWithWhitespaceOnlyFields() {
        String[] data = {"   ", "  ", "   ", "  "};
        assertFalse(factory.validate(data));
    }
}

