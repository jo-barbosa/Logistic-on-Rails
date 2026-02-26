package mapper;

import dto.WarehouseDTO;
import domain.Warehouse;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WarehouseMapperTest {

    private final WarehouseMapper mapper = new WarehouseMapper();

    @Test
    void toDTO_single_mapsId() {
        Warehouse w = new Warehouse("W1");

        WarehouseDTO dto = mapper.toDTO(w);

        assertEquals("W1", dto.getWarehouseId());
        assertEquals("W1", dto.toString());
    }

    @Test
    void toDTO_list_preservesOrder_andMapsAll() {
        List<Warehouse> warehouses = new ArrayList<>();
        warehouses.add(new Warehouse("W2"));
        warehouses.add(new Warehouse("W1"));
        warehouses.add(new Warehouse("W3"));

        var dtos = mapper.toDTO(warehouses);

        assertEquals(3, dtos.size());
        assertEquals(List.of("W2", "W1", "W3"),
                dtos.stream().map(WarehouseDTO::getWarehouseId).toList());
    }

    @Test
    void toDTO_emptyCollection() {
        assertThrows(IllegalArgumentException.class, () -> mapper.toDTO(new ArrayList<>()));
    }

    @Test
    void toDTO_nullWarehouse_throws() {
        assertThrows(IllegalArgumentException.class, () -> mapper.toDTO((Warehouse) null));
    }

}
