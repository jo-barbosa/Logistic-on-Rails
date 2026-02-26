package controller;

import adapter.StationAccess;
import domain.Filters;
import domain.GeoRect;
import service.RectangleSearchService;
import trees.KDTree;
import trees.KDTreeNodeInterface;

import java.util.List;
import java.util.Set;

/**
 * GeoSearchController
 * -------------------
 * Thin façade that encapsulates the USEI08 rectangle search functionality.
 * It owns the RectangleSearchService and exposes:
 *  - search(rect, filters): List<E>
 *  - diagnostics over the KD-tree (node count, height, distinct bucket sizes)
 *
 * @param <E> the station-like type stored in KD-tree
 */
public class GeoSearchController<E extends Comparable<E> & KDTreeNodeInterface> {

    private final KDTree<E> kd;
    private final RectangleSearchService<E> service;

    public GeoSearchController(KDTree<E> kd, StationAccess<E> access) {
        if (kd == null) throw new IllegalArgumentException("kd must not be null");
        if (access == null) throw new IllegalArgumentException("access must not be null");
        this.kd = kd;
        this.service = new RectangleSearchService<>(kd, access);
    }

    /** Executes the USEI08 rectangle query with optional filters. */
    public List<E> search(GeoRect rect, Filters filters) {
        return service.searchByRectangle(rect, filters);
    }

    // ---------- Diagnostics over the KD-tree (useful for UI and reporting) ----------

    /** @return number of KD nodes (distinct coordinates). */
    public int nodeCount() {
        return kd.nodeCount();
    }

    /** @return KD tree height (-1 empty, 0 root only). */
    public int height() {
        return kd.treeHeight();
    }

    /** @return distinct bucket sizes across the KD tree. */
    public Set<Integer> distinctBucketSizes() {
        return kd.distinctBucketSizes();
    }

    public int totalElementCount() {
        return kd.totalElementCount();
    }
}