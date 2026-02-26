package trees;

import domain.IndexNode;
import domain.Station;
import domain.Stations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link KDTree} using the real {@link Station} class.
 */
class KDTreeTest {

    private Stations stations;
    private Stations stationsUSEI10;
    private KDTree<Station> kdTree;
    private KDTree<Station> kdTreeUSEI10;

    @BeforeEach
    void setUp() {
        stations = new Stations();

        /*
         * Load station info
         */

        String[][] rows = new String[][]{
                {"PT", "Europe/Lisbon", "WET/GMT", "Campanhã",    "0.0", "0.0", "true",  "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "S. Bento",    "0.0", "0.0", "true",  "false", "false"},

                {"PT", "Europe/Lisbon", "WET/GMT", "Trofa",       "1.0", "1.0", "true",  "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Aveiro",      "2.0", "2.0", "true",  "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Coimbra",     "3.0", "3.0", "true",  "false", "false"},

                {"PT", "Europe/Lisbon", "WET/GMT", "Santarem",    "4.0", "4.0", "true",  "false", "false"},

                {"PT", "Europe/Lisbon", "WET/GMT", "VFX",         "5.0", "5.0", "true",  "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sintra",      "6.0", "6.0", "true",  "false", "false"},

                {"PT", "Europe/Lisbon", "WET/GMT", "S. Apolónia", "7.0", "7.0", "true",  "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "G. Oriente",  "7.0", "7.0", "true",  "false", "false"}

        };

        for (String[] row : rows) {
            stations.loadStation(row);
        }


        stations.bulkBuildKDTree();
        kdTree = stations.getKDTStation();
        //kdTree.printBucketsInOrder();


        /*Santarem (4,4) [1] axis=X
            ├── L: Aveiro (2,2) [1] axis=Y
            │   ├── L: {Trofa} (1,1) [1] axis=X
            |   |   └── L: {Campanhã, S. Bento} (0,0) [2] axis=Y
            │   └── R: {Coimbra} (3,3) [1] axis=X
            │
            └── R: {Sintra} (6,6) [1] axis=Y
                └── L: {VFX} (5,5) [1] axis=X
                └── R: {G. Oriente, S. Apolónia} (7,7) [2] axis=X*/

        /*
         * Add USEI10 test stations with realistic coordinates
         */
        stationsUSEI10 = new Stations();
        String[][] usei10_Teststations = new String[][]{
                {"PT", "Europe/Lisbon", "WET/GMT", "Lisbon",   "38.7223", "-9.1393", "true", "true", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Porto",    "41.1579", "-8.6291", "true", "true", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Faro",     "37.0194", "-7.9304", "true", "true", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "CoimbraR", "40.2111", "-8.4291", "true", "true", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Braga",    "41.5503", "-8.4201", "true", "true", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Cascais", "38.6979", "-9.4223", "true", "true", "false"}
        };

        for (String[] row : usei10_Teststations) {
            stationsUSEI10.loadStation(row);
        }
        stationsUSEI10.bulkBuildKDTree();
        kdTreeUSEI10 = stationsUSEI10.getKDTStation();
    }

    @Test
    void testNodeCountAndBucketSizes() {
        // Distinct coordinates in our test set:
        // (0,0), (1,1), (2,2), (3,3), (4,4), (5,5), (6,6), (7,7) => 8 KD nodes
        assertEquals(8, kdTree.nodeCount(), "KD-tree should have 8 nodes (distinct coords)");

        // For 8 nodes in a balanced KD-tree, height should be 3:
        // root (0), children (1), grandchildren (2), great-grandchildren (3)
        assertEquals(3, kdTree.treeHeight(), "Tree height should be 3 for this setup");

        // Duplicate coords:
        // - (0,0): Campanhã, S. Bento  -> bucket size 2
        // - (7,7): G. Oriente, S. Apolónia -> bucket size 2
        // All others have size 1.
        var sizes = kdTree.distinctBucketSizes();
        assertTrue(sizes.contains(1), "There should be buckets of size 1");
        assertTrue(sizes.contains(2), "There should be buckets of size 2");
        assertEquals(2, sizes.size(), "Only bucket sizes 1 and 2 are expected");
    }

    @Test
    void testBuildFromSortedLists() {

        KDTree.KDNode<Station> root =
                (KDTree.KDNode<Station>) kdTree.root;

        assertNotNull(root, "Root should not be null");

        // Root should have exactly one station: Santarem at (4.0,4.0)
        assertEquals(1, root.getBucketSize(), "Root bucket should have 1 station");
        assertEquals("Santarem", root.getBucket().get(0).getName(),
                "Root should be Santarem (coords 4.0,4.0)");

        // Level 1: left and right children
        KDTree.KDNode<Station> left1 = root.getLeft();
        KDTree.KDNode<Station> right1 = root.getRight();

        assertNotNull(left1, "Root should have a left child");
        assertNotNull(right1, "Root should have a right child");

        // Left child bucket: {Trofa}
        assertEquals(1, left1.getBucketSize(), "Left child bucket size should be 1");
        assertEquals("Aveiro", left1.getBucket().get(0).getName(),
                "Left child should be Aveiro");

        // Right child bucket: {Sintra}
        assertEquals(1, right1.getBucketSize(), "Right child bucket size should be 2");
        assertEquals("Sintra", right1.getBucket().get(0).getName());

        // Level 2: left subtree under left1
        KDTree.KDNode<Station> left_left2 = left1.getLeft();
        KDTree.KDNode<Station> left_right2 = left1.getRight();

        assertNotNull(left_left2, "Left child should have a left child");
        assertNotNull(left_right2, "Left child should have a right child");

        // left-left: bucket {Trofa} at (1.0,1.0)
        assertEquals(1, left_left2.getBucketSize(), "Left-left bucket size should be 1");
        assertEquals("Trofa", left_left2.getBucket().get(0).getName(),
                "Left child should be Trofa");


        // left-right: bucket {Coimbra} at (3.0,3.0)
        assertEquals(1, left_right2.getBucketSize(), "Left-right bucket size should be 1");
        assertEquals("Coimbra", left_right2.getBucket().get(0).getName());

        // Level 3:

        KDTree.KDNode<Station> left_left_left3 = left_left2.getLeft();
        KDTree.KDNode<Station> left_left_right3 = left_left2.getRight();
        assertNotNull(left_left_left3, "Left child should have a left child");
        assertNull(left_left_right3, "Right child should not have a right child");
        assertEquals(2, left_left_left3.getBucketSize(), "Left child bucket size should be 2");
        assertEquals("Campanhã", left_left_left3.getBucket().get(0).getName());
        assertEquals("S. Bento", left_left_left3.getBucket().get(1).getName());

        KDTree.KDNode<Station> left_right_left3b = left_right2.getLeft();
        KDTree.KDNode<Station> left_right_right3b = left_right2.getRight();

        assertNull(left_right_left3b, "Left child should not have a right child");
        assertNull(left_right_right3b, "Right child should not have a right child");

        // Level 2: right subtree under right1
        KDTree.KDNode<Station> right_left2 = right1.getLeft();
        KDTree.KDNode<Station> right_right2 = right1.getRight();

        assertNotNull(right_left2, "Right child should have a left child");
        assertNotNull(right_right2, "Right child should have a right child");

        // right-left: bucket {VFX} at (5.0,5.0)
        assertEquals(1, right_left2.getBucketSize(), "Right-left bucket size should be 1");
        assertEquals("VFX", right_left2.getBucket().get(0).getName());

        // right-right: bucket {G. Oriente, S. Apolónia} at (7.0, 7.0)
        assertEquals(2, right_right2.getBucketSize(), "Right-right bucket size should be 2");
        assertEquals("G. Oriente", right_right2.getBucket().get(0).getName());
        assertEquals("S. Apolónia", right_right2.getBucket().get(1).getName());

        // Level 3 (no further childs after level 2 in right subtree)
        KDTree.KDNode<Station> right_left_left3 = right_left2.getLeft();
        KDTree.KDNode<Station> right_left_right3 = right_left2.getRight();
        KDTree.KDNode<Station> right_right_left3 = right_right2.getLeft();
        KDTree.KDNode<Station> right_right_right3 = right_right2.getRight();

        assertNull(right_right_left3, "Right child should not have a left child");
        assertNull(right_right_right3, "Right child should not have a right child");
        assertNull(right_left_left3, "Left child should not have a left child");
        assertNull(right_left_right3, "Left child should not have a right child");

    }

    @Test
    void testInsert() {
        /*Santarem (4,4) [1] axis=X
            ├── L: Aveiro (2,2) [1] axis=Y
            │   ├── L: {Trofa} (1,1) [1] axis=X
            |   |   └── L: {Campanhã, S. Bento} (0,0) [2] axis=Y
            │   └── R: {Coimbra} (3,3) [1] axis=X
            │
            └── R: {Sintra} (6,6) [1] axis=Y
                └── L: {VFX} (5,5) [1] axis=X
                └── R: {G. Oriente, S. Apolónia} (7,7) [2] axis=X*/

        Station newStation = new Station("Évora", "PT", "PT", "PT",
                8, 10, true,
                true, true);

        kdTree.insert(newStation);
        // should have 9 distinct nodes now
        assertEquals(9, kdTree.nodeCount(), "KD-tree should have 9 nodes (distinct coords)");

        // height should remain unchanged
        assertEquals(3, kdTree.treeHeight(), "Tree height should remain 3");

        KDTree.KDNode<Station> root =
                (KDTree.KDNode<Station>) kdTree.root;

        assertNotNull(root, "Root should not be null");

        KDTree.KDNode<Station> right_right_right3 = root.getRight().getRight().getRight();

        assertNotNull(right_right_right3, "Right child should have a right child");
        assertEquals(1, right_right_right3.getBucketSize(), "Right-right bucket size should be 1");
        assertEquals("Évora", right_right_right3.getBucket().get(0).getName());

    }

    @Test
    void testInsertSameCoordinates() {
        /*Santarem (4,4) [1] axis=X
            ├── L: Aveiro (2,2) [1] axis=Y
            │   ├── L: {Trofa} (1,1) [1] axis=X
            |   |   └── L: {Campanhã, S. Bento} (0,0) [2] axis=Y
            │   └── R: {Coimbra} (3,3) [1] axis=X
            │
            └── R: {Sintra} (6,6) [1] axis=Y
                └── L: {VFX} (5,5) [1] axis=X
                └── R: {G. Oriente, S. Apolónia} (7,7) [2] axis=X*/

        Station newStation = new Station("Évora", "PT", "PT", "PT",
                8, 10, true,
                true, true);

        kdTree.insert(newStation);

        Station newStationSameCoords= new Station("Évora Apeadeiro", "PT", "PT", "PT",
                8, 10, true,
                true, true);

        kdTree.insert(newStationSameCoords);
        // should have 9 distinct nodes
        assertEquals(9, kdTree.nodeCount(), "KD-tree should have 9 nodes (distinct coords)");

        // height should remain unchanged
        assertEquals(3, kdTree.treeHeight(), "Tree height should remain 3");

        KDTree.KDNode<Station> root =
                (KDTree.KDNode<Station>) kdTree.root;

        KDTree.KDNode<Station> right_right_right3 = root.getRight().getRight().getRight();

        assertNotNull(right_right_right3, "Right child should have a right child");
        assertEquals(2, right_right_right3.getBucketSize(), "Right-right bucket size should be 1");
        assertEquals("Évora", right_right_right3.getBucket().get(0).getName());
        assertEquals("Évora Apeadeiro", right_right_right3.getBucket().get(1).getName());

    }

    @Test
    void testNodeGetX(){
        /*Santarem (4,4) [1] axis=X
            ├── L: Aveiro (2,2) [1] axis=Y
            │   ├── L: {Trofa} (1,1) [1] axis=X
            |   |   └── L: {Campanhã, S. Bento} (0,0) [2] axis=Y
            │   └── R: {Coimbra} (3,3) [1] axis=X
            │
            └── R: {Sintra} (6,6) [1] axis=Y
                └── L: {VFX} (5,5) [1] axis=X
                └── R: {G. Oriente, S. Apolónia} (7,7) [2] axis=X*/

        KDTree.KDNode<Station> root =
                (KDTree.KDNode<Station>) kdTree.root;
        KDTree.KDNode<Station> left1 = root.getLeft();

        assertEquals(4, root.getX());
        assertEquals(2, left1.getX());
    }

    @Test
    void testNodeGetY(){
        /*Santarem (4,4) [1] axis=X
            ├── L: Aveiro (2,2) [1] axis=Y
            │   ├── L: {Trofa} (1,1) [1] axis=X
            |   |   └── L: {Campanhã, S. Bento} (0,0) [2] axis=Y
            │   └── R: {Coimbra} (3,3) [1] axis=X
            │
            └── R: {Sintra} (6,6) [1] axis=Y
                └── L: {VFX} (5,5) [1] axis=X
                └── R: {G. Oriente, S. Apolónia} (7,7) [2] axis=X*/

        KDTree.KDNode<Station> root =
                (KDTree.KDNode<Station>) kdTree.root;
        KDTree.KDNode<Station> left1 = root.getLeft();
        KDTree.KDNode<Station> right1 = root.getRight();
        assertEquals(4, root.getY());
        assertEquals(2, left1.getY());
        assertEquals(6, right1.getY());
    }

    @Test
    void testNodeGetCoords(){
        /*Santarem (4,4) [1] axis=X
            ├── L: Aveiro (2,2) [1] axis=Y
            │   ├── L: {Trofa} (1,1) [1] axis=X
            |   |   └── L: {Campanhã, S. Bento} (0,0) [2] axis=Y
            │   └── R: {Coimbra} (3,3) [1] axis=X
            │
            └── R: {Sintra} (6,6) [1] axis=Y
                └── L: {VFX} (5,5) [1] axis=X
                └── R: {G. Oriente, S. Apolónia} (7,7) [2] axis=X*/

        KDTree.KDNode<Station> root =
                (KDTree.KDNode<Station>) kdTree.root;
        KDTree.KDNode<Station> left1 = root.getLeft();
        Point2D.Double rootCoords = new Point2D.Double(4, 4);
        Point2D.Double leftCoords = new Point2D.Double(2, 2);
        assertEquals(rootCoords, root.getCoords());
        assertEquals(leftCoords, left1.getCoords());
    }

    @Test
    void testNodeGetDivx(){
        /*Santarem (4,4) [1] axis=X
            ├── L: Aveiro (2,2) [1] axis=Y
            │   ├── L: {Trofa} (1,1) [1] axis=X
            |   |   └── L: {Campanhã, S. Bento} (0,0) [2] axis=Y
            │   └── R: {Coimbra} (3,3) [1] axis=X
            │
            └── R: {Sintra} (6,6) [1] axis=Y
                └── L: {VFX} (5,5) [1] axis=X
                └── R: {G. Oriente, S. Apolónia} (7,7) [2] axis=X*/

        KDTree.KDNode<Station> root =
                (KDTree.KDNode<Station>) kdTree.root;
        KDTree.KDNode<Station> left1 = root.getLeft();
        assertTrue(root.isDivX());
        assertFalse(left1.isDivX());
    }

    @Test
    void testNodeGetBucketSize(){
        /*Santarem (4,4) [1] axis=X
            ├── L: Aveiro (2,2) [1] axis=Y
            │   ├── L: {Trofa} (1,1) [1] axis=X
            |   |   └── L: {Campanhã, S. Bento} (0,0) [2] axis=Y
            │   └── R: {Coimbra} (3,3) [1] axis=X
            │
            └── R: {Sintra} (6,6) [1] axis=Y
                └── L: {VFX} (5,5) [1] axis=X
                └── R: {G. Oriente, S. Apolónia} (7,7) [2] axis=X*/

        KDTree.KDNode<Station> root =
                (KDTree.KDNode<Station>) kdTree.root;
        KDTree.KDNode<Station> left1 = root.getLeft();
        KDTree.KDNode<Station> left1_left2= left1.getLeft();
        KDTree.KDNode<Station> left1_left1_left3= left1_left2.getLeft();
        assertEquals(1, root.getBucketSize());
        assertEquals(1, left1.getBucketSize());
        assertEquals(1, left1_left2.getBucketSize());
        assertEquals(2, left1_left1_left3.getBucketSize());
    }

    @Test
    void testDistinctBucketSizes_emptyTree() {
        KDTree<Station> kd = new KDTree<>();
        Set<Integer> sizes = kd.distinctBucketSizes();
        assertTrue(sizes.isEmpty());
    }

    @Test
    void testDistinctBucketSizes_singleNodeSingleElement() {
        KDTree<Station> kd = new KDTree<>();
        Station s = new Station("A", "PT", "PT", "PT",
                1, 1, true, true, true);
        kd.insert(s);
        Set<Integer> sizes = kd.distinctBucketSizes();
        assertEquals(Set.of(1), sizes);
    }

    @Test
    void testDistinctBucketSizes_singleNodeMultipleElements() {
        KDTree<Station> kd = new KDTree<>();
        Station s1 = new Station("A", "PT", "PT", "PT",
                1, 1, true, true, true);
        Station s2 = new Station("B", "PT", "PT", "PT",
                1, 1, true, true, true);
        kd.insert(s1);
        kd.insert(s2); // same coords → same bucket
        Set<Integer> sizes = kd.distinctBucketSizes();
        assertEquals(Set.of(2), sizes);
    }

    @Test
    void testDistinctBucketSizes_multipleNodesAndBuckets() {
        KDTree<Station> kd = new KDTree<>();

        // Node 1: coords (1,1), bucket size 2
        kd.insert(new Station("A1", "PT", "PT", "PT",
                1, 1, true, true, true));
        kd.insert(new Station("A2", "PT", "PT", "PT",
                1, 1, true, true, true));

        // Node 2: coords (2,2), bucket size 1
        kd.insert(new Station("B1", "PT", "PT", "PT",
                2, 2, true, true, true));

        // Node 3: coords (3,3), bucket size 3
        kd.insert(new Station("C1", "PT", "PT", "PT",
                3, 3, true, true, true));
        kd.insert(new Station("C2", "PT", "PT", "PT",
                3, 3, true, true, true));
        kd.insert(new Station("C3", "PT", "PT", "PT",
                3, 3, true, true, true));

        Set<Integer> sizes = kd.distinctBucketSizes();

        // Expect bucket sizes {1, 2, 3} in some order
        assertEquals(Set.of(1, 2, 3), sizes);
    }

    @Test
    void testFindRoot() {
        Point2D p = new Point2D.Double(4, 4);

        KDTree.KDNode<Station> node = kdTree.find(p);

        assertNotNull(node);
        assertEquals(4.0, node.getX());
        assertEquals(4.0, node.getY());
        assertEquals(1, node.getBucketSize());
        assertEquals("Santarem", node.getBucket().get(0).getName());
    }

    @Test
    void testFindLeafNode() {
        Point2D p = new Point2D.Double(2, 2); // Aveiro

        KDTree.KDNode<Station> node = kdTree.find(p);

        assertNotNull(node);
        assertEquals(2.0, node.getX());
        assertEquals(2.0, node.getY());
        assertEquals(1, node.getBucketSize());
        assertEquals("Aveiro", node.getBucket().get(0).getName());
    }

    @Test
    void testFindNodeWithMultipleStationsInBucket() {
        Point2D p = new Point2D.Double(0, 0); // {Campanhã, S. Bento}

        KDTree.KDNode<Station> node = kdTree.find(p);

        assertNotNull(node);
        assertEquals(0.0, node.getX());
        assertEquals(0.0, node.getY());

        assertEquals(2, node.getBucketSize());
        assertEquals("Campanhã", node.getBucket().get(0).getName());
        assertEquals("S. Bento", node.getBucket().get(1).getName());
    }

    @Test
    void testFindNonExistingPoint() {
        Point2D p = new Point2D.Double(999, 999);

        KDTree.KDNode<Station> node = kdTree.find(p);

        assertNull(node);
    }

    @Test
    void testFindOnEmptyTree() {
        KDTree<Station> emptyTree = new KDTree<>();

        Point2D p = new Point2D.Double(4, 4);

        KDTree.KDNode<Station> node = emptyTree.find(p);

        assertNull(node);
    }

    @Test
    void testBalancedTreeWith30Stations() {
        Stations big_stations = new Stations();
        String[][] rows = new String[][]{
                // 20 unique coordinates
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta01", "-10.0", "-10.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta02", "-8.0", "-2.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta03", "-7.0", "-4.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta04", "-6.0", "5.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta05", "-5.0", "1.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta06", "-4.0", "-6.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta07", "-3.0", "7.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta08", "-2.0", "5.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta09", "-1.5", "3.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta10", "0.0", "-5.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta11", "1.0", "-4.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta12", "2.0", "6.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta13", "3.0", "3.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta14", "4.0", "7.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta15", "5.0", "2.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta16", "6.0", "-3.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta17", "7.0", "1.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta18", "8.0", "4.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta19", "9.0", "-2.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Sta20", "10.0", "0.0", "true", "false", "false"},

                // 3 stations with the SAME coords (-1.0, -1.0)
                {"PT", "Europe/Lisbon", "WET/GMT", "Cluster3_A", "-1.0", "-1.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Cluster3_B", "-1.0", "-1.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Cluster3_C", "-1.0", "-1.0", "true", "false", "false"},

                // 5 stations with the SAME coords (2.5, -3.5)
                {"PT", "Europe/Lisbon", "WET/GMT", "Cluster5_A", "2.5", "-3.5", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Cluster5_B", "2.5", "-3.5", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Cluster5_C", "2.5", "-3.5", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Cluster5_D", "2.5", "-3.5", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Cluster5_E", "2.5", "-3.5", "true", "false", "false"},

                // 2 stations with the SAME coords (0.0, 4.0)
                {"PT", "Europe/Lisbon", "WET/GMT", "Cluster2_A", "0.0", "4.0", "true", "false", "false"},
                {"PT", "Europe/Lisbon", "WET/GMT", "Cluster2_B", "0.0", "4.0", "true", "false", "false"}
        };

        for (String[] row : rows) {
            big_stations.loadStation(row);
        }

        big_stations.bulkBuildKDTree();
        KDTree<Station> bigTree = big_stations.getKDTStation();

    /*    Sta05 (1.0, -5.0) [1] axis=X
            ├── L: Sta10 (-5.0, 0.0) [1] axis=Y
            │   ├── L: Sta03 (-4.0, -7.0) [1] axis=X
            │   │   ├── L: Sta06 (-6.0, -4.0) [1] axis=Y
            │   │   │   └── L: Sta01 (-10.0, -10.0) [1] axis=X
            │   │   └── R: {Cluster3_A, Cluster3_B, Cluster3_C} (-1.0, -1.0) [3] axis=Y
            │   │       └── L: Sta02 (-2.0, -8.0) [1] axis=X
            │   └── R: Sta16 (-3.0, 6.0) [1] axis=X
            │       ├── L: {Cluster5_A, Cluster5_B, Cluster5_C, Cluster5_D, Cluster5_E} (-3.5, 2.5) [5] axis=Y
            │       │   └── L: Sta11 (-4.0, 1.0) [1] axis=X
            │       └── R: Sta20 (0.0, 10.0) [1] axis=Y
            │           └── L: Sta19 (-2.0, 9.0) [1] axis=X
            └── R: Sta12 (6.0, 2.0) [1] axis=Y
                ├── L: Sta04 (5.0, -6.0) [1] axis=X
                │   ├── L: {Cluster2_A, Cluster2_B} (4.0, 0.0) [2] axis=Y
                │   │   └── L: Sta09 (3.0, -1.5) [1] axis=X
                │   └── R: Sta08 (5.0, -2.0) [1] axis=Y
                │       └── L: Sta07 (7.0, -3.0) [1] axis=X
                └── R: Sta13 (3.0, 3.0) [1] axis=X
                    ├── L: Sta17 (1.0, 7.0) [1] axis=Y
                    │   └── L: Sta15 (2.0, 5.0) [1] axis=X
                    └── R: Sta18 (4.0, 8.0) [1] axis=Y
                        └── L: Sta14 (7.0, 4.0) [1] axis=X*/

        assertEquals(23, bigTree.nodeCount(), "Should have 23 distinct coordinate nodes");
        assertEquals(4, bigTree.treeHeight(), "Height should be 4 (root level 0, deepest level 4)");

        Set<Integer> sizes = bigTree.distinctBucketSizes();
        assertEquals(Set.of(1, 2, 3, 5), sizes, "Bucket sizes should be {1,2,3,5}");

        KDTree.KDNode<Station> root = (KDTree.KDNode<Station>) bigTree.root;
        assertNotNull(root);

        // Root: Sta05 (x=lon=1.0, y=lat=-5.0), axis=X
        assertTrue(root.isDivX());
        assertEquals(1.0, root.getX());
        assertEquals(-5.0, root.getY());
        assertEquals(1, root.getBucketSize());
        assertEquals("Sta05", root.getBucket().get(0).getName());

        // ---------------- LEFT SUBTREE ----------------
        KDTree.KDNode<Station> left1 = root.getLeft();
        assertNotNull(left1);
        assertFalse(left1.isDivX());
        assertEquals(-5.0, left1.getX());
        assertEquals(0.0, left1.getY());
        assertEquals("Sta10", left1.getBucket().get(0).getName());

        KDTree.KDNode<Station> left1_left2 = left1.getLeft(); // Sta03
        assertNotNull(left1_left2);
        assertTrue(left1_left2.isDivX());
        assertEquals(-4.0, left1_left2.getX());
        assertEquals(-7.0, left1_left2.getY());
        assertEquals("Sta03", left1_left2.getBucket().get(0).getName());

        KDTree.KDNode<Station> left1_left2_left3 = left1_left2.getLeft(); // Sta06
        assertNotNull(left1_left2_left3);
        assertFalse(left1_left2_left3.isDivX());
        assertEquals(-6.0, left1_left2_left3.getX());
        assertEquals(-4.0, left1_left2_left3.getY());
        assertEquals("Sta06", left1_left2_left3.getBucket().get(0).getName());

        KDTree.KDNode<Station> left1_left2_left3_left4 = left1_left2_left3.getLeft(); // Sta01
        assertNotNull(left1_left2_left3_left4);
        assertTrue(left1_left2_left3_left4.isDivX());
        assertEquals(-10.0, left1_left2_left3_left4.getX());
        assertEquals(-10.0, left1_left2_left3_left4.getY());
        assertEquals("Sta01", left1_left2_left3_left4.getBucket().get(0).getName());
        assertNull(left1_left2_left3_left4.getLeft());
        assertNull(left1_left2_left3_left4.getRight());

        KDTree.KDNode<Station> left1_left2_right3 = left1_left2.getRight(); // Cluster3_*
        assertNotNull(left1_left2_right3);
        assertFalse(left1_left2_right3.isDivX());
        assertEquals(-1.0, left1_left2_right3.getX());
        assertEquals(-1.0, left1_left2_right3.getY());
        assertEquals(3, left1_left2_right3.getBucketSize());
        assertEquals("Cluster3_A", left1_left2_right3.getBucket().get(0).getName());
        assertEquals("Cluster3_B", left1_left2_right3.getBucket().get(1).getName());
        assertEquals("Cluster3_C", left1_left2_right3.getBucket().get(2).getName());

        KDTree.KDNode<Station> left1_left2_right3_left4 = left1_left2_right3.getLeft(); // Sta02
        assertNotNull(left1_left2_right3_left4);
        assertTrue(left1_left2_right3_left4.isDivX());
        assertEquals(-2.0, left1_left2_right3_left4.getX());
        assertEquals(-8.0, left1_left2_right3_left4.getY());
        assertEquals("Sta02", left1_left2_right3_left4.getBucket().get(0).getName());
        assertNull(left1_left2_right3_left4.getLeft());
        assertNull(left1_left2_right3_left4.getRight());

        KDTree.KDNode<Station> left1_right2 = left1.getRight(); // Sta16
        assertNotNull(left1_right2);
        assertTrue(left1_right2.isDivX());
        assertEquals(-3.0, left1_right2.getX());
        assertEquals(6.0, left1_right2.getY());
        assertEquals("Sta16", left1_right2.getBucket().get(0).getName());

        KDTree.KDNode<Station> left1_right2_left3 = left1_right2.getLeft(); // Cluster5_*
        assertNotNull(left1_right2_left3);
        assertFalse(left1_right2_left3.isDivX());
        assertEquals(-3.5, left1_right2_left3.getX());
        assertEquals(2.5, left1_right2_left3.getY());
        assertEquals(5, left1_right2_left3.getBucketSize());
        assertEquals("Cluster5_A", left1_right2_left3.getBucket().get(0).getName());
        assertEquals("Cluster5_E", left1_right2_left3.getBucket().get(4).getName());

        KDTree.KDNode<Station> left1_right2_left3_left4 = left1_right2_left3.getLeft(); // Sta11
        assertNotNull(left1_right2_left3_left4);
        assertTrue(left1_right2_left3_left4.isDivX());
        assertEquals(-4.0, left1_right2_left3_left4.getX());
        assertEquals(1.0, left1_right2_left3_left4.getY());
        assertEquals("Sta11", left1_right2_left3_left4.getBucket().get(0).getName());
        assertNull(left1_right2_left3_left4.getLeft());
        assertNull(left1_right2_left3_left4.getRight());

        KDTree.KDNode<Station> left1_right2_right3 = left1_right2.getRight(); // Sta20
        assertNotNull(left1_right2_right3);
        assertFalse(left1_right2_right3.isDivX());
        assertEquals(0.0, left1_right2_right3.getX());
        assertEquals(0.0 + 10.0, left1_right2_right3.getY()); // (lon=0, lat=10)
        assertEquals("Sta20", left1_right2_right3.getBucket().get(0).getName());

        KDTree.KDNode<Station> left1_right2_right3_left4 = left1_right2_right3.getLeft(); // Sta19
        assertNotNull(left1_right2_right3_left4);
        assertTrue(left1_right2_right3_left4.isDivX());
        assertEquals(-2.0, left1_right2_right3_left4.getX());
        assertEquals(9.0, left1_right2_right3_left4.getY());
        assertEquals("Sta19", left1_right2_right3_left4.getBucket().get(0).getName());
        assertNull(left1_right2_right3_left4.getLeft());
        assertNull(left1_right2_right3_left4.getRight());

        // ---------------- RIGHT SUBTREE ----------------
        KDTree.KDNode<Station> right1 = root.getRight(); // Sta12
        assertNotNull(right1);
        assertFalse(right1.isDivX());
        assertEquals(6.0, right1.getX());
        assertEquals(2.0, right1.getY());
        assertEquals("Sta12", right1.getBucket().get(0).getName());

        KDTree.KDNode<Station> right1_left2 = right1.getLeft(); // Sta04
        assertNotNull(right1_left2);
        assertTrue(right1_left2.isDivX());
        assertEquals(5.0, right1_left2.getX());
        assertEquals(-6.0, right1_left2.getY());
        assertEquals("Sta04", right1_left2.getBucket().get(0).getName());

        KDTree.KDNode<Station> right1_left2_left3 = right1_left2.getLeft(); // Cluster2_*
        assertNotNull(right1_left2_left3);
        assertFalse(right1_left2_left3.isDivX());
        assertEquals(4.0, right1_left2_left3.getX());
        assertEquals(0.0, right1_left2_left3.getY());
        assertEquals(2, right1_left2_left3.getBucketSize());
        assertEquals("Cluster2_A", right1_left2_left3.getBucket().get(0).getName());
        assertEquals("Cluster2_B", right1_left2_left3.getBucket().get(1).getName());

        KDTree.KDNode<Station> right1_left2_left3_left4 = right1_left2_left3.getLeft(); // Sta09
        assertNotNull(right1_left2_left3_left4);
        assertTrue(right1_left2_left3_left4.isDivX());
        assertEquals(3.0, right1_left2_left3_left4.getX());
        assertEquals(-1.5, right1_left2_left3_left4.getY());
        assertEquals("Sta09", right1_left2_left3_left4.getBucket().get(0).getName());
        assertNull(right1_left2_left3_left4.getLeft());
        assertNull(right1_left2_left3_left4.getRight());

        KDTree.KDNode<Station> right1_left2_right3 = right1_left2.getRight(); // Sta08
        assertNotNull(right1_left2_right3);
        assertFalse(right1_left2_right3.isDivX());
        assertEquals(5.0, right1_left2_right3.getX());
        assertEquals(-2.0, right1_left2_right3.getY());
        assertEquals("Sta08", right1_left2_right3.getBucket().get(0).getName());

        KDTree.KDNode<Station> right1_left2_right3_left4 = right1_left2_right3.getLeft(); // Sta07
        assertNotNull(right1_left2_right3_left4);
        assertTrue(right1_left2_right3_left4.isDivX());
        assertEquals(7.0, right1_left2_right3_left4.getX());
        assertEquals(-3.0, right1_left2_right3_left4.getY());
        assertEquals("Sta07", right1_left2_right3_left4.getBucket().get(0).getName());
        assertNull(right1_left2_right3_left4.getLeft());
        assertNull(right1_left2_right3_left4.getRight());

        KDTree.KDNode<Station> right1_right2 = right1.getRight(); // Sta13
        assertNotNull(right1_right2);
        assertTrue(right1_right2.isDivX());
        assertEquals(3.0, right1_right2.getX());
        assertEquals(3.0, right1_right2.getY());
        assertEquals("Sta13", right1_right2.getBucket().get(0).getName());

        KDTree.KDNode<Station> right1_right2_left3 = right1_right2.getLeft(); // Sta17
        assertNotNull(right1_right2_left3);
        assertFalse(right1_right2_left3.isDivX());
        assertEquals(1.0, right1_right2_left3.getX());
        assertEquals(7.0, right1_right2_left3.getY());
        assertEquals("Sta17", right1_right2_left3.getBucket().get(0).getName());

        KDTree.KDNode<Station> right1_right2_left3_left4 = right1_right2_left3.getLeft(); // Sta15
        assertNotNull(right1_right2_left3_left4);
        assertTrue(right1_right2_left3_left4.isDivX());
        assertEquals(2.0, right1_right2_left3_left4.getX());
        assertEquals(5.0, right1_right2_left3_left4.getY());
        assertEquals("Sta15", right1_right2_left3_left4.getBucket().get(0).getName());
        assertNull(right1_right2_left3_left4.getLeft());
        assertNull(right1_right2_left3_left4.getRight());

        KDTree.KDNode<Station> right1_right2_right3 = right1_right2.getRight(); // Sta18
        assertNotNull(right1_right2_right3);
        assertFalse(right1_right2_right3.isDivX());
        assertEquals(4.0, right1_right2_right3.getX());
        assertEquals(8.0, right1_right2_right3.getY());
        assertEquals("Sta18", right1_right2_right3.getBucket().get(0).getName());

        KDTree.KDNode<Station> right1_right2_right3_left4 = right1_right2_right3.getLeft(); // Sta14
        assertNotNull(right1_right2_right3_left4);
        assertTrue(right1_right2_right3_left4.isDivX());
        assertEquals(7.0, right1_right2_right3_left4.getX());
        assertEquals(4.0, right1_right2_right3_left4.getY());
        assertEquals("Sta14", right1_right2_right3_left4.getBucket().get(0).getName());
        assertNull(right1_right2_right3_left4.getLeft());
        assertNull(right1_right2_right3_left4.getRight());

    }

    // TESTES FOR THE USEI10
    @Test
    @DisplayName("findInRadius() should return Lisbon and Cascais for radius 50 km")
    void testFindInRadius_LisbonNearby() {
        List<Station> results = kdTreeUSEI10.findInRadius(38.7223, -9.1393, 50.0);
        List<String> names = results.stream().map(Station::getName).toList();
        assertTrue(names.contains("Lisbon"), "Lisbon should be included");
        assertTrue(names.contains("Cascais"), "Cascais should be included");
        assertFalse(names.contains("Porto"), "Porto should not be included in 50 km radius");
    }

    @Test
    @DisplayName("findInRadius() should return all USEI10 stations for radius 500 km")
    void testFindInRadius_AllUSEI10Stations() {
        List<Station> results = kdTreeUSEI10.findInRadius(38.7223, -9.1393, 500.0);
        List<String> usei10Names = List.of("Lisbon", "Porto", "Faro", "CoimbraR", "Braga", "Cascais");
        List<String> names = results.stream().map(Station::getName).filter(usei10Names::contains).toList();
        assertEquals(usei10Names.size(), names.size(), "All USEI10 stations should be included");
        assertTrue(names.containsAll(usei10Names), "Result should contain all USEI10 stations");
    }

    @Test
    @DisplayName("findInRadius() should return empty list for coordinates far from Portugal")
    void testFindInRadius_NoStations() {
        List<Station> results = kdTreeUSEI10.findInRadius(0.0, 0.0, 100.0);
        assertTrue(results.isEmpty(), "No stations should be found in the ocean");
    }

    @Test
    void testHight(){
        Station station = new Station ("PT", "Europe/Lisbon", "WET/GMT", "Campanhã",
                0.0, 0.0, true,  false, false);
        KDTree<Station> KDtest = new KDTree<>();
        KDtest.insert(station);
        assertEquals(0, KDtest.treeHeight());

        Station stationB = new Station ("PT", "Europe/Lisbon", "WET/GMT", "Campanhã",
                0.3, 0.0, true,  false, false);

        KDtest.insert(stationB);
        assertEquals(1, KDtest.treeHeight());
    }
}