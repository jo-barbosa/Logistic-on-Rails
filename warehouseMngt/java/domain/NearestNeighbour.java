package domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Sequencing strategy that orders pick stops by repeatedly selecting the nearest
 * unvisited stop from the current position using a provided {@code DistanceCalculator}.
 *
 * <p>If two candidate stops are at the same distance from the current position,
 * a tie is broken using the {@link #TIE} comparator which compares aisle then bay.</p>
 *
 * <p>This implementation does not modify the input list and returns a new list
 * containing the stops in visit order. The starting position is obtained from
 * {@link DistanceCalculator#origin()}.</p>
 */
public class NearestNeighbour implements SequencingStrategy {

    /**
     * Tie-break comparator used when two stops are equal distance from the current
     * position. Compares by aisle first, then by bay.
     */
    private static final Comparator<PickStop> TIE =
            Comparator.comparingInt(PickStop::aisle)
                    .thenComparingInt(PickStop::bay);

    /**
     * Produce an ordered list of pick stops by repeatedly selecting the nearest
     * remaining stop to the current position.
     *
     * @param stops the collection of pick stops to sequence; this list is not modified
     * @param calc  the distance calculator used to compute distances and obtain the origin
     * @return a new list with the stops ordered according to the nearest-neighbour heuristic
     */
    @Override
    public List<PickStop> sequence(List<PickStop> stops, DistanceCalculator calc) {
        Objects.requireNonNull(stops, "stops must not be null");
        Objects.requireNonNull(calc, "calc must not be null");
        if (stops.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("stops must not contain null elements");
        }

        List<PickStop> remaining = new ArrayList<>(stops);
        List<PickStop> result    = new ArrayList<>(stops.size());

        Coordinate current = Objects.requireNonNull(calc.origin(), "calc.origin() returned null");

        while (!remaining.isEmpty()) {
            PickStop best = null;
            int bestDist  = Integer.MAX_VALUE;

            for (PickStop cand : remaining) {
                int d = calc.distance(current, cand.coord());
                if (d < bestDist || (d == bestDist && (best == null || TIE.compare(cand, best) < 0))) {
                    best = cand;
                    bestDist = d;
                }
            }

            result.add(best);
            current = best.coord();
            remaining.remove(best);
        }
        return result;
    }
}