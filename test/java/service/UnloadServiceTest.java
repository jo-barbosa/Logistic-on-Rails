package service;

import domain.*;
import org.junit.Before;
import org.junit.Test;
import service.UnloadService;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class UnloadServiceTest {
    Warehouses warehouses;
    Warehouse warehouse;
    Wagons wagons;
    UnloadService unloadService;

    //sem data de expiração
    private String [] wagondata1 = {"WGN001","BOX00001","SKU0022","7","","2025-07-05T15:42:00"};
    private String [] wagondata2 = {"WGN001","BOX00002","SKU0008","26","2026-01-05","2025-07-21T22:02:00"};
    private String [] wagondata3 = {"WGN001","BOX00003","SKU0006","52","2026-09-20","2025-09-17T21:57:00"};
    private String [] wagondata4 = {"WGN001","BOX00004","SKU0022","19","2026-01-10","2025-09-06T12:45:00"};
    // sem data de expiração
    private String [] wagondata5 = {"WGN001","BOX00005","SKU0016","64","","2025-08-06T17:56:00"};
    private String [] wagondata6 = {"WGN001","BOX00006","SKU0006","48","2026-05-16","2025-08-03T22:13:00"};
    private String [] wagondata7 = {"WGN001","BOX00007","SKU0001","55","2028-12-17","2025-09-23T21:48:00"};
    private String [] wagondata8 = {"WGN001","BOX00008","SKU0018","34","2026-01-05","2025-08-04T03:07:00"};
    private String [] wagondata9 = {"WGN001","BOX00009","SKU0019","75","2026-02-04","2025-08-14T02:43:00"};
    // sem data de expiração
    private String [] wagondata10 = {"WGN001","BOX00010","SKU0005","74","","2025-08-06T00:19:00"};
    //ordem geral de armazenamento das boxes para cumprir FEFO/FIFO
    //2,4,8,9,6,3,7,1,10,5

    @Before
    public void setUp() {

        wagons = new Wagons();
        String [] baydata1 = {"W1","1","1","4"};
        String [] baydata2 = {"W1","1","2","10"};
        String [] baydata3 = {"W1","1","3","12"};
        String [] baydata4 = {"W1","1","4","15"};

        warehouses = new Warehouses();
        warehouse = warehouses.getOrCreateWarehouse("W1");
        warehouse.loadBay(baydata1);
        warehouse.loadBay(baydata2);
        warehouse.loadBay(baydata3);
        warehouse.loadBay(baydata4);

    }



    @Test
    public void testConstructor_NullWagons_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new UnloadService(null, warehouse);
        });
    }

    @Test
    public void testConstructor_NullWarehouse_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new UnloadService(wagons, null);
        });

    }

    @Test
    public void testUnloadWagons_InvalidWagons_ThrowsException() {
        //at this point, wagons is initialized but empty
        wagons = new Wagons(); // Reset to empty for this test
        unloadService = new UnloadService(wagons, warehouse);
        assertThrows(IllegalArgumentException.class, () -> {
            unloadService.unloadWagons();
        });

    }

    @Test
    public void testUnloadWagons_SuccessfulUnload() {
        wagons.loadWagon(wagondata1);
        wagons.loadWagon(wagondata2);
        wagons.loadWagon(wagondata3);
        wagons.loadWagon(wagondata4);
        wagons.loadWagon(wagondata5);
        wagons.loadWagon(wagondata6);
        wagons.loadWagon(wagondata7);
        wagons.loadWagon(wagondata8);
        wagons.loadWagon(wagondata9);
        wagons.loadWagon(wagondata10);

        unloadService = new UnloadService(wagons, warehouse);
        unloadService.unloadWagons();

        // Verify that boxes are all stored
        assertEquals(10, warehouse.getTotalBoxesStored());
        List<Bay> bays = warehouse.getAllBays();

        assertTrue(bays.get(0).getBoxes().stream()
            .anyMatch(box -> "BOX00002".equals(box.getBoxId())));
        assertTrue(bays.get(1).getBoxes().stream()
            .anyMatch(box -> "BOX00005".equals(box.getBoxId())));

    }


}