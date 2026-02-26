# USEI14 – Compute Maximum Throughput Between Two Hubs

## 1. Overview

### Maximum Throughput Computation Module
**Purpose:** Determine the maximum number of trains per day that can traverse a railway corridor, given edge capacity constraints.

---

###  Architecture Overview

This feature follows a clean, layered separation of responsibilities inspired by MVC:


---

### UI Layer

### `ComputeMaxThroughputUI`
- Handles user input (source station ID, target station ID).
- Displays results and manages interaction flow.
- Delegates non-UI logic to the controller.

---

### Controller Layer

### `ComputeMaxThroughputController`
- Retrieves and validates selected stations.
- Accesses the network map.
- Delegates computation to the service layer.
- Returns the final maximum throughput to the UI.

---

### Service Layer

### `ComputeMaxThroughputService`
- Main entry point for max-flow computation.
- Converts the railway map into an appropriate flow graph.
- Calls:
  ```
  EdmondsKarpAlgorithm.computeMaxFlow(graph, source, sink)

### Graph infrastructure

Classes

`Graph<V, E>` 
 - Generic adjacency-list–based graph.

 - Supports directed edges.

`MapGraph`

 - Railway-specific implementation of Graph.

`MapVertex`

 - Encapsulates metadata for a station (ID, name, etc.).

`Edge`

 -Directed edge with capacity attributes.

`EdgeWeights / GraphWeight`

 - Store and manage per-edge capacities.

### EdmondsKarpAlgorithm

- Implementation of the classical Edmonds–Karp max-flow algorithm, core steps:

  - Use BFS to find shortest augmenting paths in the residual graph.
  - Compute bottleneck capacity along the path.
  - Update residual capacities (forward/backward edges).
  - Repeat until no augmenting path exists.

## 2. Temporal analysis complexity

The maximum throughput computation in USEI14 is implemented through the class
`EdmondsKarpAlgorithm`, which follows the classical Edmonds–Karp variant of the Ford–Fulkerson method.
The temporal complexity arises directly from how the algorithm is coded in:

`EdmondsKarpAlgorithm.computeMaxFlow(...)`

`EdmondsKarpAlgorithm.bfs(...)`

Residual updates inside the main loop

Underlying adjacency-list operations inside `Graph` and `MapGraph`

Below is a detailed breakdown referencing the specific operations performed in your implementation.

### BFS Cost

Augmenting paths are discovered via:

````````
boolean foundPath = bfs(graph, source, sink, parentMap);
````````
Inside bfs, the algorithm:

1 - Iterates over all outgoing edges of the current vertex using:

`for (Edge<V> edge : graph.getOutgoingEdges(u))`


2 - Checks residual capacity stored in `capacity[u][v]`.

3 - Enqueues neighbors via a standard queue.

Because adjacency lists are used (from `Graph` and `MapGraph`), scanning all outgoing edges across the
BFS amounts to a full traversal of the adjacency structure:

$ BFS=O(E)$

with $E$ being the total amount of `Edges` in the `Graph`.

### Residual Capacity Update Cost

Once BFS finds a path, `computeMaxFlow walks backward through the path using the parentMap:

````````
V v = sink;
while (!v.equals(source)) {
    V u = parentMap.get(v);
    flow[u][v] += pathFlow;
    flow[v][u] -= pathFlow;
    residual[u][v] -= pathFlow;
    residual[v][u] += pathFlow;
    v = u;
}
````````
This loop touches at most one edge per vertex on the path—never more than E in total—so the upper bound for updating the residual graph remains:

$O(E)$

Since residual matrix updates are constant-time operations, the complexity is dominated by graph traversal.

### Number of Augmenting Path Iterations

The main loop is:

````````
while (bfs(graph, source, sink, parentMap)) {
    // compute bottleneck (pathFlow)
    // update flow and residual matrices
    maxFlow += pathFlow;
}
````````
Each successful BFS:

- Finds the shortest path in terms of edge count.

- After augmentation, some edges on this shortest path become saturated.

- This increases the shortest-path distance of at least one edge in the residual graph.

This is the classical Edmonds–Karp amortization result:

- BFS always returns the shortest augmenting path.

- Residual updates modify the length structure exactly as in the theoretical proof.

Therefore, the number of augmentations is bounded by:

$O(VE)$

being $V$ the total amount of `vertices` and $E$ the total amount of `edges`.

### Total Time Complexity

Overall:
- Each BFS: $O(E)$
- Each agumentation round: $O(E)$
- Number of rounds: $O(VE)$

In total:

$T(n) = O(VE²)$

### Practical Complexity in Our Network Context

Since our provided data represents a sparse transporation graph, meaning:

$E≈V$

in practice, our implementation behaves closer to:

$O(V^3)$

## 3. Output and Output Analysis

maxflow summary: source stid, target stid, maxFlowValue

The expected output is a maxflow summary, returned and printed via the UI, such as:
``````
=== COMPUTED RESULT ===
Source Station: SCHAERBEEK
Sink Station: DIEGEM
Max Flow: 79
``````

- Source station: The station name selected as the origin of the computation
- Sink station: The destination station name
- Max Flow: The total maximum throughput (sum of saturated augmenting paths), representing the upper limit of trains/day (or arbitrary capacity units)

## 4. Conclusion

This user story delivers a reliable and theoretically grounded maximum throughput computation using the Edmonds–Karp algorithm. The implementation adheres to clean separation of responsibilities:

- UI handles interaction

- Controller manages workflow

- Service performs the algorithm

- Graph classes encapsulate domain topology

- EdmondsKarpAlgorithm delivers the computation

The algorithm’s worst-case time complexity of O(VE²) is well-suited for railway networks, which are typically sparse. The output gives analysts a valuable upper-bound estimate for routing capacity, supporting smarter operational planning.