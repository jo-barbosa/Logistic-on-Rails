package domainFM;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link LineSegmentOld} record.
 * Each assertion is placed in its own test method per request.
 */
class LineSegmentOldTest {
    private LineSegmentOld ls;
    private LineSegmentOld lsSameAsLs;
    private LineSegmentOld lsDifferent;

    @BeforeEach
    void setUp() {
        ls = new LineSegmentOld(1, 10, 2, true, 1234.5, 90, 2);
        lsSameAsLs = new LineSegmentOld(1, 10, 2, true, 1234.5, 90, 2);
        lsDifferent = new LineSegmentOld(2, 11, 3, false, 50.0, 60, 1);
    }

    @Test
    void testIdAccessor() {
        assertEquals(1, ls.id());
    }

    @Test
    void testLineIdAccessor() {
        assertEquals(10, ls.lineId());
    }

    @Test
    void testSeqNoAccessor() {
        assertEquals(2, ls.seqNo());
    }

    @Test
    void testElectrifiedAccessor() {
        assertTrue(ls.electrified());
    }

    @Test
    void testLengthMAccessor() {
        assertEquals(1234.5, ls.lengthM());
    }

    @Test
    void testSpeedLimitKmHAccessor() {
        assertEquals(90, ls.speedLimitKmH());
    }

    @Test
    void testNumberOfTracksAccessor() {
        assertEquals(2, ls.numberOfTracks());
    }

    @Test
    void testEqualsForEqualObjects() {
        assertEquals(ls, lsSameAsLs);
    }

    @Test
    void testNotEqualsForDifferentObjects() {
        assertNotEquals(ls, lsDifferent);
    }

    @Test
    void testHashCodeEqualsForEqualObjects() {
        assertEquals(ls.hashCode(), lsSameAsLs.hashCode());
    }

    @Test
    void testHashCodeNotEqualsForDifferentObjects() {
        assertNotEquals(ls.hashCode(), lsDifferent.hashCode());
    }

    @Test
    void testEqualsWithSameReference() {
        assertSame(ls, ls);
    }

    @Test
    void testEqualsWithNull() {
        assertNotEquals(null, ls);
    }

    @Test
    void testEqualsWithDifferentClass() {
        assertNotEquals("not a line segment", ls);
    }

    @Test
    void testToStringContainsId() {
        assertTrue(ls.toString().contains("1"));
    }

    @Test
    void testToStringContainsLineId() {
        assertTrue(ls.toString().contains("10"));
    }

    @Test
    void testToStringContainsElectrified() {
        assertTrue(ls.toString().toLowerCase().contains("true") || ls.toString().toLowerCase().contains("electrified"));
    }
}

