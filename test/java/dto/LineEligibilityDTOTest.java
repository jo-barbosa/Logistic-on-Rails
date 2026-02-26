package dto;

import domain.AllocationStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class LineEligibilityDTOTest {

    @Test
    void constructor_setsAllFields() {
        LineEligibilityDTO dto = new LineEligibilityDTO(
                "ORD0001", 2, "SKU0002", 5, 3, AllocationStatus.PARTIAL);

        assertEquals("ORD0001", dto.orderId);
        assertEquals(2, dto.lineNo);
        assertEquals("SKU0002", dto.sku);
        assertEquals(5, dto.requestedQty);
        assertEquals(3, dto.allocatedQty);
        assertEquals(AllocationStatus.PARTIAL.toString(), dto.status);
    }

    @ParameterizedTest
    @EnumSource(AllocationStatus.class)
    void status_isEnumToString(AllocationStatus status) {
        LineEligibilityDTO dto = new LineEligibilityDTO(
                "ORDX", 1, "SKU", 1, 0, status);

        assertEquals(status.toString(), dto.status);
    }

    @Test
    void constructor_nullStatus_throwsNpe() {
        assertThrows(NullPointerException.class, () ->
                new LineEligibilityDTO("ORD", 1, "SKU", 1, 0, null));
    }

    @Test
    void constructor_nullOrderId_throwsNpe() {
        assertThrows(NullPointerException.class, () ->
                new LineEligibilityDTO(null, 1, "SKU", 1, 0, AllocationStatus.PARTIAL));
    }

    @Test
    void constructor_nullSKU_throws() {
        assertThrows(NullPointerException.class, () ->
                new LineEligibilityDTO("ORD1", 1, null, 1, 0, AllocationStatus.PARTIAL));
    }

    @Test
    void constructor_InvalidNo_throws() {
        assertThrows(IllegalArgumentException.class, () ->
                new LineEligibilityDTO("ORD1", 1, "SKU001", -1, 0, AllocationStatus.PARTIAL));
    }

    @Test
    void constructor_InvalidQty_throws() {
        assertThrows(IllegalArgumentException.class, () ->
                new LineEligibilityDTO("ORD1", 1, "SKU001", 1, -5, AllocationStatus.PARTIAL));
    }

    @Test
    void toString_matchesExpectedFormat() {
        LineEligibilityDTO dto = new LineEligibilityDTO(
                "ORD0001", 4, "SKU0007", 5, 2, AllocationStatus.ELIGIBLE);

        String expected = "| ORD0001  | lineNo  4 | SKU0007 | Requested   5 | allocated:   2 | Status: ELIGIBLE       |";
        assertEquals(expected, dto.toString());
    }

}
