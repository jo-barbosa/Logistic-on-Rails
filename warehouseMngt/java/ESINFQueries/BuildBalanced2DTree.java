package ESINFQueries;

import dataLoader.DataLoader;
import domain.IndexNode;
import domain.Station;
import domain.Stations;
import domain.TimezoneCountryKey;
import trees.AVL;
import trees.KDTree;

import java.util.ArrayList;
import java.util.List;
import java.util.SortedSet;

public class BuildBalanced2DTree {

    public static void main(String[] args) {
        DataLoader loader = new DataLoader();
        loader.loadStations();
        Stations stations = loader.getStations();

        KDTree<Station> kdTree = stations.getKDTStation();

        System.out.println("=== Balanced 2D KD-Tree over Stations ===");
        System.out.println("Node count       : " + kdTree.nodeCount());
        System.out.println("Tree height      : " + kdTree.treeHeight());
        System.out.println("Bucket sizes (distinct): " + kdTree.distinctBucketSizes());
        //kdTree.printBucketsInOrder();
        //kdTree.printBucketsInOrderWithAxis();
    }

}
