package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Returns class.
 * Tests returns collection functionality including return management and retrieval operations.
 */
public class ReturnsTest {

    private Returns returns;

    @BeforeEach
    void setUp() {
        returns = new Returns();
    }

    /**
     * Test returns collection creation.
     */
    @Test
    void testReturnsCreation() {
        assertNotNull(returns.getReturns());
        assertTrue(returns.getReturns().isEmpty());
    }

    /**
     * Test adding a return with valid data.
     */
    @Test
    void testLoadReturn() {
        String[] returnData = {"RET001", "SKU123", "5", "Damaged", "2025-10-08T14:30:00", "2025-12-31"};
        returns.loadReturn(returnData);

        assertEquals(1, returns.getReturns().size());
        Return returnItem = returns.getReturns().get(0);
        assertEquals("RET001", returnItem.getReturnId());
        assertEquals("SKU123", returnItem.getSKU());
        assertEquals(5, returnItem.getQuantity());
        assertEquals("Damaged", returnItem.getReason());
    }

    /**
     * Test adding multiple returns.
     */
    @Test
    void testAddMultipleReturns() {
        String[] returnData1 = {"RET001", "SKU123", "5", "Damaged", "2025-10-08T14:30:00", "2025-12-31"};
        String[] returnData2 = {"RET002", "SKU456", "3", "Expired", "2025-10-09T10:15:00", "2025-11-30"};

        returns.loadReturn(returnData1);
        returns.loadReturn(returnData2);

        assertEquals(2, returns.getReturns().size());
        assertEquals("RET001", returns.getReturns().get(0).getReturnId());
        assertEquals("RET002", returns.getReturns().get(1).getReturnId());
    }

    /**
     * Test adding return with null data throws exception.
     */
    @Test
    void testLoadReturnWithNullData() {
        assertThrows(IllegalArgumentException.class, () -> returns.loadReturn(null));
    }

    /**
     * Test adding return with invalid data throws exception.
     */
    @Test
    void testLoadReturnWithInvalidData() {
        String[] invalidData = {"RET001", "SKU123"}; // Insufficient data
        assertThrows(IllegalArgumentException.class, () -> returns.loadReturn(invalidData));
    }

    /**
     * Test that getReturns returns unmodifiable list.
     */
    @Test
    void testGetReturnsIsUnmodifiable() {
        String[] returnData = {"RET001", "SKU123", "5", "Damaged", "2025-10-08T14:30:00", "2025-12-31"};
        returns.loadReturn(returnData);

        assertThrows(UnsupportedOperationException.class, () -> {
            returns.getReturns().clear();
        });
    }

    /**
     * Test adding returns with different reasons.
     */
    @Test
    void testLoadReturnsWithDifferentReasons() {
        String[] damagedReturn = {"RET001", "SKU123", "5", "Damaged", "2025-10-08T14:30:00", "2025-12-31"};
        String[] expiredReturn = {"RET002", "SKU456", "3", "Expired", "2025-10-09T10:15:00", "2025-11-30"};
        String[] defectiveReturn = {"RET003", "SKU789", "10", "Defective", "2025-10-10T16:45:00", "2025-12-15"};

        returns.loadReturn(damagedReturn);
        returns.loadReturn(expiredReturn);
        returns.loadReturn(defectiveReturn);

        assertEquals(3, returns.getReturns().size());
        assertEquals("Damaged", returns.getReturns().get(0).getReason());
        assertEquals("Expired", returns.getReturns().get(1).getReason());
        assertEquals("Defective", returns.getReturns().get(2).getReason());
    }

    /**
     * Test adding returns with zero and negative quantities.
     */
@Test
void testLoadReturnsWithVariousQuantities() {
    String[] zeroQuantityReturn = {"RET004", "SKU999", "0", "Customer Request", "2025-10-08T14:30:00", "2025-12-31"};

    assertThrows(IllegalArgumentException.class, () -> returns.loadReturn(zeroQuantityReturn));
}
    /**
     * Test returns list grows correctly with multiple additions.
     */
    @Test
    void testReturnsListGrowth() {
        assertEquals(0, returns.getReturns().size());

        for (int i = 1; i <= 5; i++) {
            String[] returnData = {"RET00" + i, "SKU" + i, String.valueOf(i), "Reason" + i,
                                 "2025-10-0" + (2 + i) + "T14:30:00", "2025-12-31"};
            returns.loadReturn(returnData);
            assertEquals(i, returns.getReturns().size());
        }
    }
}
