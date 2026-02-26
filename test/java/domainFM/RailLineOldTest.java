package domainFM;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RailLineOldTest {

    @Test
    void testIdAccessorReturnsValue() {
        RailLineOld rl = new RailLineOld(1, "Main", 2, 3, 4);
        assertEquals(1, rl.id());
    }

    @Test
    void testNameAccessorReturnsValue() {
        RailLineOld rl = new RailLineOld(1, "Main", 2, 3, 4);
        assertEquals("Main", rl.name());
    }

    @Test
    void testNodeAIdAccessorReturnsValue() {
        RailLineOld rl = new RailLineOld(1, "Main", 2, 3, 4);
        assertEquals(2, rl.nodeAId());
    }

    @Test
    void testNodeBIdAccessorReturnsValue() {
        RailLineOld rl = new RailLineOld(1, "Main", 2, 3, 4);
        assertEquals(3, rl.nodeBId());
    }

    @Test
    void testGaugeIdAccessorReturnsValue() {
        RailLineOld rl = new RailLineOld(1, "Main", 2, 3, 4);
        assertEquals(4, rl.gaugeId());
    }

    @Test
    void testEqualsSameValues() {
        RailLineOld rl1 = new RailLineOld(1, "Main", 2, 3, 4);
        RailLineOld rl2 = new RailLineOld(1, "Main", 2, 3, 4);
        assertEquals(rl1, rl2);
    }

    @Test
    void testNotEqualsDifferentId() {
        RailLineOld rl1 = new RailLineOld(1, "Main", 2, 3, 4);
        RailLineOld rl2 = new RailLineOld(99, "Main", 2, 3, 4);
        assertNotEquals(rl1, rl2);
    }

    @Test
    void testHashCodeConsistentForEqualObjects() {
        RailLineOld rl1 = new RailLineOld(1, "Main", 2, 3, 4);
        RailLineOld rl2 = new RailLineOld(1, "Main", 2, 3, 4);
        assertEquals(rl1.hashCode(), rl2.hashCode());
    }

    @Test
    void testToStringContainsName() {
        RailLineOld rl = new RailLineOld(1, "Main", 2, 3, 4);
        assertTrue(rl.toString().contains("Main"));
    }
}
