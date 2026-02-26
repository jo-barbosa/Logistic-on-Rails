package domainFM;

/**
 * Represents a segment of a railway line with its properties.
 *
 * @param id               Unique identifier for the line segment.
 * @param lineId           Identifier of the line to which this segment belongs.
 * @param seqNo            Sequence number of the segment within the line.
 * @param electrified      Indicates if the segment is electrified.
 * @param lengthM         Length of the segment in meters.
 * @param speedLimitKmH   Speed limit on the segment in kilometers per hour.
 * @param numberOfTracks  Number of tracks in the segment.
 */
public record LineSegmentOld(
        int id, int lineId, int seqNo, boolean electrified,
        double lengthM, int speedLimitKmH, int numberOfTracks) {

}

