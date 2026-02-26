package dtoFM;

/**
 * DTO representing an estimate for a railway segment.
 *
 * @param seqNo            Sequence number of the segment.
 * @param lengthM         Length of the segment in meters.
 * @param segmentLimitKmH Speed limit of the segment in kilometers per hour.
 * @param locoCapKmH      Locomotive capability in kilometers per hour.
 * @param appliedSpeedKmH Applied speed in kilometers per hour.
 * @param timeSec         Estimated time to traverse the segment in seconds.
 * @param electrified     Indicates if the segment is electrified.
 */
public record SegmentEstimateDTO(
        int seqNo,
        double lengthM,
        int segmentLimitKmH,
        double locoCapKmH,
        double appliedSpeedKmH,
        double timeSec,
        boolean electrified
) {

}

