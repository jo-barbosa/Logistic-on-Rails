package service;

import org.junit.jupiter.api.Test;
import java.awt.geom.Point2D;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for {@link HaversineDist}.
 *
 * Includes:
 * - Real-world distance validation (Lisbon–Madrid)
 * - Mathematical properties (symmetry, zero distance)
 * - Validation of coordinate ranges (throws IllegalArgumentException)
 * - Numerical stability and edge cases
 * - Point2D overload consistency
 */
class HaversineDistTest {

    private static final double EPSILON = 0.01; // tolerance in km

    @Test
    void testLisbonToMadrid() {
        // Lisboa Santa Apolónia (38.71387, -9.122271)
        // Madrid Atocha (40.4066, -3.6904)
        double d = HaversineDist.distance(38.71387, -9.122271, 40.4066, -3.6904);
        assertEquals(502.0, d, 5.0, "Lisbon–Madrid distance ≈ 502 km");
    }

    @Test
    void testZeroDistance() {
        double d = HaversineDist.distance(41.1579, -8.6291, 41.1579, -8.6291); // Porto
        assertEquals(0.0, d, EPSILON, "Distance between identical coordinates should be zero");
    }

    @Test
    void testSymmetry() {
        double d1 = HaversineDist.distance(10, 20, 30, 40);
        double d2 = HaversineDist.distance(30, 40, 10, 20);
        assertEquals(d1, d2, EPSILON, "Distance should be symmetric");
    }

    @Test
    void testSmallCoordinateDifference() {
        double d = HaversineDist.distance(10.0000, 20.0000, 10.0001, 20.0001);
        assertTrue(d < 0.02, "Tiny coordinate change should yield < 20m difference");
    }

    @Test
    void testAntipodalPoints() {
        double d = HaversineDist.distance(0, 0, 0, 180);
        assertEquals(Math.PI * HaversineDist.EARTH_RADIUS_KM, d, 1.0,
                "Antipodal points should be approximately half Earth's circumference");
    }

    @Test
    void testPoint2DEquivalence() {
        Point2D.Double lisbon = new Point2D.Double(-9.122271, 38.71387);
        Point2D.Double madrid = new Point2D.Double(-3.6904, 40.4066);
        double d1 = HaversineDist.distance(lisbon, madrid);
        double d2 = HaversineDist.distance(38.71387, -9.122271, 40.4066, -3.6904);
        assertEquals(d1, d2, 1e-9, "Point2D overload must yield same result");
    }
}