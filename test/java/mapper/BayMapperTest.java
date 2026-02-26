package mapper;

import static org.junit.Assert.*;
import org.junit.Test;
import domain.Bay;
import dto.BayDTO;

/**
 * Unit tests for BayMapper.
 */
public class BayMapperTest {

    /**
     * Tests the toDTO method with a valid Bay object.
     */
    @Test
    public void testToDTO() {
        Bay bay = new Bay("W1", "A1", "B1", 10);
        BayDTO dto = BayMapper.toDTO(bay);
        assertNotNull(dto);
        assertEquals("B1", dto.getBayId());
        assertEquals("A1", dto.getAisleId());
        assertEquals("W1", dto.getWarehouseId());
        assertEquals(10, dto.getCapacity());
        assertEquals(0, dto.getCurrentLoad());
    }

    /**
     * Tests the toDTO method with null input.
     */
    @Test
    public void testToDTOWithNull() {
        BayDTO dto = BayMapper.toDTO(null);
        assertNull(dto);
    }

}