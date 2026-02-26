package mapper;

import static org.junit.Assert.*;
import org.junit.Test;
import domain.Box;
import dto.BoxDTO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Unit tests for BoxMapper.
 */
public class BoxMapperTest {

    /**
     * Tests the toDTO method with a valid Box object.
     */
    @Test
    public void testToDTO() {
        LocalDate expiry = LocalDate.of(2025, 12, 31);
        LocalDateTime received = LocalDateTime.of(2025, 10, 25, 10, 0);
        Box box = new Box("B1", "SKU1", 10, Optional.of(expiry), received);
        box.setWarehouseId("W1");
        box.setAisleId("A1");
        box.setBayId("BAY1");
        BoxDTO dto = BoxMapper.toDTO(box);
        assertNotNull(dto);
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

    /**
     * Tests the toDTO method with null input.
     */
    @Test
    public void testToDTOWithNull() {
        BoxDTO dto = BoxMapper.toDTO(null);
        assertNull(dto);
    }

}