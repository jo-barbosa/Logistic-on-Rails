package mapper;

import dto.AllocationFragmentDTO;
import domain.Box;
import domain.OrderLine;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;


public class AllocationMapperTest {
    private AllocationMapper mapper = new AllocationMapper();
    private LocalDateTime now = LocalDateTime.of(2025, 1, 1, 10, 0);

    @Test
    public void testCorrectMapping() {

        OrderLine l1 = new OrderLine("ORD0001", 1, "SKU0001", 5);
        OrderLine l2 = new OrderLine("ORD0002", 2, "SKU0002", 3);
        Box box1 = new Box("BOX1", "SKU0001", 2, Optional.empty(), now);
        box1.setBayId("A1");
        box1.setAisleId("B1");
        Box box2 = new Box("BOX2", "SKU0007", 10, Optional.empty(), now);
        box2.setBayId("A2");
        box2.setAisleId("B2");


        l1.allocate(box1, 2);
        l2.allocate(box2, 1);

        List<OrderLine> input = new LinkedList<>();
        input.add(l1);
        input.add(l2);

        mapper.toFragmentDTO(input);
        // Act
        LinkedList<AllocationFragmentDTO> dtos = mapper.toFragmentDTO(input);

        // Assert
        assertNotNull(dtos);
        assertEquals(2, dtos.size());

        AllocationFragmentDTO d1 = dtos.get(0);
        assertEquals("ORD0001", d1.orderId);
        assertEquals(1, d1.lineNo);
        assertEquals("SKU0001", d1.sku);
        assertEquals(2, d1.qty);
        assertEquals("BOX1", d1.boxId);
        assertEquals("B1", d1.aisle);
        assertEquals("A1", d1.bay);

        AllocationFragmentDTO d2 = dtos.get(1);
        assertEquals("ORD0002", d2.orderId);
        assertEquals(2, d2.lineNo);
        assertEquals("SKU0002", d2.sku);
        assertEquals(1, d2.qty);
        assertEquals("BOX2", d2.boxId);
        assertEquals("B2", d2.aisle);
        assertEquals("A2", d2.bay);
    }

    @Test
    void toFragmentDTO_emptyInput_throwsIllegalArgumentException() {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> mapper.toFragmentDTO(List.of()));
        assertTrue(ex.getMessage().toLowerCase().contains("empty"));
    }

    @Test
    void toFragmentDTO_emptyList_throwsIllegalArgumentException() {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> mapper.toFragmentDTO(List.of()));
        assertTrue(ex.getMessage().toLowerCase().contains("empty"));
    }

    @Test
    void toFragmentDTO_nullList_throwsNullPointerException() {
        assertThrows(IllegalArgumentException.class, () -> mapper.toFragmentDTO(new LinkedList<>()));
    }

    @Test
    void toFragmentDTO_listContainingNull_throwsIllegalArgumentException() {
        List<OrderLine> input = new LinkedList<>();
        input.add(null);

        assertThrows(IllegalArgumentException.class, () -> mapper.toFragmentDTO(input));
    }

    @Test
    void toFragmentDTO_nullLine(){
        assertThrows(IllegalArgumentException.class, () -> mapper.toLineFragmentDTO(null));
    }
}
