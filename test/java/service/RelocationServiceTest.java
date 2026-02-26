package service;

import dto.BayDTO;
import dto.BoxDTO;
import repos.WMSRepository;
import domain.*;
import mapper.BayMapper;
import mapper.BoxMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.RelocationService;
import service.UnloadService;
import tracking.MovementRegistry;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.Assert.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class RelocationServiceTest {

    private WMSRepository repo;
    private Orders orders;
    private Map<String, AllocationMode> modeByOrderIdMap = new HashMap<>();
    private Wagons wagons;
    private Warehouse warehouse;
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
        warehouse = warehouses.getOrCreateWarehouse("W1");

        warehouse.loadBay(new String[]{"W1", "1", "1", "2"});
        warehouse.loadBay(new String[]{"W1", "2", "2", "2"});
        warehouse.loadBay(new String[]{"W1", "3", "1", "1"});
        warehouse.loadBay(new String[]{"W1", "4", "2", "1"});
        warehouse.loadBay(new String[]{"W1", "5", "3", "1"});

        repo.setWarehouses(warehouses);

        modeByOrderIdMap = new HashMap<>();
        modeByOrderIdMap.put("ORD00001", AllocationMode.PARTIAL);
        modeByOrderIdMap.put("ORD00002", AllocationMode.STRICT);
        modeByOrderIdMap.put("ORD00003", AllocationMode.PARTIAL);

        wagons = new Wagons();
        wagons.loadWagon(new String[]{"WGN001","BOX00001","SKU0001","26","2026-01-05","2025-07-21T22:02:00"});
        wagons.loadWagon(new String[]{"WGN002","BOX00002","SKU0002","26","2026-01-05","2025-07-21T22:02:00"});

        repo.setWagons(wagons);

        UnloadService uService = new UnloadService(wagons, warehouse);
        uService.unloadWagons();

        WMSRepository.disableTestMode();
    }

    @Test
    public void testCreator() {
        assertDoesNotThrow(RelocationService::new);
    }

    @Test
    public void testRelocateBox() {
        Box boxA = warehouse.getBoxesBySKU("SKU0001").get(0);
        BoxDTO boxADTO = BoxMapper.toDTO(boxA);

        Box boxB = warehouse.getBoxesBySKU("SKU0002").get(0);
        BoxDTO boxBDTO = BoxMapper.toDTO(boxB);

        // original locations
        assertEquals("1", boxA.getAisleId());
        assertEquals("1", boxA.getBayId());

        assertEquals("1", boxB.getAisleId());
        assertEquals("1", boxB.getBayId());

        // targeted locations
        Bay bayA = new Bay(warehouse.getWarehouseId(), "4", "2", 3);
        BayDTO bayADTO = BayMapper.toDTO(bayA);

        Bay bayB = new Bay(warehouse.getWarehouseId(), "5", "3", 1);
        BayDTO bayBDTO = BayMapper.toDTO(bayB);


        RelocationService service = new RelocationService();
        service.relocateBox(boxADTO, bayADTO);
        service.relocateBox(boxBDTO, bayBDTO);

        // after relocation locations
        assertEquals("4", boxA.getAisleId());
        assertEquals("2", boxA.getBayId());

        assertEquals("5", boxB.getAisleId());
        assertEquals("3", boxB.getBayId());

    }

    @Test
    public void testRelocateInvalidBox() {
        Box invalidBox = new Box("BOX77", "SKU0001", 2, Optional.empty(), now);
        invalidBox.setAisleId("7");
        invalidBox.setBayId("99");
        invalidBox.setWarehouseId("W1");
        BoxDTO invalidBoxDTO = BoxMapper.toDTO(invalidBox);

        // original locations
        assertEquals("7", invalidBox.getAisleId());
        assertEquals("99", invalidBox.getBayId());

        // targeted locations
        Bay bayA = new Bay(warehouse.getWarehouseId(), "4", "2", 3);
        BayDTO bayADTO = BayMapper.toDTO(bayA);
        RelocationService service = new RelocationService();
        assertThrows(IllegalArgumentException.class, () -> service.relocateBox(invalidBoxDTO, bayADTO));
    }

    @Test
    public void testRelocateInvalidBay() {
        Box boxA = warehouse.getBoxesBySKU("SKU0001").get(0);
        BoxDTO boxADTO = BoxMapper.toDTO(boxA);

        // targeted locations
        Bay invalidBay = new Bay(warehouse.getWarehouseId(), "4", "99", 3);
        BayDTO invalidBayADTO = BayMapper.toDTO(invalidBay);
        RelocationService service = new RelocationService();
        assertThrows(NullPointerException.class, () -> service.relocateBox(boxADTO, invalidBayADTO));
    }

    @Test
    public void testRelocateBoxIncreasesMovementCount() {
        MovementRegistry registry = MovementRegistry.getInstance();
        int startCount = registry.getAllMovements().size();
        Box boxA = warehouse.getBoxesBySKU("SKU0001").get(0);
        BoxDTO boxADTO = BoxMapper.toDTO(boxA);

        // targeted locations
        Bay bayA = new Bay(warehouse.getWarehouseId(), "4", "2", 3);
        BayDTO bayADTO = BayMapper.toDTO(bayA);

        RelocationService service = new RelocationService();
        service.relocateBox(boxADTO, bayADTO);

        int increment = registry.getAllMovements().size() - startCount;

        // after relocation locations
        assertEquals(1, increment);
    }

    @Test
    public void testGetAvailableTargetBays() {
        Box boxA = warehouse.getBoxesBySKU("SKU0001").get(0);
        BoxDTO boxADTO = BoxMapper.toDTO(boxA);


        RelocationService service = new RelocationService();
        assertEquals(4, service.getAvailableTargetBays(boxADTO).size());

    }

    @Test
    public void testGetAvailableTargetNotAllEmpty() {

        // unload aditional wagons
        wagons.loadWagon(new String[]{"WGN002","BOX00003","SKU0002","26","2026-01-05","2025-07-21T22:02:00"});
        wagons.loadWagon(new String[]{"WGN002","BOX00004","SKU0002","26","2026-01-05","2025-07-21T22:02:00"});
        wagons.loadWagon(new String[]{"WGN002","BOX00005","SKU0002","26","2026-01-05","2025-07-21T22:02:00"});

        UnloadService uService = new UnloadService(wagons, warehouse);
        uService.unloadWagons();

        Box boxA = warehouse.getBoxesBySKU("SKU0001").get(0);
        BoxDTO boxADTO = BoxMapper.toDTO(boxA);

        RelocationService service = new RelocationService();
        assertEquals(2, service.getAvailableTargetBays(boxADTO).size());

    }

    @Test
    public void testGetAllBoxes() {
        RelocationService service = new RelocationService();
        List<BoxDTO> boxes = service.getAllBoxes();
        assertFalse(boxes.isEmpty());
        assertEquals(2, boxes.size());
        assertEquals("BOX00001", boxes.get(1).getBoxId());
        assertEquals("BOX00002", boxes.get(0).getBoxId());



    }

}
