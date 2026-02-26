package controller;

import domain.StationVertex;
import dto.RiskAwarePathDTO;
import graphs.EdgeWeights;
import graphs.Graph;
import mapper.RiskAwarePathMapper;
import repos.WMSRepository;
import service.RiskAwarePathService;
import service.RiskAwarePathService.PathResult;

import java.util.Map;
import java.util.TreeMap;

/**
 * Controller for the Risk-Aware Shortest Path use case (US EI15).
 * <p>
 * This controller orchestrates the interaction between the UI and the underlying
 * domain services. It is responsible for:
 * <ul>
 * <li>Fetching the graph from the repository.</li>
 * <li>Providing station data to the UI (lists and names).</li>
 * <li>Validating station IDs.</li>
 * <li>Delegating the path calculation to the {@link RiskAwarePathService}.</li>
 * </ul>
 * </p>
 */
public class RiskAwarePathController {

    private final WMSRepository repository;
    private final Graph<StationVertex, EdgeWeights> graph;
    private final RiskAwarePathService service;

    /**
     * Initializes the controller by fetching the singleton repository instance
     * and the station graph.
     */
    public RiskAwarePathController() {
        this.repository = WMSRepository.getInstance();
        // Retrieves the map graph from the station repository
        this.graph = repository.getStations().getMapGraph();
        this.service = new RiskAwarePathService();
    }

    /**
     * Computes the shortest path considering risk (costs).
     *
     * @param sourceId The ID of the start station.
     * @param destId   The ID of the target station.
     * @return A DTO containing path details, costs, and warnings (or null if calculation fails).
     */
    public RiskAwarePathDTO getRiskAwarePath(String sourceId, String destId) {
        StationVertex vSource = getStationById(sourceId);
        StationVertex vDest = getStationById(destId);

        if (vSource == null || vDest == null) {
            return null; // Invalid stations
        }

        PathResult result = service.calculateShortestPath(this.graph, vSource, vDest);
        return RiskAwarePathMapper.toDTO(result, sourceId, destId);
    }

    /**
     * Retrieves all available stations in the graph, mapped by ID.
     * <p>
     * Used by the UI to display the selection list.
     * Uses a {@link TreeMap} to ensure the list is sorted by ID.
     * </p>
     *
     * @return A Map where Key = Station ID and Value = Station Name.
     */
    public Map<String, String> getStationsList() {
        Map<String, String> map = new TreeMap<>();
        if (graph != null) {
            for (StationVertex v : graph.vertices()) {
                map.put(String.valueOf(v.getStationId()), v.getStationName());
            }
        }
        return map;
    }

    /**
     * Checks if a station with the given ID exists in the current graph.
     * <p>
     * This method allows the UI to validate input without accessing the graph directly.
     * </p>
     *
     * @param id The station ID to check.
     * @return {@code true} if the station exists, {@code false} otherwise.
     */
    public boolean stationExists(String id) {
        return getStationById(id) != null;
    }

    /**
     * Retrieves the name of a station given its ID.
     * Useful for providing feedback to the user in the UI.
     *
     * @param id The station ID.
     * @return The name of the station, or "Unknown" if not found.
     */
    public String getStationName(String id) {
        StationVertex v = getStationById(id);
        return (v != null) ? v.getStationName() : "Unknown";
    }

    /**
     * Helper method to find a vertex object by its string ID.
     *
     * @param id The station ID.
     * @return The StationVertex object, or null if not found.
     */
    private StationVertex getStationById(String id) {
        if (graph == null) return null;
        for (StationVertex v : graph.vertices()) {
            if (String.valueOf(v.getStationId()).equals(id)) {
                return v;
            }
        }
        return null;
    }
}