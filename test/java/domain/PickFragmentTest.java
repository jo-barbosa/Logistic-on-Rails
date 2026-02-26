package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PickFragmentTest {

    private PickFragment fragment;
    private final String ORDER_ID = "ORD00001";
    private final int LINE_NO = 4;
    private final String SKU = "SKU1379";
    private final int QTY = 10;
    private final String BOX_ID = "BOX001";
    private final String AISLE_ID = "A-01";
    private final String BAY_ID = "B-02";
    private final double UNIT_WEIGHT = 2.5; // 10 * 2.5 = 25.0 total

    @BeforeEach
    void setUp() {
        // Set up a valid PickFragment for the tests
        fragment = new PickFragment(ORDER_ID, LINE_NO, SKU, QTY, BOX_ID, AISLE_ID, BAY_ID);
    }

    @Test
    void testConstructor_ValidParameters_InitializesCorrectly() {
        // Act: Access the initialized fields
        String orderId = fragment.getOrderId();
        int lineNo = fragment.getLineNo();
        String sku = fragment.getSku();
        int qty = fragment.getQty();
        String boxId = fragment.getBoxId();
        String aisleId = fragment.getAisleId();
        String bayId = fragment.getBayId();
        double calculatedWeight = fragment.getCalculatedWeight();

        // Assert: Verify that the PickFragment is initialized correctly
        assertEquals(ORDER_ID, orderId, "The orderId must match the one passed to the constructor.");
        assertEquals(LINE_NO, lineNo, "The lineNo must match the one passed to the constructor.");
        assertEquals(SKU, sku, "The sku must match the one passed to the constructor.");
        assertEquals(QTY, qty, "The qty must match the one passed to the constructor.");
        assertEquals(BOX_ID, boxId, "The boxId must match the one passed to the constructor.");
        assertEquals(AISLE_ID, aisleId, "The aisleId must match the one passed to the constructor.");
        assertEquals(BAY_ID, bayId, "The bayId must match the one passed to the constructor.");
        assertEquals(0.0, calculatedWeight, "The initial calculated weight must be 0.0.");
    }

    @Test
    void testConstructor_NullParameters_ThrowsNullPointerException() {
        // Arrange: Define test cases for null parameters
        Object[][] testCases = {
                {null, LINE_NO, SKU, QTY, BOX_ID, AISLE_ID, BAY_ID, "Order ID cannot be null."},
                {ORDER_ID, LINE_NO, null, QTY, BOX_ID, AISLE_ID, BAY_ID, "SKU cannot be null."},
                {ORDER_ID, LINE_NO, SKU, QTY, null, AISLE_ID, BAY_ID, "Box ID cannot be null."},
                {ORDER_ID, LINE_NO, SKU, QTY, BOX_ID, null, BAY_ID, "Aisle cannot be null."},
                {ORDER_ID, LINE_NO, SKU, QTY, BOX_ID, AISLE_ID, null, "Bay cannot be null."}
        };

        for (Object[] testCase : testCases) {
            String orderId = (String) testCase[0];
            int lineNo = (Integer) testCase[1];
            String sku = (String) testCase[2];
            int qty = (Integer) testCase[3];
            String boxId = (String) testCase[4];
            String aisle = (String) testCase[5];
            String bay = (String) testCase[6];
            String expectedMessage = (String) testCase[7];

            // Act & Assert: Verify that a NullPointerException is thrown
            NullPointerException exception = assertThrows(NullPointerException.class,
                    () -> new PickFragment(orderId, lineNo, sku, qty, boxId, aisle, bay),
                    "Must throw NullPointerException for null parameter: " + expectedMessage);
            assertEquals(expectedMessage, exception.getMessage(), "The exception message must be the expected one.");
        }
    }

    @Test
    void testConstructor_NonPositiveLineNoOrQty_ThrowsIllegalArgumentException() {
        // Arrange: Define test cases for non-positive lineNo or qty
        Object[][] testCases = {
                {ORDER_ID, 0, SKU, QTY, BOX_ID, AISLE_ID, BAY_ID},
                {ORDER_ID, -1, SKU, QTY, BOX_ID, AISLE_ID, BAY_ID},
                {ORDER_ID, LINE_NO, SKU, 0, BOX_ID, AISLE_ID, BAY_ID},
                {ORDER_ID, LINE_NO, SKU, -1, BOX_ID, AISLE_ID, BAY_ID}
        };

        for (Object[] testCase : testCases) {
            String orderId = (String) testCase[0];
            int lineNo = (Integer) testCase[1];
            String sku = (String) testCase[2];
            int qty = (Integer) testCase[3];
            String boxId = (String) testCase[4];
            String aisle = (String) testCase[5];
            String bay = (String) testCase[6];

            // Act & Assert: Verify that an IllegalArgumentException is thrown
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> new PickFragment(orderId, lineNo, sku, qty, boxId, aisle, bay),
                    "Must throw IllegalArgumentException for non-positive lineNo or qty: lineNo=" + lineNo + ", qty=" + qty);
            assertEquals("Line number and quantity must be positive.",
                    exception.getMessage(),
                    "The exception message must be the expected one.");
        }
    }

    @Test
    void testCalculateWeight_ValidUnitWeight_CalculatesCorrectly() {
        // Act: Calculate weight with unit weight of 2.5 kg
        fragment.calculateWeight(UNIT_WEIGHT);

        // Assert: Verify that the calculated weight is correct (10 * 2.5 = 25.0 kg)
        assertEquals(25.0, fragment.getCalculatedWeight(), "The calculated weight must be 25.0 kg.");
    }

    @Test
    void testCalculateWeight_ZeroUnitWeight_CalculatesCorrectly() {
        // Act: Calculate weight with unit weight of 0.0 kg
        fragment.calculateWeight(0.0);

        // Assert: Verify that the calculated weight is 0.0 (10 * 0.0 = 0.0 kg)
        assertEquals(0.0, fragment.getCalculatedWeight(), "The calculated weight must be 0.0 for zero unit weight.");
    }

    @Test
    void testCalculateWeight_NegativeUnitWeight_ThrowsIllegalArgumentException() {
        // Arrange: Define invalid unit weight
        double invalidUnitWeight = -1.0;

        // Act & Assert: Verify that an IllegalArgumentException is thrown
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> fragment.calculateWeight(invalidUnitWeight),
                "Must throw IllegalArgumentException for negative unit weight: " + invalidUnitWeight);
        assertEquals("Unit weight cannot be negative.",
                exception.getMessage(),
                "The exception message must be the expected one.");
        assertEquals(0.0, fragment.getCalculatedWeight(), "The calculated weight must remain 0.0.");
    }

    @Test
    void testGetCalculatedWeight_BeforeCalculation_ReturnsZero() {
        // Act: Get calculated weight
        double calculatedWeight = fragment.getCalculatedWeight();

        // Assert: Verify that the calculated weight is 0.0
        assertEquals(0.0, calculatedWeight, "The calculated weight must be 0.0 before calculation.");
    }

    @Test
    void testGetters_ReturnCorrectValues() {
        // Arrange: Calculate weight to ensure all fields are set
        fragment.calculateWeight(UNIT_WEIGHT);

        // Act: Call all getters
        String orderId = fragment.getOrderId();
        int lineNo = fragment.getLineNo();
        String sku = fragment.getSku();
        int qty = fragment.getQty();
        String boxId = fragment.getBoxId();
        String aisleId = fragment.getAisleId();
        String bayId = fragment.getBayId();
        double calculatedWeight = fragment.getCalculatedWeight();

        // Assert: Verify that all getters return the correct values
        assertEquals(ORDER_ID, orderId, "getOrderId must return the correct orderId.");
        assertEquals(LINE_NO, lineNo, "getLineNo must return the correct lineNo.");
        assertEquals(SKU, sku, "getSku must return the correct sku.");
        assertEquals(QTY, qty, "getQty must return the correct quantity.");
        assertEquals(BOX_ID, boxId, "getBoxId must return the correct boxId.");
        assertEquals(AISLE_ID, aisleId, "getAisleId must return the correct aisleId.");
        assertEquals(BAY_ID, bayId, "getBayId must return the correct bayId.");
        assertEquals(25.0, calculatedWeight, "getCalculatedWeight must return the correct calculated weight.");
    }

    @Test
    void testCompareTo_DifferentWeights_ReturnsCorrectOrder() {
        // Arrange: Create two fragments with different weights
        PickFragment fragment1 = new PickFragment(ORDER_ID, LINE_NO, SKU, QTY, BOX_ID, AISLE_ID, BAY_ID);
        fragment1.calculateWeight(2.5); // Weight = 25.0 kg
        PickFragment fragment2 = new PickFragment("ORD00002", 2, "SKU1380", 5, "BOX002", "A-02", "B-03");
        fragment2.calculateWeight(6.0); // Weight = 30.0 kg

        // Act & Assert: Verify descending order (larger weight comes first)
        assertTrue(fragment1.compareTo(fragment2) > 0, "fragment1 (25.0 kg) should be greater than fragment2 (30.0 kg) in descending order.");
        assertTrue(fragment2.compareTo(fragment1) < 0, "fragment2 (30.0 kg) should be less than fragment1 (25.0 kg) in descending order.");
    }

    @Test
    void testCompareTo_EqualWeights_ReturnsZero() {
        // Arrange: Create two fragments with the same weight
        PickFragment fragment1 = new PickFragment(ORDER_ID, LINE_NO, SKU, QTY, BOX_ID, AISLE_ID, BAY_ID);
        fragment1.calculateWeight(2.5); // Weight = 25.0 kg
        PickFragment fragment2 = new PickFragment("ORD00002", 2, "SKU1380", 5, "BOX002", "A-02", "B-03");
        fragment2.calculateWeight(5.0); // Weight = 25.0 kg (5 * 5.0)

        // Act & Assert: Verify that compareTo returns 0 for equal weights
        assertEquals(0, fragment1.compareTo(fragment2), "Fragments with equal weights should return 0.");
        assertEquals(0, fragment2.compareTo(fragment1), "Fragments with equal weights should return 0 (symmetric).");
    }

    @Test
    void testToString_ReturnsCorrectString() {
        // Arrange: Calculate weight to include in toString
        fragment.calculateWeight(UNIT_WEIGHT);

        // Act: Call toString
        String result = fragment.toString();

        // Assert: Verify the toString representation
        assertEquals(String.format("PickFragment{orderId='%s', lineNo=%d, sku='%s', qty=%d, boxId='%s', aisle='%s', bay='%s', weight=%.2f}",
                        ORDER_ID, LINE_NO, SKU, QTY, BOX_ID, AISLE_ID, BAY_ID, 25.0),
                result,
                "The toString representation must reflect all attributes correctly.");
    }

    @Test
    void testToString_BeforeWeightCalculation_ReturnsCorrectString() {
        // Act: Call toString
        String result = fragment.toString();

        // Assert: Verify the toString representation
        assertEquals(String.format("PickFragment{orderId='%s', lineNo=%d, sku='%s', qty=%d, boxId='%s', aisle='%s', bay='%s', weight=%.2f}",
                        ORDER_ID, LINE_NO, SKU, QTY, BOX_ID, AISLE_ID, BAY_ID, 0.0),
                result,
                "The toString representation must reflect all attributes with zero weight before calculation.");
    }

    @Test
    void testEqualsAndHashCode_EqualFragments_ReturnsTrueAndSameHash() {
        // Arrange: Create two fragments with the same orderId, lineNo, qty, and boxId
        PickFragment fragment1 = new PickFragment(ORDER_ID, LINE_NO, SKU, QTY, BOX_ID, AISLE_ID, BAY_ID);
        fragment1.calculateWeight(UNIT_WEIGHT); // Weight = 25.0 kg
        PickFragment fragment2 = new PickFragment(ORDER_ID, LINE_NO, "SKU1380", QTY, BOX_ID, "A-02", "B-03");
        fragment2.calculateWeight(UNIT_WEIGHT); // Weight = 25.0 kg

        // Act & Assert: Verify equality and hashCode
        assertEquals(fragment1, fragment2, "Fragments with same orderId, lineNo, qty, and boxId should be equal.");
        assertEquals(fragment1.hashCode(), fragment2.hashCode(), "Equal fragments must have the same hashCode.");
    }

    @Test
    void testEqualsAndHashCode_DifferentFragments_ReturnsFalse() {
        // Arrange: Create fragments with different orderId, lineNo, qty, or boxId
        PickFragment fragment1 = new PickFragment(ORDER_ID, LINE_NO, SKU, QTY, BOX_ID, AISLE_ID, BAY_ID);
        fragment1.calculateWeight(UNIT_WEIGHT); // Weight = 25.0 kg
        PickFragment fragment2 = new PickFragment("ORD00002", LINE_NO, SKU, QTY, BOX_ID, AISLE_ID, BAY_ID); // Different orderId
        PickFragment fragment3 = new PickFragment(ORDER_ID, 5, SKU, QTY, BOX_ID, AISLE_ID, BAY_ID); // Different lineNo
        PickFragment fragment4 = new PickFragment(ORDER_ID, LINE_NO, SKU, 5, BOX_ID, AISLE_ID, BAY_ID); // Different qty
        PickFragment fragment5 = new PickFragment(ORDER_ID, LINE_NO, SKU, QTY, "BOX002", AISLE_ID, BAY_ID); // Different boxId

        // Act & Assert: Verify inequality
        assertNotEquals(fragment1, fragment2, "Fragments with different orderId should not be equal.");
        assertNotEquals(fragment1, fragment3, "Fragments with different lineNo should not be equal.");
        assertNotEquals(fragment1, fragment4, "Fragments with different qty should not be equal.");
        assertNotEquals(fragment1, fragment5, "Fragments with different boxId should not be equal.");
    }

    @Test
    void testEquals_NullAndDifferentClass_ReturnsFalse() {
        // Arrange: Create a fragment
        PickFragment fragment1 = new PickFragment(ORDER_ID, LINE_NO, SKU, QTY, BOX_ID, AISLE_ID, BAY_ID);

        // Act & Assert: Verify null and different class
        assertNotEquals(fragment1, null, "Fragment should not be equal to null.");
        assertNotEquals(fragment1, new Object(), "Fragment should not be equal to a different class.");
    }

    @Test
    void testEquals_SameObject_ReturnsTrue() {
        // Act & Assert: Verify that a fragment is equal to itself
        assertEquals(fragment, fragment, "Fragment should be equal to itself.");
    }
}