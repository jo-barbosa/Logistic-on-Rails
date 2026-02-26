package domainFM;

/**
 * Represents a wagon entity.
 *
 * @param id             Unique identifier.
 * @param modelId        Wagon model identifier.
 * @param corporationId  Owner corporation identifier.
 * @param typeId         Wagon type identifier.
 * @param number         Wagon number.
 * @param yearInService  Year the wagon entered service.
 */
public record Wagon(int id, int modelId, int corporationId, int typeId, String number, int yearInService) {}
