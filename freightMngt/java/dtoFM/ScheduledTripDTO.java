package dtoFM;

import domainFM.ScheduleOld;

import java.util.List;

/**
 * Represents the result of scheduling a train trip, including segment estimates and crossings.
 *
 * @param scheduleOld         The schedule for the trip.
 * @param segmentEstimates List of per-segment travel estimates.
 * @param crossings        List of required crossing operations.
 */

public record ScheduledTripDTO(
        ScheduleOld scheduleOld,
        List<SegmentEstimateDTO> segmentEstimates,
        List<CrossingOperationDTO> crossings,
        List<SegmentPassageDTO> passageTimes
) {}
