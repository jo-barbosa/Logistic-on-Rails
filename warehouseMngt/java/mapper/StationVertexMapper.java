package mapper;
import domain.StationVertex;
import dto.StationVertexDTO;
import java.util.*;

/**
 * Mapper responsible for converting StationVertex domain objects
 * into StationVertexDTOs for external use.
 */
public class StationVertexMapper {

    /**
     * Converts a map of StationVertex objects into a sorted map of StationVertexDTOs,
     * ordered ascending by station ID.
     *
     * @param stationVertexMap map containing station vertices indexed by ID
     * @return TreeMap<Integer, StationVertexDTO> sorted by station ID
     */
    public Map<Integer, StationVertexDTO> toDTO(HashMap<Integer, StationVertex> stationVertexMap) {
        if (stationVertexMap.isEmpty()) {
            throw new IllegalArgumentException("No station vertices available");
        }
        Map<Integer, StationVertexDTO> DTOmap = new TreeMap<>();
        for (StationVertex stationVertex : stationVertexMap.values()) {
            StationVertexDTO dto = toStationVertexDTO(stationVertex);
            DTOmap.put(dto.getStationId(), dto);
        }
        return DTOmap;

    }

    /**
     * Converts a single StationVertex domain object into a DTO.
     *
     * @param stationVertex the domain station vertex
     * @return corresponding DTO, or null if input is null
     */
    private StationVertexDTO toStationVertexDTO(StationVertex stationVertex) {
        if (stationVertex == null) {
            return null;
        } else {
            return new StationVertexDTO(
                    stationVertex.getStationId(),
                    stationVertex.getStationName()
            );
        }

    }
}
