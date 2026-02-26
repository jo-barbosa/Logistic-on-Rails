package domainFM;

import java.time.LocalDateTime;

/**
 * Associates a freight with a train for a specific period.
 *
 * @param id        Unique identifier.
 * @param trainId   Train identifier.
 * @param freightId Freight identifier.
 * @param startDate Start date of assignment.
 * @param endDate   End date of assignment (nullable).
 */
public record TrainFreight(int id, int trainId, int freightId, LocalDateTime startDate, LocalDateTime endDate) {}

