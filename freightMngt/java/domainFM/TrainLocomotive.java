package domainFM;

import java.time.LocalDateTime;

/**
 * Associates a locomotive with a train for a specific period.
 * This represents the assignment of a locomotive to a train, including the time window
 * during which the locomotive is part of the train's composition.
 *
 * @param id        Unique identifier for this assignment.
 * @param trainId   Identifier of the train.
 * @param locoId    Identifier of the locomotive.
 * @param startDate Start date and time of the assignment (inclusive).
 * @param endDate   End date and time of the assignment (nullable; if null, assignment is ongoing).
 */
public record TrainLocomotive(
        int id,
        int trainId,
        int locoId,
        LocalDateTime startDate,
        LocalDateTime endDate
) {}

