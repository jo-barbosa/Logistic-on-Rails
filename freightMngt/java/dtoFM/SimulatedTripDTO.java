package dtoFM;

import domainFM.Schedule;
import java.util.List;

/**
 * Represents the result of a train simulation (USLP10), including physics-based
 * time estimates and the detailed passage timeline.
 *
 * <p>This DTO encapsulates the final {@link Schedule} domain object (containing the overall
 * departure/arrival dates) and the granular simulation details required for analysis and plotting.</p>
 *
 * @param schedule         The domain Schedule object created/updated by the simulation.
 * @param simulationResults List of per-segment physics estimates (speed, time, energy).
 * @param timelineSteps     Detailed timeline of node passages (with LocalDateTime precision).
 */
public record SimulatedTripDTO(
        Schedule schedule,
        List<SegmentSimulationResultDTO> simulationResults,
        List<SimulationTimelineStepDTO> timelineSteps
) {}