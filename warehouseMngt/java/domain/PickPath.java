package domain;

import java.util.List;

/**
 * Output DTO representing an ordered sequence of pick stops and the computed total distance.
 *
 * <p>The total distance is the cumulative distance along the ordered stops and does not include
 * a return leg to the starting point.</p>
 *
 * @param orderedStops ordered list of {@link PickStop} instances representing the route
 * @param totalDistance total distance in the same units used by the application (no return leg)
 */
public record PickPath(List<PickStop> orderedStops, int totalDistance) {}