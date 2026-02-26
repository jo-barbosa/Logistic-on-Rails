package controller;

import static org.junit.Assert.*;
import org.junit.Test;
import java.util.List;

/**
 * Unit tests for DispatchController.
 */
public class DispatchControllerTest {

    /**
     * Tests the constructor of DispatchController.
     */
    @Test
    public void testConstructor() {
        DispatchController controller = new DispatchController();
        assertNotNull(controller);
    }

    /**
     * Tests the getListOfOrdersIdsReadyForDispatch method.
     */
    @Test
    public void testGetListOfOrdersIdsReadyForDispatch() {
        DispatchController controller = new DispatchController();
        List<String> orders = controller.getListOfOrdersIdsReadyForDispatch();
        assertNotNull(orders);
    }

    /**
     * Tests the dispatchOrder method, expecting an IllegalArgumentException for invalid order ID.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testDispatchOrder() {
        DispatchController controller = new DispatchController();
        controller.dispatchOrder("invalid");
    }

}