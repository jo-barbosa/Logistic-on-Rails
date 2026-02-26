package controller;

import dto.RadiusSearchResultDTO;
import dto.StationDistDTO;
import service.RadiusSearchService;

import java.util.List;

/**
 * Controller for USEI10.
 * Acts as intermediary between UI and Service.
 */
public class RadiusSearchController {

    private final RadiusSearchService service;

    public RadiusSearchController() {
        this.service = new RadiusSearchService();
    }

    /**
     * Executes the radius search and returns the aggregated result DTO.
     *
     * @param lat Latitude
     * @param lon Longitude
     * @param radiusKm Radius in km
     * @return RadiusSearchResultDTO containing AVL and summary
     */
    public RadiusSearchResultDTO radiusSearch(double lat, double lon, double radiusKm) {
        return service.radiusSearch(lat, lon, radiusKm);
    }

    /**
     * Prepares displayable stations for UI.
     *
     * @param result The result DTO from radiusSearch()
     * @return List of StationDistDTO for UI
     */
    public List<StationDistDTO> getDisplayableStations(RadiusSearchResultDTO result) {
        return service.getDisplayableStations(result);
    }
}