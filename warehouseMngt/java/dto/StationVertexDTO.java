package dto;

/**
 * Data Transfer Object (DTO) representing a station vertex in the railway network graph.
 * <p>
 * This DTO is used to expose a simplified, immutable view of station entities
 * to upper layers such as the UI or controllers, without revealing the internal
 * domain model. It contains only the essential attributes required for selection
 * and display.
 */

public class StationVertexDTO {
    /**
     * Unique identifier of the station.
     */
    private final int stationId;

    /**
     * Readable name of the station.
     */
    private final String stationName;

    /**
     * Constructs a new StationVertexDTO with the given station ID and station name.
     *
     * @param stationId   unique station identifier
     * @param stationName descriptive station name
     */
    public StationVertexDTO(int stationId, String stationName) {
        this.stationId = stationId;
        this.stationName = stationName;
    }

    /**
     * Returns the unique identifier of the station.
     *
     * @return station ID
     */
    public int getStationId() {
        return stationId;
    }

    /**
     * Returns the readable name of the station.
     *
     * @return station name
     */
    public String getStationName() {
        return stationName;
    }

    /**
     * Returns a formatted string representation of the DTO.
     * <p>
     * Format: {@code "  ID | Station Name"}
     *
     * @return formatted station description
     */
    @Override
    public String toString() {
        return String.format("%4d | %s", stationId, stationName);
    }
}