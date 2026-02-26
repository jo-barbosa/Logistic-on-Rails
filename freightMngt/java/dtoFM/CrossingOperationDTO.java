package dtoFM;

import java.time.LocalDateTime;

/**
 * Represents a required crossing or waiting event for a train.
 *
 * @param id                Unique identifier for the crossing operation.
 * @param trainId           The train that must wait or cross.
 * @param conflictingTrainId The other train involved in the crossing.
 * @param segmentId         The segment where the crossing occurs.
 * @param stationId         The station or siding where the crossing occurs.
 * @param estimatedTime     The estimated time of the crossing.
 * @param reason            Reason for the crossing (e.g., "Single track conflict").
 */
public record CrossingOperationDTO(
        int id,
        int trainId,
        int conflictingTrainId,
        int segmentId,
        int stationId,
        LocalDateTime estimatedTime,
        String reason
) {}

