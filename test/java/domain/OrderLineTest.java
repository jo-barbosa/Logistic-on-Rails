package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class OrderLineTest {

    private OrderLine orderLineA;
    private OrderLine orderLineB;
    private OrderLine orderLineC;
    private OrderLine orderLineD;
    private Box boxA;
    private Box boxB;

    @BeforeEach
    public void setUp() {
        orderLineA = new OrderLine("ORD001", 1, "SKU101", 3);
        orderLineB = new OrderLine("ORD001", 2, "SKU102", 3);
        orderLineC = new OrderLine("ORD002", 1, "SKU101", 10);
        orderLineD = new OrderLine("ORD002", 2, "SKU115", 3);
        boxA = new Box("BOX001", "SKU001", 100, Optional.of(LocalDate.of(2026, 12, 31)), LocalDateTime.of(2024, 1, 1, 10, 0, 0));
        boxA = new Box("BOX002", "SKU003", 100, Optional.of(LocalDate.of(2026, 12, 31)), LocalDateTime.of(2024, 1, 1, 10, 0, 0));

    }

    @Test
    public void testGetOrderId() {
        assertEquals("ORD001", orderLineA.getOrderId());
        assertEquals("ORD002", orderLineC.getOrderId());
        }

    @Test
    public void testGetLineNo() {
        assertEquals(1, orderLineA.getLineNo());
        assertEquals(2, orderLineB.getLineNo());
        }

    @Test
    public void testGetSKU() {
        assertEquals("SKU101", orderLineA.getSKU());
        assertEquals("SKU115", orderLineD.getSKU());
        }

    @Test
    public void testGetRequestedQty() {
        assertEquals(3, orderLineA.getRequestedQty());
        assertEquals(10, orderLineC.getRequestedQty());
    }


    @Test
    public void testEquals() {

        OrderLine sameAsA = new OrderLine("ORD001", 1, "XYZ", 99);
        assertTrue(orderLineA.equals(sameAsA));
        assertFalse(orderLineA.equals(orderLineB));
        assertFalse(orderLineA.equals(orderLineC));
        assertTrue(orderLineA.equals(orderLineA));
        assertTrue(orderLineA.equals(sameAsA) && sameAsA.equals(orderLineA));
        assertFalse(orderLineA.equals(null));
        assertFalse(orderLineA.equals("not-an-orderline"));
    }

    @Test
    public void equalsAndHashCode_consistent_caseInsensitiveOrderId() {
        OrderLine a = new OrderLine("ORD001", 1, "SKU-A", 5);
        OrderLine b = new OrderLine("ord001", 1, "SKU-B", 99);

        // equality by (orderId case-insensitive, lineNo)
        assertEquals(a, b, "OrderLines with same orderId (ignore case) and lineNo must be equal");
        assertEquals(a.hashCode(), b.hashCode() );
    }

    @Test
    public void hashCode_sameForDifferentCaseOrderId_sameLineNo() {
        OrderLine upper = new OrderLine("ABC", 7, "X", 1);
        OrderLine lower = new OrderLine("abc", 7, "Y", 2);

        assertEquals(upper, lower);
        assertEquals(upper.hashCode(), lower.hashCode());
    }

    @Test
    public void hashCode_differsWhenLineNoDiffers() {
        OrderLine a = new OrderLine("ORD42", 1, "SKU002", 1);
        OrderLine b = new OrderLine("ORD42", 2, "SKU002", 1);

        assertFalse(a.equals(b));
        Set<OrderLine> set = new HashSet<>();
        set.add(a);
        set.add(b);
        assertEquals(2, set.size());
    }

    @Test
    public void hashCode_ignoresSkuAndQuantity() {
        OrderLine a = new OrderLine("ORD42", 10, "SKU-A", 1);
        OrderLine b = new OrderLine("ORD42", 10, "SKU-B", 999);

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testAllocate(){
        OrderLine line = new OrderLine("O", 1, "SKU101", 10);
        line.allocate(boxA, 4);
        line.allocate(boxB, 3);

        Map<Box, Integer> picks = line.getPicks();
        assertEquals(2, picks.size());
        assertEquals(4, picks.get(boxA));
        assertEquals(3, picks.get(boxB));

    }

    @Test
    public void testGetStatus(){
        OrderLine line = new OrderLine("O", 1, "SKU101", 10);
        assertEquals(AllocationStatus.UNPROCESSED, line.getStatus());
    }

    @Test
    public void testSetStatus() {
        OrderLine line = new OrderLine("O", 1, "SKU101", 5);

        assertEquals(AllocationStatus.UNPROCESSED, line.getStatus());

        line.setStatus(); // nothing allocated
        assertEquals(AllocationStatus.UNDISPATCHABLE, line.getStatus());

        line.allocate(boxA, 2);
        line.setStatus();

        assertEquals(AllocationStatus.PARTIAL, line.getStatus());

        line.allocate(boxB, 3);
        line.setStatus();
        assertEquals(AllocationStatus.ELIGIBLE, line.getStatus());

    }

    @Test
    public void testGetAllocatedQty(){
        OrderLine line = new OrderLine("O", 1, "SKU101", 6);
        assertEquals(0, line.getAllocatedQty());

        line.allocate(boxA, 4);
        assertEquals(4, line.getAllocatedQty());

        line.allocate(boxB, 2);
        assertEquals(6, line.getAllocatedQty());
    }


    @Test
    public void testGetPicks(){
        OrderLine line = new OrderLine("O", 1, "SKU101", 4);
        line.allocate(boxA, 1);
        line.allocate(boxB, 3);

        Map<Box,Integer> picks = line.getPicks();
        assertTrue(picks.containsKey(boxA));
        assertTrue(picks.containsKey(boxB));
        assertEquals(1, picks.get(boxA));
        assertEquals(3, picks.get(boxB));
    }


}

