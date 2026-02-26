## Time Complexity Analysis

This analysis evaluates the performance cost (Big O) of the main operations in the system, which uses three AVL trees (`AVL<E>`) where `E` is an `IndexNode` that aggregates a key and a `SortedSet` of values.

> **Variable Definitions:**
> * $n$ = **Total** number of valid station records to be loaded. (Only valid records are considered).
> * $k$ = Number of **unique keys** in a main tree (e.g., unique latitudes). ($k \le n$).
> * $m$ = Average number of stations **per unique key** (i.e., the average size of the `SortedSet<Station>` in each `IndexNode`). We note that, for latitude and longitude, $m \approx 1$.
> * $r$ = Number of unique keys (i.e., `IndexNode`s) **returned by a range query**. ($r \le k$).
> * $n_{result}$ = The **total number of stations** (not keys) returned by a query. ($n_{result} \approx r \times m$).

---

### 1. Tree Construction (Data Loading)

This is the analysis of the cost to load all $n$ valid stations, an operation executed $n$ times (once for each station). Our implementation (`Stations.loadStation()`) follows the "find-then-insert" logic.

The cost of inserting a **single station** is dominated by three steps:

1.  **`new IndexNode<>(key)` (Dummy Key Creation):**
    A "dummy" instance of `IndexNode` is created containing only the key (e.g., latitude) for search purposes.
    * **Cost:** $O(1)$

2.  **`avl.find(dummyKey)` (Search in Main Tree):**
    The main `AVL<E>` (with $k$ nodes) is searched. `find()` uses `IndexNode.compareTo()` (which compares only the key) to find the existing node.
    * **Cost:** $O(\log k)$

3.  **Insertion (Two Scenarios):**
    * **Scenario A: Key does not exist (`find` returns `null`)**
      A new `IndexNode` is created (containing the `TreeSet` with the station) and inserted into the main `AVL`.
        * **Cost:** $O(\log k)$
    * **Scenario B: Key already exists (`find` returns `existingNode`)**
      The station is added to the `TreeSet` (the `SortedSet`) *inside* the `existingNode`. This `TreeSet` contains, on average, $m$ stations.
        * **Cost:** $O(\log m)$

The cost to insert **one** station is the sum of the search and the insertion: $O(1) + O(\log k) + O(\log m \text{ or } \log k)$. In either case, the cost per insertion is $O(\log k + \log m)$.

The **total** cost to load all $n$ stations is this cost, repeated $n$ times:

* **Total Cost:** $Cost = n \times O(\log k + \log m)$

We can simplify this formula. Knowing that $n \approx k \times m$ (and $m \approx n/k$):

* $Cost = O(n \times (\log k + \log(n/k)))$
* $Cost = O(n \times (\log k + \log n - \log k))$
* $Cost = O(n \times \log n)$

**Total Loading Complexity: $O(n \log n)$**

(This confirms that, even with this implementation, the total construction cost is optimal.)

---

### 2. Exact Key Queries (Query 1, 2, and 3)

This is the analysis of the cost of `findStationsByLatitude(...)`, `findStationsByLongitude(...)` and `findStationsByTimezoneGroupandCountry(...)`.

1.  **`new IndexNode<>(key)` (Dummy Key Creation):**
    Creation of the "dummy" key for search (e.g., `new IndexNode<>(38.71387)`).
    * **Cost:** $O(1)$
2.  **`avl.find(dummyKey)`:** The dominant operation is the search in the main AVL tree (with $k$ nodes) to find the correct `IndexNode`.
    * **Cost:** $O(\log k)$
3.  **`resultNode.getValues()`:** Retrieving the `SortedSet` from within the node.
    * **Cost:** $O(1)$

Since $k \le n$, the worst-case complexity is $O(\log n)$.

**Exact Search Complexity: $O(\log n)$**

---

### 3. Range Queries (Query 4 and 5)

This is the analysis of the cost of `findStationsByLatitudeRange(min, max)` and `findStationsByLongitudeRange(min, max)`.
The total complexity is divided into finding the nodes in the tree and then processing the data within those nodes.

1.  **`avl.searchRange(minKey, maxKey)` (Finding the Nodes):**
    The tree is traversed to find all $r$ `IndexNode`s whose keys are within the range.
    * Cost to find the start: $O(\log k)$
    * Cost to traverse the $r$ results: $O(r)$
    * **Partial Cost (Tree):** $O(\log k + r)$

2.  **`flattenNodeIterable(...)` (Processing Results):**
    The query does not end until all results are "unpacked". We must iterate through the $r$ found `IndexNode`s and, for each one, iterate through its internal `SortedSet` (of average size $m$). The total number of processed stations is $n_{result}$.
    * **Partial Cost (Iteration):** $O(n_{result})$

The total complexity of the operation (find + process) is the sum of all steps.

* **Total Cost:** $O((\log k + r) + n_{result})$

**Range Search Complexity: $O(\log n + r + n_{result})$**

In the worst case (e.g., a query for the entire range), $r$ approaches $k$, and $n_{result}$ approaches $n$. The complexity becomes $O(\log n + n + n)$, which simplifies to $O(n)$.

---

## Query Examples

All example code demonstrating how to execute exact searches (by latitude, longitude, or group/country) and range searches can be found in the following file:

* Run **[`USEI06Queries`](../../warehouseMngt/java/ESINFQueries/USEI06Queries.java)**
* View **[`USEI06Queries.java`](../../warehouseMngt/java/ESINFQueries/USEI06Queries.java)**