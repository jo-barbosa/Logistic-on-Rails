package dtoFM;


import java.time.LocalDateTime;

/**
 * Passage time of a train at a specific line segment.
 */
public record SegmentPassageDTO(
        int lineSegmentId,
        int seqNo,
        int lineId,
        int startNodeId,
        int endNodeId,
        LocalDateTime startTime,
        LocalDateTime arrivalTime,
        boolean stopAtNode,
        int numberOfTracks,
        String direction,
        int preferredWaitNodeId
) {}
