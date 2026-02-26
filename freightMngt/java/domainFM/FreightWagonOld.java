package domainFM;

import java.time.LocalDateTime;

/**
 * Associates a wagon with a freight for a specific period.
 *
 * @param id        Unique identifier.
 * @param freightId Freight identifier.
 * @param wagonId   Wagon identifier.
 * @param modelId   Wagon model identifier.
 * @param startDate Start date of assignment.
 * @param endDate   End date of assignment (nullable).
 */

public record FreightWagonOld(
        int id,
        int freightId,
        int wagonId,
        int modelId, // <-- add this field
        LocalDateTime startDate,
        LocalDateTime endDate
) {
    public int modelId() {
        return modelId;
    }
}


