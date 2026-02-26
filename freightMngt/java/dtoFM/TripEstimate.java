package dtoFM;

import java.util.List;

/**
 * Represents an estimate for a trip, including line name, segments, total length, total time, and average speed.
 *
 * @param lineName        The name of the line for the trip.
 * @param segments        A list of segment estimates that make up the trip.
 * @param totalLengthM   The total length of the trip in meters.
 * @param totalTimeSec   The total time of the trip in seconds.
 * @param averageSpeedKmH The average speed of the trip in kilometers per hour.
 */
public record TripEstimate(
        String lineName,
        List<SegmentEstimateDTO> segments,
        double totalLengthM,
        double totalTimeSec,
        double averageSpeedKmH
) {

}
