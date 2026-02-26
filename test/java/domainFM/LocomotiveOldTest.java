package domainFM;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LocomotiveOldTest {

    @Test
    void testIdAccessor() {
        LocomotiveOld l = new LocomotiveOld(1, "Loco", 2, true, 3, 80.0, 100.0);
        assertEquals(1, l.id());
    }

    @Test
    void testNameAccessor() {
        LocomotiveOld l = new LocomotiveOld(1, "Loco", 2, true, 3, 80.0, 100.0);
        assertEquals("Loco", l.name());
    }

    @Test
    void testModelIdAccessor() {
        LocomotiveOld l = new LocomotiveOld(1, "Loco", 42, true, 3, 80.0, 100.0);
        assertEquals(42, l.modelId());
    }

    @Test
    void testElectricAccessor() {
        LocomotiveOld l = new LocomotiveOld(1, "Loco", 2, true, 3, 80.0, 100.0);
        assertTrue(l.electric());
    }

    @Test
    void testGaugeIdAccessor() {
        LocomotiveOld l = new LocomotiveOld(1, "Loco", 2, true, 7, 80.0, 100.0);
        assertEquals(7, l.gaugeId());
    }

    @Test
    void testOperationalSpeedAccessor() {
        LocomotiveOld l = new LocomotiveOld(1, "Loco", 2, true, 3, 88.5, 100.0);
        assertEquals(88.5, l.operationalSpeedKmH(), 1e-9);
    }

    @Test
    void testMaxSpeedAccessor() {
        LocomotiveOld l = new LocomotiveOld(1, "Loco", 2, true, 3, 80.0, 120.0);
        assertEquals(120.0, l.maxSpeedKmH(), 1e-9);
    }

    @Test
    void testLocoCapUsesMaxWhenLower() {
        LocomotiveOld l = new LocomotiveOld(1, "Loco", 2, true, 3, 100.0, 80.0);
        assertEquals(80.0, l.locoCapKmH(), 1e-9);
    }

    @Test
    void testLocoCapUsesOperationalWhenMaxHigher() {
        LocomotiveOld l = new LocomotiveOld(1, "Loco", 2, true, 3, 90.0, 120.0);
        assertEquals(90.0, l.locoCapKmH(), 1e-9);
    }

    @Test
    void testLocoCapUsesOperationalWhenMaxZero() {
        LocomotiveOld l = new LocomotiveOld(1, "Loco", 2, true, 3, 95.0, 0.0);
        assertEquals(95.0, l.locoCapKmH(), 1e-9);
    }

    @Test
    void testLocoCapUsesOperationalWhenMaxNegative() {
        LocomotiveOld l = new LocomotiveOld(1, "Loco", 2, true, 3, 70.0, -10.0);
        assertEquals(70.0, l.locoCapKmH(), 1e-9);
    }
}

