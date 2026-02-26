package mapper;

import dto.OrderDTO;
import domain.Order;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class OrderMapperTest {

    private final OrderMapper mapper = new OrderMapper();

    @Test
    void toOrderDTO_mapsOrderId() {
        // Adjust constructor if your Order signature differs
        Order order = new Order("ORD0001", LocalDateTime.of(2030, 12, 25, 10, 30), 1);

        OrderDTO dto = mapper.toOrderDTO(order);

        assertNotNull(dto);
        assertEquals("ORD0001", dto.orderId);
        assertEquals(dto.toString(), order.getOrderId());
    }

    @Test
    void toOrderDTO_nullOrder_throwsNpe() {
        assertThrows(IllegalArgumentException.class, () -> mapper.toOrderDTO(null));
    }
}
