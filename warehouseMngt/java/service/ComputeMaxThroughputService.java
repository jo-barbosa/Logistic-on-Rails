package service;

import domain.StationVertex;
import domain.Stations;
import graphs.EdgeWeights;
import graphs.EdmondsKarpAlgorithm;
import graphs.Graph;


/**
 * Service responsible for computing the maximum throughput (maximum flow)
 * between two stations in the railway network graph.
 * <p>
 * This service acts as a domain-level façade that validates station identifiers,
 * retrieves the corresponding graph entities, and delegates flow computation
 * to the Edmonds–Karp algorithm implementation.
 */
public class ComputeMaxThroughputService {
    /**
     * Repository of stations and their corresponding network graph.
     */
    private Stations stations;

    /**
     * Constructs the service with the given station repository.
     *
     * @param stations the stations repository providing access to the network graph
     */
    public ComputeMaxThroughputService(Stations stations) {
        this.stations = stations;
    }

    /**
     * Computes the maximum throughput (maximum flow) between two stations,
     * identified by their unique station IDs.
     *
     * @param sourceId ID of the source station (flow origin)
     * @param sinkId   ID of the sink station (flow destination)
     * @return the computed maximum flow value
     *
     * @throws IllegalArgumentException if either station ID is invalid or does not exist
     * @throws IllegalStateException    if the network graph is not available
     */
    public int computeMaxThroughPut(int sourceId, int sinkId) {

        StationVertex sourceSt = stations.getStationVertexById(sourceId);
        StationVertex sinkSt = stations.getStationVertexById(sinkId);

        if (sourceSt == null) {
            throw new IllegalArgumentException("Source station ID " + sourceId + " does not exist.");
        }
        if (sinkSt == null) {
            throw new IllegalArgumentException("Sink station ID " + sinkId + " does not exist.");
        }

        Graph<StationVertex, EdgeWeights> mapGraph = stations.getMapGraph();
        if (mapGraph == null) {
            throw new IllegalStateException("Graph not initialized: cannot compute maximum throughput.");
        }

        int maxThroughput = EdmondsKarpAlgorithm.maxFlow(mapGraph, sourceSt, sinkSt);
        return maxThroughput;
    }

}
