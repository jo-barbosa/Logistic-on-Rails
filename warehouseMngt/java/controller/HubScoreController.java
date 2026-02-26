package controller;

import domain.StationVertex;
import dto.HubScoreDTO;
import graphs.EdgeWeights;
import graphs.Graph;
import mapper.HubScoreMapper;
import repos.WMSRepository;
import service.HubScoreService;
import service.HubScoreService.HubStats;

import java.util.ArrayList;
import java.util.List;

public class HubScoreController {
    /** Repository providing access to warehouse management data. */
    private WMSRepository repository;
    /** Graph representing the stations and their connections. */
    private Graph<StationVertex, EdgeWeights> graph;
    /** Service performing hub score analysis. */
    private HubScoreService service;

    public HubScoreController() {
        this.repository = WMSRepository.getInstance();
        this.graph = repository.getStations().getUndirectedGraph();
        this.service = new HubScoreService();
    }
    /**
     * Triggers the Hub Analysis process and returns Data Transfer Objects.
     * * @return A list of HubScoreDTO ordered by HubScore (descending), ready for UI display.
     */
    public List<HubScoreDTO> getOrderedHubs() {
        // 1. Validação
        if (this.graph == null || this.graph.numVertices() == 0) {
            return new ArrayList<>();
        }

        List<HubStats<StationVertex>> rawResults = service.analyzeHubs(this.graph);
        return HubScoreMapper.toDTOList(rawResults);
    }


}
