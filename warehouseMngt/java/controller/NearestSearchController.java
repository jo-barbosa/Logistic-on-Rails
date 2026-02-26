package controller;

import dto.StationDistDTO;
import service.NearestSearchService;

import java.util.List;
import java.util.Objects;

/**
 * Controller para USEI09 - Proximity Search (Nearest-N with Filters).
 */
public class NearestSearchController {

    private final NearestSearchService nearestSearchService;

    public NearestSearchController(NearestSearchService nearestSearchService) {
        this.nearestSearchService = Objects.requireNonNull(nearestSearchService, "nearestSearchService cannot be null");
    }

    public List<StationDistDTO> nearestSearch(
            double lat,
            double lon,
            int n,
            String timeZoneFilter
    ) {
        return nearestSearchService.findNearestN(lat, lon, n, timeZoneFilter);
    }

}