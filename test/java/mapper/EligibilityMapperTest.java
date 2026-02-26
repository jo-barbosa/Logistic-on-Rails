package mapper;

import dto.LineEligibilityDTO;
import domain.AllocationStatus;
import domain.OrderLine;
import org.junit.jupiter.api.Test;

import java.util.LinkedList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EligibilityMapperTest {

    private final EligibilityMapper mapper = new EligibilityMapper();

    @Test
    void toEligibilityDTO_mapsAllFields_andPreservesOrder() {
        // Arrange
        OrderLine l1 = new OrderLine("ORD0001", 1, "SKU0001", 5);
        OrderLine l2 = new OrderLine("ORD0002", 2, "SKU0002", 3);


        List<OrderLine> input = new LinkedList<>();
        input.add(l1);
        input.add(l2);

        LinkedList<LineEligibilityDTO> dtos = mapper.toEligibilityDTO(input);

        assertNotNull(dtos);
        assertEquals(2, dtos.size());

        LineEligibilityDTO d1 = dtos.get(0);
        assertEquals("ORD0001", d1.orderId);
        assertEquals(1, d1.lineNo);
        assertEquals("SKU0001", d1.sku);
        assertEquals(5, d1.requestedQty);
        assertEquals(0, d1.allocatedQty);
        assertEquals(AllocationStatus.UNPROCESSED.toString(), d1.status);

        LineEligibilityDTO d2 = dtos.get(1);
        assertEquals("ORD0002", d2.orderId);
        assertEquals(2, d2.lineNo);
        assertEquals("SKU0002", d2.sku);
        assertEquals(3, d2.requestedQty);
        assertEquals(0, d2.allocatedQty);
        assertEquals(AllocationStatus.UNPROCESSED.toString(), d2.status);
    }

    @Test
    void toEligibilityDTO_emptyList_throwsIllegalArgumentException() {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> mapper.toEligibilityDTO(List.of()));
        assertTrue(ex.getMessage().toLowerCase().contains("empty"));
    }

    @Test
    void toEligibilityDTO_nullList_throwsNullPointerException() {
        assertThrows(IllegalArgumentException.class, () -> mapper.toEligibilityDTO(new LinkedList<>()));
    }

    @Test
    void toEligibilityDTO_listContainingNull_throwsIllegalArgumentException() {
        List<OrderLine> input = new LinkedList<>();
        input.add(null);

        NullPointerException ex =
                assertThrows(NullPointerException.class, () -> mapper.toEligibilityDTO(input));
        assertTrue(ex.getMessage().toLowerCase().contains("cannot be null"));
    }
}
