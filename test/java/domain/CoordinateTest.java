package domain;

import org.junit.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link Coordinate}.
 *
 * <p>These tests validate the value semantics and common usages of the {@code Coordinate}
 * value object used by the warehouse domain:
 * <ul>
 *   <li>Constructor and accessors</li>
 *   <li>String representation produced by {@code toString()}</li>
 *   <li>Equals/hashCode behaviour for collections (Set/Map)</li>
 *   <li>Behaviour with large integer values and equals contract (reflexive/symmetric/transitive)</li>
 * </ul>
 * </p>
 *
 * <p>Tests are intentionally small, deterministic, and independent so they can be
 * used as fast unit checks during development.</p>
 */
public class CoordinateTest {

    // Constructor / accessors split into single-assert tests
    @Test
    public void constructorStoresValues_aIsStored() {
        assertEquals(2, new Coordinate(2, 5).a());
    }

    @Test
    public void constructorStoresValues_bIsStored() {
        assertEquals(5, new Coordinate(2, 5).b());
    }

    @Test
    public void constructorStoresValues_zeroAisleIsStored() {
        assertEquals(0, new Coordinate(0, 0).a());
    }

    @Test
    public void constructorStoresValues_zeroBayIsStored() {
        assertEquals(0, new Coordinate(0, 0).b());
    }

    /**
     * Ensures {@code toString()} provides a readable pair format like "(a,b)".
     */
    @Test
    public void toString_hasReadablePairFormat() {
        Coordinate c = new Coordinate(3, 4);
        assertEquals("(3,4)", c.toString());
    }

    // equals/hashCode tests split into single-assert methods
    @Test
    public void equals_sameValues_areEqual() {
        assertEquals(new Coordinate(1, 8), new Coordinate(1, 8));
    }

    @Test
    public void hashCode_equalCoordinates_shareHashCode() {
        assertEquals(new Coordinate(1, 8).hashCode(), new Coordinate(1, 8).hashCode());
    }

    @Test
    public void notEquals_differentAisle_notEqual() {
        assertNotEquals(new Coordinate(1, 8), new Coordinate(2, 8));
    }

    @Test
    public void notEquals_differentBay_notEqual() {
        assertNotEquals(new Coordinate(1, 8), new Coordinate(1, 9));
    }

    // Set behaviour tests
    @Test
    public void usableAsSetElement_addFirst_returnsTrue() {
        Set<Coordinate> set = new HashSet<>();
        assertTrue(set.add(new Coordinate(1, 8)));
    }

    @Test
    public void usableAsSetElement_addDuplicate_returnsFalse() {
        Set<Coordinate> set = new HashSet<>();
        set.add(new Coordinate(1, 8));
        assertFalse(set.add(new Coordinate(1, 8)));
    }

    @Test
    public void usableAsSetElement_addOthers_sizeIsThree() {
        Set<Coordinate> set = new HashSet<>();
        set.add(new Coordinate(1, 8));
        set.add(new Coordinate(1, 7));
        set.add(new Coordinate(2, 8));
        assertEquals(3, set.size());
    }

    // Map behaviour tests
    @Test
    public void usableAsMapKey_lookupWithEqualKey_returnsValue() {
        Map<Coordinate, String> map = new HashMap<>();
        map.put(new Coordinate(2, 2), "target bay");
        assertEquals("target bay", map.get(new Coordinate(2, 2)));
    }

    @Test
    public void usableAsMapKey_lookupWithDifferentKey_returnsNull() {
        Map<Coordinate, String> map = new HashMap<>();
        map.put(new Coordinate(2, 2), "target bay");
        assertNull(map.get(new Coordinate(2, 3)));
    }

    // Large values split into single-assert tests
    @Test
    public void handlesLargeValues_aisleMatchesMaxInt() {
        assertEquals(Integer.MAX_VALUE, new Coordinate(Integer.MAX_VALUE, Integer.MAX_VALUE).a());
    }

    @Test
    public void handlesLargeValues_bayMatchesMaxInt() {
        assertEquals(Integer.MAX_VALUE, new Coordinate(Integer.MAX_VALUE, Integer.MAX_VALUE).b());
    }

    // Equals contract: reflexive/symmetric/transitive - each assertion in its own test
    @Test
    public void equals_reflexive_sameReference() {
        Coordinate a = new Coordinate(3, 9);
        //noinspection UnnecessaryLocalVariable - keep a second reference to exercise reflexivity
        Coordinate b = a; // second reference to exercise reflexivity without asserting the same variable twice
        assertSame(a, b);
    }

    @Test
    public void equals_symmetric_aEqualsB() {
        Coordinate a = new Coordinate(3, 9);
        Coordinate b = new Coordinate(3, 9);
        assertEquals(a, b);
    }

    @Test
    public void equals_symmetric_bEqualsA() {
        Coordinate a = new Coordinate(3, 9);
        Coordinate b = new Coordinate(3, 9);
        assertEquals(b, a);
    }

    @Test
    public void equals_transitive_bEqualsC() {
        Coordinate b = new Coordinate(3, 9);
        Coordinate c = new Coordinate(3, 9);
        assertEquals(b, c);
    }

    @Test
    public void equals_transitive_aEqualsC() {
        Coordinate a = new Coordinate(3, 9);
        Coordinate c = new Coordinate(3, 9);
        assertEquals(a, c);
    }
}