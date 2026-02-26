package controller;

import dto.AllocationFragmentDTO;
import dto.LineEligibilityDTO;
import repos.WMSRepository;
import domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.Assert.*;

public class AllocateOrdersControllerTest {

    private WMSRepository repo;
    private Orders orders;
    private Map<String, AllocationMode> modeByOrderIdMap = new HashMap<>();
    private LocalDateTime now = LocalDateTime.of(2025, 1, 1, 10, 0);


    @BeforeEach
    public void setUp() throws Exception {
        WMSRepository.enableTestMode();
        repo = WMSRepository.getInstance();

        orders = new Orders();
        orders.loadOrder(new String[]{"ORD00001", "2025-09-29T09:00:00", "2"});
        orders.loadOrder(new String[]{"ORD00002", "2025-09-29T09:00:00", "0"});
        orders.loadOrder(new String[]{"ORD00003", "2025-09-29T09:00:00", "99"});
        orders.loadOrderLine(new String[]{"ORD00001", "1", "SKU0001", "1"});
        orders.loadOrderLine(new String[]{"ORD00001", "2", "SKU0002", "1"});
        orders.loadOrderLine(new String[]{"ORD00001", "3", "SKU0003", "1"});
        orders.loadOrderLine(new String[]{"ORD00001", "4", "SKU0007", "5"});
        orders.loadOrderLine(new String[]{"ORD00002", "1", "SKU0001", "2"});
        orders.loadOrderLine(new String[]{"ORD00002", "2", "SKU0003", "1"});
        orders.loadOrderLine(new String[]{"ORD00002", "3", "SKU0002", "10"});
        orders.loadOrderLine(new String[]{"ORD00003", "1", "SKU0002", "50"});

        repo.setOrders(orders);
        Warehouses warehouses = new Warehouses();
        Warehouse warehouse = warehouses.getOrCreateWarehouse("W1");

        warehouse.loadBay(new String[]{"W1", "1", "1", "2"});
        warehouse.loadBay(new String[]{"W1", "1", "2", "2"});
        warehouse.loadBay(new String[]{"W1", "2", "1", "2"});

        warehouse.storeBox(new Box("BOX1", "SKU0001", 2, Optional.empty(), now));
        warehouse.storeBox(new Box("BOX2", "SKU0002", 10, Optional.empty(), now));
        warehouse.storeBox(new Box("BOX3", "SKU0002", 10, Optional.empty(), now));
        warehouse.storeBox(new Box("BOX4", "SKU0002", 1, Optional.empty(), now));
        warehouse.storeBox(new Box("BOX5", "SKU0007", 2, Optional.empty(), now));
        warehouse.storeBox(new Box("BOX6", "SKU0002", 1, Optional.empty(), now));

        repo.setWarehouses(warehouses);

        modeByOrderIdMap = new HashMap<>();
        modeByOrderIdMap.put("ORD00001", AllocationMode.PARTIAL);
        modeByOrderIdMap.put("ORD00002", AllocationMode.STRICT);
        modeByOrderIdMap.put("ORD00003", AllocationMode.PARTIAL);

        WMSRepository.disableTestMode();
    }

    @Test
    public void testDefaultMode(){
        AllocateOrdersController ctrl = new AllocateOrdersController("W1");
        assertEquals(AllocationMode.STRICT, ctrl.getModeByOrderIdMap().get("ORD00001"));
        assertEquals(AllocationMode.STRICT, ctrl.getModeByOrderIdMap().get("ORD00002"));
        assertEquals(AllocationMode.STRICT, ctrl.getModeByOrderIdMap().get("ORD00003"));
    }

    @Test
    public void testChangeMode(){
        AllocateOrdersController ctrl = new AllocateOrdersController("W1");

        ctrl.changeMode("ORD00001", AllocationMode.PARTIAL);
        ctrl.changeMode("ORD00002", AllocationMode.STRICT);
        ctrl.changeMode("ORD00003", AllocationMode.PARTIAL);

        assertEquals(AllocationMode.PARTIAL, ctrl.getModeByOrderIdMap().get("ORD00001"));
        assertEquals(AllocationMode.STRICT, ctrl.getModeByOrderIdMap().get("ORD00002"));
        assertEquals(AllocationMode.PARTIAL, ctrl.getModeByOrderIdMap().get("ORD00003"));

    }

    @Test
    public void testCreateModeByOrderIdMap(){
        AllocateOrdersController ctrl = new AllocateOrdersController("W1");
        Map<String, AllocationMode> modeByOrderIdMap = ctrl.getModeByOrderIdMap();
        assertTrue(modeByOrderIdMap.containsKey("ORD00001"));
        assertEquals(AllocationMode.STRICT, modeByOrderIdMap.get("ORD00001"));
        assertEquals(AllocationMode.STRICT, modeByOrderIdMap.get("ORD00002"));
        assertEquals(AllocationMode.STRICT, modeByOrderIdMap.get("ORD00003"));
        assertTrue(modeByOrderIdMap.containsKey("ORD00002"));
        assertTrue(modeByOrderIdMap.containsKey("ORD00003"));
        assertFalse(modeByOrderIdMap.containsKey("ORD00004"));

        ctrl.allocate();
        Map<String, AllocationMode> modeByOrderIdMapAfterAllocation = ctrl.createModeByOrderIdMap();
        assertFalse(modeByOrderIdMapAfterAllocation.containsKey("ORD00001"));
        assertFalse(modeByOrderIdMapAfterAllocation.containsKey("ORD00001"));
        assertFalse(modeByOrderIdMapAfterAllocation.containsKey("ORD00001"));
    }

    @Test
    public void testAllocate(){
        AllocateOrdersController ctrl = new AllocateOrdersController("W1");
        assertFalse(orders.getOrderById("ORD00001").isProcessed());
        assertFalse(orders.getOrderById("ORD00002").isProcessed());
        assertFalse(orders.getOrderById("ORD00003").isProcessed());
        assertTrue(ctrl.allocate());
        assertTrue(orders.getOrderById("ORD00001").isProcessed());
        assertTrue(orders.getOrderById("ORD00002").isProcessed());
        assertTrue(orders.getOrderById("ORD00003").isProcessed());

    }

    @Test
    public void testAllocateSavesResul(){
        AllocateOrdersController ctrl = new AllocateOrdersController("W1");
        ctrl.allocate();
        Map<String, Map<String, Order>> allocations = repo.getAllocations();
        assertFalse(allocations.isEmpty());
        assertTrue(allocations.containsKey("W1"));
        Map<String, Order> orders = allocations.get("W1");
        assertFalse(orders.isEmpty());
        assertTrue(orders.containsKey("ORD00001"));
        assertTrue(orders.containsKey("ORD00002"));
        assertTrue(orders.containsKey("ORD00003"));
    }

    @Test
    public void testDisplayAllocation() {
        AllocateOrdersController ctrl = new AllocateOrdersController("W1");
        ctrl.allocate();
        LinkedList<AllocationFragmentDTO> fragments = ctrl.displayAllocation();
        assertFalse(fragments.isEmpty());
        assertEquals("ORD00001", fragments.getFirst().orderId = "ORD00001");
    }

    @Test
    public void testDisplayEligibility() {
        AllocateOrdersController ctrl = new AllocateOrdersController("W1");
        ctrl.allocate();
        LinkedList<LineEligibilityDTO> lines = ctrl.displayEligibility();
        assertFalse(lines.isEmpty());
        assertEquals("ORD00001", lines.getFirst().orderId = "ORD00001");
    }
}
