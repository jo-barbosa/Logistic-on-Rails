## Temporal Complexity Analysis: USEI09 Nearest‑N Search

This document presents a formal analysis of the computational complexity (Big O notation) associated with the `findNearestN` operation of USEI09. The operation is logically composed of two stages:

1. A **nearest‑N search** performed on a pre‑constructed 2D KD‑Tree to identify the N stations closest to a target point `(lat, lon)`.
2. A **post-processing step** inside `NearestSearchService` that applies the time zone filter, recomputes distances, and sorts the final DTO list.

> **Variable Definitions:**
> * $M$ = The total number of stations (points) stored in the KD‑Tree.
> * $N$ = The number of nearest neighbours requested by the user.
> * $d$ = The number of dimensions for the KD‑Tree ($d=2$: latitude, longitude).

---

### 1. Stage 1: KD‑Tree Nearest‑N Search

The first stage corresponds to the method `KDTree.findNearestN(lat, lon, n)`.

#### Algorithm Overview
The algorithm performs a recursive traversal of the KD‑Tree starting from the root.
- At each node, it calculates the distance to the target and updates a **max‑heap (priority queue)** of size $N$.
- It prioritizes the "closer" subtree (based on the splitting plane).
- It prunes the "far" subtree if the distance to the splitting plane is greater than the worst distance currently in the heap.

#### Complexity

* **Expected Complexity**: $O(\log M + N \log N)$
    - **Tree Traversal**: In a balanced KD‑Tree, the height is $O(\log M)$. With effective pruning, the number of nodes visited to find the $N$ nearest neighbours is proportional to the depth of the tree plus the number of neighbours.
    - **Heap Operations**: For each relevant node, we perform insertion/removal operations on a heap of size $N$. Each operation costs $O(\log N)$.
    - **Total**: $O(\log M)$ traversal + $O(N \log N)$ for heap maintenance.

* **Worst‑Case Complexity**: $O(M \log N)$
    - If the tree is unbalanced or the data distribution makes pruning ineffective (e.g., all points are equidistant or the target is very far), the algorithm may visit all $M$ nodes.
    - For each of the $M$ nodes, we update the heap ($O(\log N)$).
    - **Total**: $O(M \log N)$. Since $N \le M$, this is bounded by $O(M \log M)$.

---

### 2. Stage 2: Post‑Processing (Service Layer)

The `NearestSearchService` processes the list of $N$ candidates returned by the tree.

1. **Time Zone Filter**: Iterates over the $N$ candidates. Cost: $O(N)$.
2. **Distance Calculation & DTO Creation**: Constant time per candidate. Cost: $O(N)$.
3. **Sorting**: The list of DTOs is sorted by distance. Sorting $N$ elements costs $O(N \log N)$.

**Total Stage 2 Cost**: $O(N \log N)$.

---

### 3. Overall Complexity

Combining both stages:

$$ \text{Total} = \text{Stage 1} + \text{Stage 2} $$

* **Expected Case**:
  $$ O(\log M + N \log N) + O(N \log N) \approx O(\log M + N \log N) $$

* **Worst Case**:
  $$ O(M \log N) + O(N \log N) \approx O(M \log N) $$

### Summary

| Scenario | Time Complexity |
| :--- | :--- |
| **Expected** (Balanced Tree) | $O(\log M + N \log N)$ |
| **Worst Case** (Unbalanced/No Pruning) | $O(M \log N)$ |

Where $M$ is the number of stations and $N$ is the number of requested neighbours.