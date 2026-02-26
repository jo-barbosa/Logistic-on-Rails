package mapper;

import dto.WarehouseDTO;
import domain.Warehouse;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class WarehouseMapper {

    public WarehouseDTO toDTO(Warehouse w) {
        if (w == null) {
            throw new IllegalArgumentException("Warehouse cannot be null");
        }
        return new WarehouseDTO(w.getWarehouseId());
    }
    public List<WarehouseDTO> toDTO(Collection<Warehouse> list) {
        if (list == null || list.isEmpty()) {
            throw new IllegalArgumentException("Warehouse collection cannot be null");
        }
        List<WarehouseDTO> dtos = new ArrayList<>();
        for (Warehouse w : list) {
            dtos.add(toDTO(w));
        }
        return dtos;
    }
}
