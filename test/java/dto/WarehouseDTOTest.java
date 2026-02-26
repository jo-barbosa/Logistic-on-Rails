package dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WarehouseDTOTest {

    @Test
    void constructor_setsField_getter_returnsSame() {
        WarehouseDTO dto = new WarehouseDTO("W1");
        assertEquals("W1", dto.getWarehouseId());
    }


    @Test
    void constructor_null() {
        assertThrows(IllegalArgumentException.class, () -> new WarehouseDTO(null));

    }

    @Test
    void allowsEmptyId() {
        assertThrows(IllegalArgumentException.class, () -> new WarehouseDTO(""));
    }

    @Test
    void testToString() {
        WarehouseDTO a = new WarehouseDTO("W1");
        assertEquals("W1", a.toString());
    }

    @Test
    void testGetWarehouseId() {
        WarehouseDTO a = new WarehouseDTO("W1");
        assertEquals("W1", a.getWarehouseId());
    }
}