package controller;

import dto.WarehouseDTO;
import repos.WMSRepository;
import domain.Warehouse;
import mapper.WarehouseMapper;

import java.util.Collection;
import java.util.List;

public class SelectWarehouseController {
    private WMSRepository repository;
    private final WarehouseMapper mapper = new WarehouseMapper();
    String warehouseId;

    public SelectWarehouseController() {
        repository = WMSRepository.getInstance();
    }

    /** Returns warehouses as DTOs, sorted by name (stable for menus). */
    public List<WarehouseDTO> listWarehouses() {
       Collection<Warehouse> warehouseMap = repository.getWarehouses().getWarehouses();
       if (warehouseMap.isEmpty()) {
           return null;
       }
       return mapper.toDTO(warehouseMap);
    }

    /** Validates the index and returns the selected DTO. */
    public WarehouseDTO selectByIndex(List<WarehouseDTO> list, int indexOneBased) {
        if (list == null || list.isEmpty()) throw new IllegalArgumentException("No warehouses available.");
        if (indexOneBased < 1 || indexOneBased > list.size()) throw new IllegalArgumentException("Invalid index.");
        return list.get(indexOneBased - 1);
    }
}
