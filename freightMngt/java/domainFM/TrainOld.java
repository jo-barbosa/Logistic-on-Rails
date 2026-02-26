package domainFM;

/**
 * Represents a train entity.
 *
 * @param id            Unique identifier for the train.
 * @param code          Train code.
 * @param corporationId Operator corporation identifier.
 */
public record TrainOld(int id, String code, int corporationId) {}
