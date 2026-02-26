package domain;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Unit tests for the {@link DeterministicSweep} sequencing strategy.
 */
public class DeterministicSweepStrategyTest {

    private final DistanceCalculator calc = new DistanceCalculator();
    private final DeterministicSweep strat = new DeterministicSweep();

    // Shared sample stops used by the tests
    private List<PickStop> sampleStops() {
        return Arrays.asList(
                new PickStop(null, 3, 4, 4),
                new PickStop(null, 1, 8, 5),
                new PickStop(null, 2, 2, 2)
        );
    }

    /**
     * Ensures the first item in the ordered list is the expected stop (aisle 1,
     * bay 8).
     */
    @Test
    public void firstStopAisleIs1() {
        List<PickStop> stops = sampleStops();
        List<PickStop> ordered = strat.sequence(stops, calc);

        assertEquals(1, ordered.get(0).aisle());
    }

    @Test
    public void firstStopBayIs8() {
        List<PickStop> stops = sampleStops();
        List<PickStop> ordered = strat.sequence(stops, calc);

        assertEquals(8, ordered.get(0).bay());
    }

    /**
     * Ensures the second item in the ordered list is the expected stop (aisle
     * 2, bay 2).
     */
    @Test
    public void secondStopAisleIs2() {
        List<PickStop> stops = sampleStops();
        List<PickStop> ordered = strat.sequence(stops, calc);

        assertEquals(2, ordered.get(1).aisle());
    }

    @Test
    public void secondStopBayIs2() {
        List<PickStop> stops = sampleStops();
        List<PickStop> ordered = strat.sequence(stops, calc);

        assertEquals(2, ordered.get(1).bay());
    }

    /**
     * Ensures the third item in the ordered list is the expected stop (aisle
     * 3, bay 4).
     */
    @Test
    public void thirdStopAisleIs3() {
        List<PickStop> stops = sampleStops();
        List<PickStop> ordered = strat.sequence(stops, calc);

        assertEquals(3, ordered.get(2).aisle());
    }

    @Test
    public void thirdStopBayIs4() {
        List<PickStop> stops = sampleStops();
        List<PickStop> ordered = strat.sequence(stops, calc);

        assertEquals(4, ordered.get(2).bay());
    }

    /**
     * Validates the total distance reported by {@link DistanceCalculator}
     * for a known ordered list of pick stops matches the example value.
     *
     * <p>This test uses the example sequence from the project documentation and
     * asserts the computed total travel distance equals 33, ensuring the
     * distance calculation logic remains consistent with the example.</p>
     */
    @Test
    public void totalDistanceMatchesExample() {
        List<PickStop> ordered = Arrays.asList(
                new PickStop(null, 1, 8, 5),
                new PickStop(null, 2, 2, 2),
                new PickStop(null, 3, 4, 4)
        );
        int total = calc.totalDistance(calc.origin(), ordered);
        assertEquals(33, total);
    }
}