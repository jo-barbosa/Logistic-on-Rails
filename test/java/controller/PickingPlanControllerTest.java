package controller;

import dto.PickingPlanDTO;
import repos.WMSRepository;
import domain.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.AllocationService;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class PickingPlanControllerTest {

    private PickingPlanController controller;
    private WMSRepository repository;
    private final String WAREHOUSE_ID = "W1";
    private final LocalDateTime NOW = LocalDateTime.of(2025, 10, 25, 23, 52);
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;

    @BeforeEach
    public void setUp() {
        WMSRepository.enableTestMode();
        repository = WMSRepository.getInstance();

        // Configure Items with mock weights using loadItem
        Items items = new Items();
        items.loadItem(new String[]{"SKU0001", "Item1", "Category1", "Unit1", "1.0", "10.0"});
        items.loadItem(new String[]{"SKU0002", "Item2", "Category2", "Unit2", "1.0", "5.0"});
        repository.setItems(items);

        // Set up orders with initial lines
        Orders orders = new Orders();
        orders.loadOrder(new String[]{"ORD00001", "2025-11-01T09:00:00", "2"});
        orders.loadOrder(new String[]{"ORD00002", "2025-11-02T09:00:00", "0"});
        orders.loadOrderLine(new String[]{"ORD00001", "1", "SKU0001", "1"});
        orders.loadOrderLine(new String[]{"ORD00001", "2", "SKU0002", "10"});
        orders.loadOrderLine(new String[]{"ORD00002", "1", "SKU0001", "2"});
        repository.setOrders(orders);

        // Set up warehouses
        Warehouses warehouses = new Warehouses();
        Warehouse warehouse = warehouses.getOrCreateWarehouse(WAREHOUSE_ID);
        warehouse.loadBay(new String[]{WAREHOUSE_ID, "1", "1", "2"});
        warehouse.storeBox(new Box("BOX1", "SKU0001", 5, Optional.empty(), NOW, WAREHOUSE_ID, "1", "1"));
        warehouse.storeBox(new Box("BOX2", "SKU0002", 12, Optional.empty(), NOW, WAREHOUSE_ID, "1", "1"));
        repository.setWarehouses(warehouses);

        Map<String, AllocationMode> allocationModes = new HashMap<>();
        allocationModes.put("ORD00001", AllocationMode.PARTIAL);
        allocationModes.put("ORD00002", AllocationMode.PARTIAL);

        repository.disableTestMode();

        AllocationService allocationService = new AllocationService(warehouse, orders, allocationModes);

        allocationService.allocate();

        controller = new PickingPlanController(WAREHOUSE_ID);

        System.setOut(new PrintStream(outContent));
        System.setErr(new PrintStream(errContent));


    }

    @AfterEach
    public void tearDown() {
        WMSRepository.disableTestMode();
        System.setOut(originalOut);
        System.setErr(originalErr);
        outContent.reset();
        errContent.reset();
    }

    @Test
    void testConstructor_ValidWarehouseId_InitializesCorrectly() {
        PickingPlanController ctrl = new PickingPlanController(WAREHOUSE_ID);
        assertNotNull(ctrl, "Controller should be initialized.");
    }

    @Test
    void testConstructor_NullOrEmptyWarehouseId_ThrowsIllegalArgumentException() {
        IllegalArgumentException nullException = assertThrows(IllegalArgumentException.class,
                () -> new PickingPlanController(null),
                "Null warehouseId should throw IllegalArgumentException.");
        assertEquals("Warehouse ID cannot be null or empty.", nullException.getMessage());

        IllegalArgumentException emptyException = assertThrows(IllegalArgumentException.class,
                () -> new PickingPlanController(""),
                "Empty warehouseId should throw IllegalArgumentException.");
        assertEquals("Warehouse ID cannot be null or empty.", emptyException.getMessage());

        IllegalArgumentException blankException = assertThrows(IllegalArgumentException.class,
                () -> new PickingPlanController("   "),
                "Blank warehouseId should throw IllegalArgumentException.");
        assertEquals("Warehouse ID cannot be null or empty.", blankException.getMessage());
    }

    @Test
    void testGetAvailableHeuristics_ReturnsAllHeuristics() {
        List<PackingHeuristic> heuristics = controller.getAvailableHeuristics();
        assertEquals(3, heuristics.size(), "Should return all three heuristics.");
        assertTrue(heuristics.contains(PackingHeuristic.FIRST_FIT), "Should include FIRST_FIT.");
        assertTrue(heuristics.contains(PackingHeuristic.FIRST_FIT_DECREASING), "Should include FIRST_FIT_DECREASING.");
        assertTrue(heuristics.contains(PackingHeuristic.BEST_FIT_DECREASING), "Should include BEST_FIT_DECREASING.");
    }

    @Test
    void testGeneratePickingPlan_ValidInputs_ReturnsCorrectPlan() {
        Map<String, Order> selectedOrders = new HashMap<>();
        selectedOrders.put("ORD00001", repository.getOrders().getOrderById("ORD00001"));
        PickingPlanDTO plan = controller.generatePickingPlan(100.0, PackingHeuristic.FIRST_FIT, selectedOrders);
        assertNotNull(plan, "Plan should not be null.");
        assertEquals(PackingHeuristic.FIRST_FIT, plan.getPickingPlan().getHeuristic(), "Heuristic should match.");
        assertFalse(plan.getPickingPlan().getTrolleys().isEmpty(), "Plan should have at least one trolley.");
        assertEquals(1, plan.getPickingPlan().getTrolleys().size(), "Should use one trolley for 80.0 kg.");
    }

    @Test
    void testGeneratePickingPlan_NullHeuristic_ThrowsNullPointerException() {
        Map<String, Order> selectedOrders = new HashMap<>();
        selectedOrders.put("ORD00001", repository.getOrders().getOrderById("ORD00001"));
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> controller.generatePickingPlan(100.0, null, selectedOrders),
                "Null heuristic should throw NullPointerException.");
        assertEquals("Heuristic cannot be null.", exception.getMessage());
    }

    @Test
    void testGeneratePickingPlan_NonPositiveCapacity_ThrowsIllegalArgumentException() {
        Map<String, Order> selectedOrders = new HashMap<>();
        selectedOrders.put("ORD00001", repository.getOrders().getOrderById("ORD00001"));
        IllegalArgumentException zeroException = assertThrows(IllegalArgumentException.class,
                () -> controller.generatePickingPlan(0.0, PackingHeuristic.FIRST_FIT, selectedOrders),
                "Zero capacity should throw IllegalArgumentException.");
        assertEquals("Trolley capacity must be a positive value.", zeroException.getMessage());

        IllegalArgumentException negativeException = assertThrows(IllegalArgumentException.class,
                () -> controller.generatePickingPlan(-10.0, PackingHeuristic.FIRST_FIT, selectedOrders),
                "Negative capacity should throw IllegalArgumentException.");
        assertEquals("Trolley capacity must be a positive value.", negativeException.getMessage());
    }

    @Test
    void testGeneratePickingPlan_NoSelectedOrders_ThrowsIllegalArgumentException() {
        Map<String, Order> selectedOrders = new HashMap<>();
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> controller.generatePickingPlan(100.0, PackingHeuristic.FIRST_FIT, selectedOrders),
                "No selected orders should throw IllegalArgumentException.");
        assertEquals("No selected orders provided to generate a picking plan.", exception.getMessage());
    }

    @Test
    void testGeneratePickingPlan_FirstFitDecreasing_SortsFragments() {
        Map<String, Order> selectedOrders = new HashMap<>();
        selectedOrders.put("ORD00001", repository.getOrders().getOrderById("ORD00001"));
        PickingPlanDTO plan = controller.generatePickingPlan(100.0, PackingHeuristic.FIRST_FIT_DECREASING, selectedOrders);
        assertNotNull(plan, "Plan should not be null.");
        assertEquals(PackingHeuristic.FIRST_FIT_DECREASING, plan.getPickingPlan().getHeuristic(), "Heuristic should match.");
        assertFalse(plan.getPickingPlan().getTrolleys().isEmpty(), "Plan should have at least one trolley.");
    }

    @Test
    void testGeneratePickingPlan_FragmentExceedsCapacity_Skipped() {
        Map<String, Order> selectedOrders = new HashMap<>();
        selectedOrders.put("ORD00001", repository.getOrders().getOrderById("ORD00001"));
        selectedOrders.put("ORD00002", repository.getOrders().getOrderById("ORD00002"));
        PickingPlanDTO plan = controller.generatePickingPlan(70.0, PackingHeuristic.FIRST_FIT, selectedOrders);
        assertNotNull(plan, "Plan should not be null.");
        assertEquals(2, plan.getPickingPlan().getTrolleys().size(), "Should use two trolleys for fragments.");
    }

    @Test
    void testGeneratePickingPlan_SplitLogic_HandlesFragmentSplit() {
        Orders orders = repository.getOrders();
        Order order = orders.getOrderById("ORD00001");
        OrderLine splitLine = new OrderLine("ORD00001", 3, "SKU0002", 15); // 15 * 5.0 kg = 75.0 kg
        order.tryAddOrderLine(splitLine);
        repository.setOrders(orders);
        repository.saveAllocations(WAREHOUSE_ID, orders);

        Map<String, Order> selectedOrders = new HashMap<>();
        selectedOrders.put("ORD00001", order);
        PickingPlanDTO plan = controller.generatePickingPlan(50.0, PackingHeuristic.FIRST_FIT, selectedOrders);
        assertNotNull(plan, "Plan should not be null.");
        assertTrue(plan.getPickingPlan().getTrolleys().size() >= 2, "Should use at least 2 trolleys due to split.");
        String outLog = outContent.toString();
        assertTrue(outLog.contains("Added partial fragment") && outLog.contains("Remainder of"),
                "Log should report partial fragment addition and remainder.");
    }

    @Test
    void testCreatePartialOrder_ValidIndices_CreatesPartialOrder() {
        Order originalOrder = repository.getOrders().getOrderById("ORD00001");
        List<Integer> selectedLineIndices = Arrays.asList(0, 1); // Select lines 1 and 2
        Order partialOrder = controller.createPartialOrder(originalOrder, selectedLineIndices);
        assertNotNull(partialOrder, "Partial order should not be null.");
        assertEquals(originalOrder.getOrderId(), partialOrder.getOrderId(), "Order ID should match.");
        assertEquals(2, partialOrder.getOrderLines().size(), "Should have 2 lines.");
        assertEquals(originalOrder.getDueDate(), partialOrder.getDueDate(), "Due date should match.");
        assertEquals(originalOrder.getPriority(), partialOrder.getPriority(), "Priority should match.");
    }

    @Test
    void testCreatePartialOrder_InvalidIndices_ThrowsIllegalArgumentException() {
        Order originalOrder = repository.getOrders().getOrderById("ORD00001");
        List<Integer> invalidIndices = Arrays.asList(5); // Index out of range
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> controller.createPartialOrder(originalOrder, invalidIndices),
                "Invalid index should throw IllegalArgumentException.");
        assertTrue(exception.getMessage().contains("Invalid line index"));
    }

    @Test
    void testCreatePartialOrder_NullOrder_ThrowsIllegalArgumentException() {
        List<Integer> selectedLineIndices = Arrays.asList(0);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> controller.createPartialOrder(null, selectedLineIndices),
                "Null order should throw IllegalArgumentException.");
        assertEquals("Original order cannot be null.", exception.getMessage());
    }

    @Test
    void testCreatePartialOrder_NullIndices_ThrowsIllegalArgumentException() {
        Order originalOrder = repository.getOrders().getOrderById("ORD00001");
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> controller.createPartialOrder(originalOrder, null),
                "Null indices should throw IllegalArgumentException.");
        assertEquals("No line indices provided for partial order.", exception.getMessage());
    }

}