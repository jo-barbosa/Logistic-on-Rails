package domainFM;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StationTest {

    @Test
    void testIdAccessor_returnsCorrectId() {
        Station s = new Station(1, "A");
        assertEquals(1, s.id());
    }

    @Test
    void testNameAccessor_returnsCorrectName() {
        Station s = new Station(2, "Main");
        assertEquals("Main", s.name());
    }

    @Test
    void testEquality_sameValues_areEqual() {
        Station a = new Station(3, "S");
        Station b = new Station(3, "S");
        assertEquals(a, b);
    }

    @Test
    void testInequality_differentId_notEqual() {
        Station a = new Station(4, "S");
        Station b = new Station(5, "S");
        assertNotEquals(a, b);
    }

    @Test
    void testInequality_differentName_notEqual() {
        Station a = new Station(6, "A");
        Station b = new Station(6, "B");
        assertNotEquals(a, b);
    }

    @Test
    void testHashCode_equalForEqualObjects() {
        Station a = new Station(7, "X");
        Station b = new Station(7, "X");
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void testToString_containsClassName() {
        Station s = new Station(8, "Central");
        assertTrue(s.toString().contains("Station"));
    }
}

