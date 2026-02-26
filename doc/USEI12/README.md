# USEI12 — Compute Minimal Backbone Network

## 1. Context and Goal

Major railway infrastructure planning often requires identifying a **minimal backbone**: the smallest set of tracks that still connects all reachable stations while minimizing total track length. This provides a baseline for:

- maintenance planning,
- cost estimation for expansion,
- prioritizing upgrades.

**Goal:** Compute a **Minimum Spanning Tree (MST)** over the rail network (treated as **undirected**) using **track distance** as the weight, then export it for visualization.

---

## 2. Algorithm and Complexity

### Algorithm Chosen

We compute the Minimal Backbone Network using a **Minimum Spanning Tree** algorithm (Kruskal), minimizing total **distance**.

Since the underlying graph is treated as undirected, each real corridor is considered bidirectional.

### Time Complexity Analysis

Let:

- \(V\) = number of vertices
- \(E\) = number of edges returned by `g.edges()`

Our algorithm performs:

1. **Add all vertices to `mst`**

$
O(V)
$

2. **Copy edges and sort them by weight**

- Copy edges into a list: \(O(E)\)
- Sort edges: \(O(E \log E)\)

3. **Process each edge and run DFS for cycle detection**

For each edge, we execute:

```java
LinkedList<V> reachable = Algorithms.DepthFirstSearch(mst, vOrig);
reachable.contains(vDest);
```
```DepthFirstSearch(mst, vOrig)``` runs in
$O(V+E_mst)$

Since mst is a forest during construction,
$E_mst≤V−1$
so DFS is
$O(V)$

````reachable.contains(vDest)```` on a ````LinkedList```` is
$O(V)$

So, per ````Edge```` we have: $O(V) + O(V) = O(V)$

Over all edges:

$O(V E)$

Total complexity:
$T(V,E)=O(V)+O(ElogE)+O(EV)$

The dominant term is:

$T(V,E)=O(EV)$


### Practical Complexity in Our Network Context

Our railway network dataset behaves like a **sparse transportation graph**, meaning:

$
E \approx V
$

So in practice the algorithm behaves close to:

$
T(V, E) \approx O(V V) \approx O(V^2)
$

---

## 3. Output and Output Analysis

### 3.1 Minimal Backbone Network Graph

The main output is a **Graph representing the MST**, stored in the domain (`Stations`) for later use.

Properties:

- Contains all reachable stations (vertices)
- Contains the minimum number of corridors that keep connectivity (edges)
- Minimizes total distance

> Note: In our graph implementation, undirected edges are internally stored twice (A→B and B→A). This doubles `numEdges()` but does not change correctness.

---

### 3.2 DOT File Export (GraphViz)

The MST is exported into a `.dot` file, with each station placed at its **XY coordinates**:

- Each vertex includes: `pos="x,y!"`
- Each edge represents a corridor in the backbone
- The DOT format is compatible with GraphViz tooling

Example excerpt:

```dot
graph MinimalBackboneNetwork {
  layout=neato;
  overlap=false;
  splines=true;

  "SCHAERBEEK" [pos="323.42,128.59!"];
  "DIEGEM"     [pos="348.10,140.20!"];

  "SCHAERBEEK" -- "DIEGEM";
}
