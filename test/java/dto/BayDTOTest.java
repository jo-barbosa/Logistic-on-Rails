package dto;

import static org.junit.Assert.*;
import org.junit.Test;

public class BayDTOTest {

    @Test
    public void testDefaultConstructor() {
        BayDTO dto = new BayDTO();
        assertNull(dto.getBayId());
        assertNull(dto.getAisleId());
        assertNull(dto.getWarehouseId());
        assertEquals(0, dto.getCapacity());
        assertEquals(0, dto.getCurrentLoad());
    }

    @Test
    public void testParameterizedConstructor() {
        BayDTO dto = new BayDTO("B1", "A1", "W1", 10, 5);
        assertEquals("B1", dto.getBayId());
        assertEquals("A1", dto.getAisleId());
        assertEquals("W1", dto.getWarehouseId());
        assertEquals(10, dto.getCapacity());
        assertEquals(5, dto.getCurrentLoad());
    }

}