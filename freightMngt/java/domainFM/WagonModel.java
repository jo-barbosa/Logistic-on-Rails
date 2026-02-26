package domainFM;

/**
 * Represents a wagon model with weight and payload capacity.
 *
 * @param id               Unique identifier.
 * @param weightT          Tare weight in tons.
 * @param payloadCapacityT Payload capacity in tons.
 */
public record WagonModel(int id, double weightT, double payloadCapacityT) {}