package domain;

import java.util.List;

/**
 * Strategy interface for sequencing the pick path.
 *
 * <p>Implementations provide an algorithm to order a list of {@code PickStop} instances using a
 * provided {@code DistanceCalculator}. Implementations should not modify the supplied {@code stops}
 * list unless explicitly documented; returning a new ordered list is recommended.
 *
 * @see PickStop
 * @see DistanceCalculator
 */
public interface SequencingStrategy {
    /**
     * Produce an ordered sequence of pick stops.
     *
     * @param stops the list of stops to sequence; must not be {@code null}. The list may be empty.
     * @param calc the distance calculator used to evaluate travel cost between stops; must not be {@code null}
     * @return a {@link List} of {@code PickStop} instances in the chosen visit order. Implementations
     *         are expected to return a new list or clearly document if they return the original list.
     */
    List<PickStop> sequence(List<PickStop> stops, DistanceCalculator calc);
}