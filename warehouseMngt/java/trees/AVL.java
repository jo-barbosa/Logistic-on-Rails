/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package trees;

// Imports needed for the new searchRange method
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a self-balancing AVL (Adelson-Velsky and Landis) tree.
 * <p>
 * This tree functions as a Sorted Set, storing elements of type E.
 * It extends the basic BST and adds balancing operations (rotations)
 * to ensure that insert and remove operations maintain a logarithmic height.
 *
 * @param <E> the type of element stored, must be Comparable
 */
public class AVL <E extends Comparable<E>> extends BST<E> {

    /**
     * Returns the balance factor of the node.
     * The balance factor is the height of the left subtree minus
     * the height of the right subtree.
     *
     * @param node The node to check.
     * @return The balance factor (leftHeight - rightHeight).
     */
    private int balanceFactor(Node<E> node){
        if (node == null) {
            return 0; // A null node has 0 balance
        }
        int leftHeight = height(node.getLeft());
        int rightHeight = height(node.getRight());
        return leftHeight - rightHeight;
    }

    /**
     * Performs a single right rotation (LL case) around the node.
     *
     * @param node The node to rotate.
     * @return The new root of this subtree.
     */
    private Node<E> rightRotation(Node<E> node){
        Node<E> leftson = node.getLeft();
        node.setLeft(leftson.getRight());
        leftson.setRight(node);
        updateHeight(node);
        updateHeight(leftson);
        node = leftson;
        return node;
    }

    /**
     * Performs a single left rotation (RR case) around the node.
     *
     * @param node The node to rotate.
     * @return The new root of this subtree.
     */
    private Node<E> leftRotation(Node<E> node){
        Node<E> rightson = node.getRight();
        node.setRight(rightson.getLeft());
        rightson.setLeft(node);
        updateHeight(node);
        updateHeight(rightson);
        node = rightson;
        return node;
    }

    /**
     * Performs the necessary double rotations (LR or RL cases)
     * to balance the node.
     *
     * @param node The node to balance.
     * @return The new root of this subtree.
     */
    private Node<E> twoRotations(Node<E> node){
        if (balanceFactor(node) > 1) { // left heavy
            // left-right case
            if (balanceFactor(node.getLeft()) < 0) {
                node.setLeft( leftRotation(node.getLeft()) );
            }
            // left-left case
            node = rightRotation(node);
        }
        else if (balanceFactor(node) < -1) { // right heavy
            // right-left case
            if (balanceFactor(node.getRight()) > 0) {
                node.setRight( rightRotation(node.getRight()) );
            }
            // right-right case
            node = leftRotation(node);
        }
        return node;
    }

    /**
     * Balances the subtree rooted at node if its balance factor is -2 or 2.
     *
     * @param node The node to balance.
     * @return The new root of the (potentially) balanced subtree.
     */
    private Node<E> balanceNode(Node<E> node) {
        if (node == null) {
            return null;
        }
        int bf = balanceFactor(node);
        if (bf > 1 || bf < -1) {
            node = twoRotations(node);
        }
        return node;
    }

    /**
     * Inserts an element into the AVL tree.
     * <p>
     * Note: This implementation behaves like a Set; duplicate elements
     * (where compareTo == 0) are ignored and not inserted.
     *
     * @param element The element to insert.
     */
    @Override
    public void insert(E element){
        root = insert(element, root);
    }

    /**
     * Private recursive helper for insertion.
     * Inserts the element and balances the tree on the way up.
     *
     * @param element The element to insert.
     * @param node The current node in the recursion.
     * @return The new root of this subtree.
     */
    private Node<E> insert(E element, Node<E> node){
        if (node == null) {
            return new Node<>(element, null, null);
        }

        int compareResult = element.compareTo(node.getElement());

        if (compareResult < 0) {
            node.setLeft( insert(element, node.getLeft()) );
        }
        else if (compareResult > 0) {
            node.setRight( insert(element, node.getRight()) );
        }
        // else: compareResult == 0, duplicate found.
        // This Set implementation ignores duplicates, so we just return the node.

        updateHeight(node);
        return balanceNode(node);
    }

    /**
     * Removes an element from the AVL tree.
     * The tree will rebalance itself after removal if necessary.
     *
     * @param element The element to remove.
     */
    @Override
    public void remove(E element){
        root = remove(element, root());
    }

    /**
     * Private recursive helper for removal.
     * Removes the element and balances the tree on the way up.
     *
     * @param element The element to remove.
     * @param node The current node in the recursion.
     * @return The new root of this subtree.
     */
    private Node<E> remove(E element, Node<E> node) {
        if (node == null) {
            return null; // Element not found
        }

        int compareResult = element.compareTo(node.getElement());

        if (compareResult == 0) { // node is the Node to be removed

            if (node.getLeft() == null && node.getRight() == null) { // node is a leaf
                return null;
            }
            if (node.getLeft() == null) {   // has only right child
                return node.getRight();
            }
            if (node.getRight() == null) {  // has only left child
                return node.getLeft();
            }

            // has two child trees
            // replace the elem with the smallest of right subtree and remove it
            E smallElem = smallestElement(node.getRight());
            node.setElement(smallElem);
            node.setRight( remove(smallElem, node.getRight()) );
        }
        else if (compareResult < 0) {
            node.setLeft( remove(element, node.getLeft()) );
        }
        else {
            node.setRight( remove(element, node.getRight()) );
        }
        updateHeight(node);
        return balanceNode(node);
    }

    /**
     * Checks if this AVL tree is equal to another object.
     *
     * @param otherObj The object to compare with.
     * @return true if the other object is an AVL tree with the
     * same structure and elements, false otherwise.
     */
    @Override
    public boolean equals(Object otherObj) {

        if (this == otherObj)
            return true;

        if (otherObj == null || this.getClass() != otherObj.getClass())
            return false;

        AVL<E> second = (AVL<E>) otherObj;
        return equals(root, second.root);
    }

    /**
     * Private recursive helper to check for tree equality.
     *
     * @param root1 The root of the first tree.
     * @param root2 The root of the second tree.
     * @return true if the subtrees are equal, false otherwise.
     */
    public boolean equals(Node<E> root1, Node<E> root2) {
        if (root1 == null && root2 == null)
            return true;
        else if (root1 != null && root2 != null) {
            if (root1.getElement().compareTo(root2.getElement()) == 0) {
                return equals(root1.getLeft(), root2.getLeft())
                        && equals(root1.getRight(), root2.getRight());
            } else
                return false;
        }
        else return false;
    }

    /**
     * Finds and returns the element in the tree equal to the given element.
     * <p>
     * This search relies on the `E.compareTo()` and `E.equals()` methods.
     * For IndexNode, this means the `equals()` method must compare keys only.
     *
     * @param element The element to find (e.g., a "dummy" IndexNode with only a key).
     * @return The element found in the tree, or null if not found.
     */
    public E find(E element) {
        // This relies on the find(Node, E) method inherited from the parent BST class
        Node<E> node = find(root, element);
        return node != null ? node.getElement() : null;
    }

    // -----------------------------------------------------------------
    // --- METHOD ADDED TO SUPPORT RANGE QUERIES ---
    // -----------------------------------------------------------------

    /**
     * Finds all elements in the tree that are between
     * minElement and maxElement (inclusive).
     *
     * @param minElement the minimum element boundary (e.g., a "dummy" IndexNode)
     * @param maxElement the maximum element boundary (e.g., a "dummy" IndexNode)
     * @return an Iterable of elements E within the range
     */
    public Iterable<E> searchRange(E minElement, E maxElement) {
        List<E> results = new ArrayList<>();
        searchRange(root, minElement, maxElement, results);
        return results;
    }

    /**
     * Private recursive helper for the range search.
     * Performs an optimized traversal to find all elements within the boundaries.
     *
     * @param node     The current node in the recursion.
     * @param min      The minimum element boundary.
     * @param max      The maximum element boundary.
     * @param results  The list to accumulate results.
     */
    private void searchRange(Node<E> node, E min, E max, List<E> results) {
        if (node == null) {
            return;
        }

        int compareMin = node.getElement().compareTo(min);
        int compareMax = node.getElement().compareTo(max);

        // 1. If current node is greater than min, it's possible
        //    the left subtree has valid elements (closer to min).
        if (compareMin > 0) {
            searchRange(node.getLeft(), min, max, results);
        }

        // 2. If current node is within the range [min, max], add it.
        //    (compareMin >= 0 AND compareMax <= 0)
        if (compareMin >= 0 && compareMax <= 0) {
            results.add(node.getElement());
        }

        // 3. If current node is less than max, it's possible
        //    the right subtree has valid elements (closer to max).
        if (compareMax < 0) {
            searchRange(node.getRight(), min, max, results);
        }
    }

    
}