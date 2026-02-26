package domainFM;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Represents the occupancy of a physical infrastructure segment by a specific train 
 * during a time interval in a multi-train dispatch system.
 * <p>
 * This class is used to detect conflicts between train segments and to manage delay propagation.
 * It tracks the time interval a train occupies a segment, any delays applied, and conflict details.
 * The class is mutable to allow updating times and delays as the dispatch process evolves.
 */
public class TrafficSegment {

    private final int trainId;
    private final int segmentId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Duration accumulatedDelay = Duration.ZERO;

    /**
     * Index of this segment in the train's original route.
     */
    private int routeIndex;

    /**
     * Description of the conflict that caused a delay at this segment, if any.
     */
    private String conflictInfo = null;

    /**
     * The specific delay duration generated exactly at this segment.
     */
    private Duration delayHere = Duration.ZERO;

    /**
     * Constructs a TrafficSegment.
     *
     * @param trainId   Identifier of the train
     * @param segmentId Identifier of the physical segment (Line/Track)
     * @param startTime Entrance time in the segment
     * @param endTime   Exit time from the segment
     */
    public TrafficSegment(int trainId, int segmentId, LocalDateTime startTime, LocalDateTime endTime) {
        this.trainId = trainId;
        this.segmentId = segmentId;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    /**
     * Determines if this segment's time interval overlaps or touches the time interval of another segment
     * on the same physical segment.
     *
     * @param other The other traffic segment to check against
     * @return true if the time intervals overlap or touch on the same segment; false otherwise
     */
    public boolean overlaps(TrafficSegment other) {
        if (this.segmentId != other.segmentId) return false;

        boolean startsBeforeOtherEnds = !this.startTime.isAfter(other.endTime);
        boolean endsAfterOtherStarts = !this.endTime.isBefore(other.startTime);

        return startsBeforeOtherEnds && endsAfterOtherStarts;
    }

    /**
     * Applies a delay by shifting the entire time interval of this segment forward.
     * Updates both the accumulated delay and the local delay at this segment.
     *
     * @param delay The duration to add to the segment's start and end times
     */
    public void applyDelay(Duration delay) {
        this.startTime = this.startTime.plus(delay);
        this.endTime = this.endTime.plus(delay);
        this.accumulatedDelay = this.accumulatedDelay.plus(delay);
    }

    /** @return The index of this segment in the train's original route */
    public int getRouteIndex() { return routeIndex; }
    public void setRouteIndex(int routeIndex) { this.routeIndex = routeIndex; }

    /** @return Description of the conflict that caused a delay, if any */
    public String getConflictInfo() { return conflictInfo; }
    public void setConflictInfo(String conflictInfo) { this.conflictInfo = conflictInfo; }

    /** @return The specific delay duration generated exactly at this segment */
    public Duration getDelayHere() { return delayHere; }
    public void setDelayHere(Duration delayHere) { this.delayHere = delayHere; }

    public int getTrainId() { return trainId; }
    public int getSegmentId() { return segmentId; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public Duration getAccumulatedDelay() { return accumulatedDelay; }
}