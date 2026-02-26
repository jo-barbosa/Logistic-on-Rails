package domain;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Unit tests covering edge cases for the {@code PickStop} value object.
 *
 * <p>These tests document and verify the current, permissive behavior of {@code PickStop}:
 * <ul>
 *   <li>Instances are immutable value objects (no validation performed in constructor).</li>
 *   <li>{@code warehouseId} may be {@code null} or any {@link String} (including empty,
 *       whitespace-only or unicode).</li>
 *   <li>{@code aisle}, {@code bay} and {@code totalQty} are stored as provided and may be
 *       zero, negative, or extreme integer values.</li>
 * </ul>
 *
 * <p>If you introduce stricter validation later (for example disallowing negative coordinates
 * or quantities), update the affected tests to expect {@link IllegalArgumentException} or
 * similar behavior.</p>
 */
public class PickStopTest {

    // ---------------------------
    // Zero and boundary integers
    // ---------------------------

    @Test
    public void zeroValues_warehouseId_isAccepted() {
        PickStop s = new PickStop("W0", 0, 0, 0);
        assertEquals("W0", s.warehouseId());
    }

    @Test
    public void zeroValues_aisle_isAccepted() {
        PickStop s = new PickStop("W0", 0, 0, 0);
        assertEquals(0, s.aisle());
    }

    @Test
    public void zeroValues_bay_isAccepted() {
        PickStop s = new PickStop("W0", 0, 0, 0);
        assertEquals(0, s.bay());
    }

    @Test
    public void zeroValues_totalQty_isAccepted() {
        PickStop s = new PickStop("W0", 0, 0, 0);
        assertEquals(0, s.totalQty());
    }

    @Test
    public void zeroValues_coord_a_isZero() {
        PickStop s = new PickStop("W0", 0, 0, 0);
        assertEquals(0, s.coord().a());
    }

    @Test
    public void zeroValues_coord_b_isZero() {
        PickStop s = new PickStop("W0", 0, 0, 0);
        assertEquals(0, s.coord().b());
    }

    @Test
    public void maxIntValues_aisle_isStored() {
        PickStop s = new PickStop("WMax", Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, s.aisle());
    }

    @Test
    public void maxIntValues_bay_isStored() {
        PickStop s = new PickStop("WMax", Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, s.bay());
    }

    @Test
    public void maxIntValues_totalQty_isStored() {
        PickStop s = new PickStop("WMax", Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, s.totalQty());
    }

    @Test
    public void minIntValues_aisle_isStored_currentBehavior() {
        PickStop s = new PickStop("WMin", Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, s.aisle());
    }

    @Test
    public void minIntValues_bay_isStored_currentBehavior() {
        PickStop s = new PickStop("WMin", Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, s.bay());
    }

    @Test
    public void minIntValues_totalQty_isStored_currentBehavior() {
        PickStop s = new PickStop("WMin", Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, s.totalQty());
    }

    // ---------------------------
    // Null, empty, whitespace, unicode warehouseId
    // ---------------------------

    @Test
    public void warehouseId_null_isAllowed() {
        PickStop nullWh = new PickStop(null, 1, 2, 3);
        assertNull(nullWh.warehouseId());
    }

    @Test
    public void warehouseId_emptyString_isAllowed() {
        PickStop emptyWh = new PickStop("", 1, 2, 3);
        assertEquals("", emptyWh.warehouseId());
    }

    @Test
    public void warehouseId_null_and_empty_areDistinct() {
        PickStop nullWh = new PickStop(null, 1, 2, 3);
        PickStop emptyWh = new PickStop("", 1, 2, 3);
        assertNotEquals("null and empty-string IDs should not be equal objects", nullWh, emptyWh);
    }

    @Test
    public void warehouseId_empty_preserved() {
        PickStop empty = new PickStop("", 1, 2, 3);
        assertEquals("", empty.warehouseId());
    }

    @Test
    public void warehouseId_space_preserved() {
        PickStop space = new PickStop(" ", 1, 2, 3);
        assertEquals(" ", space.warehouseId());
    }

    @Test
    public void warehouseId_tab_preserved() {
        PickStop tabs  = new PickStop("\t", 1, 2, 3);
        assertEquals("\t", tabs.warehouseId());
    }

    @Test
    public void warehouseId_empty_and_space_areDistinct() {
        PickStop empty = new PickStop("", 1, 2, 3);
        PickStop space = new PickStop(" ", 1, 2, 3);
        assertNotEquals(empty, space);
    }

    @Test
    public void warehouseId_space_and_tab_areDistinct() {
        PickStop space = new PickStop(" ", 1, 2, 3);
        PickStop tabs  = new PickStop("\t", 1, 2, 3);
        assertNotEquals(space, tabs);
    }

    @Test
    public void warehouseId_empty_and_tab_areDistinct() {
        PickStop empty = new PickStop("", 1, 2, 3);
        PickStop tabs  = new PickStop("\t", 1, 2, 3);
        assertNotEquals(empty, tabs);
    }

    @Test
    public void warehouseId_unicode_supported() {
        String unicode = "W🚚–仓库–Δ"; // mix of emoji + non-latin
        PickStop u = new PickStop(unicode, 3, 4, 5);
        assertEquals(unicode, u.warehouseId());
    }

    @Test
    public void warehouseId_veryLong_supported() {
        byte[] longBytes = new byte[4096];
        for (int i = 0; i < longBytes.length; i++) longBytes[i] = (byte) ('A' + (i % 26));
        String veryLong = new String(longBytes, StandardCharsets.US_ASCII);
        PickStop l = new PickStop(veryLong, 3, 4, 5);
        assertEquals(veryLong, l.warehouseId());
    }

    @Test
    public void warehouseId_caseSensitivity_matters() {
        PickStop upper = new PickStop("W1", 2, 2, 3);
        PickStop lower = new PickStop("w1", 2, 2, 3);
        assertNotEquals("IDs differ by case → distinct values", upper, lower);
    }

    // ---------------------------
    // Equality nuances
    // ---------------------------

    @Test
    public void equality_includesTotalQty_currentBehavior_notEqualWhenQtyDiffers() {
        PickStop a = new PickStop("W1", 1, 1, 10);
        PickStop b = new PickStop("W1", 1, 1, 11);
        assertNotEquals("Different quantities → not equal (current semantics)", a, b);
    }

    @Test
    public void equalsHashCode_addsFirstStop_returnsTrue() {
        Set<PickStop> set = new HashSet<>();
        assertTrue(set.add(new PickStop("W1", 1, 1, 10)));
    }

    @Test
    public void equalsHashCode_addsStopWithDifferentQty_returnsTrue() {
        Set<PickStop> set = new HashSet<>();
        set.add(new PickStop("W1", 1, 1, 10));
        assertTrue(set.add(new PickStop("W1", 1, 1, 11))); // qty differs → distinct under current semantics
    }

    @Test
    public void equalsHashCode_addsStopWithDifferentBay_returnsTrue() {
        Set<PickStop> set = new HashSet<>();
        set.add(new PickStop("W1", 1, 1, 10));
        assertTrue(set.add(new PickStop("W1", 1, 2, 10)));
    }

    @Test
    public void equalsHashCode_addsStopWithDifferentWarehouse_returnsTrue() {
        Set<PickStop> set = new HashSet<>();
        set.add(new PickStop("W1", 1, 1, 10));
        assertTrue(set.add(new PickStop("W2", 1, 1, 10)));
    }

    @Test
    public void equalsHashCode_finalSize_shouldBe4() {
        Set<PickStop> set = new HashSet<>();
        set.add(new PickStop("W1", 1, 1, 10));
        set.add(new PickStop("W1", 1, 1, 11));
        set.add(new PickStop("W1", 1, 2, 10));
        set.add(new PickStop("W2", 1, 1, 10));
        assertEquals(4, set.size());
    }

    // ---------------------------
    // Constructive guidance for future validation (optional)
    // ---------------------------

    /*
     * Notes for future validation rules: if you enforce non-negative aisles/bays/qtys, update
     * the commented tests below to expect IllegalArgumentException on invalid constructor inputs.
     */

    // @Test(expected = IllegalArgumentException.class)
    // public void negativeAisle_rejected_afterValidationIsAdded() {
    //     new PickStop("W", -1, 0, 1);
    // }

    // @Test(expected = IllegalArgumentException.class)
    // public void negativeBay_rejected_afterValidationIsAdded() {
    //     new PickStop("W", 0, -1, 1);
    // }

    // @Test(expected = IllegalArgumentException.class)
    // public void negativeQty_rejected_afterValidationIsAdded() {
    //     new PickStop("W", 0, 0, -1);
    // }
}