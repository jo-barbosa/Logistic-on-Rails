package controller;

import domain.*;
import repos.WMSRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Controller responsible for providing read-only information about the
 * 2D-tree (KD-tree) structure used to store {@link Stations} in the system.
 * <p>
 * It acts as a façade over the {@link WMSRepository} and delegates queries
 * related to the underlying KD-tree of stations.
 */
public class TwoDTreeDataController {

    /**
     * Singleton repository that provides access to domain data,
     * including the {@link Stations} collection.
     */
    private WMSRepository repository;

    /**
     * Collection of stations, internally stored using a 2D-tree (KD-tree)
     * structure in the domain layer.
     */
    private Stations stations;

    /**
     * Creates a new {@code TwoDTreeDataController} instance.
     * <p>
     * The controller obtains the singleton instance of {@link WMSRepository}
     * and retrieves the {@link Stations} object from it.
     */
    public TwoDTreeDataController() {
        this.repository = WMSRepository.getInstance();
        this.stations = repository.getStations();
    }

    /**
     * Returns the distinct bucket sizes used in the KD-tree structure.
     * <p>
     * A "bucket size" typically represents the maximum number of elements
     * stored in a leaf node before a split occurs (implementation-dependent).
     *
     * @return a set containing all distinct bucket sizes present in the
     *         underlying KD-tree of stations
     */
    public Set<Integer> getDistinctBucketSizes(){
        return stations.getDistinctBucketSizes();
    }

    /**
     * Returns the height of the KD-tree that stores the stations.
     * <p>
     * The height is usually defined as the number of edges on the longest
     * path from the root to a leaf node.
     *
     * @return the height of the KD-tree
     */
    public int getKdTreeHeight(){
        return stations.getKdTreeHeight();
    }

    /**
     * Returns the total number of nodes in the KD-tree that stores the stations.
     *
     * @return the number of nodes in the KD-tree
     */
    public int getNodeCount(){
        return stations.getNodeCount();
    }

}
