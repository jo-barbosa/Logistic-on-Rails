package mapper;

import domain.StationVertex;
import dto.HubScoreDTO;
import service.HubScoreService.HubStats;

import java.util.ArrayList;
import java.util.List;

public class HubScoreMapper {

    /**
     * Converts a single HubStats object into a HubScoreDTO.
     */
    public static HubScoreDTO toDTO(HubStats<StationVertex> stats) {
        if (stats == null) return null;

        StationVertex station = stats.getStation();

        String id = (station != null) ? String.valueOf(station.getStationId()) : "N/A";

        String name = (station != null) ? station.getStationName() : "Unknown";

        return new HubScoreDTO(
                id,
                name,
                stats.getDegree(),
                stats.getStrength(),
                stats.getCloseness(),
                stats.getBetweenness(),
                stats.getNormalizedStrength(),
                stats.getNormalizedCloseness(),
                stats.getNormalizedBetweenness(),
                stats.getHubScore()
        );
    }

    /**
     * Converts a list of HubStats into a list of HubScoreDTOs.
     */
    public static List<HubScoreDTO> toDTOList(List<HubStats<StationVertex>> statsList) {
        List<HubScoreDTO> dtos = new ArrayList<>();
        if (statsList != null) {
            for (HubStats<StationVertex> stat : statsList) {
                dtos.add(toDTO(stat));
            }
        }
        return dtos;
    }
}