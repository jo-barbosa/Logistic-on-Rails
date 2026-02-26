package dtoFM;

import domainFM.LineNode;

/**
 * Data Transfer Object (DTO) representing a station (line node) for presentation layers.
 *
 * <p>This DTO is a lightweight, UI-friendly projection of a {@link LineNode}, exposing only:
 * <ul>
 *   <li>the station identifier ({@code stationId})</li>
 *   <li>the station name ({@code name})</li>
 * </ul>
 * It is commonly used in route listings, planned route displays, and selection menus.</p>
 */
public class StationDTO {
    /** Unique identifier of the station (maps to {@link LineNode#getNodeId()}). */
    private int stationId;

    /** Human-readable station name (maps to {@link LineNode#getName()}). */
    private String name;

    /**
     * Creates a {@code StationDTO} from raw station values.
     *
     * @param stationId the station id
     * @param name the station name
     */
    public StationDTO(int stationId, String name) {
        this.stationId = stationId;
        this.name = name;
    }

    /**
     * Creates a {@code StationDTO} from a domain {@link LineNode}.
     *
     * @param lineNode the line node to convert into a station DTO
     * @throws NullPointerException if {@code lineNode} is {@code null}
     */
    public StationDTO(LineNode lineNode) {
        this.stationId = lineNode.getNodeId();
        this.name = lineNode.getName();
    }

    /**
     * @return the station id
     */
    public int getStationId() {
        return stationId;
    }

    /**
     * @return the station name
     */
    public String getName() {
        return name;
    }

    /**
     * @return a compact string representation for logs/UI lists
     */
    @Override
    public String toString() {
        return "[" + name + "]";
    }
}
