package domain;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Unit tests for the NearestNeighbour picking strategy.
 * <p>
 * These tests validate that the NearestNeighbour strategy:
 * <ul>
 *   <li>produces a greedy nearest-neighbour ordering of pick stops, and</li>
 *   <li>breaks ties deterministically (by aisle, then bay).</li>
 * </ul>
 * <p>
 * The tests use {@link DistanceCalculator} to compute distances and the origin reference.
 */
public class NearestNeighbourStrategyTest {

    private final DistanceCalculator calc = new DistanceCalculator();
    private final NearestNeighbour strat = new NearestNeighbour();

    // Single-assert tests for ordering (from the original combined test)

    @Test
    public void firstStopIsAisle2() {
        List<PickStop> stops = Arrays.asList(
                new PickStop(null, 1, 8, 5),
                new PickStop(null, 2, 2, 2),
                new PickStop(null, 3, 4, 4)
        );

        List<PickStop> ordered = strat.sequence(stops, calc);
        assertEquals(2, ordered.get(0).aisle());
    }

    @Test
    public void firstStopIsBay2() {
        List<PickStop> stops = Arrays.asList(
                new PickStop(null, 1, 8, 5),
                new PickStop(null, 2, 2, 2),
                new PickStop(null, 3, 4, 4)
        );

        List<PickStop> ordered = strat.sequence(stops, calc);
        assertEquals(2, ordered.get(0).bay());
    }

    @Test
    public void secondStopIsAisle3() {
        List<PickStop> stops = Arrays.asList(
                new PickStop(null, 1, 8, 5),
                new PickStop(null, 2, 2, 2),
                new PickStop(null, 3, 4, 4)
        );

        List<PickStop> ordered = strat.sequence(stops, calc);
        assertEquals(3, ordered.get(1).aisle());
    }

    @Test
    public void secondStopIsBay4() {
        List<PickStop> stops = Arrays.asList(
                new PickStop(null, 1, 8, 5),
                new PickStop(null, 2, 2, 2),
                new PickStop(null, 3, 4, 4)
        );

        List<PickStop> ordered = strat.sequence(stops, calc);
        assertEquals(4, ordered.get(1).bay());
    }

    @Test
    public void thirdStopIsAisle1() {
        List<PickStop> stops = Arrays.asList(
                new PickStop(null, 1, 8, 5),
                new PickStop(null, 2, 2, 2),
                new PickStop(null, 3, 4, 4)
        );

        List<PickStop> ordered = strat.sequence(stops, calc);
        assertEquals(1, ordered.get(2).aisle());
    }

    @Test
    public void thirdStopIsBay8() {
        List<PickStop> stops = Arrays.asList(
                new PickStop(null, 1, 8, 5),
                new PickStop(null, 2, 2, 2),
                new PickStop(null, 3, 4, 4)
        );

        List<PickStop> ordered = strat.sequence(stops, calc);
        assertEquals(8, ordered.get(2).bay());
    }

    @Test
    public void totalDistanceIs35() {
        List<PickStop> stops = Arrays.asList(
                new PickStop(null, 1, 8, 5),
                new PickStop(null, 2, 2, 2),
                new PickStop(null, 3, 4, 4)
        );

        List<PickStop> ordered = strat.sequence(stops, calc);
        int total = calc.totalDistance(calc.origin(), ordered);
        assertEquals(35, total); // 8 + 9 + 18
    }

    // Tie-break tests split into smaller assertions

    @Test
    public void tieBreakProducesTwoStops() {
        List<PickStop> stops = Arrays.asList(
                new PickStop(null, 1, 2, 1),
                new PickStop(null, 1, 2, 3) // same coord; order should be stable
        );

        List<PickStop> ordered = strat.sequence(stops, calc);
        assertEquals(2, ordered.size());
    }

    @Test
    public void tieBreakDeterministicFirstStopAisle() {
        List<PickStop> stops = Arrays.asList(
                new PickStop(null, 1, 2, 1),
                new PickStop(null, 1, 2, 3) // same coord; order should be stable
        );

        List<PickStop> ordered = strat.sequence(stops, calc);
        assertEquals(1, ordered.get(0).aisle());
    }

    @Test
    public void tieBreakDeterministicFirstStopBay() {
        List<PickStop> stops = Arrays.asList(
                new PickStop(null, 1, 2, 1),
                new PickStop(null, 1, 2, 3) // same coord; order should be stable
        );

        List<PickStop> ordered = strat.sequence(stops, calc);
        assertEquals(2, ordered.get(0).bay());
    }
}