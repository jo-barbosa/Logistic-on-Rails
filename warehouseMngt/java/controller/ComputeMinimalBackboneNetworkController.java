package controller;

import domain.Stations;
import repos.WMSRepository;
import service.ComputeMaxThroughputService;
import service.ComputeMinimalBackboneNetworkService;

/**
 * Controller for USEI12 — Minimal Backbone Network.
 * <p>
 * Coordinates the workflow between the UI layer and the domain/service layer by:
 * <ul>
 *   <li>Accessing the shared {@link WMSRepository} to obtain the current {@link Stations} instance</li>
 *   <li>Delegating the computation of the Minimal Backbone Network (MST) to the service</li>
 *   <li>Delegating the export of the computed backbone network (DOT + SVG) to the service</li>
 * </ul>
 * The controller also centralizes basic exception handling and returns simple
 * success/failure results suitable for console-based UIs.
 */
public class ComputeMinimalBackboneNetworkController {
    /** Central repository providing access to domain data such as stations and graphs. */
    private final WMSRepository repository;

    /** In-memory representation of the station network. */
    private final Stations stations;

    /** Service responsible for computing the minimal backbone network (MST). */
    private final ComputeMinimalBackboneNetworkService service;

    /**
     * Creates the controller, initializing access to the repository, stations, and service layer.
     */
    public ComputeMinimalBackboneNetworkController() {
        this.repository = WMSRepository.getInstance();
        this.stations = repository.getStations();
        this.service = new ComputeMinimalBackboneNetworkService(stations);
    }

    /**
     * Computes the Minimal Backbone Network (Minimum Spanning Tree) over the station network.
     * <p>
     * The service computes the MST (treating the network as undirected) and stores the result
     * in {@link Stations} for subsequent use (e.g., export).
     *
     * @return {@code true} if the MST was computed successfully; {@code false} otherwise.
     */
    public boolean computeMinimalBackboneNetwork() {
        try {
            return service.computeMinimalBackboneNetwork();
        } catch (Exception e) {
            System.err.println("Error computing minimal backbone network: " + e.getMessage());
            return false;
        }
    }

    /**
     * Exports the currently computed Minimal Backbone Network.
     * <p>
     * Delegates to the service to:
     * <ul>
     *   <li>Generate a DOT representation of the MST with fixed node positions</li>
     *   <li>Write the DOT file to disk</li>
     *   <li>Invoke GraphViz {@code neato} to generate the SVG visualization</li>
     * </ul>
     * If the backbone network has not been computed yet, the service is expected
     * to throw an exception which is caught and reported here.
     */
    public void exportMinimalBackboneNetwork() {
        try {
           service.exportMinimalBackboneNetwork();
        } catch (Exception e) {
            System.err.println("Error exporting minimal backbone network: " + e.getMessage());
        }
    }
}
