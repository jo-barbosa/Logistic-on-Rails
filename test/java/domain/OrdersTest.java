package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.Map;
import java.util.PriorityQueue;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Orders class.
 */
public class OrdersTest {

    private Orders orders;
    private LocalDateTime now = LocalDateTime.of(2025, 1, 1, 10, 0);

    @BeforeEach
    void setUp() {
        orders = new Orders();
    }

    private static LocalDateTime future(int days) {
        return LocalDateTime.now().plusDays(days).withNano(0);
    }

    private static String[] orderData (String id, String dueISO, String priority) {
        return new String[] {id, dueISO, priority};
    }

    private static String[] lineData (String id, String lineNo, String sku, String qty) {
        return new String[]{id, lineNo, sku, qty};
    }

    @Test
    void isDuplicateOrderId_trueFalse_andCaseInsensitive() {
        orders.loadOrder(new String[]{"abc", "2025-01-01T09:00:00", "0"});
        assertTrue(orders.isDuplicateOrderId("ABC"));
        assertTrue(orders.isDuplicateOrderId("aBc"));
        assertFalse(orders.isDuplicateOrderId("DEF"));
    }

    @Test
    void testLoadOrderAddsNewOrder() {
        orders.loadOrder(orderData("ORD001", "2025-12-25T10:30:00", "1"));

        Order fetched = orders.getOrderById("ORD001");
        assertNotNull(fetched);

        LinkedList<OrderLine> lines = orders.getOrderLines("ORD001");
        assertNotNull(lines);
        assertTrue(lines.isEmpty());

        Map<String, Order> map = orders.getOrders();
        assertEquals(1, map.size());
    }

    @Test
    void testLoadOrderRejectsDuplicateOrderId() {
        orders.loadOrder(orderData("ORD001", "2025-12-25T10:30:00", "1"));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> orders.loadOrder(orderData("ORD001", "2025-12-26T12:00:00", "2"))
        );
        assertTrue(ex.getMessage().toLowerCase().contains("duplicate"));
    }

    @Test
    void testIsDuplicateOrderIdWorksCaseInsensitive() {
        orders.loadOrder(orderData("ord001", "2025-12-25T10:30:00", "1"));
        assertTrue(orders.isDuplicateOrderId("ORD001"));
        assertTrue(orders.isDuplicateOrderId("Ord001"));
        assertFalse(orders.isDuplicateOrderId("ORD002"));
    }


    @Test
    void testGetOrderFindsCaseInsensitive() {
        orders.loadOrder(orderData("ord002", "2025-01-01T09:00:00", "0"));
        Order found = orders.getOrderById("ORD002");
        assertNotNull(found);
        assertEquals("ORD002", found.getOrderId());
    }

    @Test
    void testGetOrderThrowsWhenNotFound() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> orders.getOrderById("MISSING")
        );
        assertTrue(ex.getMessage().toLowerCase().contains("not found"));
    }


    @Test
    void testLoadOrderLineAddsLineToExistingOrder() {
        orders.loadOrder(orderData("ORD001", "2025-12-25T10:30:00", "1"));
        orders.loadOrderLine(lineData("ORD001", "1", "SKU101", "3"));

        LinkedList<OrderLine> lines = orders.getOrderLines("ORD001");
        assertEquals(1, lines.size());
        OrderLine ol = lines.getFirst();
        assertEquals("ORD001", ol.getOrderId());
        assertEquals(1, ol.getLineNo());
        assertEquals("SKU101", ol.getSKU());
        assertEquals(3, ol.getRequestedQty());
    }

    @Test
    void testLoadOrderLineRejectsDuplicateLineNoWithinOrder() {
        orders.loadOrder(orderData("ORD001", "2025-12-25T10:30:00", "1"));

        orders.loadOrderLine(lineData("ORD001", "1", "SKU101", "3"));
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> orders.loadOrderLine(lineData("ORD001", "1", "SKU999", "5"))
        );
        assertTrue(ex.getMessage().toLowerCase().contains("duplicate"));
        assertTrue(ex.getMessage().toLowerCase().contains("lineno"));
    }

    @Test
    void testLoadOrderLineAllowsSameLineNoInDifferentOrders() {
        orders.loadOrder(orderData("ORD001", "2025-12-25T10:30:00", "1"));
        orders.loadOrder(orderData("ORD002", "2025-12-26T10:30:00", "2"));

        orders.loadOrderLine(lineData("ORD001", "1", "SKU101", "3"));
        assertDoesNotThrow(() -> orders.loadOrderLine(lineData("ORD002", "1", "SKU202", "4")));
    }

    @Test
    void testLoadOrderLineThrowsWhenOrderIdUnknown() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> orders.loadOrderLine(lineData("NOPE", "1", "SKU101", "3"))
        );
        assertTrue(ex.getMessage().toLowerCase().contains("not found"));
    }


    @Test
    void testTryAddOrderLine() {
        orders.loadOrder(orderData("ORD001", "2025-12-25T10:30:00", "1"));
        orders.loadOrderLine(lineData("ORD001", "2", "SKU-A", "1"));

        Order order = orders.getOrderById("ORD001");
        OrderLine candidateSameNo = new OrderLine("ORD001", 2, "SKU-B", 9);
        OrderLine candidateDifferentNo = new OrderLine("ORD001", 3, "SKU-C", 1);

        assertFalse(order.tryAddOrderLine(candidateSameNo));
        assertTrue(order.tryAddOrderLine(candidateDifferentNo));
    }


    @Test
    void testGetOrderLinesReturnsLiveList() {
        orders.loadOrder(orderData("ORD001", "2025-12-25T10:30:00", "1"));
        orders.loadOrderLine(lineData("ORD001", "1", "SKU101", "3"));
        orders.loadOrderLine(lineData("ORD001", "2", "SKU102", "5"));

        LinkedList<OrderLine> lines = orders.getOrderLines("ORD001");
        assertEquals(2, lines.size());
        assertEquals(1, lines.get(0).getLineNo());
        assertEquals(2, lines.get(1).getLineNo());
    }

    @Test
    void testGetOrdersExposesMapWithEntries() {
        orders.loadOrder(orderData("ORD001", "2025-12-25T10:30:00", "1"));
        orders.loadOrder(orderData("ORD002", "2025-12-26T12:00:00", "2"));

        Map<String, Order> map = orders.getOrders();
        assertEquals(2, map.size());
    }

    @Test
    void getOrderLines_throwsOnNullOrBlank() {
        assertThrows(IllegalArgumentException.class, () -> orders.getOrderLines(null));
        assertThrows(IllegalArgumentException.class, () -> orders.getOrderLines(" "));
    }

    @Test
    void getOrderById_throwsOnNullOrBlank() {
        assertThrows(IllegalArgumentException.class, () -> orders.getOrderById(null));
        assertThrows(IllegalArgumentException.class, () -> orders.getOrderById(""));
    }

    @Test
    void loadOrderLine_allowsCaseInsensitiveOrderId() {
        orders.loadOrder(new String[]{"ordX", "2025-12-25T10:30:00", "1"});
        assertDoesNotThrow(() -> orders.loadOrderLine(new String[]{"ORDx", "1", "SKU101", "2"}));
        assertEquals(1, orders.getOrderLines("ORDX").size());
    }

    @Test
    void loadOrder_duplicateMessageHasOrderId() {
        orders.loadOrder(new String[]{"ORD123", "2025-12-25T10:30:00", "1"});
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> orders.loadOrder(new String[]{"ord123", "2025-12-26T10:30:00", "2"}));
        String msg = ex.getMessage().toLowerCase();
        assertAll(
                () -> assertTrue(msg.contains("duplicate")),
                () -> assertTrue(msg.contains("ord123")) // case-insensitive duplicate should include the id
        );
    }

    @Test
    void loadOrderLine_sameLineNoSameOrder_rejected_differentOrder_allowed() {
        orders.loadOrder(new String[]{"A", "2025-12-25T10:30:00", "1"});
        orders.loadOrder(new String[]{"B", "2025-12-26T10:30:00", "1"});

        orders.loadOrderLine(new String[]{"A", "1", "SKU1", "1"});

        assertThrows(IllegalArgumentException.class, () ->
                orders.loadOrderLine(new String[]{"A", "1", "SKU2", "2"}));

        assertDoesNotThrow(() ->
                orders.loadOrderLine(new String[]{"B", "1", "SKU3", "3"}));
    }


    @Test
    void isDuplicateOrderId_nullInput_behavior() {
        assertThrows(NullPointerException.class, () -> orders.isDuplicateOrderId(null));
    }

    @Test
    void getOrderById_errorMessageContainsId() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> orders.getOrderById("NO_SUCH"));
        assertTrue(ex.getMessage().contains("NO_SUCH"));
    }

    @Test
    void testOrderInsertionForProcessingDifferentPriorities() {
        // Given three orders:
        //  - same priority (1)
        //  - ORD00001 is due today (earliest date)
        //  - ORD00002 and 3 share the same later due date; tie breaks by orderId ASC
        Orders ordersTest = new Orders();
        ordersTest.loadOrder(orderData("ORD00001", "2025-12-25T10:30:00", "2"));
        ordersTest.loadOrder(orderData("ORD00002", "2025-12-26T12:00:00", "3"));
        ordersTest.loadOrder(orderData("ORD00003", "2025-12-26T12:00:00", "1"));

        PriorityQueue<Order> pq = ordersTest.getPendingOrders();
        assertEquals("ORD00003", pq.poll().getOrderId());
        assertEquals("ORD00001", pq.poll().getOrderId());
        assertEquals("ORD00002", pq.poll().getOrderId());
        assertTrue(pq.isEmpty());
    }

    @Test
    void testOrderInsertionForProcessingSamePriority() {
        // Given three orders:
        //  - same priority (1)
        //  - ORD00001 is due today (earliest date)
        //  - ORD00002 and 3 share the same later due date; tie breaks by orderId ASC
        Orders ordersTest = new Orders();
        ordersTest.loadOrder(orderData("ORD00001", "2025-12-25T10:30:00", "1"));
        ordersTest.loadOrder(orderData("ORD00002", "2025-12-26T12:00:00", "1"));
        ordersTest.loadOrder(orderData("ORD00003", "2025-12-26T12:00:00", "1"));

        PriorityQueue<Order> pq = ordersTest.getPendingOrders();
        assertEquals("ORD00001", pq.poll().getOrderId());
        assertEquals("ORD00002", pq.poll().getOrderId());
        assertEquals("ORD00003", pq.poll().getOrderId());
        assertTrue(pq.isEmpty());
    }

    @Test
    void testOrderInsertionForProcessingSamePriorityAndDate() {
        // Given three orders:
        //  - same priority (1)
        //  - same due date
        //  - tie breaks by orderId ASC
        Orders ordersTest = new Orders();
        ordersTest.loadOrder(orderData("ORD00001", "2025-12-25T10:30:00", "1"));
        ordersTest.loadOrder(orderData("ORD00002", "2025-12-25T10:30:00", "1"));
        ordersTest.loadOrder(orderData("ORD00003", "2025-12-25T10:30:00", "1"));

        PriorityQueue<Order> pq = ordersTest.getPendingOrders();
        assertEquals("ORD00001", pq.poll().getOrderId(), "earliest due date first");
        assertEquals("ORD00002", pq.poll().getOrderId(), "tie on date -> ID ASC");
        assertEquals("ORD00003", pq.poll().getOrderId(), "tie on date -> ID ASC");
        assertTrue(pq.isEmpty());
    }


}

