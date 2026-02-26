package dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderDTOTest {

    @Test
    void constructor_setsOrderId() {
        OrderDTO dto = new OrderDTO("ORD0001");
        assertEquals("ORD0001", dto.orderId);
    }

    @Test
    void constructor_NullOrderId() {
    assertThrows(IllegalArgumentException.class, () -> new OrderDTO(null));
    }

    @Test
    void constructor_EmptyOrderId() {
    assertThrows(IllegalArgumentException.class, () -> new OrderDTO(""));
    }

    @Test
    void testToString() {
        OrderDTO dto = new OrderDTO("ORD0001");
        assertEquals("ORD0001", dto.toString());
    }
}
