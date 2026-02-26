package controller;

import dto.BayDTO;
import dto.BoxDTO;
import service.RelocationService;

import java.util.List;

/**
 * Controller for relocating boxes.
 */
public class RelocateBoxesController {
    /**
     * The service for relocating boxes.
     */
    RelocationService relocationService;

    /**
     * Constructs a new RelocateBoxesController.
     */
    public RelocateBoxesController() {
        relocationService = new RelocationService();
    }

    /**
     * Retrieves all boxes.
     * @return the list of all boxes
     */
    public List<BoxDTO> getAllBoxes() {
        return relocationService.getAllBoxes();
    }

    /**
     * Retrieves available target bays for the given box.
     * @param box the box to relocate
     * @return the list of available target bays
     */
    public List<BayDTO> getAvailableTargetBays(BoxDTO box) {
        return relocationService.getAvailableTargetBays(box);
    }

    /**
     * Relocates the box to the target bay.
     * @param box the box to relocate
     * @param targetBay the target bay
     * @return true if successful, false otherwise
     */
    public boolean relocateBox(BoxDTO box, BayDTO targetBay) {
        return relocationService.relocateBox(box, targetBay);
    }
}
