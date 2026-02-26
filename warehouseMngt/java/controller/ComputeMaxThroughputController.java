package controller;

import domain.Stations;
import dto.StationVertexDTO;
import mapper.StationVertexMapper;
import repos.WMSRepository;
import service.ComputeMaxThroughputService;
import java.util.Map;
import java.util.TreeMap;

/**
 * Controller responsible for coordinating the computation of maximum throughput (maximum flow)
 * between two stations, as defined in USI14. It exposes simplified access to the service layer
 * and provides DTO-formatted station data to UI components.
 * <p>
 * This controller acts as an intermediary between the UI and domain/service layers,
 * ensuring that only validated inputs and properly formatted results reach the UI.
 */
public class ComputeMaxThroughputController {
    /**
     * Central repository providing access to domain data such as stations and graphs.
     */
    private WMSRepository repository;


    /**
     * Domain-level representation of the station network.
     */
    private Stations stations;

    /**
     * Service responsible for executing maximum throughput computations.
     */
    private ComputeMaxThroughputService service;


    /**
     * Constructs the controller and initializes the required domain objects and services.
     * <p>
     * Uses the singleton {@link WMSRepository} instance to access station data.
     */
    public ComputeMaxThroughputController() {
        this.repository = WMSRepository.getInstance();
        this.stations = repository.getStations();
        this.service = new ComputeMaxThroughputService(stations);
    }

    /**
     * Delegates the computation of maximum throughput (maximum flow) between two stations
     * to the underlying service layer.
     *
     * @param selectedSourceId ID of the source station as selected by the user
     * @param selectedSinkId   ID of the sink station as selected by the user
     * @return the computed maximum throughput value
     *
     * @throws IllegalArgumentException if either ID is invalid or the station does not exist
     * @throws IllegalStateException    if the graph is uninitialized or unavailable
     */
    public int computeMaxThroughput(int selectedSourceId, int selectedSinkId) {
        return service.computeMaxThroughPut(selectedSourceId, selectedSinkId);
    }

    /**
     * Retrieves a sorted map of station vertices in DTO format for use by UI components.
     * <p>
     * The returned map is sorted by station ID, ensuring stable ordering for menus and
     * index-based selection operations. A new {@link StationVertexMapper} instance is used
     * to convert the domain objects into DTOs.
     *
     * @return a {@code TreeMap<Integer, StationVertexDTO>} sorted by station ID
     *
     * @throws IllegalArgumentException if no stations are available in the system
     */
    public Map<Integer, StationVertexDTO> getStationVerticesDTOMap() {
        Map<Integer, StationVertexDTO> map = new TreeMap<>();
        StationVertexMapper mapper = new StationVertexMapper();
        map = mapper.toDTO(stations.getStationVertexMap());
        return map;
    }

}
