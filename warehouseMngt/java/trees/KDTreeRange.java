/**
 * KD-Tree rectangle range search utilities.
 *
 * <p>This class provides a range-search implementation on top of the project's KD-tree
 * structure. Coordinates use the convention {@code x=longitude, y=latitude}.
 * The search is inclusive on rectangle boundaries and supports an optional
 * predicate filter to further restrict results.</p>
 */
package trees;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** KD-Tree rectangle range search with pruning (x=lon, y=lat). */
public final class KDTreeRange {
    private KDTreeRange() {}

    /**
     * Performs an axis-aligned rectangle range search on the provided KD-tree.
     *
     * @param tree the KD-tree to search
     * @param latMin minimum latitude (south boundary), inclusive
     * @param latMax maximum latitude (north boundary), inclusive
     * @param lonMin minimum longitude (west boundary), inclusive
     * @param lonMax maximum longitude (east boundary), inclusive
     * @param extraFilter optional predicate applied to matched values (may be null)
     * @param <E> value type stored in the KD-tree
     * @return a list of values whose points lie inside the rectangle and that satisfy {@code extraFilter}
     */
    public static <E extends Comparable<E> & KDTreeNodeInterface>
    List<E> rangeSearch(KDTree<E> tree,
                        double latMin, double latMax,
                        double lonMin, double lonMax,
                        Predicate<E> extraFilter) {

        KDTree.KDNode<E> root = (KDTree.KDNode<E>) tree.root();  // BST.root() is protected
        List<E> out = new ArrayList<>();
        rec(root, latMin, latMax, lonMin, lonMax, extraFilter, out);
        return out;
    }

    /**
     * Recursive helper that visits nodes and prunes subtrees based on splitting axis.
     *
     * <p>For each node we test all values in the node's bucket (co-located points) using an
     * inclusive rectangle test. Then, depending on the node's splitting axis (X=longitude, Y=latitude),
     * we recurse into the left/right subtrees only when the splitting coordinate could lie within
     * the query rectangle.</p>
     *
     * @param node current KD-node (may be null)
     * @param latMin minimum latitude
     * @param latMax maximum latitude
     * @param lonMin minimum longitude
     * @param lonMax maximum longitude
     * @param extraFilter optional predicate to apply to candidate values
     * @param out list to append matching values to
     * @param <E> value type stored in the KD-tree
     */
    private static <E extends Comparable<E> & KDTreeNodeInterface>
    void rec(KDTree.KDNode<E> node,
             double latMin, double latMax,
             double lonMin, double lonMax,
             Predicate<E> extraFilter,
             List<E> out) {
        if (node == null) return;

        // Visit bucket (co-located points) — inclusive rectangle test
        for (E e : node.getBucket()) {
            Point2D.Double p = e.getPoint(); // convention: x=lon, y=lat
            double lon = p.x, lat = p.y;
            if (lat >= latMin && lat <= latMax && lon >= lonMin && lon <= lonMax) {
                if (extraFilter == null || extraFilter.test(e)) out.add(e);
            }
        }

        // Prune by splitting axis
        if (node.isDivX()) { // split on longitude (X)
            if (lonMin <= node.getX()) rec(node.getLeft(),  latMin, latMax, lonMin, lonMax, extraFilter, out);
            if (node.getX() <= lonMax) rec(node.getRight(), latMin, latMax, lonMin, lonMax, extraFilter, out);
        } else {             // split on latitude (Y)
            if (latMin <= node.getY()) rec(node.getLeft(),  latMin, latMax, lonMin, lonMax, extraFilter, out);
            if (node.getY() <= latMax) rec(node.getRight(), latMin, latMax, lonMin, lonMax, extraFilter, out);
        }
    }
}