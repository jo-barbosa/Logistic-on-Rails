package controller;

import static org.junit.Assert.*;
import org.junit.Test;

public class UnloadWagonsControllerTest {

    @Test
    public void testConstructor() {
        UnloadWagonsController controller = new UnloadWagonsController();
        assertNotNull(controller);
    }

    @Test
    public void testSetWarehouse_ValidId() {
        UnloadWagonsController controller = new UnloadWagonsController();
        controller.setWarehouse("W1");

    }

    @Test
    public void testSetWarehouse_NullId() {
        UnloadWagonsController controller = new UnloadWagonsController();
        try {
            controller.setWarehouse(null);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("warehouse cannot be null.", e.getMessage());
        }
    }



    @Test
    public void testUnloadWagons() {
        UnloadWagonsController controller = new UnloadWagonsController();
        controller.setWarehouse("W1");
                                                                                                                                                                                                                                                                                                                                                                                                                      controller.unloadWagons();

    }
}