package service;

import domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.AllocationService;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class AllocationServiceTest {

    private LocalDateTime now = LocalDateTime.of(2025, 1, 1, 10, 0);
    private Warehouse warehouse;
    private Orders orders = new Orders();
    private Map<String, AllocationMode> modeByOrderIdMap = new HashMap<>();
    private Box box1;
    private Box box2;
    private Box box3;
    private Box box4;
    private Box box5;
    private Box box6;

        @BeforeEach
        public void setUp() throws Exception {
            warehouse = new Warehouse("W1");
            orders.loadOrder(new String[]{"ORD00001", "2025-09-29T09:00:00", "2"});
            orders.loadOrder(new String[]{"ORD00002", "2025-09-29T09:00:00", "0"});
            orders.loadOrder(new String[]{"ORD00003", "2025-09-29T09:00:00", "99"});
            orders.loadOrderLine(new String[]{"ORD00001","1","SKU0001","1"});
            orders.loadOrderLine(new String[]{"ORD00001","2","SKU0002","1"});
            orders.loadOrderLine(new String[]{"ORD00001","3","SKU0003","1"});
            orders.loadOrderLine(new String[]{"ORD00001","4","SKU0007","5"});
            orders.loadOrderLine(new String[]{"ORD00002","1","SKU0001","2"});
            orders.loadOrderLine(new String[]{"ORD00002","2","SKU0003","1"});
            orders.loadOrderLine(new String[]{"ORD00002","3","SKU0002","10"});
            orders.loadOrderLine(new String[]{"ORD00003","1","SKU0002","50"});
            modeByOrderIdMap = new HashMap<>();
            modeByOrderIdMap.put("ORD00001", AllocationMode.PARTIAL);
            modeByOrderIdMap.put("ORD00002", AllocationMode.STRICT);
            modeByOrderIdMap.put("ORD00003", AllocationMode.PARTIAL);
            warehouse.loadBay(new String[] {"W1", "1", "1", "2"});  // warehouseId, aisleId, bayId, capacityBoxes
            warehouse.loadBay(new String[] {"W1", "1", "2", "2"});  // warehouseId, aisleId, bayId, capacityBoxes
            warehouse.loadBay(new String[] {"W1", "2", "1", "2"});  // warehouseId, aisleId, bayId, capacityBoxes
            box1 = new Box("BOX1", "SKU0001", 2, Optional.empty(), now);
            box2 = new Box("BOX2", "SKU0002", 10, Optional.empty(), now);
            box3 = new Box("BOX3", "SKU0002", 10, Optional.empty(), now);
            box4 = new Box("BOX4", "SKU0002", 1, Optional.empty(), now);
            box5 = new Box("BOX5", "SKU0007", 2, Optional.empty(), now);
            box6 = new Box("BOX6", "SKU0002", 1, Optional.empty(), now);
            warehouse.storeBox(box1);
            warehouse.storeBox(box2);
            warehouse.storeBox(box3);
            warehouse.storeBox(box4);
            warehouse.storeBox(box5);
            warehouse.storeBox(box6);
        }


        @Test
        public void testConstructorValid() {
        assertDoesNotThrow(() -> new AllocationService(warehouse, orders, modeByOrderIdMap));

        }

        @Test
        public void testConstructorNullWarehouse() {
            assertThrows(IllegalArgumentException.class, () ->
                    new AllocationService(null, orders, modeByOrderIdMap));
        }

        @Test
        public void testConstructorNullOrders() {
            assertThrows(IllegalArgumentException.class, () -> new AllocationService(warehouse, null, modeByOrderIdMap));
        }

        @Test
        public void testConstructorNullModeByOrderId() {
            assertThrows(IllegalArgumentException.class, () -> new AllocationService(warehouse, orders, null));
        }

        @Test
        public void testConstructorAllNull() {
            assertThrows(IllegalArgumentException.class, () -> new AllocationService(null, null, null));
        }

        @Test
        public void testCalculatePickQty() {
            AllocationService allocationService = new AllocationService(warehouse, orders, modeByOrderIdMap);
            assertEquals(2, allocationService.calculatePickQty(2,3));
            assertEquals(2, allocationService.calculatePickQty(2,2));
            assertEquals(1, allocationService.calculatePickQty(2,1));
            assertEquals(0, allocationService.calculatePickQty(0,3));
        }


        @Test
        public void testTryAllocateNullBoxList() {
            AllocationService service = new AllocationService(warehouse, orders, modeByOrderIdMap);
            int remaining = service.tryAllocate(null, 10);
            assertEquals(10, remaining);
            assertTrue(service.getPickBoxesMap().isEmpty());
        }

        @Test
        public void testTryAllocateHighQty() {
            AllocationService service = new AllocationService(warehouse, orders, modeByOrderIdMap);
            LinkedList<Box> boxList = new LinkedList<>();
            Box box = new Box("BOX1", "SKU0001", 5, Optional.empty(), now);
            boxList.add(box);
            int remaining = service.tryAllocate(boxList, 10);
            assertEquals(5, remaining);
            assertTrue(service.getPickBoxesMap().containsKey(box));
            assertEquals(5, service.getPickBoxesMap().get(box));
        }

    @Test
    public void testTryAllocateLowQty() {
        AllocationService service = new AllocationService(warehouse, orders, modeByOrderIdMap);
        LinkedList<Box> boxList = new LinkedList<>();
        Box box = new Box("BOX1", "SKU0001", 10, Optional.empty(), now);
        boxList.add(box);
        int remaining = service.tryAllocate(boxList, 3);
        assertEquals(0, remaining);
        assertTrue(service.getPickBoxesMap().containsKey(box));
        assertEquals(3, service.getPickBoxesMap().get(box));
    }

    @Test
    public void testTryAllocateMultipleBoxesFullAllocation() {
        AllocationService service = new AllocationService(warehouse, orders, modeByOrderIdMap);
        LinkedList<Box> boxList = new LinkedList<>();
        Box boxA= new Box("BOX1", "SKU0001", 1, Optional.empty(), now);
        Box boxB = new Box("BOX2", "SKU0001", 9, Optional.empty(), now);
        Box boxC = new Box("BOX3", "SKU0001", 10, Optional.empty(), now);
        boxList.add(boxA);
        boxList.add(boxB);
        boxList.add(boxC);
        int remaining = service.tryAllocate(boxList, 10);
        assertEquals(0, remaining);
        assertTrue(service.getPickBoxesMap().containsKey(boxA));
        assertTrue(service.getPickBoxesMap().containsKey(boxB));
        assertEquals(1, service.getPickBoxesMap().get(boxA));
        assertEquals(9, service.getPickBoxesMap().get(boxB));
        assertFalse(service.getPickBoxesMap().containsKey(boxC));
        assertNull(service.getPickBoxesMap().get(boxC));
    }

    @Test
    public void testTryAllocateMultipleBoxesPartialAllocation() {
        AllocationService service = new AllocationService(warehouse, orders, modeByOrderIdMap);
        LinkedList<Box> boxList = new LinkedList<>();
        Box boxA= new Box("BOXA", "SKU0001", 1, Optional.empty(), now);
        Box boxB = new Box("BOXB", "SKU0001", 9, Optional.empty(), now);
        Box boxC = new Box("BOXC", "SKU0001", 10, Optional.empty(), now);
        boxList.add(boxA);
        boxList.add(boxB);
        boxList.add(boxC);
        int remaining = service.tryAllocate(boxList, 30);
        assertEquals(10, remaining);
        assertTrue(service.getPickBoxesMap().containsKey(boxA));
        assertTrue(service.getPickBoxesMap().containsKey(boxB));
        assertTrue(service.getPickBoxesMap().containsKey(boxC));
        assertEquals(1, service.getPickBoxesMap().get(boxA));
        assertEquals(9, service.getPickBoxesMap().get(boxB));
        assertEquals(10, service.getPickBoxesMap().get(boxC));
    }

    @Test
    public void testTryAllocateInvalidQty() {
        AllocationService service = new AllocationService(warehouse, orders, modeByOrderIdMap);
        LinkedList<Box> boxList = new LinkedList<>();
        Box box = new Box("BOX1", "SKU0001", 5, Optional.empty(), now);
        boxList.add(box);
        assertThrows(IllegalArgumentException.class, () -> service.tryAllocate(boxList, -3));
    }


    @Test
    public void testExecuteSTRICTOrderLineNoEnoughItems() {
        AllocationService service = new AllocationService(warehouse, orders, modeByOrderIdMap);
        OrderLine line = new OrderLine("ORD00001", 10, "SKU0001", 10);
        int requiredQty = line.getRequestedQty();
        // warehouse has 1 box with SKU0001 (2 items)
        LinkedList<Box> boxList = warehouse.getBoxesBySKU("SKU0001");
        int remainingRequiredQty = service.tryAllocate(boxList, requiredQty);
        boolean allocated = service.execute(line,remainingRequiredQty, AllocationMode.STRICT);
        assertFalse(allocated);
        assertTrue(service.getPickBoxesMap().containsKey(box1));
        assertEquals(0, line.getAllocatedQty());
        assertEquals(AllocationStatus.UNDISPATCHABLE, line.getStatus());
        assertTrue(service.getAllocatedOrderLines().contains(line));
    }

    @Test
    public void testExecuteSTRICOrderLineWithMultipleBoxesELIGIBLE() {
        AllocationService service = new AllocationService(warehouse, orders, modeByOrderIdMap);
        OrderLine line = new OrderLine("ORD00001", 10, "SKU0002", 20);
        int requiredQty = line.getRequestedQty();
        // warehouse has 3 box with SKU0002
        // box2 with 10 items
        // box3 with 10 items
        // box4 with 1 item
        LinkedList<Box> boxList = warehouse.getBoxesBySKU("SKU0002");
        int remainingRequiredQty = service.tryAllocate(boxList, requiredQty);
        boolean allocated = service.execute(line,remainingRequiredQty, AllocationMode.STRICT);
        assertTrue(allocated);
        assertTrue(service.getPickBoxesMap().containsKey(box2));
        assertTrue(service.getPickBoxesMap().containsKey(box3));
        assertFalse(service.getPickBoxesMap().containsKey(box4));
        assertEquals(AllocationStatus.ELIGIBLE, line.getStatus());
        assertTrue(service.getAllocatedOrderLines().contains(line));
    }

    @Test
    public void testExecutePARTIALOrderLineWithMultipleBoxesELIGIBLE() {
        AllocationService service = new AllocationService(warehouse, orders, modeByOrderIdMap);
        OrderLine line = new OrderLine("ORD00001", 10, "SKU0002", 20);
        int requiredQty = line.getRequestedQty();
        // warehouse has 3 box with SKU0002
        // box2 with 10 items
        // box3 with 10 items
        // box4 with 1 item
        LinkedList<Box> boxList = warehouse.getBoxesBySKU("SKU0002");
        int remainingRequiredQty = service.tryAllocate(boxList, requiredQty);
        boolean allocated = service.execute(line,remainingRequiredQty, AllocationMode.PARTIAL);
        assertTrue(allocated);
        assertTrue(service.getPickBoxesMap().containsKey(box2));
        assertTrue(service.getPickBoxesMap().containsKey(box3));
        assertFalse(service.getPickBoxesMap().containsKey(box4));
        assertEquals(AllocationStatus.ELIGIBLE, line.getStatus());
        assertTrue(service.getAllocatedOrderLines().contains(line));
    }

    @Test
    public void testExecutePARTIALOrderLineWithMultipleBoxes() {
        AllocationService service = new AllocationService(warehouse, orders, modeByOrderIdMap);
        OrderLine line = new OrderLine("ORD00001", 10, "SKU0002", 30);
        int requiredQty = line.getRequestedQty();
        // warehouse has 3 box with SKU0002
        // box2 with 10 items
        // box3 with 10 items
        // box4 with 1 item
        LinkedList<Box> boxList = warehouse.getBoxesBySKU("SKU0002");
        int remainingRequiredQty = service.tryAllocate(boxList, requiredQty);
        boolean allocated = service.execute(line,remainingRequiredQty, AllocationMode.PARTIAL);
        assertTrue(allocated);
        assertFalse(service.getPickBoxesMap().containsKey(box1));
        assertTrue(service.getPickBoxesMap().containsKey(box2));
        assertEquals(AllocationStatus.PARTIAL, line.getStatus());
        assertTrue(service.getAllocatedOrderLines().contains(line));
    }

    @Test
    public void testExecutePARTIALOrderLineUpdatesLineCorrectQuantity() {
        AllocationService service = new AllocationService(warehouse, orders, modeByOrderIdMap);
        OrderLine line = new OrderLine("ORD00001", 10, "SKU0002", 30);
        int requiredQty = line.getRequestedQty();
        // warehouse has 3 box with SKU0002
        // box2 with 10 items
        // box3 with 10 items
        // box4 with 1 item
        LinkedList<Box> boxList = warehouse.getBoxesBySKU("SKU0002");
        int remainingRequiredQty = service.tryAllocate(boxList, requiredQty);
        boolean allocated = service.execute(line,remainingRequiredQty, AllocationMode.PARTIAL);
        assertTrue(allocated);
        assertEquals(10, line.getPicks().get(box2));
        assertEquals(10, line.getPicks().get(box3));
        assertEquals(1, line.getPicks().get(box4));
        assertEquals(22, line.getAllocatedQty());
        assertEquals(AllocationStatus.PARTIAL, line.getStatus());
    }

    @Test
    public void testExecutePARTIALOrderLineWithMultipleBoxesWithNoBoxesAvailable() {
        AllocationService service = new AllocationService(warehouse, orders, modeByOrderIdMap);
        OrderLine line = new OrderLine("ORD00001", 10, "SKU009", 30);
        int requiredQty = line.getRequestedQty();
        // warehouse has no boxes with SKU0009

        LinkedList<Box> boxList = warehouse.getBoxesBySKU("SKU0009");
        int remainingRequiredQty = service.tryAllocate(boxList, requiredQty );
        boolean allocated = service.execute(line,remainingRequiredQty, AllocationMode.PARTIAL);
        assertFalse(allocated);
        assertTrue(service.getPickBoxesMap().isEmpty());
        assertEquals(0, line.getAllocatedQty());
        assertEquals(AllocationStatus.UNDISPATCHABLE, line.getStatus());
        assertTrue(service.getAllocatedOrderLines().contains(line));
    }

    @Test
    public void testExecuteSTRICTOrderLineWithMultipleBoxesWithNoBoxesAvailable() {
        AllocationService service = new AllocationService(warehouse, orders, modeByOrderIdMap);
        OrderLine line = new OrderLine("ORD00001", 10, "SKU009", 30);
        int requiredQty = line.getRequestedQty();
        // warehouse has no boxes with SKU0009

        LinkedList<Box> boxList = warehouse.getBoxesBySKU("SKU0009");
        int remainingRequiredQty = service.tryAllocate(boxList, requiredQty );
        boolean allocated = service.execute(line,remainingRequiredQty, AllocationMode.STRICT);
        assertFalse(allocated);
        assertTrue(service.getPickBoxesMap().isEmpty());
        assertEquals(0, line.getAllocatedQty());
        assertEquals(AllocationStatus.UNDISPATCHABLE, line.getStatus());
        assertTrue(service.getAllocatedOrderLines().contains(line));
    }

    @Test
    public void testExecuteRemovesFullyUsedBoxes() {
        AllocationService service = new AllocationService(warehouse, orders, modeByOrderIdMap);
        OrderLine line = new OrderLine("ORD00001", 10, "SKU0002", 30);
        int requiredQty = line.getRequestedQty();
        // warehouse has 3 box with SKU0002
        // box2 with 10 items
        // box3 with 10 items
        // box4 with 1 item
        LinkedList<Box> boxList = warehouse.getBoxesBySKU("SKU0002");
        int remainingRequiredQty = service.tryAllocate(boxList, requiredQty);
        boolean allocated = service.execute(line,remainingRequiredQty, AllocationMode.PARTIAL);
        assertTrue(allocated);
        assertTrue(warehouse.isBoxIdUnique(box2.getBoxId()));
        assertTrue(warehouse.isBoxIdUnique(box3.getBoxId()));
        assertTrue(warehouse.isBoxIdUnique(box4.getBoxId()));

    }

    @Test
    public void testExecuteDoesNotRemovePartiallyUsedBoxes() {
        AllocationService service = new AllocationService(warehouse, orders, modeByOrderIdMap);
        OrderLine line = new OrderLine("ORD00001", 10, "SKU0002", 15);
        int requiredQty = line.getRequestedQty();
        // warehouse has 3 box with SKU0002
        // box2 with 10 items --- fully used
        // box3 with 10 items --- partially used
        // box4 with 1 item --- not used
        LinkedList<Box> boxList = warehouse.getBoxesBySKU("SKU0002");
        int remainingRequiredQty = service.tryAllocate(boxList, requiredQty);
        boolean allocated = service.execute(line,remainingRequiredQty, AllocationMode.PARTIAL);
        assertTrue(allocated);
        assertTrue(warehouse.isBoxIdUnique(box2.getBoxId()));
        assertFalse(warehouse.isBoxIdUnique(box3.getBoxId()));
        assertFalse(warehouse.isBoxIdUnique(box4.getBoxId()));
    }

    @Test
    public void testAllocate() {
        AllocationService service = new AllocationService(warehouse, orders, modeByOrderIdMap);
        //  Orders has 2 orders:
        //      ORD00001 with 3 lines: [low priority]   -----> PARTIAL
        //            line 1: requesting 1 x SKU0001   -----> should be undispatchable
        //                   should have 0 boxes
        //            line 2: requesting 1 x SKU0002   -----> should be eligible
        //                   should have 1 boxes
        //            line 3: requesting 1 x SKU0003   -----> should be undispatchable
        //                   should have 0 boxes
        //            line 4: requesting 5 x SKU0007   -----> should be partial
        //                   should have 1 boxes
        //      ORD00002 with 2 lines: [high priority]  -----> STRICT
        //            line 1: requesting 2 x SKU0001   -----> should be eligible
        //                   should have 1 boxes
        //            line 2: requesting 1 x SKU0003   -----> should be undispatchable
        //                   should have 0 boxes
        //            line 3: requesting 10 x SKU0002   -----> should be eligible
        //                   should have 1 boxes
        //      ORD00003 with 1 line: [low priority]  -----> PARTIAL
        //            line 1: requesting 50 x SKU0002   -----> should be partial
        //                   should have 3 boxes
        //   Warehouse has :
        //            1 box with SKU0001
        //              box1 with 2 items
        //            3 box with SKU0002
        //              box2 with 10 items
        //              box3 with 10 items
        //              box4 with 1 item
        //              box6 with 1 item
        //            1 box with SKU0007
        //              box5 with 2 items

        service.allocate();

        Order orderA  = orders.getOrderById("ORD00001");
        Order orderB = orders.getOrderById("ORD00002");
        Order orderC = orders.getOrderById("ORD00003");

        OrderLine oALine1 = orderA.getOrderLineByLineNo(1);
        OrderLine oALine2 = orderA.getOrderLineByLineNo(2);
        OrderLine oALine3 = orderA.getOrderLineByLineNo(3);
        OrderLine oALine4 = orderA.getOrderLineByLineNo(4);

        OrderLine oBLine1 = orderB.getOrderLineByLineNo(1);
        OrderLine oBLine2 = orderB.getOrderLineByLineNo(2);
        OrderLine oBLine3 = orderB.getOrderLineByLineNo(3);

        OrderLine oCLine1 = orderC.getOrderLineByLineNo(1);


        assertEquals(AllocationStatus.UNDISPATCHABLE, oALine1.getStatus());
        assertEquals(AllocationStatus.ELIGIBLE, oALine2.getStatus());
        assertEquals(AllocationStatus.UNDISPATCHABLE, oALine3.getStatus());
        assertEquals(AllocationStatus.PARTIAL, oALine4.getStatus());

        assertEquals(AllocationStatus.ELIGIBLE, oBLine1.getStatus());
        assertEquals(AllocationStatus.UNDISPATCHABLE, oBLine2.getStatus());
        assertEquals(AllocationStatus.ELIGIBLE, oBLine3.getStatus());

        assertEquals(AllocationStatus.PARTIAL, oCLine1.getStatus());

        assertTrue(orders.getPendingOrders().isEmpty());
        assertTrue(orderA.isProcessed());
        assertTrue(orderB.isProcessed());

    }

    @Test
    public void testAllocate_NumberBoxesPerOrderLine(){
            AllocationService service = new AllocationService(warehouse, orders, modeByOrderIdMap);
            service.allocate();
        //  Orders has 2 orders:
        //      ORD00001 with 3 lines: [low priority]   -----> PARTIAL
        //            line 1: requesting 1 x SKU0001   -----> should be undispatchable
        //                   should have 0 boxes
        //            line 2: requesting 1 x SKU0002   -----> should be eligible
        //                   should have 1 boxes
        //            line 3: requesting 1 x SKU0003   -----> should be undispatchable
        //                   should have 0 boxes
        //            line 4: requesting 5 x SKU0007   -----> should be partial
        //                   should have 1 boxes
        //      ORD00002 with 2 lines: [high priority]  -----> STRICT
        //            line 1: requesting 2 x SKU0001   -----> should be eligible
        //                   should have 1 boxes
        //            line 2: requesting 1 x SKU0003   -----> should be undispatchable
        //                   should have 0 boxes
        //            line 3: requesting 10 x SKU0002   -----> should be eligible
        //                   should have 1 boxes
        //      ORD00003 with 1 line: [low priority]  -----> PARTIAL
        //            line 1: requesting 50 x SKU0002   -----> should be partial
        //                   should have 3 boxes
        //   Warehouse has :
        //            1 box with SKU0001
        //              box1 with 2 items
        //            3 box with SKU0002
        //              box2 with 10 items
        //              box3 with 10 items
        //              box4 with 1 item
        //              box6 with 1 item
        //            1 box with SKU0007
        //              box5 with 2 items
        Order orderA  = orders.getOrderById("ORD00001");
        Order orderB = orders.getOrderById("ORD00002");
        Order orderC = orders.getOrderById("ORD00003");

        OrderLine oALine1 = orderA.getOrderLineByLineNo(1);
        OrderLine oALine2 = orderA.getOrderLineByLineNo(2);
        OrderLine oALine3 = orderA.getOrderLineByLineNo(3);
        OrderLine oALine4 = orderA.getOrderLineByLineNo(4);

        OrderLine oBLine1 = orderB.getOrderLineByLineNo(1);
        OrderLine oBLine2 = orderB.getOrderLineByLineNo(2);
        OrderLine oBLine3 = orderB.getOrderLineByLineNo(3);

        OrderLine oCLine1 = orderC.getOrderLineByLineNo(1);

        assertEquals(0, oALine1.getPicks().size());

        assertEquals(1, oALine2.getPicks().size());
        assertEquals(0, oALine3.getPicks().size());
        assertEquals(1, oALine4.getPicks().size());

        assertEquals(1, oBLine1.getPicks().size());
        assertEquals(0, oBLine2.getPicks().size());
        assertEquals(1, oBLine3.getPicks().size());

    }

    @Test
    public void testAllocate_AllocatedQtyOrderLine(){
        AllocationService service = new AllocationService(warehouse, orders, modeByOrderIdMap);
        service.allocate();
        //  Orders has 2 orders:
        //      ORD00001 with 3 lines: [low priority]   -----> PARTIAL
        //            line 1: requesting 1 x SKU0001   -----> should be undispatchable
        //                   should have 0 boxes
        //            line 2: requesting 1 x SKU0002   -----> should be eligible
        //                   should have 1 boxes
        //            line 3: requesting 1 x SKU0003   -----> should be undispatchable
        //                   should have 0 boxes
        //            line 4: requesting 5 x SKU0007   -----> should be partial
        //                   should have 1 boxes
        //      ORD00002 with 2 lines: [high priority]  -----> STRICT
        //            line 1: requesting 2 x SKU0001   -----> should be eligible
        //                   should have 1 boxes
        //            line 2: requesting 1 x SKU0003   -----> should be undispatchable
        //                   should have 0 boxes
        //            line 3: requesting 10 x SKU0002   -----> should be eligible
        //                   should have 1 boxes
        //      ORD00003 with 1 line: [low priority]  -----> PARTIAL
        //            line 1: requesting 50 x SKU0002   -----> should be partial
        //                   should have 3 boxes
        //   Warehouse has :
        //            1 box with SKU0001
        //              box1 with 2 items
        //            3 box with SKU0002
        //              box2 with 10 items
        //              box3 with 10 items
        //              box4 with 1 item
        //              box6 with 1 item
        //            1 box with SKU0007
        //              box5 with 2 items
        Order orderA  = orders.getOrderById("ORD00001");
        Order orderB = orders.getOrderById("ORD00002");
        Order orderC = orders.getOrderById("ORD00003");

        OrderLine oALine1 = orderA.getOrderLineByLineNo(1);
        OrderLine oALine2 = orderA.getOrderLineByLineNo(2);
        OrderLine oALine3 = orderA.getOrderLineByLineNo(3);
        OrderLine oALine4 = orderA.getOrderLineByLineNo(4);

        OrderLine oBLine1 = orderB.getOrderLineByLineNo(1);
        OrderLine oBLine2 = orderB.getOrderLineByLineNo(2);
        OrderLine oBLine3 = orderB.getOrderLineByLineNo(3);

        OrderLine oCLine1 = orderC.getOrderLineByLineNo(1);

        assertEquals(0, oALine1.getAllocatedQty());
        assertEquals(1, oALine2.getAllocatedQty());
        assertEquals(0, oALine3.getAllocatedQty());
        assertEquals(2, oALine4.getAllocatedQty());

        assertEquals(2, oBLine1.getAllocatedQty());
        assertEquals(0, oBLine2.getAllocatedQty());
        assertEquals(10, oBLine3.getAllocatedQty());

        assertEquals(11, oCLine1.getAllocatedQty());
    }

}
