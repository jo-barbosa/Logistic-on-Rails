package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.LinkedList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Order class.
 * Tests  {@code Order} functionality.
 */
public class OrderTest {

    private Order orderA;
    private Order orderB;
    private Order orderC;
    private Order orderD;
    private LocalDateTime dueDateA;
    private LocalDateTime dueDateB;
    private LocalDateTime dueDateC;

    @BeforeEach
    public void setUp() {
        dueDateA = LocalDateTime.of(2030, 12, 25, 10, 30);
        dueDateB = LocalDateTime.of(2028, 11, 3, 9, 20);
        dueDateC = LocalDateTime.of(2028, 10, 2, 1, 10);
        orderA = new Order("ORD001", dueDateA, 0);
        orderB = new Order("ORD002", dueDateB, 1);
        orderC = new Order("ORD003", dueDateB, 2);
        orderD = new Order("ORD004", dueDateC, 0);
    }

    private static LocalDateTime future(int days) {
        return LocalDateTime.now().plusDays(days).withNano(0);
    }

    @Test
    void constructor_ok() {
        Order o = new Order("ORD001", future(10), 1);
        assertAll(
                () -> assertEquals("ORD001", o.getOrderId()),
                () -> assertEquals(1, o.getPriority()),
                () -> assertTrue(o.getDueDate().isAfter(LocalDateTime.now()))
        );
    }

    @Test
    void constructor_nullOrderId_throws() {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> new Order(null, dueDateB, 1));
        assertTrue(ex.getMessage().toLowerCase().contains("orderid"));
    }

    @Test
    void constructor_emptyOrderId_throws() {
        assertThrows(IllegalArgumentException.class, () -> new Order("   ", dueDateA, 1));
    }

    @Test
    void constructor_nullDueDate_throws() {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> new Order("ORD001", null, 1));
        assertTrue(ex.getMessage().toLowerCase().contains("duedate"));
    }

//    @Test
//    void constructor_pastDueDate_throws() {
//        LocalDateTime past = LocalDateTime.now().minusMinutes(1);
//        IllegalArgumentException ex =
//                assertThrows(IllegalArgumentException.class, () -> new Order("ORD001", past, 1));
//        assertTrue(ex.getMessage().toLowerCase().contains("past"));
//    }

    @Test
    void constructor_priorityLessThanOne_throws() {
        assertThrows(IllegalArgumentException.class, () -> new Order("ORD001", future(1), -5));
    }

    @Test
    public void testGetOrderId() {
        assertEquals("ORD001", orderA.getOrderId());
        assertEquals("ORD002", orderB.getOrderId());
        assertEquals("ORD003", orderC.getOrderId());
    }

    @Test
    public void testGetOrderIdInteger() {
        assertEquals(1, orderA.getOrderIdInteger());
        assertEquals(2, orderB.getOrderIdInteger());
        assertEquals(3, orderC.getOrderIdInteger());
    }

    @Test
    public void testSetOrderId() {
        orderA.setOrderId("ORD005");
        assertEquals("ORD005", orderA.getOrderId());
        orderA.setOrderId("ORD001");
        assertNotEquals("ORD005", orderA.getOrderId());
        orderA.setOrderId("ORD001");
        assertEquals("ORD001", orderA.getOrderId());
    }

    @Test
    public void testGetDueDate() {
        assertEquals(dueDateA, orderA.getDueDate());
        assertEquals(dueDateB, orderB.getDueDate());
        assertNotEquals(dueDateC, orderB.getDueDate());
    }

    @Test
    public void testSetDueDate() {
        orderA.setDueDate(dueDateB);
        assertEquals(dueDateB, orderA.getDueDate());
        orderA.setDueDate(dueDateA);
        assertNotEquals(dueDateB, orderA.getDueDate());
    }

    @Test
    public void testGetPriority() {
        assertEquals(0, orderA.getPriority());
        assertEquals(1, orderB.getPriority());
        assertNotEquals(0, orderC.getPriority());
    }

    @Test
    public void testEquals() {
        assertTrue(orderA.equals(orderA));
        assertFalse(orderA.equals(orderB));
        orderB.setDueDate(orderA.getDueDate());
        orderB.setPriority(orderA.getPriority());
        orderB.setOrderId(orderA.getOrderId());
        assertTrue(orderA.equals(orderB));
        orderB.setDueDate(dueDateB);
        orderB.setPriority(1);
        orderB.setOrderId("ORD002");
        assertFalse(orderA.equals(orderB));
    }


    @Test
    public void testCompareTo() {
        Order high = new Order("ORD001", future(3), 0);
        Order low = new Order("ORD002", future(1), 1);

        assertTrue(high.compareTo(low) < 0);
        assertTrue(low.compareTo(high) > 0);

        orderB.setPriority(0);
        assertTrue(high.compareTo(low) < 0);

        orderB.setDueDate(future(3));
        assertTrue(high.compareTo(low) < 0);
        assertTrue(high.compareTo(high) == 0);
    }

    @Test
    void testTryAddOrderLine() {
        Order order = new Order("ORD001", future(3), 0);
        OrderLine line1 = new OrderLine("ORD001", 1, "SKU101", 3 );
        OrderLine line2 = new OrderLine("ORD001", 1, "SKU102", 3 );
        OrderLine line3 = new OrderLine("ORD001", 2, "SKU103", 3 );
        assertTrue(order.tryAddOrderLine(line1));
        assertFalse(order.tryAddOrderLine(line2));
        assertTrue(order.tryAddOrderLine(line3));
    }

    @Test
    void testLineInsertionOrder() {
        Order order = new Order("ORD001", future(3), 0);
        OrderLine line1 = new OrderLine("ORD001", 3, "SKU003", 2 );
        OrderLine line2 = new OrderLine("ORD001", 1, "SKU001", 4 );
        OrderLine line3 = new OrderLine("ORD001", 4, "SKU004", 1 );
        OrderLine line4 = new OrderLine("ORD001", 2, "SKU002", 3 );
        assertTrue(order.tryAddOrderLine(line1));
        assertTrue(order.tryAddOrderLine(line2));
        assertTrue(order.tryAddOrderLine(line3));
        assertTrue(order.tryAddOrderLine(line4));

        LinkedList<OrderLine> orderLines = order.getOrderLines();
        int expectedNo = 1;
        for (OrderLine orderLine : orderLines) {
            assertEquals(expectedNo, orderLine.getLineNo());
            assertEquals("SKU00" + expectedNo, orderLine.getSKU());
            assertEquals(5 - expectedNo, orderLine.getRequestedQty());
            expectedNo++;
        }

    }

    @Test
    void testGetOrderLines() {
        Order order = new Order("ORD001", future(3), 0);
        assertEquals(0, order.getOrderLines().size());

        OrderLine line1 = new OrderLine("ORD001", 1, "SKU101", 3 );
        OrderLine line2 = new OrderLine("ORD001", 2, "SKU102", 3 );
        OrderLine line3 = new OrderLine("ORD001", 3, "SKU103", 3 );

        order.tryAddOrderLine(line1);
        assertEquals(1, order.getOrderLines().size());
        order.tryAddOrderLine(line2);
        assertEquals(2, order.getOrderLines().size());
        order.tryAddOrderLine(line3);
        assertEquals(3, order.getOrderLines().size());

    }

    @Test
    void testIsProcessed() {
        Order order = new Order("ORD001", future(3), 0);
        assertFalse(order.isProcessed());
    }

    @Test
    void testMarkProcessed() {
        Order order = new Order("ORD001", future(3), 0);
        order.markProcessed();
        assertTrue(order.isProcessed());

        order.markProcessed();
        assertTrue(order.isProcessed());
    }

    @Test
    void testGetOrderLineByLineNo() {
        Order order = new Order("ORD001", future(3), 0);
        assertThrows(IllegalArgumentException.class, () -> order.getOrderLineByLineNo(1));
        OrderLine line1 = new OrderLine("ORD001", 1, "SKU101", 3 );
        OrderLine line2 = new OrderLine("ORD001", 2, "SKU102", 3 );
        OrderLine line3 = new OrderLine("ORD001", 3, "SKU103", 3 );
        order.tryAddOrderLine(line1);
        assertDoesNotThrow(() -> order.getOrderLineByLineNo(1));
        assertEquals(line1, order.getOrderLineByLineNo(1));
        assertEquals(1, order.getOrderLines().size());
        assertThrows(IllegalArgumentException.class, () -> order.getOrderLineByLineNo(-5));
        assertThrows(IllegalArgumentException.class, () -> order.getOrderLineByLineNo(0));
        order.tryAddOrderLine(line2);
        order.tryAddOrderLine(line3);
        assertEquals(line2, order.getOrderLineByLineNo(2));
        assertEquals(line3, order.getOrderLineByLineNo(3));
        assertThrows(IllegalArgumentException.class, () -> order.getOrderLineByLineNo(17));
    }

    @Test
    void testHashCode() {
        Order order = new Order("ORD001", future(3), 0);
        Order order2 = new Order("ORD001", future(6), 0);
        Order order3 = new Order("ORD002", future(3), 1);
        assertEquals(order.hashCode(), order2.hashCode());
        assertNotEquals(order.hashCode(), order3.hashCode());
        assertEquals(order.hashCode(), order.hashCode());
        assertNotEquals(order2.hashCode(), order3.hashCode());
        String s = "ORD001";
        assertNotEquals(order.hashCode(), s.hashCode());
    }

}
