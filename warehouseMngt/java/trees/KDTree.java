package trees;

import service.HaversineDist;

import domain.Station;

import java.awt.geom.Point2D;
import java.util.*;

/**
 * A custom implementation of 2D KD-tree (k = 2) built over elements {@code E} that expose their coordinates
 * via {@link KDTreeNodeInterface#getPoint()}.
 * <p>
 * This tree extends {@link BST} but uses the BST node structure only as a
 * container; ordering is driven by latitude/longitude, not by {@code K}.
 * <p>
 *
 * @param <E> element, must be {@link Comparable} and implement {@link KDTreeNodeInterface}
 */
public class KDTree<E extends Comparable<E> & KDTreeNodeInterface>
        extends BST<E> {

    /**
     * Returns the total number of elements stored in the tree.
     * Unlike size() which counts nodes (distinct coordinates),
     * this method sums the size of all buckets.
     *
     * @return total number of elements
     */
    public int totalElementCount() {
        return totalElementCount((KDNode<E>) root);
    }

    /**
     * Recursive helper to sum bucket sizes.
     *
     * @param node current node
     * @return sum of elements in this subtree
     */
    private int totalElementCount(KDNode<E> node) {
        if (node == null) {
            return 0;
        }
        // Soma: elementos neste nó + lado esquerdo + lado direito
        return node.getBucketSize()
                + totalElementCount(node.getLeft())
                + totalElementCount(node.getRight());
    }

    /**
     * Node of the KD-tree.
     * <p>
     * Each {@code KDNode} represents a distinct coordinate pair (lat, lon) and
     * keeps a bucket of all elements {@code E} at that location, sorted by name.
     * The {@code divX} flag indicates the split dimension:
     * <ul>
     *   <li>{@code true}  → node splits on X (longitude)</li>
     *   <li>{@code false} → node splits on Y (latitude)</li>
     * </ul>
     *
     * @param <E> value type, must be {@link Comparable} and implement {@link KDTreeNodeInterface}
     */
    protected static class KDNode<E extends Comparable<E> & KDTreeNodeInterface>
            extends BST.Node<E> {

        // All elements in this node share this point (lat, lon)
        private final Point2D.Double coords;

        // Bucket for all V’s at coords (sorted by name ascending)
        private final ArrayList<E> bucket;

        // true → split on X (lat) at this node; false → split on Y (lon)
        private final boolean divX;

        /**
         * Creates a KDNode holding the first element for its bucket.
         *
         * @param element  first element at these coordinates
         * @param splitByX {@code true} if this node splits along X (longitude),
         *                 {@code false} for Y (latitude)
         */

        KDNode(E element, boolean splitByX) {
            super(element, null, null);
            this.coords = element.getPoint();
            this.bucket = new ArrayList<>();
            this.bucket.add(element);
            this.divX = splitByX;
        }

        // ---- Coordinate helpers ----

        /**
         * Returns the X coordinate (longitude) of this node.
         *
         * @return X coordinate
         */
        double getX() {
            return coords.x;
        }

        /**
         * Returns the Y coordinate (latitude) of this node.
         *
         * @return Y coordinate
         */
        double getY() {
            return coords.y;
        }

        /**
         * Returns whether this node splits along the X axis.
         *
         * @return {@code true} if split dimension is X, {@code false} if Y
         */
        boolean isDivX() {
            return divX;
        }

        /**
         * Returns the coordinate pair for this node.
         *
         * @return point representing (lat, lon)
         */
        Point2D.Double getCoords() {
            return coords;
        }

        // ---- Bucket helpers ----

        /**
         * Returns the bucket of elements stored at these coordinates.
         *
         * @return mutable list containing all {@code V} at this node
         */
        ArrayList<E> getBucket() {
            return bucket;
        }

        /**
         * Adds an element to this node's bucket and keeps the bucket sorted
         * by the natural order of {@code V} (name ascending).
         *
         * @param elem element to add to the bucket
         */
        void addToBucket(E elem) {
            bucket.add(elem);
            // keep stations sorted by name (assuming V.compareTo compares by name)
            bucket.sort(Comparator.naturalOrder());
        }

        /**
         * Returns the number of elements in this node's bucket.
         *
         * @return bucket size
         */
        int getBucketSize() {
            return bucket.size();
        }

        // ---- Children (typed as KDNode) ----


        @Override
        public KDNode<E> getLeft() {
            return (KDNode<E>) super.getLeft();
        }

        @Override
        public KDNode<E> getRight() {
            return (KDNode<E>) super.getRight();
        }


        /**
         * Sets the left child for this node.
         *
         * @param n left child node
         */
        public void setLeft(KDNode<E> n) {
            super.setLeft(n);
        }

        /**
         * Sets the right child for this node.
         *
         * @param n right child node
         */
        public void setRight(KDNode<E> n) {
            super.setRight(n);
        }

        /**
         * Checks if the given point has exactly the same coordinates as this node.
         *
         * @param p point to compare
         * @return {@code true} if {@code p.x == coords.x && p.y == coords.y}
         */
        boolean samePoint(Point2D.Double p) {
            return p.x == coords.x && p.y == coords.y;
        }
    }

    /** Comparator to sort KDNodes by X-coordinate (longitude). */
    private final Comparator<KDNode<E>> cmpX = new Comparator<KDNode<E>>() {
        @Override
        public int compare(KDNode<E> p1, KDNode<E> p2) {
            return Double.compare(p1.getX(), p2.getX());
        }
    };

    /** Comparator to sort KDNodes by Y-coordinate (latitude). */
    private final Comparator<KDNode<E>> cmpY = new Comparator<KDNode<E>>() {
        @Override
        public int compare(KDNode<E> p1, KDNode<E> p2) {
            return Double.compare(p1.getY(), p2.getY());
        }
    };

    // --------- Incremental insert (optional, not used in bulk build) ---------

    /**
     * Inserts an element into the KD-tree, using the given key for the underlying
     * {@link BST.Node}. The spatial placement is determined by the element's
     * coordinates from {@link KDTreeNodeInterface#getPoint()}.
     * <p>
     * If a node with the same coordinates already exists, the element is added
     * to that node's bucket (preserving name-sorted order), rather than creating
     * a new node.
     *
     * @param elem element to insert
     */
    @Override
    public void insert(E elem) {
        root = insert((KDNode<E>) root, elem, true); // start splitting on X at root
    }

    /**
     * Recursive helper for incremental KD-tree insertion.
     *
     * @param node current KDNode (subtree root)
     * @param elem element to insert
     * @param divX {@code true} if this level splits along X, {@code false} if Y
     * @return root of the updated subtree
     */
    private KDNode<E> insert(KDNode<E> node, E elem, boolean divX) {
        if (node == null) {
            return new KDNode<>(elem, divX);
        }

        Point2D.Double p = elem.getPoint();

        // Same coordinates → same node (bucket)
        if (node.samePoint(p)) {
            node.addToBucket(elem);
            return node;
        }

        // Decide left/right based on current splitting axis
        int cmp;
        if (node.isDivX()) {
            cmp = Double.compare(p.x, node.getX());
        } else {
            cmp = Double.compare(p.y, node.getY());
        }

        if (cmp < 0) {
            node.setLeft(insert(node.getLeft(), elem, !node.isDivX()));
        } else {
            node.setRight(insert(node.getRight(), elem, !node.isDivX()));
        }
        updateHeight(node);

        return node;
    }

    /*// --------- Bulk build V1: balanced 2D-tree ---------

    *//**
     * Builds a balanced KD-tree from two lists:
     * one sorted by X (longitude) and one sorted by Y (latitude).
     * <p>
     * Both lists must contain exactly the same elements (same {@code V}'s),
     * just in different sort orders. No additional sorting is performed
     * inside this method; only linear-time partitioning is used at each level.
     *
     * @param sortedByX list of elements sorted by X (longitude)
     * @param sortedByY list of elements sorted by Y (latitude)
     *//*
    public void buildFromSortedLists(List<E> sortedByX, List<E> sortedByY) {
        if (sortedByX == null || sortedByY == null ||
                sortedByX.isEmpty() || sortedByY.isEmpty()) {
            root = null;
        } else {
            root = buildFromSorted(sortedByX, sortedByY, true); // start splitting on X
        }
    }

    *//**
     * Recursive bulk-build using two lists:
     * one sorted by X, one sorted by Y.
     *
     * @param sortedByX elements sorted by X (longitude)
     * @param sortedByY elements sorted by Y (latitude)
     * @param divX      true if this level splits on X, false if on Y
     * @return root of the constructed subtree
     *//*
    private KDNode<E> buildFromSorted(List<E> sortedByX, List<E> sortedByY, boolean divX) {
        if (sortedByX.isEmpty()) { // sortedByY will also be empty if inputs are consistent
            return null;
        }

        if (divX) {
            // --- Split on X using sortedByX as primary list ---
            int n = sortedByX.size();
            int mid = n / 2;
            E medianVal = sortedByX.get(mid);

            KDNode<E> node = new KDNode<>(medianVal, true);
            Point2D.Double pMid = node.getCoords();

            // Partition sortedByX into leftX/rightX
            List<E> leftX = new ArrayList<>();
            List<E> rightX = new ArrayList<>();

            for (E e : sortedByX) {
                if (e == medianVal) {
                    continue; // already stored in node.bucket as first element
                }
                Point2D.Double p = e.getPoint();
                if (p.x == pMid.x && p.y == pMid.y) {
                    // Same coordinates → same bucket
                    node.addToBucket(e);
                } else if (p.x < pMid.x) {
                    leftX.add(e);
                } else {
                    // p.x > pMid.x or tie → go right (ties on X but different Y)
                    rightX.add(e);
                }
            }

            // Partition sortedByY into leftY/rightY using X coordinate comparison
            List<E> leftY = new ArrayList<>();
            List<E> rightY = new ArrayList<>();

            for (E e : sortedByY) {
                if (e == medianVal) {
                    continue; // median already used
                }
                Point2D.Double p = e.getPoint();
                if (p.x == pMid.x && p.y == pMid.y) {
                    // already added to bucket via sortedByX loop
                    continue;
                } else if (p.x < pMid.x) {
                    leftY.add(e);
                } else {
                    rightY.add(e);
                }
            }

            node.setLeft(buildFromSorted(leftX, leftY, false));   // next level: split on Y
            node.setRight(buildFromSorted(rightX, rightY, false));
            return node;

        } else {
            // --- Split on Y using sortedByY as primary list ---
            int n = sortedByY.size();
            int mid = n / 2;
            E medianVal = sortedByY.get(mid);

            KDNode<E> node = new KDNode<>( medianVal, false);
            Point2D.Double pMid = node.getCoords();

            // Partition sortedByY into leftY/rightY
            List<E> leftY = new ArrayList<>();
            List<E> rightY = new ArrayList<>();

            for (E e : sortedByY) {
                if (e == medianVal) {
                    continue;
                }
                Point2D.Double p = e.getPoint();
                if (p.x == pMid.x && p.y == pMid.y) {
                    node.addToBucket(e);
                } else if (p.y < pMid.y) {
                    leftY.add(e);
                } else {
                    // p.y > pMid.y or tie on Y → go right
                    rightY.add(e);
                }
            }

            // Partition sortedByX into leftX/rightX using Y coordinate
            List<E> leftX = new ArrayList<>();
            List<E> rightX = new ArrayList<>();

            for (E e : sortedByX) {
                if (e == medianVal) {
                    continue;
                }
                Point2D.Double p = e.getPoint();
                if (p.x == pMid.x && p.y == pMid.y) {
                    // already added to bucket
                    continue;
                } else if (p.y < pMid.y) {
                    leftX.add(e);
                } else {
                    rightX.add(e);
                }
            }

            node.setLeft(buildFromSorted(leftX, leftY, true));    // next level: split on X
            node.setRight(buildFromSorted(rightX, rightY, true));
            return node;
        }
    }*/

    // --------- Diagnostic Helpers for USEI07 ---------

    /**
     * Returns the number of KD nodes in the tree.
     * <p>
     * This corresponds to the number of distinct coordinate pairs (lat, lon),
     * not the total number of stations.
     *
     * @return number of KDNodes (distinct coordinates)
     */
    public int nodeCount() {
        return size();
    }

    /**
     * Returns the height of the KD-tree.
     * <ul>
     *   <li>An empty tree has height -1.</li>
     *   <li>A tree with only a root has height 0.</li>
     * </ul>
     *
     * @return height of the KD-tree
     */
    public int treeHeight() {
        return height(); // BST.height()
    }

    /**
     * Computes the set of distinct bucket sizes across all nodes.
     * <p>
     * For example, a result of {@code [1, 2, 3]} means there are nodes with
     * buckets of size 1, 2, and 3.
     *
     * @return a set of distinct bucket sizes
     */
    public Set<Integer> distinctBucketSizes() {
        Set<Integer> sizes = new HashSet<>();
        collectBucketSizes((KDNode<E>) root, sizes);
        return sizes;
    }

    /**
     * Recursive helper to collect bucket sizes from each node into the provided set.
     *
     * @param node  current KDNode
     * @param sizes set to fill with distinct bucket sizes
     */
    private void collectBucketSizes(KDNode<E> node, Set<Integer> sizes) {
        if (node == null) return;
        sizes.add(node.getBucketSize());
        collectBucketSizes(node.getLeft(), sizes);
        collectBucketSizes(node.getRight(), sizes);
    }

    /**
     * Debug helper: prints coordinates and bucket contents using an in-order
     * traversal of the KD-tree. Intended for manual inspection and testing.
     */
    public void printBucketsInOrder() {
        printBucketsInOrder((KDNode<E>) root);
    }

    /**
     * Recursive in-order traversal used by {@link #printBucketsInOrder()}.
     *
     * @param node current KDNode
     */
    private void printBucketsInOrder(KDNode<E> node) {
        if (node == null) return;
        printBucketsInOrder(node.getLeft());
        System.out.println(
                "Coords: (" + node.getX() + ", " + node.getY() + "), " +
                        "bucketSize=" + node.getBucketSize()
        );
        for (E e : node.getBucket()) {
            System.out.println("   - " + e);
        }
        printBucketsInOrder(node.getRight());
    }

    /**
     * Debug helper: prints coordinates, axis (X/Y), level, and bucket contents
     * using an in-order traversal.
     * Used for visually confirm that the split
     * dimension alternates with depth (X at even levels, Y at odd levels).
     */
    public void printBucketsInOrderWithAxis() {
        printBucketsInOrderWithAxis((KDNode<E>) root, 0);
    }

    /**
     * Recursive in-order traversal with level/axis information used by
     * {@link #printBucketsInOrderWithAxis()}.
     *
     * @param node  current KDNode
     * @param level depth of this node in the tree (root has level 0)
     */
    private void printBucketsInOrderWithAxis(KDNode<E> node, int level) {
        if (node == null) return;

        printBucketsInOrderWithAxis(node.getLeft(), level + 1);

        String axis = node.isDivX() ? "X" : "Y";
        System.out.println(
                "Level " + level +
                        " | axis=" + axis +
                        " | Coords: (" + node.getX() + ", " + node.getY() + ")" +
                        " | bucketSize=" + node.getBucketSize()
        );
        for (E e: node.getBucket()) {
            System.out.println("   - " + e);
        }

        printBucketsInOrderWithAxis(node.getRight(), level + 1);
    }

    /**
     * Searches the KD-tree for a node located at the given point.
     * <p>
     * The search follows the same splitting logic used during insertion:
     * at each level, the comparison is performed on X or Y depending on
     * the node's {@code divX} flag. If a node with coordinates exactly
     * matching the given {@link Point2D} is found, that node is returned.
     * <p>
     * If no such node exists in the tree, this method returns {@code null}.
     *
     * @param point the spatial coordinates to search for (X = longitude, Y = latitude)
     * @return the {@link KDNode} whose coordinates match {@code point},
     *         or {@code null} if the tree contains no node at that location
     */
    public KDNode<E> find(Point2D point) {
        return find((KDNode<E>) root, point);
    }

    /**
     * Recursive helper for {@link #find(Point2D)}.
     * <p>
     * At each node, this method first checks whether the node's coordinates
     * match the target point. If not, it descends either left or right
     * depending on the node's splitting axis:
     * <ul>
     *   <li>If {@code divX == true}, compare X coordinates</li>
     *   <li>If {@code divX == false}, compare Y coordinates</li>
     * </ul>
     *
     * @param node  current subtree root
     * @param p     target point to search for
     * @return the matching {@link KDNode}, or {@code null} if not found
     */
    private KDNode<E> find(KDNode<E> node, Point2D p) {
        if (node == null) return null;


        Point2D.Double pd = new Point2D.Double(p.getX(), p.getY());
        if (node.samePoint(pd)) {
            return node;
        }


        int cmp;
        if (node.isDivX()) {
            // split on X → compare X
            cmp = Double.compare(p.getX(), node.getX());
        } else {
            // split on Y → compare Y
            cmp = Double.compare(p.getY(), node.getY());
        }

        if (cmp < 0) {
            return find(node.getLeft(), p);
        } else {
            return find(node.getRight(), p);
        }
    }

    // =========================================================================
    /**
     * Builds the KD-tree in bulk from pre-bucketed, axis-sorted data.
     * <p>
     * The input maps must contain the same set of points as keys:
     * <ul>
     *   <li>{@code bucketByX} – buckets of elements keyed by their {@link Point2D.Double}
     *       coordinates, ordered according to the X-axis (e.g., longitude).</li>
     *   <li>{@code bucketByY} – buckets of elements keyed by the same coordinates,
     *       ordered according to the Y-axis (e.g., latitude).</li>
     * </ul>
     * If either map is {@code null} or empty, the KD-tree is cleared (the root is set to {@code null}).
     * Otherwise, this method initializes the tree by delegating to the recursive
     * {@code bulkBuild(...)} helper, starting with a split on the X-axis.
     *
     * @param bucketByX map of coordinates to buckets of elements, sorted by X
     * @param bucketByY map of coordinates to buckets of elements, sorted by Y
     */
    public void bulkBuild(Map<Point2D.Double, LinkedList<E>> bucketByX, Map<Point2D.Double, LinkedList<E>> bucketByY) {
        if (bucketByX == null || bucketByY == null ||
                bucketByX.isEmpty() || bucketByY.isEmpty()) {
            root = null;
        } else {
            root = bulkBuild(bucketByX, bucketByY, true); // start splitting on X
        }
    }

    /**
     * Recursively builds a balanced KD-tree from axis-sorted buckets.
     * <p>
     * This method is called internally by {@link #bulkBuild(Map, Map)} and
     * alternates the splitting dimension at each level:
     * <ul>
     *     <li>If {@code divX} is {@code true}, it splits on the X-coordinate
     *         using {@code bucketByX} as the primary ordered view and partitions
     *         both X- and Y-sorted maps around the median X.</li>
     *     <li>If {@code divX} is {@code false}, it splits on the Y-coordinate
     *         using {@code bucketByY} as the primary ordered view and partitions
     *         both maps around the median Y.</li>
     * </ul>
     * For the chosen median point, a {@link KDNode} is created and its bucket
     * is filled with all elements at that coordinate. The remaining points
     * are split into left/right submaps, which are then used in the recursive
     * calls for the left and right children.
     *
     * @param bucketByX map of coordinates to buckets of elements, ordered by X
     *                  (used as primary view when {@code divX} is {@code true})
     * @param bucketByY map of coordinates to buckets of elements, ordered by Y
     *                  (used as primary view when {@code divX} is {@code false})
     * @param divX      {@code true} if the current level splits on the X-axis,
     *                  {@code false} if it splits on the Y-axis
     * @return the root {@link KDNode} of the subtree built from the given buckets,
     *         or {@code null} if there is no data to build from
     */
    private KDNode<E> bulkBuild(Map<Point2D.Double, LinkedList<E>> bucketByX,
                                Map<Point2D.Double, LinkedList<E>> bucketByY,
                                boolean divX) {

        if (divX) {
            // --- split on X using bucketByX as primary ---

            int n = bucketByX.size();
            int midIndex = n / 2;

            // 1) pick median entry by X (thanks to LinkedHashMap + in-order AVL)
            Map.Entry<Point2D.Double, LinkedList<E>> medianEntry = null;
            int i = 0;
            for (Map.Entry<Point2D.Double, LinkedList<E>> e : bucketByX.entrySet()) {
                if (i == midIndex) {
                    medianEntry = e;
                    break;
                }
                i++;
            }

            if (medianEntry == null) {
                return null;
            }

            Point2D.Double midPoint = medianEntry.getKey();
            LinkedList<E> medianBucket = medianEntry.getValue();

            if (medianBucket.isEmpty()) {
                return null;
            }


            // 2) create KD node and fill its bucket
            KDNode<E> node = new KDNode<>(medianBucket.getFirst(), true);
            for (int k = 1; k < medianBucket.size(); k++) {
                node.addToBucket(medianBucket.get(k));
            }

            // 3) partition bucketByX into leftX / rightX
            Map<Point2D.Double, LinkedList<E>> leftX  = new LinkedHashMap<>();
            Map<Point2D.Double, LinkedList<E>> rightX = new LinkedHashMap<>();

            for (Map.Entry<Point2D.Double, LinkedList<E>> e : bucketByX.entrySet()) {
                Point2D.Double p = e.getKey();
                if (p.equals(midPoint)) {
                    continue; // skip median; already used for this node
                }
                if (p.x < midPoint.x) {
                    leftX.put(p, e.getValue());
                } else {
                    // p.x > midPoint.x or tie on X → go right
                    rightX.put(p, e.getValue());
                }
            }

            // 4) partition bucketByY into leftY / rightY based on X coordinate
            Map<Point2D.Double, LinkedList<E>> leftY  = new LinkedHashMap<>();
            Map<Point2D.Double, LinkedList<E>> rightY = new LinkedHashMap<>();

            for (Map.Entry<Point2D.Double, LinkedList<E>> e : bucketByY.entrySet()) {
                Point2D.Double p = e.getKey();
                if (p.equals(midPoint)) {
                    continue; // same coordinate as median
                }
                if (p.x < midPoint.x) {
                    leftY.put(p, e.getValue());
                } else {
                    rightY.put(p, e.getValue());
                }
            }

            // 5) recurse: next level splits on Y
            node.setLeft(bulkBuild(leftX, leftY, false));
            node.setRight(bulkBuild(rightX, rightY, false));
            updateHeight(node);
            return node;

        } else {
            // --- split on Y using bucketByY as primary ---

            int n = bucketByY.size();
            int midIndex = n / 2;

            // 1) pick median entry by Y
            Map.Entry<Point2D.Double, LinkedList<E>> medianEntry = null;
            int i = 0;
            for (Map.Entry<Point2D.Double, LinkedList<E>> e : bucketByY.entrySet()) {
                if (i == midIndex) {
                    medianEntry = e;
                    break;
                }
                i++;
            }

            if (medianEntry == null) {
                return null;
            }

            Point2D.Double midPoint = medianEntry.getKey();
            LinkedList<E> medianBucket = medianEntry.getValue();

            if (medianBucket.isEmpty()) {
                return null;
            }

            // 2) create KD node and fill its bucket
            KDNode<E> node = new KDNode<>(medianBucket.getFirst(), false);
            for (int k = 1; k < medianBucket.size(); k++) {
                node.addToBucket(medianBucket.get(k));
            }

            // 3) partition bucketByY into leftY / rightY
            Map<Point2D.Double, LinkedList<E>> leftY  = new LinkedHashMap<>();
            Map<Point2D.Double, LinkedList<E>> rightY = new LinkedHashMap<>();

            for (Map.Entry<Point2D.Double, LinkedList<E>> e : bucketByY.entrySet()) {
                Point2D.Double p = e.getKey();
                if (p.equals(midPoint)) {
                    continue;
                }
                if (p.y < midPoint.y) {
                    leftY.put(p, e.getValue());
                } else {
                    // p.y > midPoint.y or tie on Y → go right
                    rightY.put(p, e.getValue());
                }
            }

            // 4) partition bucketByX into leftX / rightX based on Y coordinate
            Map<Point2D.Double, LinkedList<E>> leftX  = new LinkedHashMap<>();
            Map<Point2D.Double, LinkedList<E>> rightX = new LinkedHashMap<>();

            for (Map.Entry<Point2D.Double, LinkedList<E>> e : bucketByX.entrySet()) {
                Point2D.Double p = e.getKey();
                if (p.equals(midPoint)) {
                    continue;
                }
                if (p.y < midPoint.y) {
                    leftX.put(p, e.getValue());
                } else {
                    rightX.put(p, e.getValue());
                }
            }

            // 5) recurse: next level splits on X
            node.setLeft(bulkBuild(leftX, leftY, true));
            node.setRight(bulkBuild(rightX, rightY, true));
            updateHeight(node);
            return node;
        }
    }


    // Methods for USEI10 (Radius Search)

    /**
     * Finds all elements within a specified radius (in km) of a target point.
     * This is the public entry point for the radius search.
     *
     * @param targetLat Latitude of the search center.
     * @param targetLon Longitude of the search center.
     * @param radiusKm  The search radius in kilometers.
     * @return A List of elements (V) found within the radius.
     */
    public List<E> findInRadius(double targetLat, double targetLon, double radiusKm) {
        // 1. Create the accumulator list
        List<E> results = new ArrayList<>();

        // 2. Start the private recursive search
        findInRadius((KDNode<E>) root, targetLat, targetLon, radiusKm, results);

        // 3. Return the populated list
        return results;
    }

    /**
     * Private recursive helper for the radius search.
     * It uses pruning to efficiently discard branches of the tree.
     *
     * @param node       The current KDNode being inspected.
     * @param targetLat  The latitude of the search center.
     * @param targetLon  The longitude of the search center.
     * @param radiusKm   The search radius in kilometers.
     * @param results    The accumulator list to add found elements to.
     */
    private void findInRadius(KDNode<E> node, double targetLat, double targetLon, double radiusKm, List<E> results) {
        // Base case: If the node is null, we've gone off the tree.
        if (node == null) {
            return;
        }

        double epsilon = 0.001; // 1 meter tolerance

        double nodeLat = node.getY();
        double nodeLon = node.getX();

        // Check the current node

        // Calculate the distance from the target point to the *current node's point*
        double distToNodeKm = HaversineDist.distance(targetLat, targetLon, nodeLat, nodeLon);

        // If this node is inside the radius (with tolerance), add all its elements (from the bucket)
        if (distToNodeKm <= radiusKm + epsilon) {
            results.addAll(node.getBucket());
        }

        // Determine pruning logic

        // Find the "good" side (where the target point is)
        // and the "bad" side (the other side).
        KDNode<E> goodSide;
        KDNode<E> badSide;
        double targetCoord, nodeCoord;

        if (node.isDivX()) { // Node splits on X (Longitude)
            targetCoord = targetLon;
            nodeCoord = nodeLon;
        } else { // Node splits on Y (Latitude)
            targetCoord = targetLat;
            nodeCoord = nodeLat;
        }

        if (targetCoord < nodeCoord) {
            goodSide = node.getLeft();
            badSide = node.getRight();
        } else {
            goodSide = node.getRight();
            badSide = node.getLeft();
        }

        // Recurse

        // Always search the "good" side (the one containing the target point)
        findInRadius(goodSide, targetLat, targetLon, radiusKm, results);

        // Calculate the shortest distance from the target point to the
        // splitting plane (the dividing line).
        double distToPlaneKm;
        if (node.isDivX()) { // X-split (Longitude plane)
            distToPlaneKm = HaversineDist.distance(targetLat, targetLon, targetLat, nodeLon);
        } else { // Y-split (Latitude plane)
            distToPlaneKm = HaversineDist.distance(targetLat, targetLon, nodeLat, targetLon);
        }

        // Pruning: Only search the "bad" side if the circle of our
        // search radius *crosses* the splitting plane.
        // If the plane is further away than our radius, we can safely
        // prune (ignore) the entire "bad" side.
        if (distToPlaneKm <= radiusKm + epsilon) {
            findInRadius(badSide, targetLat, targetLon, radiusKm, results);
        }
    }
    // END of methods for USEI10

    // --------- Nearest-N search for USEI09 ---------

    /**
     * Pequeno helper para guardar um elemento com a respetiva distância ao ponto de consulta.
     */
    private static final class Neighbor<T> {
        final T value;
        final double distanceKm;

        Neighbor(T value, double distanceKm) {
            this.value = value;
            this.distanceKm = distanceKm;
        }
    }

    /**
     * Encontra os N elementos mais próximos de um ponto (lat, lon) usando uma pesquisa
     * nearest-neighbour em kd-tree, com heap e poda.
     *
     * @param targetLat latitude do ponto alvo (graus)
     * @param targetLon longitude do ponto alvo (graus)
     * @param n         número de vizinhos a devolver (N >= 1)
     * @return lista com até N elementos, ordenada por distância crescente
     */
    public List<E> findNearestN(double targetLat, double targetLon, int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("n must be >= 1");
        }
        if (root == null) {
            return new ArrayList<>();
        }

        // Max-heap: o pior (maior distância) fica no topo.
        PriorityQueue<Neighbor<E>> heap = new PriorityQueue<>(
                Comparator.comparingDouble((Neighbor<E> nb) -> nb.distanceKm).reversed()
        );

        @SuppressWarnings("unchecked")
        KDNode<E> kdRoot = (KDNode<E>) root;

        findNearestNRecursive(kdRoot, targetLat, targetLon, n, heap);

        // Extrair do heap e ordenar por distância crescente
        List<Neighbor<E>> neighbors = new ArrayList<>(heap);
        neighbors.sort(Comparator.comparingDouble(nb -> nb.distanceKm));

        List<E> result = new ArrayList<>();
        for (Neighbor<E> nb : neighbors) {
            result.add(nb.value);
        }
        return result;
    }

    /**
     * Helper recursivo para o nearest-N.
     */
    private void findNearestNRecursive(
            KDNode<E> node,
            double targetLat,
            double targetLon,
            int n,
            PriorityQueue<Neighbor<E>> heap
    ) {
        if (node == null) {
            return;
        }

        double nodeLat = node.getY(); // Y = latitude
        double nodeLon = node.getX(); // X = longitude

        // 1) Processar o bucket deste nó (todas as E partilham as mesmas coords)
        double distToNodeKm = HaversineDist.distance(targetLat, targetLon, nodeLat, nodeLon);

        for (E value : node.getBucket()) {
            Neighbor<E> candidate = new Neighbor<>(value, distToNodeKm);

            if (heap.size() < n) {
                heap.offer(candidate);
            } else if (distToNodeKm < heap.peek().distanceKm) {
                heap.poll();
                heap.offer(candidate);
            }
        }

        // 2) Escolher goodSide / badSide com base no eixo de corte
        KDNode<E> goodSide;
        KDNode<E> badSide;
        double targetCoord;
        double nodeCoord;

        if (node.isDivX()) { // split em X (longitude)
            targetCoord = targetLon;
            nodeCoord = nodeLon;
        } else {             // split em Y (latitude)
            targetCoord = targetLat;
            nodeCoord = nodeLat;
        }

        if (targetCoord < nodeCoord) {
            goodSide = node.getLeft();
            badSide = node.getRight();
        } else {
            goodSide = node.getRight();
            badSide = node.getLeft();
        }

        // 3) Explorar sempre primeiro o ramo "bom"
        findNearestNRecursive(goodSide, targetLat, targetLon, n, heap);

        // 4) Poda: decidir se vale a pena explorar o ramo "mau"
        double distToPlaneKm;
        if (node.isDivX()) {
            // plano vertical em longitude = nodeLon
            distToPlaneKm = HaversineDist.distance(targetLat, targetLon, targetLat, nodeLon);
        } else {
            // plano horizontal em latitude = nodeLat
            distToPlaneKm = HaversineDist.distance(targetLat, targetLon, nodeLat, targetLon);
        }

        double worstBestDist = heap.isEmpty() ? Double.POSITIVE_INFINITY : heap.peek().distanceKm;

        if (heap.size() < n || distToPlaneKm < worstBestDist) {
            findNearestNRecursive(badSide, targetLat, targetLon, n, heap);
        }
    }
}



