package controller;

import static org.junit.Assert.*;
import org.junit.Test;
import dto.BoxDTO;
import dto.BayDTO;
import java.util.List;

/**
 * Unit tests for RelocateBoxesController.
 */
public class RelocateBoxesControllerTest {

    /**
     * Tests the constructor of RelocateBoxesController.
     */
    @Test
    public void testConstructor() {
        RelocateBoxesController controller = new RelocateBoxesController();
        assertNotNull(controller);
    }

    /**
     * Tests the getAllBoxes method.
     */
    @Test
    public void testGetAllBoxes() {
        RelocateBoxesController controller = new RelocateBoxesController();
        List<BoxDTO> boxes = controller.getAllBoxes();
        assertNotNull(boxes);
    }

    /**
     * Tests the getAvailableTargetBays method.
     */
    @Test
    public void testGetAvailableTargetBays() {
        RelocateBoxesController controller = new RelocateBoxesController();
        BoxDTO box = new BoxDTO();
        List<BayDTO> bays = controller.getAvailableTargetBays(box);
        assertNotNull(bays);
    }

    /**
     * Tests the relocateBox method, expecting an IllegalArgumentException for invalid data.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testRelocateBox() {
        RelocateBoxesController controller = new RelocateBoxesController();
        BoxDTO box = new BoxDTO();
        BayDTO bay = new BayDTO();
        controller.relocateBox(box, bay);
    }

}