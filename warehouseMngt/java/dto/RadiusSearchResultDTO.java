package dto;

import trees.AVL;

/**
 * DTO holding the AVL tree and summary for USEI10.
 */
public class RadiusSearchResultDTO {

    private final AVL<RadiusSearchResultKeyDTO> stationsByDistance;
    private final DensitySummaryDTO summary;

    public RadiusSearchResultDTO(AVL<RadiusSearchResultKeyDTO> stationsByDistance, DensitySummaryDTO summary) {
        this.stationsByDistance = stationsByDistance;
        this.summary = summary;
    }

    public AVL<RadiusSearchResultKeyDTO> getStationsByDistance() {
        return stationsByDistance;
    }

    public DensitySummaryDTO getSummary() {
        return summary;
    }

    @Override
    public String toString() {
        return String.format("RadiusSearchResultDTO { AVL size: %d, Summary: %s }",
                stationsByDistance.size(), summary.toString());
    }
}