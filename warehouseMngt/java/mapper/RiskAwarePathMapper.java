package mapper;

import domain.StationVertex;
import dto.RiskAwarePathDTO;
import service.RiskAwarePathService.PathResult;

import java.util.ArrayList;
import java.util.List;

public class RiskAwarePathMapper {

    public static RiskAwarePathDTO toDTO(PathResult result, String sourceId, String destId) {
        List<String> stationNames = new ArrayList<>();

        if (result.getPath() != null) {
            for (StationVertex v : result.getPath()) {
                stationNames.add(v.getStationName());
            }
        }

        return new RiskAwarePathDTO(
                sourceId,
                destId,
                stationNames,
                result.getTotalCost(),
                result.hasNegativeCycle()
        );
    }
}