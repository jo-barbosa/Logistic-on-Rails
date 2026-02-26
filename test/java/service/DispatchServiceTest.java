package service;

import repos.WMSRepository;
import domain.*;
import org.junit.jupiter.api.BeforeEach;
import service.AllocationService;
import service.DispatchService;
import service.UnloadService;
import tracking.MovementRegistry;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class DispatchServiceTest {

    private WMSRepository repo;
    private Orders orders;
    private Map<String, AllocationMode> modeByOrderIdMap = new HashMap<>();
    private Wagons wagons;
    private Warehouse warehouse;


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
        warehouse = warehouses.getOrCreateWarehouse("W1");

        warehouse.loadBay(new String[]{"W1", "1", "1", "2"});
        warehouse.loadBay(new String[]{"W1", "1", "2", "2"});
        warehouse.loadBay(new String[]{"W1", "2", "1", "2"});

        repo.setWarehouses(warehouses);

        modeByOrderIdMap = new HashMap<>();
        modeByOrderIdMap.put("ORD00001", AllocationMode.PARTIAL);
        modeByOrderIdMap.put("ORD00002", AllocationMode.STRICT);
        modeByOrderIdMap.put("ORD00003", AllocationMode.PARTIAL);

        wagons = new Wagons();
        wagons.loadWagon(new String[]{"WGN001","BOX00001","SKU0001","26","2026-01-05","2025-07-21T22:02:00"});
        wagons.loadWagon(new String[]{"WGN002","BOX00002","SKU0002","26","2026-01-05","2025-07-21T22:02:00"});

        repo.setWagons(wagons);

        WMSRepository.disableTestMode();
    }

    @Test
    public void testGetListOfOrdersIdsReadyForDispatch() {
        DispatchService service = new DispatchService();
        List<String> ordersBeforeAllocation = service.getListOfOrdersIdsReadyForDispatch();
        System.out.println(ordersBeforeAllocation.size());
        assertTrue(ordersBeforeAllocation.isEmpty());
        AllocationService allocService = new AllocationService(warehouse, orders, modeByOrderIdMap);
        allocService.allocate();
        List<String> ordersAfterAllocation = service.getListOfOrdersIdsReadyForDispatch();
        assertEquals(3, ordersAfterAllocation.size());
        assertTrue(ordersAfterAllocation.contains("ORD00001"));
        assertTrue(ordersAfterAllocation.contains("ORD00002"));
        assertTrue(ordersAfterAllocation.contains("ORD00003"));
    }



    @Test
    public void testDispatchOrderInvalidOrder() {
        DispatchService service = new DispatchService();
        assertThrows(IllegalArgumentException.class, () -> service.dispatchOrder("NOPE-123"));
    }

    @Test
    public void testDispatchOrderNotProcessed() {
        DispatchService service = new DispatchService();
        assertThrows(IllegalStateException.class,
                () -> service.dispatchOrder("ORD00001"));
    }

    @Test
    public void testDispatchOrderProcessedNoEmptyWagons() {
        DispatchService service = new DispatchService();
        AllocationService allocationService = new AllocationService(warehouse, orders, modeByOrderIdMap);
        allocationService.allocate();
        assertThrows(IllegalStateException.class,
                () -> service.dispatchOrder("ORD00001"));
    }

    @Test
    public void testDispatchOrderProcessedWithEmptyWagons() {
        DispatchService service = new DispatchService();
        UnloadService uService = new UnloadService(wagons, warehouse);
        uService.unloadWagons();
        AllocationService allocationService = new AllocationService(warehouse, orders, modeByOrderIdMap);
        allocationService.allocate();
        assertDoesNotThrow(() -> service.dispatchOrder("ORD00001"));
    }

    @Test
    public void testDispatchOrderRemovesFromReadyList() {
        UnloadService uService = new UnloadService(wagons, warehouse);
        uService.unloadWagons();

        AllocationService allocService = new AllocationService(warehouse, orders, modeByOrderIdMap);
        allocService.allocate();
        DispatchService service = new DispatchService();

        List<String> before = service.getListOfOrdersIdsReadyForDispatch();
        assertTrue(before.contains("ORD00001"));

        assertDoesNotThrow(() -> service.dispatchOrder("ORD00001"));

        List<String> after = service.getListOfOrdersIdsReadyForDispatch();
        assertFalse(after.contains("ORD00001"));
    }

    @Test
    void testDispatchOrder_writesMovementEntries() {
        MovementRegistry registry = MovementRegistry.getInstance();

        UnloadService uService = new UnloadService(wagons, warehouse);
        uService.unloadWagons();

        int startCount = registry.getAllMovements().size();

        AllocationService alloc = new AllocationService(warehouse, orders, modeByOrderIdMap);
        alloc.allocate();

        DispatchService service = new DispatchService();

        service.dispatchOrder("ORD00001");
        service.dispatchOrder("ORD00002");

        int increment = registry.getAllMovements().size() - startCount;

        assertEquals(4, increment);
    }
}
