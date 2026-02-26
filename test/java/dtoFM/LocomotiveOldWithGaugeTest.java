package dtoFM;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LocomotiveOldWithGaugeTest {

    @Test
    void id_returnsValue() {
        LocomotiveWithGauge l = new LocomotiveWithGauge(1, "LocoA", true, 1668, "Iberian", 70.0, 80.0);
        assertEquals(1, l.id());
    }

    @Test
    void name_returnsValue() {
        LocomotiveWithGauge l = new LocomotiveWithGauge(2, "LocoB", false, 1435, "Standard", 90.0, 100.0);
        assertEquals("LocoB", l.name());
    }

    @Test
    void electric_returnsValue() {
        LocomotiveWithGauge l = new LocomotiveWithGauge(3, "LocoC", true, 1435, "Standard", 90.0, 100.0);
        assertTrue(l.electric());
    }

    @Test
    void gaugeWidthMm_returnsValue() {
        LocomotiveWithGauge l = new LocomotiveWithGauge(4, "LocoD", false, 1000, "Narrow", 60.0, 80.0);
        assertEquals(1000, l.gaugeWidthMm());
    }

    @Test
    void gaugeName_returnsValue() {
        LocomotiveWithGauge l = new LocomotiveWithGauge(5, "LocoE", false, 1000, "Narrow", 60.0, 80.0);
        assertEquals("Narrow", l.gaugeName());
    }

    @Test
    void operationalSpeedKmH_returnsValue() {
        LocomotiveWithGauge l = new LocomotiveWithGauge(6, "LocoF", false, 1435, "Standard", 95.5, 120.0);
        assertEquals(95.5, l.operationalSpeedKmH(), 1e-9);
    }

    @Test
    void maxSpeedKmH_returnsValue() {
        LocomotiveWithGauge l = new LocomotiveWithGauge(7, "LocoG", false, 1435, "Standard", 95.5, 110.0);
        assertEquals(110.0, l.maxSpeedKmH(), 1e-9);
    }

    // locoCapKmH() behavior cases

    @Test
    void locoCap_whenMaxGreaterThanOperational_returnsOperational() {
        LocomotiveWithGauge l = new LocomotiveWithGauge(8, "LocoH", false, 1435, "Standard", 80.0, 100.0);
        // min(operational, max) -> 80.0
        assertEquals(80.0, l.locoCapKmH(), 1e-9);
    }

    @Test
    void locoCap_whenMaxLessThanOperational_returnsMax() {
        LocomotiveWithGauge l = new LocomotiveWithGauge(9, "LocoI", false, 1435, "Standard", 120.0, 90.0);
        // min(operational, max) -> 90.0
        assertEquals(90.0, l.locoCapKmH(), 1e-9);
    }

    @Test
    void locoCap_whenMaxIsZero_usesOperational() {
        LocomotiveWithGauge l = new LocomotiveWithGauge(10, "LocoJ", false, 1435, "Standard", 75.0, 0.0);
        // maxSpeed <= 0 should fall back to operationalSpeed
        assertEquals(75.0, l.locoCapKmH(), 1e-9);
    }
}

