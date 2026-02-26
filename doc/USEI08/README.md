# USEI08 – Search by Geographical Area (KD‑Tree Range Query)

This module implements a **spatial query** over ~64k European railway stations.  
Given a **geographic rectangle** with optional **filters**, it returns all matching stations using a **2D KD‑tree** with pruning—i.e., **no full scan**.

- **Index**: KD‑tree on `(longitude, latitude)` (x = lon, y = lat).
- **Data source**: The **Stations** aggregate (`WMSRepository`) builds and exposes the KD‑tree.
- **Service**: `RectangleSearchService` validates input, executes the range search with pruning, applies filters, and returns results in a **deterministic order**:  
  **(latitude ASC, longitude ASC, name ASC)**.
- **UI**: `ui/GeoSearch` (console) provides interactive input and quick tests (North PT & Galicia, **Around Porto**, **Around Lisbon**).

---

## Trees and KD-Tree Overview

### Trees
A **tree** is an abstract data type that stores elements hierarchically. It consists of nodes connected by edges, with:
- A single **root** node (no parent)
- **Children** nodes connected to a parent
- **Leaf nodes** with no children
- **Interior nodes** with one or more children

Key properties:
- **Height**: Maximum path length from a node to a leaf
- **Depth**: Path length from the root to a node
- **Degree**: Maximum number of children of any node

### Binary Trees
A **binary tree** is a tree where each node has at most two children, distinguished as **left** and **right**.  
Applications include expression parsing, decision processes, and searching.

### KD-Tree
A **KD-tree** (k-dimensional tree) is a binary search tree used for organizing points in a k-dimensional space.  
For k = 2 (longitude, latitude):
- Nodes alternate between splitting on **x** and **y** axes
- Used for efficient range queries in spatial datasets

---

## Contents

- [Folder structure](#folder-structure)
- [How it works](#how-it-works)
- [Public API](#public-api)
- [Temporal complexity analysis](#temporal-complexity-analysis)
- [Deterministic ordering & stability](#deterministic-ordering--stability)
- [Assumptions & validation rules](#assumptions--validation-rules)

---

## Folder structure

warehouseMngt/java/
├─ adapter/      # adapters for service/controller (e.g. StationAccessImpl.java)
├─ controller/   # GeoSearchController.java (facade over RectangleSearchService)
├─ dataLoader/   # data loading helpers and parsers used by repositories
├─ domain/       # Station, Stations and domain model types used by KD-tree
├─ dto/          # DTOs if any (lightweight transfer objects)
├─ ESINFQueries/ # example queries and runners used in documentation/tests
├─ mapper/       # mapping utilities between domain/DTOs
├─ repos/        # WMSRepository.java and other data repositories
├─ service/      # RectangleSearchService.java and other business services
├─ tracking/     # tracking/telemetry helpers used by the app
├─ trees/        # KD-tree, KDTreeNodeInterface, AVL/BST indices
├─ ui/           # GeoSearchUI.java (console) and other UI runners
└─ usecases/     # packaged use-cases and quick runners

---

## How it works

This section clarifies exactly what the code performs at each stage and what costs are paid.

1. **Load & Build (USEI07 / Stations)**
    - `WMSRepository` loads raw station records and constructs the `Stations` aggregate.
    - `Stations` builds supporting AVL indices (by longitude and latitude) during loading. These AVLs group co-located stations into buckets keyed by the coordinate value.
    - From the AVLs (or from the collection of unique coordinate buckets) a balanced **KD‑tree** is built where each KD node represents a split on either longitude (x) or latitude (y). Stations that share the exact (lon,lat) are stored in a bucket at the same KD node; each bucket contains its stations kept **name‑sorted** (via `Station.compareTo()`).
    - Implementation note: the KD‑tree is constructed once at startup (or when the Stations aggregate is built) and then used for all rectangle queries.

2. **Rectangle query (`RectangleSearchService`)**
    - Input validation & normalization:
        - Rectangle coordinates are normalized (min/max swapped if supplied in reverse).
        - Filters are validated (`TriState` and country values).
    - The KD‑tree rectangle search uses standard axis‑aligned pruning:
        - At an X‑split node (split on longitude) the algorithm:
            - recurses left if rect.lonMin <= splitX
            - recurses right if splitX <= rect.lonMax
        - At a Y‑split node (split on latitude) the algorithm:
            - recurses down if rect.latMin <= splitY
            - recurses up if splitY <= rect.latMax
        - When a KD node with a bucket is visited, every station in the bucket is tested against the rectangle (point-in-rect check) and the optional filters. Matching stations are appended to the candidate result list.
    - After traversal completes, the candidate list is sorted deterministically by (latitude ASC, longitude ASC, name ASC) before being returned to callers.

3. **Controller & UI**
    - `GeoSearchController` wraps `RectangleSearchService` and exposes `search(rect, filters)` plus KD diagnostics (node count, height, distinct bucket sizes).
    - `GeoSearchUI` provides a console runner for manual testing and quick pre-configured queries.

---

## Public API

```java
public final class GeoRect { public final double latMin, latMax, lonMin, lonMax; }
public enum TriState { ANY, TRUE, FALSE }
public final class Filters {
    public final TriState isCity;
    public final TriState isMainStation;
    public final String country; // "PT", "ES", "ALL"
}
public interface StationAccess<V> {
    String name(V v);
    String country(V v);
    boolean isCity(V v);
    boolean isMainStation(V v);
}
public class RectangleSearchService<V extends Comparable<V> & KDTreeNodeInterface> {
    public RectangleSearchService(trees.KDTree<?, V> kdTree, StationAccess<V> access);
    public java.util.List<V> searchByRectangle(GeoRect rect, Filters filters);
}
public class GeoSearchController<V extends Comparable<V> & KDTreeNodeInterface> {
    public GeoSearchController(trees.KDTree<?, V> kd, StationAccess<V> access);
    public java.util.List<V> search(GeoRect rect, Filters filters);
    public int nodeCount();
    public int height();
    public java.util.Set<Integer> distinctBucketSizes();
}
```

---

## Temporal complexity analysis

Let:
- n = total number of stations
- b = number of unique (lon, lat) buckets (b ≤ n)
- h = height of the KD-tree (O(log b) for a balanced tree)
- k = number of stations returned by the query

**KD-tree construction**:
- O(n log n) (including AVL index build and KD-tree construction)

**Rectangle range query**:
- Traversal: O(h + r_nodes), where r_nodes is the number of KD nodes intersecting the query rectangle
- Filtering: O(n_visited), where n_visited is the number of stations checked (typically much less than n)
- Sorting: O(k log k)

**Total query cost**:  
O(log b + r_nodes + n_visited + k log k)  
In practice, for selective queries, this is typically O(log n + k log k).

---

## Deterministic ordering & stability

- The service guarantees a deterministic order for returned stations: (latitude ASC, longitude ASC, name ASC).
- Co-located stations (same lon/lat) are stored in buckets that keep stations name-sorted. The final global sort ensures ordering across buckets.

---

## Assumptions & validation rules

- Rectangle coordinates are inclusive: points on the boundary are included.
- Filters must be valid enum values; country must be "PT", "ES", or "ALL".
- Input normalization: if latMin > latMax (or lonMin > lonMax), values are swapped.

---

## Quick tests & UI

Use `ui/GeoSearch` (console) for quick experiments and pre-configured test rectangles (North PT & Galicia, Around Porto, Around Lisbon). The controller exposes diagnostic methods useful for performance inspection (node count, height, distinct bucket sizes).
