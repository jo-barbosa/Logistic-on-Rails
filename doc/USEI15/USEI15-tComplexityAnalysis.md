# Temporal Complexity Analysis: USEI15 Risk-aware Shortest Path

This document presents the analysis of the temporal complexity (Big O notation) associated with the `getRiskAwarePath` operation. This operation uses the **Bellman-Ford algorithm** to calculate the shortest path in a graph that may contain negative edge weights.

The operation comprises four distinct sequential phases:

1.  **Initialization**: Setting up distance and predecessor structures.
2.  **Relaxation**: Iterative improvement of path estimates.
3.  **Negative Cycle Detection**: Verification of graph stability.
4.  **Path Reconstruction**: Building the final path sequence.

> **Variable Definitions:**
> * $V$ = The total number of vertices (stations) in the graph.
> * $E$ = The total number of edges (connections between stations) in the graph.
> * $d_{out}(v)$ = The out-degree of vertex $v$ (number of outgoing edges). Note that $\sum_{v \in V} d_{out}(v) = E$.

### 1. Phase 1: Initialization

The initial phase consists of initializing the data structures required for the algorithm.

* **Operation**:
    1.  Create a `dist` array of size $V$ and initialize all values to infinity ($\infty$), except the source vertex which is set to $0$.
    2.  Create a `predecessors` array of size $V$ initialized to null.

* **Cost**: This requires iterating through all $V$ vertices exactly once.
    * **Cost**: $O(V)$

### 2. Phase 2: Edge Relaxation

This is the core component of the Bellman-Ford algorithm.

* **Operation**: The algorithm repeats a relaxation process $V-1$ times.
    * In each iteration ($i$ from $1$ to $V-1$), the algorithm iterates over all vertices $u \in V$.
    * For each vertex $u$, it iterates over all its outgoing edges $(u, v)$ with weight $w$.
    * It performs the relaxation step: `if dist[u] + w < dist[v] then dist[v] = dist[u] + w`.

* **Cost Analysis**:
    * The outer loop runs $V-1$ times.
    * The inner loops effectively traverse every edge in the graph exactly once per outer iteration (since $\sum d_{out}(v) = E$).
    * Therefore, the work done in one full pass is proportional to $E$.
    * **Cost**: $(V-1) \times O(E) = O(V \times E)$.

### 3. Phase 3: Negative Cycle Detection

After the relaxation phase, the algorithm must verify if a negative cycle exists (which would imply that no shortest path exists).

* **Operation**:
    * Iterate over all edges $(u, v)$ in the graph one final time.
    * Check the condition: `if dist[u] + w < dist[v]`.
    * If this condition is true for any edge, a negative cycle exists.

* **Cost**: This requires visiting every edge $E$ exactly once.
    * **Cost**: $O(E)$.

### 4. Phase 4: Path Reconstruction

If no negative cycle is found, the system constructs the `RiskAwarePathDTO` by tracing the path backwards.

* **Operation**:
    * Starting from the destination vertex, follow the `predecessors` pointers back to the source.
    * Reverse the list to get the correct order.

* **Cost**: In the worst-case scenario (a linear graph), the path contains $V$ vertices.
    * **Cost**: $O(V)$.

### 5. Total Operation Complexity

The total computational complexity for the `getRiskAwarePath` use case is the summation of the costs of the four constituent phases:

* Total Cost = (Phase 1) + (Phase 2) + (Phase 3) + (Phase 4)
* Total Cost = $O(V) + O(V \times E) + O(E) + O(V)$

The term $O(V \times E)$ dominates the other linear terms ($O(V)$ and $O(E)$).

Consequently, the simplified total complexity is:

**Total Complexity:** $O(V \times E)$

