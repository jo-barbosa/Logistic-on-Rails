package mapper;

import dto.DensitySummaryDTO;
import dto.RadiusSearchResultDTO;
import dto.RadiusSearchResultKeyDTO;
import dto.StationDistDTO;
import trees.AVL;

/**
 * Mapper for converting domain and key DTOs into UI DTOs.
 */
public class RadiusSearchMapper {

    public StationDistDTO toStationDistDTO(RadiusSearchResultKeyDTO key) {
        return new StationDistDTO(key.getStationName(), key.getDistance(), key.getCountry(), key.isCity());
    }

    public RadiusSearchResultDTO toRadiusSearchResultDTO(AVL<RadiusSearchResultKeyDTO> tree, DensitySummaryDTO summary) {
        return new RadiusSearchResultDTO(tree, summary);
    }
}