package domain;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Contract tests for sequencingStrategy implementations.
 * Uses the assignment's canonical example:
 *   Input stops: (1,8), (2,2), (3,4)
 *   Strategy A (DeterministicSweep) -> order: (1,8) -> (2,2) -> (3,4), total = 33
 *   Strategy B (NearestNeighbour)   -> order: (2,2) -> (3,4) -> (1,8), total = 35
 */
@RunWith(Parameterized.class)
public class SequencingStrategyTest {

    // ---- Parameters ----
    @Parameterized.Parameters(name = "{index}: {0}")
    public static Iterable<Object[]> data() {
        return Arrays.asList(new Object[][]{
                {
                        "DeterministicSweep",
                        new DeterministicSweep(), // If your impl is 'deterministicSweep', change here
                        coords(new int[][]{{1,8},{2,2},{3,4}}),
                        33
                },
                {
                        "NearestNeighbour",
                        new NearestNeighbour(),
                        coords(new int[][]{{2,2},{3,4},{1,8}}),
                        35
                }
        });
    }

    private final String name;
    private final SequencingStrategy strategy;
    private final List<Coordinate> expectedOrder;
    private final int expectedTotalDistance;

    /**
     * Test class constructor used by JUnit parameterized runner.
     *
     * @param name                  a descriptive name for the parameterised test case
     * @param strategy              the sequencing strategy instance under test
     * @param expectedOrder         the expected order of coordinates produced by the strategy
     * @param expectedTotalDistance expected total travel distance for the canonical example
     */
    public SequencingStrategyTest(String name,
                                  SequencingStrategy strategy,
                                  List<Coordinate> expectedOrder,
                                  int expectedTotalDistance) {
        this.name = name;
        this.strategy = strategy;
        this.expectedOrder = expectedOrder;
        this.expectedTotalDistance = expectedTotalDistance;
    }

    /**
     * Helper to convert an array of int pairs into a list of {@link Coordinate}.
     *
     * @param ab array where each element is an int[2] representing {aisle, bay}
     * @return list of Coordinates corresponding to the provided pairs
     */
    private static List<Coordinate> coords(int[][] ab) {
        List<Coordinate> out = new ArrayList<>(ab.length);
        for (int[] p : ab) out.add(new Coordinate(p[0], p[1]));
        return out;
    }

    // ---- Shared fixtures ----
    /**
     * Builds the canonical example input used across tests.
     *
     * @return list of PickStop instances representing the example stops
     */
    private List<PickStop> inputExample() {
        return Arrays.asList(
                new PickStop(null, 1, 8, 5),
                new PickStop(null, 2, 2, 2),
                new PickStop(null, 3, 4, 4)
        );
    }

    /**
     * Converts a list of {@link PickStop} into their {@link Coordinate} representations.
     *
     * @param stops list of PickStop to convert
     * @return list of Coordinates in the same order as the input stops
     */
    private static List<Coordinate> toCoords(List<PickStop> stops) {
        List<Coordinate> out = new ArrayList<>(stops.size());
        for (PickStop s : stops) out.add(s.coord());
        return out;
    }

    // ============================================================
    // Tests
    // ============================================================

    /**
     * Verifies that the strategy produces the expected order on the canonical example.
     */
    @Test
    public void sequence_returnsExpectedOrder_onCanonicalExample() {
        // Arrange
        List<PickStop> original = inputExample();

        // Act
        List<PickStop> ordered = strategy.sequence(original, new DistanceCalculator());

        // Assert exact order for this strategy
        List<Coordinate> actual = toCoords(ordered);
        assertEquals("Wrong order for " + name, expectedOrder, actual);
    }

    /**
     * Ensures that the strategy does not mutate the input list when sequencing.
     */
    @Test
    public void sequence_doesNotMutateInput_onCanonicalExample() {
        // Arrange
        List<PickStop> original = inputExample();
        List<PickStop> copy = new ArrayList<>(original); // to check immutability of input

        // Act
        strategy.sequence(original, new DistanceCalculator());

        // Assert
        assertEquals("Input list mutated by strategy", copy, original);
    }

    /**
     * Asserts that the computed total travel distance for the produced ordering matches
     * the expected assignment value for the canonical example.
     */
    @Test
    public void sequence_totalDistanceMatchesExpected_onCanonicalExample() {
        // Act
        List<PickStop> ordered = strategy.sequence(inputExample(), new DistanceCalculator());

        // Assert
        DistanceCalculator calc = new DistanceCalculator();
        int total = calc.totalDistance(calc.origin(), ordered);
        assertEquals("Wrong total distance for " + name, expectedTotalDistance, total);
    }

    /**
     * Ensures that an empty input list produces an empty result without errors.
     */
    @Test
    public void sequence_handlesEmptyList() {
        List<PickStop> empty = Collections.emptyList();
        List<PickStop> ordered = strategy.sequence(empty, new DistanceCalculator());
        assertTrue("Expected empty result for empty input in " + name, ordered.isEmpty());
    }

    /**
     * Checks that the strategy visits each stop exactly once and returns a permutation
     * of the input stops (no duplicates, no omissions).
     */
    @Test
    public void sequence_visitsAllStopsOnce_andOnlyOnce_cardinality() {
        List<PickStop> original = inputExample();
        Set<String> expectedKeys = new HashSet<>();
        for (PickStop s : original) expectedKeys.add(keyOf(s));

        List<PickStop> ordered = strategy.sequence(original, new DistanceCalculator());

        assertEquals("Cardinality mismatch in " + name, expectedKeys.size(), ordered.size());
    }

    @Test
    public void sequence_visitsAllStopsOnce_andOnlyOnce_noDuplicates() {
        List<PickStop> original = inputExample();
        List<PickStop> ordered = strategy.sequence(original, new DistanceCalculator());

        Set<String> actualKeys = new HashSet<>();
        for (PickStop s : ordered) {
            String k = keyOf(s);
            assertTrue("Duplicate stop encountered in " + name + " for " + k, actualKeys.add(k));
        }
    }

    @Test
    public void sequence_visitsAllStopsOnce_andOnlyOnce_isPermutation() {
        List<PickStop> original = inputExample();
        Set<String> expectedKeys = new HashSet<>();
        for (PickStop s : original) expectedKeys.add(keyOf(s));

        List<PickStop> ordered = strategy.sequence(original, new DistanceCalculator());

        Set<String> actualKeys = new HashSet<>();
        for (PickStop s : ordered) actualKeys.add(keyOf(s));

        assertEquals("Result not a permutation of input in " + name, expectedKeys, actualKeys);
    }

    /**
     * Tests that the sequencing strategy break ties deterministically when two stops
     * are at equal distance from the origin. The expected deterministic behaviour
     * is to prefer lower aisle then lower bay (as used in the assignment's tie-break).
     */
    @Test
    public void sequence_tieBreakIsDeterministic_size() {
        List<PickStop> stops = Arrays.asList(
                new PickStop(null, 2, 0, 1),
                new PickStop(null, 1, 3, 1)
        );

        List<PickStop> ordered = strategy.sequence(stops, new DistanceCalculator());

        assertEquals(2, ordered.size());
    }

    @Test
    public void sequence_tieBreakIsDeterministic_firstStop() {
        List<PickStop> stops = Arrays.asList(
                new PickStop(null, 2, 0, 1),
                new PickStop(null, 1, 3, 1)
        );

        List<PickStop> ordered = strategy.sequence(stops, new DistanceCalculator());

        assertEquals(1, ordered.get(0).aisle());
        assertEquals(3, ordered.get(0).bay());
    }

    @Test
    public void sequence_tieBreakIsDeterministic_secondStop() {
        List<PickStop> stops = Arrays.asList(
                new PickStop(null, 2, 0, 1),
                new PickStop(null, 1, 3, 1)
        );

        List<PickStop> ordered = strategy.sequence(stops, new DistanceCalculator());

        assertEquals(2, ordered.get(1).aisle());
        assertEquals(0, ordered.get(1).bay());
    }

    // ---- helpers ----
    /**
     * Builds a stable key for a {@link PickStop} used to compare identity in tests.
     *
     * @param s pick stop to create a key for
     * @return string key in the form "{warehouseId}|{aisle}|{bay}" (empty warehouseId if null)
     */
    private static String keyOf(PickStop s) {
        return (s.warehouseId() == null ? "" : s.warehouseId()) + "|" + s.aisle() + "|" + s.bay();
    }
}
