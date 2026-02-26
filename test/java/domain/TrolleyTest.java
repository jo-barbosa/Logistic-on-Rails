package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TrolleyTest {

    private Trolley trolley;
    private static final double TROLLEY_CAPACITY = 100.0;
    private PickFragment fragment;

    @BeforeEach
    void setUp() {
        // Set up a Trolley with 100.0 kg capacity and a sample PickFragment
        trolley = new Trolley(TROLLEY_CAPACITY);
        fragment = new PickFragment("ORDER1", 1, "SKU1", 2, "BOX1", "AISLE1", "BAY1");
        fragment.calculateWeight(5.0); // Each unit weighs 5.0 kg, total 10.0 kg
    }

    @Test
    void testConstructor_ValidCapacity_InitializesCorrectly() {
        int id = trolley.getId();
        double capacity = trolley.getCapacity();
        double currentWeight = trolley.getCurrentWeight();
        List<PickFragment> fragments = trolley.getFragments();
        assertTrue(id > 0, "The trolley ID must be positive.");
        assertEquals(TROLLEY_CAPACITY, capacity, "The capacity must match the one passed to the constructor.");
        assertEquals(0.0, currentWeight, "The initial current weight must be 0.0.");
        assertNotNull(fragments, "The fragments list must not be null.");
        assertTrue(fragments.isEmpty(), "The fragments list must be empty initially.");
    }

    @Test
    void testConstructor_NonPositiveCapacity_ThrowsIllegalArgumentException() {
        double[] invalidCapacities = {0.0, -1.0};
        for (double capacity : invalidCapacities) {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> new Trolley(capacity),
                    "Must throw IllegalArgumentException for non-positive capacity: " + capacity);
            assertEquals("Trolley capacity must be a positive value.",
                    exception.getMessage(),
                    "The exception message must be the expected one.");
        }
    }

    @Test
    void testAddFragment_ValidFragment_AddsAndUpdatesWeight() {
        trolley.addFragment(fragment);
        List<PickFragment> fragments = trolley.getFragments();
        assertEquals(1, fragments.size(), "The fragments list must contain one fragment.");
        assertEquals(fragment, fragments.get(0), "The added fragment must be the same as the one passed.");
        assertEquals(10.0, trolley.getCurrentWeight(), "The current weight must be updated to 10.0 kg.");
    }

    @Test
    void testAddFragment_NullFragment_ThrowsNullPointerException() {
        PickFragment nullFragment = null;
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> trolley.addFragment(nullFragment),
                "Must throw NullPointerException when the fragment is null.");
        assertEquals("PickFragment cannot be null.",
                exception.getMessage(),
                "The exception message must be the expected one.");
    }

    @Test
    void testAddFragment_FragmentExceedsCapacity_ThrowsIllegalStateException() {
        PickFragment heavyFragment = new PickFragment("ORDER2", 2, "SKU2", 1, "BOX2", "AISLE2", "BAY2");
        heavyFragment.calculateWeight(TROLLEY_CAPACITY + 1.0); // Exceeds capacity (101.0 kg)
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> trolley.addFragment(heavyFragment),
                "Must throw IllegalStateException when the fragment exceeds capacity.");
        assertEquals(String.format("Cannot add fragment with weight %.2f to Trolley #%d. It would exceed capacity.",
                        heavyFragment.getCalculatedWeight(), trolley.getId()),
                exception.getMessage(),
                "The exception message must be the expected one.");
        assertEquals(0.0, trolley.getCurrentWeight(), "The current weight must remain 0.0.");
        assertTrue(trolley.getFragments().isEmpty(), "The fragments list must remain empty.");
    }

    @Test
    void testCanFit_ValidFragment_ReturnsTrue() {
        boolean canFit = trolley.canFit(fragment);
        assertTrue(canFit, "The fragment should fit in the trolley.");
    }

    @Test
    void testCanFit_FragmentExceedsCapacity_ReturnsFalse() {
        PickFragment heavyFragment = new PickFragment("ORDER2", 2, "SKU2", 1, "BOX2", "AISLE2", "BAY2");
        heavyFragment.calculateWeight(TROLLEY_CAPACITY + 1.0); // Exceeds capacity (101.0 kg)
        boolean canFit = trolley.canFit(heavyFragment);
        assertFalse(canFit, "The fragment should not fit in the trolley.");
    }

    @Test
    void testCanFit_NullFragment_ReturnsFalse() {
        PickFragment nullFragment = null;
        boolean canFit = trolley.canFit(nullFragment);
        assertFalse(canFit, "canFit should return false for a null fragment.");
    }

    @Test
    void testCanFitAtLeastOne_NullFragment_ThrowsNullPointerException() {
        PickFragment nullFragment = null;
        assertThrows(NullPointerException.class,
                () -> trolley.canFitAtLeastOne(nullFragment),
                "Must throw NullPointerException when the fragment is null.");
    }

    @Test
    void testCanFitAtLeastOne_ValidFragmentUnitFits_ReturnsTrue() {
        PickFragment smallFragment = new PickFragment("ORDER3", 3, "SKU3", 2, "BOX3", "AISLE3", "BAY3");
        smallFragment.calculateWeight(10.0); // 2 units, 5.0 kg each, total 10.0 kg
        boolean canFit = trolley.canFitAtLeastOne(smallFragment);
        assertTrue(canFit, "canFitAtLeastOne should return true when one unit fits.");
    }

    @Test
    void testCanFitAtLeastOne_ValidFragmentUnitDoesNotFit_ReturnsFalse() {
        PickFragment largeFragment = new PickFragment("ORDER3", 3, "SKU3", 1, "BOX3", "AISLE3", "BAY3");
        largeFragment.calculateWeight(99.0); // Nearly fills the trolley
        trolley.addFragment(largeFragment);

        PickFragment heavyUnitFragment = new PickFragment("ORDER4", 4, "SKU4", 2, "BOX4", "AISLE4", "BAY4");
        heavyUnitFragment.calculateWeight(4.0); // 2 units, 2.0 kg each, total 4.0 kg
        boolean canFit = trolley.canFitAtLeastOne(heavyUnitFragment);
        assertFalse(canFit, "canFitAtLeastOne should return false when one unit does not fit.");
    }

    @Test
    void testGetUtilization_EmptyTrolley_ReturnsZero() {
        double utilization = trolley.getUtilization();
        assertEquals(0.0, utilization, "Utilization must be 0.0 for an empty trolley.");
    }

    @Test
    void testGetUtilization_PartiallyFilledTrolley_ReturnsCorrectUtilization() {
        trolley.addFragment(fragment); // 10.0 kg in 100.0 kg capacity
        double utilization = trolley.getUtilization();
        assertEquals(0.1, utilization, 0.0001, "Utilization must be 0.1 for 10.0 kg in a 100.0 kg trolley.");
    }

    @Test
    void testGetFragments_ReturnsUnmodifiableList() {
        trolley.addFragment(fragment);
        List<PickFragment> fragments = trolley.getFragments();
        assertThrows(UnsupportedOperationException.class,
                () -> fragments.add(new PickFragment("ORDER3", 3, "SKU3", 1, "BOX3", "AISLE3", "BAY3")),
                "The fragments list must be unmodifiable.");
        assertEquals(1, fragments.size(), "The fragments list must contain the added fragment.");
        assertEquals(fragment, fragments.get(0), "The fragment in the list must be the one added.");
    }

    @Test
    void testGetId_ReturnsUniqueId() {
        Trolley anotherTrolley = new Trolley(TROLLEY_CAPACITY);
        int id1 = trolley.getId();
        int id2 = anotherTrolley.getId();
        assertTrue(id1 > 0, "The first trolley ID must be positive.");
        assertTrue(id2 > id1, "The second trolley ID must be greater than the first, ensuring uniqueness.");
    }

    @Test
    void testGetCapacity_ReturnsCorrectCapacity() {
        double capacity = trolley.getCapacity();
        assertEquals(TROLLEY_CAPACITY, capacity, "The getCapacity method must return the correct capacity.");
    }

    @Test
    void testGetCurrentWeight_AfterAddingFragments_ReturnsCorrectWeight() {
        trolley.addFragment(fragment); // 10.0 kg
        PickFragment anotherFragment = new PickFragment("ORDER2", 2, "SKU2", 3, "BOX2", "AISLE2", "BAY2");
        anotherFragment.calculateWeight(5.0); // 15.0 kg
        trolley.addFragment(anotherFragment);
        double currentWeight = trolley.getCurrentWeight();
        assertEquals(25.0, currentWeight, "The current weight must be 25.0 kg after adding two fragments.");
    }

    @Test
    void testToString_ReturnsCorrectString() {
        trolley.addFragment(fragment); // 10.0 kg
        String result = trolley.toString();
        assertEquals(String.format("Trolley #%d [Weight: %.2f/%.2f kg, Fragments: %d]",
                        trolley.getId(), 10.0, TROLLEY_CAPACITY, 1),
                result,
                "The toString representation must reflect the trolley's state correctly.");
    }

    @Test
    void testToString_EmptyTrolley_ReturnsCorrectString() {
        String result = trolley.toString();
        assertEquals(String.format("Trolley #%d [Weight: %.2f/%.2f kg, Fragments: %d]",
                        trolley.getId(), 0.0, TROLLEY_CAPACITY, 0),
                result,
                "The toString representation must reflect an empty trolley's state correctly.");
    }
}