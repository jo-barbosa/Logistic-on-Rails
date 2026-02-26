package dto;

import static org.junit.Assert.*;
import org.junit.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class BoxDTOTest {

    @Test
    public void testDefaultConstructor() {
        BoxDTO dto = new BoxDTO();
        assertNull(dto.getBoxId());
        assertNull(dto.getSku());
        assertEquals(0, dto.getQuantity());
        assertNull(dto.getExpiryDate());
        assertNull(dto.getReceivedAt());
        assertNull(dto.getWarehouseId());
        assertNull(dto.getAisleId());
        assertNull(dto.getBayId());
        assertFalse(dto.isPerishable());
    }

    @Test
    public void testParameterizedConstructor() {
        LocalDate expiry = LocalDate.of(2025, 12, 31);
        LocalDateTime received = LocalDateTime.of(2025, 10, 25, 10, 0);
        BoxDTO dto = new BoxDTO("B1", "SKU1", 10, expiry, received, "W1", "A1", "BAY1", true);
        assertEquals("B1", dto.getBoxId());
        assertEquals("SKU1", dto.getSku());
        assertEquals(10, dto.getQuantity());
        assertEquals(expiry, dto.getExpiryDate());
        assertEquals(received, dto.getReceivedAt());
        assertEquals("W1", dto.getWarehouseId());
        assertEquals("A1", dto.getAisleId());
        assertEquals("BAY1", dto.getBayId());
        assertTrue(dto.isPerishable());
    }

}