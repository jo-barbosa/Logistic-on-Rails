## Temporal Complexity Analysis: USEI10 Radius Search

This document presents a formal analysis of the computational complexity (Big O notation) associated with the `radiusSearch` operation. This operation is composite, comprising two distinct sequential phases:

1. A spatial range query executed upon a pre-constructed KD-Tree to identify all stations within a specified radius.

2. The construction of a new AVL (Adelson-Velskii and Landis) tree, populated with the results from the preceding query and sorted by distance.

> **Variable Definitions:**
> * $n$ = The total number of stations (points) stored in the main KDTree.
> * $d$ = The number of dimensions for the KD-Tree. For this project, $d=2$ (latitude, longitude), which is treated as a constant.
> * $r$ = The cardinality of the result set from the `findInRadius` query (i.e., the number of stations within the specified radius). In the worst-case scenario, $r \le n$.

### 1. Phase 1: KD-Tree Spatial Range Query

The initial phase of the operation consists of invoking `stationTree.findInRadius(lat, lon, radiusKm)`. This method executes a spatial range query.

* **Operation**: The algorithm performs a recursive traversal of the KD-Tree, beginning from the root. At each node, it assesses whether the node's coordinates fall within the search radius. A critical optimization involves leveraging the splitting plane at each node to prune (i.e., discard from traversal) entire subtrees that lie completely outside the geometric bounds of the search radius.
* **Best-Case Complexity**: $O(\log n)$ This scenario is realized when the search radius is minimal (approaching zero), resulting in the identification of zero or one station. The search performance is analogous to that of a single-point lookup in a balanced tree. 
* **Worst-Case Complexity**: $O(n)$ The worst case occurs when the search radius is large enough to encompass all, or a significant majority, of the n points. In this situation, the pruning optimization becomes ineffective, requiring the traversal of every node in the tree, which degenerates the performance to that of a linear scan.
* **Average-Case Complexity**: $O(\log n+r)$ In a typical scenario, the complexity is characterized by two parts. The algorithm first requires $O(\log n)$ time to navigate the tree to the region of interest. Subsequently, it expends $O(r)$ time to visit the $r$ nodes located within the radius (and potentially a subset of their immediate neighbors).

**Computational Cost for Phase 1**: $O(\log n+r)$

### 2. Phase 2: Resulting AVL Tree Construction

The second phase is executed within the `RadiusSearchService`. This service receives the `List<Station>` (of cardinality $r$) from Phase 1 and constructs the final sorted AVL tree.

This process is characterized by a loop iterating $r$ times. Each iteration performs two primary actions:

1. `HaversineDist.distance(...)`: Distance calculation. This is a trigonometric function comprising a fixed number of operations, independent of n or r.

* Cost: $O(1)$

2. `resultTree.insert(key, station)`: Insertion of the element into the new results AVL tree.

The computational cost of this phase is dominated by the $r$ successive insertion operations into the results AVL tree. This tree is initially empty and grows to a size of $r$.

The cost of inserting the $i$-th element into a balanced AVL tree of size $i$−1 is $O(\log i)$. The total cost is the summation of these individual insertions:

**Cost** = $∑_{i=1}^n O(\log i)=O(\log 1+\log 2 + ... + \log r)$

This summation is a standard series equivalent to $\log(r!)$, which is asymptotically bounded by $O(r\log r)$.

**Computational Cost for Phase 2**: $O(r\log r)$

(This complexity is asymptotically equivalent to that of an optimal sorting algorithm, such as MergeSort, applied to $r$ elements.)

### 3. Total Operation Complexity

The total computational complexity for the radiusSearch use case is the summation of the costs of the two constituent phases:

* Total Cost = (Phase 1 Cost) + (Phase 2 Cost)

* Total Cost = $O(\log n+r)+O(r \log r)$

The $O(r \log r)$ term, associated with the construction of the sorted result tree, is asymptotically dominant over the $O(r)$ component of the search phase.

Consequently, the simplified total complexity is determined by the cost of the initial logarithmic search in the KD-Tree plus the cost of sorting the $r$ results.

Total Complexity: $O(\log n+r \log r)$