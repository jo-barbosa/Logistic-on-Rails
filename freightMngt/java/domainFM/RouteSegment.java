package domainFM;

/**
 * Represents a segment of a route, mapping to a specific rail line and sequence.
 *
 * @param id         Unique identifier for the route segment (RouteSegmentId)
 * @param lineId     Identifier of the rail line
 * @param routeId    Identifier of the route
 * @param seqNo      Sequence number within the route
 * @param stopAtNodeB Whether the train stops at the end node of this segment
 * @param direction  Direction of travel on the line (e.g., "A2B" or "B2A")
 */
public record RouteSegment(
        int id,
        int lineId,
        int routeId,
        int seqNo,
        boolean stopAtNodeB,
        String direction
) {}

