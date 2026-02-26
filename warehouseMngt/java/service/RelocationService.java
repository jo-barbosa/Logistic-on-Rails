package service;

import dto.BayDTO;
import dto.BoxDTO;
import repos.WMSRepository;
import domain.Bay;
import domain.Box;
import domain.Warehouse;
import domain.Warehouses;
import mapper.BayMapper;
import mapper.BoxMapper;
import tracking.MovementRegistry;

import java.util.ArrayList;
import java.util.List;

/**
 * Service responsible for relocating boxes between bays within the same warehouse.
 *
 * This service ensures that boxes are moved only if the target bay has enough capacity
 * and both the box and the target bay belong to the same warehouse. It also records
 * relocation events in the MovementRegistry.
 */
public class RelocationService {
    /**
     * Repository for accessing warehouse data.
     */
    WMSRepository wmsRepository;

    /**
     * Registry for tracking box movements.
     */
    MovementRegistry movementRegistry;

    Warehouses warehouses;

    List<Bay> bays = new ArrayList<>();

    /**
     * Constructs a new RelocationService using singleton instances of
     * WMSRepository and MovementRegistry.
     */
    public RelocationService() {
        this.wmsRepository = WMSRepository.getInstance();
        this.movementRegistry = MovementRegistry.getInstance();
        this.warehouses = wmsRepository.getWarehouses();
        this.bays = warehouses.getAllBays();
    }

    /**
     * Relocates a box to a specified target bay within the same warehouse.
     *
     * The relocation is performed only if:
     * - The box and the target bay belong to the same warehouse.
     * - The box is not already located in the target bay.
     * - The target bay has sufficient capacity to accommodate the box.
     *
     * If the relocation is successful, the movement is recorded in the MovementRegistry.
     *
     * @param boxDTO       the box to relocate
     * @param targetBayDTO the target bay to which the box should be relocated
     * @return true if the relocation was successful; false otherwise
     */
    public boolean relocateBox(BoxDTO boxDTO, BayDTO targetBayDTO) {
        Warehouse warehouse = warehouses.getWarehouseById(boxDTO.getWarehouseId());
        if (warehouse == null) {
            throw new IllegalArgumentException("Warehouse not found.");
        }
        Box box = warehouse.getBoxByDTO(boxDTO);
        if (box == null) {
            throw new IllegalArgumentException("Box not found in the specified warehouse.");
        }
        Bay targetBay = warehouse.getBayByDTO(targetBayDTO);
        warehouse.relocateBox(box, targetBay);
        movementRegistry.recordMovement(MovementRegistry.MovementType.RELOCATION,
                box.getBoxId(),
                box.getSKU(),
                box.getAisleId() + ":" + box.getBayId(),
                targetBay.getAisleId() + ":" + targetBay.getBayId(),
                box.getWarehouseId());


        return true;
    }

    /**
     * Retrieves a list of available target bays for relocating the specified box.
     * Available bays are those with capacity, not the current bay of the box, and in the same warehouse.
     * @param boxDTO the box for which to find available target bays
     * @return a list of BayDTO representing available target bays
     */
    public List<BayDTO> getAvailableTargetBays(BoxDTO boxDTO) {
        List<BayDTO> availableBays = new ArrayList<>();
        //show all bays with capacity except the current bay of the box
        for (Bay bay : bays) {
            if (bay.hasCapacity() &&
                    !(bay.getBayId().equals(boxDTO.getBayId())
                            && bay.getAisleId().equals(boxDTO.getAisleId()))
                    && bay.getWarehouseId().equals(boxDTO.getWarehouseId())) {
                availableBays.add(BayMapper.toDTO(bay));
            }
        }
        return availableBays;
    }


    /**
     * Retrieves a list of all boxes in the system as DTOs.
     * @return a list of BoxDTO representing all boxes
     */
    public List<BoxDTO> getAllBoxes() {
        List<BoxDTO> boxDTOList = new ArrayList<>();
        for (Bay bay : bays) {
            for (Box box : bay.getBoxes()) {
                boxDTOList.add(BoxMapper.toDTO(box));
            }
        }
        return boxDTOList;
    }
}
