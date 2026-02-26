package dtoFM;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Represents a single step in the simulation timeline of a vehicle or service.
 * <p>
 * This record is used in the USLP10 simulation to model events such as stops and passages,
 * assisting in conflict detection and resolution.
 * <p>
 * Delay-related fields capture timing deviations:
 * <ul>
 *   <li>{@code accumulatedDelay} indicates the total delay accumulated up to this step.</li>
 *   <li>{@code newDelayHere} represents any additional delay introduced at this step.</li>
 * </ul>
 */
public record SimulationTimelineStepDTO(
        int sequenceId,
        int lineId,
        LocalDateTime arrivalTime,
        LocalDateTime departureTime,
        boolean isStop,
        long scheduledDwellTime,
        Duration accumulatedDelay,
        Duration newDelayHere,
        String conflictInfo
) {
    /**
     * Determines the operational status of this timeline step.
     * <p>
     * The status can be:
     * <ul>
     *   <li>{@code DESTINATION} if this is a final destination with zero dwell time.</li>
     *   <li>{@code WAITING} if a new delay is generated here, including conflict details.</li>
     *   <li>{@code STOP} if this is a planned commercial stop, optionally marked as late.</li>
     *   <li>{@code PASS (Late)} if this is a passage with accumulated delay.</li>
     *   <li>{@code PASS} if none of the above conditions apply.</li>
     * </ul>
     *
     * @return a string describing the operational status of this step
     */
    public String getStatus() {
        if (isStop && scheduledDwellTime == 0) return "DESTINATION";

        if (newDelayHere != null && !newDelayHere.isZero()) {
            // Forced waiting due to new delay generated here
            return "WAITING (" + conflictInfo + ")";
        }

        if (isStop) {
            String delayNote = hasDelay() ? " (Late)" : "";
            return "STOP (" + scheduledDwellTime + "min)" + delayNote;
        }

        if (hasDelay()) {
            // If there is an accumulated delay, show "PASS (Late)" to avoid confusion
            return "PASS (Late)";
        }

        return "PASS";
    }

    /**
     * Checks if there is a non-negative accumulated delay at this step.
     *
     * @return {@code true} if the accumulated delay exists, is not zero, and is not negative;
     *         {@code false} otherwise
     */
    private boolean hasDelay() {
        return accumulatedDelay != null && !accumulatedDelay.isZero() && !accumulatedDelay.isNegative();
    }
}