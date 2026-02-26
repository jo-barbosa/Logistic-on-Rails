package domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Strategy A: deterministic sweep sequencing.
 *
 * <p>This sequencing strategy orders pick stops by aisle in ascending order,
 * and for stops in the same aisle, orders by bay in ascending order.</p>
 */
public class DeterministicSweep implements SequencingStrategy {

    /**
     * Comparator which orders {@link PickStop} instances first by aisle (ascending),
     * then by bay (ascending).
     */
    private static final Comparator<PickStop> ORDER =
            Comparator.comparingInt(PickStop::aisle)
                    .thenComparingInt(PickStop::bay);

    /**
     * Produces a new list of {@link PickStop} objects ordered using the deterministic sweep
     * comparator ({@code ORDER}).
     *
     * <p>The original list passed in is not modified; a new {@link ArrayList} is returned.</p>
     *
     * @param stops the list of pick stops to sequence; must not be {@code null}
     * @param calc  a {@link DistanceCalculator} instance (not used by this strategy)
     * @return a new list containing the given stops ordered by aisle, then bay
     * @throws NullPointerException if {@code stops} is {@code null}
     */
    @Override
    public List<PickStop> sequence(List<PickStop> stops, DistanceCalculator calc) {
        var ordered = new ArrayList<>(stops);
        ordered.sort(ORDER);
        return ordered;
    }
}