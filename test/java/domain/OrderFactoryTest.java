package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the OrderFactory class.
 * Tests order factory functionality including creation and validation of orders from data arrays.
 */
public class OrderFactoryTest {

    private OrderFactory orderFactory;

    @BeforeEach
    void setUp() {
        orderFactory = new OrderFactory();
    }

    /**
     * Test creating an order with valid data.
     */
    @Test
    void testCreateOrderWithValidData() {
        String[] validData = {"ORD001", "2025-12-25T10:30:00", "0"};
        Order order = orderFactory.create(validData);

        assertNotNull(order);
        assertEquals("ORD001", order.getOrderId());
        assertEquals(LocalDateTime.of(2025, 12, 25, 10, 30), order.getDueDate());
        assertEquals(0, order.getPriority());
    }

    /**
     * Test creating order with different priority levels.
     */
    @Test
    void testCreateOrderWithDifferentPriorities() {
        String[] lowPriorityData = {"ORD002", "2025-12-26T14:15:00", "3"};
        String[] mediumPriorityData = {"ORD003", "2025-12-27T16:45:00", "2"};

        Order lowOrder = orderFactory.create(lowPriorityData);
        Order mediumOrder = orderFactory.create(mediumPriorityData);

        assertEquals(3, lowOrder.getPriority());
        assertEquals(2, mediumOrder.getPriority());
    }

    /**
     * Test creating order with null data throws exception.
     */
    @Test
    void testCreateOrderWithNullData() {
        assertThrows(IllegalArgumentException.class, () -> orderFactory.create(null));
    }

    /**
     * Test creating order with insufficient data throws exception.
     */
    @Test
    void testCreateOrderWithInsufficientData() {
        String[] insufficientData = {"ORD001", "2025-12-25T10:30:00"};
        assertThrows(IllegalArgumentException.class, () -> orderFactory.create(insufficientData));
    }

    /**
     * Test creating order with empty data array throws exception.
     */
    @Test
    void testCreateOrderWithEmptyData() {
        String[] emptyData = {};
        assertThrows(IllegalArgumentException.class, () -> orderFactory.create(emptyData));
    }

    /**
     * Test creating order with invalid date format throws exception.
     */
    @Test
    void testCreateOrderWithInvalidDateFormat() {
        String[] invalidDateData = {"ORD001", "invalid-date", "0"};
        assertThrows(IllegalArgumentException.class, () -> orderFactory.create(invalidDateData));
    }

    /**
     * Test creating order with empty orderId throws exception.
     */
    @Test
    void testCreateOrderWithEmptyOrderId() {
        String[] emptyOrderIdData = {"", "2025-12-25T10:30:00", "0"};
        assertThrows(IllegalArgumentException.class, () -> orderFactory.create(emptyOrderIdData));
    }

    /**
     * Test creating order with whitespace-only orderId throws exception.
     */
    @Test
    void testCreateOrderWithWhitespaceOrderId() {
        String[] whitespaceOrderIdData = {"   ", "2025-12-25T10:30:00", "0"};
        assertThrows(IllegalArgumentException.class, () -> orderFactory.create(whitespaceOrderIdData));
    }

    /**
     * Test creating order with empty priority throws exception.
     */
    @Test
    void testCreateOrderWithEmptyPriority() {
        String[] emptyPriorityData = {"ORD001", "2025-12-25T10:30:00", ""};
        assertThrows(IllegalArgumentException.class, () -> orderFactory.create(emptyPriorityData));
    }

    /**
     * Test validation with valid data returns true.
     */
    @Test
    void testValidateWithValidData() {
        String[] validData = {"ORD001", "2025-12-25T10:30:00", "HIGH"};
        assertTrue(orderFactory.validate(validData));
    }

    /**
     * Test validation with null data returns false.
     */
    @Test
    void testValidateWithNullData() {
        assertFalse(orderFactory.validate(null));
    }

    /**
     * Test validation with insufficient data returns false.
     */
    @Test
    void testValidateWithInsufficientData() {
        String[] insufficientData = {"ORD001", "2025-12-25T10:30:00"};
        assertFalse(orderFactory.validate(insufficientData));
    }

    /**
     * Test validation with empty orderId returns false.
     */
    @Test
    void testValidateWithEmptyOrderId() {
        String[] emptyOrderIdData = {"", "2025-12-25T10:30:00", "0"};
        assertFalse(orderFactory.validate(emptyOrderIdData));
    }

    /**
     * Test validation with null orderId returns false.
     */
    @Test
    void testValidateWithNullOrderId() {
        String[] nullOrderIdData = {null, "2025-12-25T10:30:00", "HIGH"};
        assertFalse(orderFactory.validate(nullOrderIdData));
    }

    /**
     * Test validation with empty priority returns false.
     */
    @Test
    void testValidateWithEmptyPriority() {
        String[] emptyPriorityData = {"ORD001", "2025-12-25T10:30:00", ""};
        assertFalse(orderFactory.validate(emptyPriorityData));
    }

    /**
     * Test validation with null priority returns false.
     */
    @Test
    void testValidateWithNullPriority() {
        String[] nullPriorityData = {"ORD001", "2025-12-25T10:30:00", null};
        assertFalse(orderFactory.validate(nullPriorityData));
    }
}
