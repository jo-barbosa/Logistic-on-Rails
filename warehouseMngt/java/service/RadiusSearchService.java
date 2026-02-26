package service;

import domain.Station;
import dto.DensitySummaryDTO;
import dto.RadiusSearchResultDTO;
import dto.RadiusSearchResultKeyDTO;
import dto.StationDistDTO;
import mapper.RadiusSearchMapper;
import repos.WMSRepository;
import trees.AVL;
import trees.KDTree;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for USEI10 Radius Search.
 * Complexity: O(k log k) where k = stations in radius.
 */
public class RadiusSearchService {

    private final WMSRepository repository;
    private final KDTree<Station> stationTree;
    private final RadiusSearchMapper mapper;

    public RadiusSearchService() {
        this.mapper = new RadiusSearchMapper();
        this.repository = WMSRepository.getInstance();
        this.stationTree = repository.getStations().getKDTStation();
    }

    public RadiusSearchResultDTO radiusSearch(double lat, double lon, double radiusKm) {
        if (radiusKm <= 0) throw new IllegalArgumentException("Radius must be greater than zero.");

        List<Station> stationsInRadius = stationTree.findInRadius(lat, lon, radiusKm);
        AVL<RadiusSearchResultKeyDTO> resultTree = new AVL<>();
        DensitySummaryDTO summary = new DensitySummaryDTO();

        double epsilon = 0.001;
        for (Station station : stationsInRadius) {
            double dist = HaversineDist.distance(lat, lon,
                    station.getPoint().getY(), station.getPoint().getX());
            if (dist <= radiusKm + epsilon) {
                RadiusSearchResultKeyDTO key = new RadiusSearchResultKeyDTO(
                        dist, station.getName(), station.getCountry(), station.isCity());
                resultTree.insert(key);
                summary.addStation(station);
            }
        }

        return mapper.toRadiusSearchResultDTO(resultTree, summary);
    }

    public List<StationDistDTO> getDisplayableStations(RadiusSearchResultDTO result) {
        List<StationDistDTO> displayList = new ArrayList<>();
        for (RadiusSearchResultKeyDTO key : result.getStationsByDistance().inOrder()) {
            displayList.add(mapper.toStationDistDTO(key));
        }
        return displayList;
    }
}