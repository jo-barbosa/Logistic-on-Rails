# Complexity Analysis: HubScore Algorithm

This document details the time complexity analysis of the `analyzeHubs` algorithm, responsible for calculating centrality metrics and ranking *hubs* within a railway network.

## 1. Variable Definition
For this analysis, the following variables are considered:
* **V**: Number of Vertices (Stations).
* **E**: Number of Edges (Tracks/Connections).

---

## 2. Algorithm Overview

The `analyzeHubs` algorithm computes four centrality metrics using a **Matrix-based approach** to ensure performance on large graphs:
1. **Degree**: Total number of connections.
2. **Strength**: Total capacity of connections.
3. **Harmonic Closeness**: Inverted sum of distances to all other stations.
4. **Betweenness**: Calculated using a **geometric triangular verification** approach (counting how many geodesic paths pass through a node).

These metrics are normalized and combined into a weighted **HubScore**:
$$
HubScore = 0.35 \times Betweenness_{norm} + 0.35 \times Closeness_{norm} + 0.30 \times Strength_{norm}
$$

---

## 3. Time Complexity Analysis

The algorithm follows a strict sequential pipeline optimized with primitive arrays to avoid overhead.

### Phase 1: Initialization and Matrix Caching
The algorithm maps vertices to integer indices ($0..N-1$) and initializes a primitive `double[V][V]` matrix to store distances. This allows $O(1)$ memory access in subsequent phases, bypassing expensive HashMap lookups.

* **Vertex mapping & Array Init:** $O(V)$
* **Matrix Creation:** $O(V^2)$

$$
Cost_{Initialization} = O(V^2)
$$

### Phase 2: Distances & Closeness (Floyd-Warshall)
The algorithm uses `Algorithms.minDistGraph()` (Floyd-Warshall) to compute all-pairs shortest paths. It then flattens the result into the primitive matrix.

* **Floyd-Warshall:** Three nested loops. Complexity: $O(V^3)$.
* **Matrix Population:** Iterating the graph to fill `double[][]`. Complexity: $O(V^2)$.
* **Closeness Calculation:** Iterating the matrix to sum inverted distances. Complexity: $O(V^2)$.

$$
Cost_{Closeness} = O(V^3)
$$

### Phase 3: Degree and Strength
The algorithm iterates through the adjacency list of the graph.
* **Undirected Graphs:** Iterates outgoing edges once ($E$).
* **Directed Graphs:** Iterates incoming and outgoing edges ($2E$).

$$
Cost_{Degree/Strength} = O(V + E)
$$

### Phase 4: Betweenness Centrality 
Instead of simulating paths via BFS (which can be exponential), the algorithm uses a **Triangular Inequality Check** on the distance matrix.

1. **Triple Loop Structure:** The algorithm iterates through all triplets $(i, j, k)$ where $i$ is origin, $j$ is destination, and $k$ is the intermediate node.
2. **Geometric Check:** For every triplet, it checks if:
   $$Distance(i, k) + Distance(k, j) == Distance(i, j)$$
   If true, vertex $k$ lies on a shortest path between $i$ and $j$.
3. **Undirected Optimization:** If the graph is undirected, the inner loop starts at $j = i + 1$, reducing the number of checks by 50% (symmetry), though the asymptotic complexity remains cubic.

* **Complexity:** Three nested loops of size $V$.

$$
Cost_{Betweenness} = O(V^3)
$$

### Phase 5: Normalization and Sorting
1. **Normalization:** Single pass over the stats array: $O(V)$.
2. **Sorting:** Uses Java's TimSort on the result list: $O(V \log V)$.

$$
Cost_{Final} = O(V \log V)
$$

---

## 4. Total Time Complexity

Summing all phases:

$$
Total = O(V^2) + O(V^3) + O(E) + O(V^3) + O(V \log V)
$$

The cubic terms from Floyd-Warshall and the Betweenness Triple Loop dominate the function.

**Final Time Complexity:**
$$O(V^3)$$

This guarantees deterministic performance regardless of graph topology (sparse or dense).

---
