package domainFM;

/**
 * Represents a rail line connecting two nodes with a specific gauge.
 *
 * @param id       the unique identifier of the rail line
 * @param name     the name of the rail line
 * @param nodeAId  the identifier of the first node
 * @param nodeBId  the identifier of the second node
 * @param gaugeId  the identifier of the gauge used by the rail line
 */
public record RailLineOld(int id, String name, int nodeAId, int nodeBId, int gaugeId) {

}
