package dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AllocationFragmentDTOTest {

    @Test
    void testAllFields() {
        AllocationFragmentDTO dto = new AllocationFragmentDTO(
                "ORD0001", 3, "SKU0007", 2, "BOX42", "1", "2");

        assertEquals("ORD0001", dto.orderId);
        assertEquals(3, dto.lineNo);
        assertEquals("SKU0007", dto.sku);
        assertEquals(2, dto.qty);
        assertEquals("BOX42", dto.boxId);
        assertEquals("1", dto.aisle);
        assertEquals("2", dto.bay);
    }


    @Test
    void test_toString_matchesExpectedFormat() {
        AllocationFragmentDTO dto = new AllocationFragmentDTO(
                "ORD0001", 4, "SKU0002", 5, "BOX1", "A1", "B2");

        String expected = "| ORD0001  | lineNo  4 | SKU0002 | Qty    5 | BoxId: BOX1            | Aisle: A1    | Bay: B2   |";
        assertEquals(expected, dto.toString());
    }



    @Test
    void testHandlesEmptyStrings() {
        assertThrows(IllegalArgumentException.class, ()-> new AllocationFragmentDTO(
                "", 0, "", 0, "", "", ""));

    }

    @Test
    void testHandlesNulls() {
        assertThrows(IllegalArgumentException.class, ()-> new AllocationFragmentDTO(null, 3, null,
                0, null, null, null));
    }

    @Test
    void testNegativeNumbers() {
        assertThrows(IllegalArgumentException.class, ()-> new AllocationFragmentDTO("ORD0001", -4,
                "SKU0002", 5, "BOX1", "A1", "B2"));
        assertThrows(IllegalArgumentException.class, ()-> new AllocationFragmentDTO("ORD0001", 4,
                "SKU0002", -5, "BOX1", "A1", "B2"));
    }
}
