package service;

import domain.Station;
import dto.StationDistDTO;
import repos.WMSRepository;
import trees.KDTree;

import java.util.*;

/**
 * USEI09 - Proximity Search (Nearest-N with Filters)
 *
 * Usa a KDTree de estações para encontrar os N vizinhos mais próximos de (lat, lon),
 * com filtro opcional por time zone. Distâncias em km com HaversineDist.
 */
public class NearestSearchService {

    private final KDTree<Station> stationTree;
    WMSRepository repository;

    /**
     * Construtor.
     *
     */
    public NearestSearchService() {
        this.repository = WMSRepository.getInstance();
        this.stationTree = repository.getStations().getKDTStation();
    }

    /**
     * Encontra os N estações mais próximas de (lat, lon), com filtro opcional de time zone.
     *
     * @param lat            latitude alvo (graus)
     * @param lon            longitude alvo (graus)
     * @param n              número de vizinhos a devolver (N >= 1)
     * @param timeZoneFilter filtro opcional de time zone (por ex. "Europe/Lisbon"); null/blank -> sem filtro
     * @return lista com até N StationDistDTO, ordenada por distância crescente (km)
     */
    public List<StationDistDTO> findNearestN(
            double lat,
            double lon,
            int n,
            String timeZoneFilter
    ) {
        if (n <= 0) {
            throw new IllegalArgumentException("n must be >= 1");
        }

        String tzFilter = (timeZoneFilter == null || timeZoneFilter.isBlank())
                ? null
                : timeZoneFilter.trim();

        // 1) nearest-N puro na KDTree (sem filtro de time zone)
        List<Station> nearestStations = stationTree.findNearestN(lat, lon, n);

        // 2) aplicar filtro de time zone e construir DTOs
        List<StationDistDTO> result = new ArrayList<>();
        for (Station s : nearestStations) {

            if (tzFilter != null && !tzFilter.equals(s.getTimeZone())) {
                continue;
            }

            double dKm = HaversineDist.distance(
                    lat,
                    lon,
                    s.getLatitude(),
                    s.getLongitude()
            );

            StationDistDTO dto = new StationDistDTO(
                    s.getName(),
                    dKm,
                    s.getCountry(),
                    s.isCity()
            );
            result.add(dto);

            if (result.size() == n) {
                break;
            }
        }

        result.sort(Comparator.comparingDouble(StationDistDTO::getDistanceKm));
        return result;
    }
}