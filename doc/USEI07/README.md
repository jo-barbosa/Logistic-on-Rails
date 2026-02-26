# USEI07 – Balanced 2D KD-Tree (Latitude & Longitude)

## 1. Overview

This user story implements a **balanced 2D KD-Tree** to index approximately **64,000 European train stations** using their geographical coordinates (longitude, latitude).  
The objective is to enable fast and deterministic:

- Range searches
- Nearest-neighbour queries
- Spatial lookups

To guarantee balance, the KD-Tree is built using a **bulk median-based construction**, not incremental insertion.

Stations that share the same coordinates (e.g., Lisbon Santa Apolónia & Lisbon Oriente) must be stored together in **buckets**, kept **sorted by station name**.

To ensure accurate balancing of the KD tree, unique coordinates (longitude, latitude) were used to determine the median longitude and latitude, according to client specifications.


---

## 2. Temporal analysis complexity

In this section, a temporal analysis of the full US is described, subdivided into logic fragments.

USEI07 main method: `bulkBuildKDTree` called in `Stations` repository after full `Station` load from `dataloader`and after each `AVL` is constructed.

````
public void bulkBuildKDTree() {
   Map<Point2D.Double, LinkedList<Station>> bucketByX = new LinkedHashMap<>();
   List<Station> sortedByX = new ArrayList<>();
      for (IndexNode<Double, Station> node : avlByLongitude.inOrder()) {
         SortedSet<Station> vals = node.getValues();
         if (vals != null && !vals.isEmpty()) {
            for (Station station : vals) {
               Point2D.Double p = station.getPoint();
               bucketByX.computeIfAbsent(p, k -> new LinkedList<>()).add(station);
            }
         }
      }
            
   Map<Point2D.Double, LinkedList<Station>> bucketByY = new LinkedHashMap<>();
   List<Station> sortedByY = new ArrayList<>();
     for (IndexNode<Double, Station> node : avlByLatitude.inOrder()) {
         SortedSet<Station> vals = node.getValues();
         if (vals != null && !vals.isEmpty()) {
             for (Station station : vals) {
                 Point2D.Double p = station.getPoint();
                 bucketByY.computeIfAbsent(p, k -> new LinkedList<>()).add(station);
             }
         }
     }

  KDTree.bulkBuild(bucketByX, bucketByY);
}

````

### Building Sorted Lists from the AVLs
The KD-Tree is constructed using both AVLs generated in USEI06 (using inOrder tranversing) of each AVL, producing the following lists:

- `List<IndexNode<Double, Station>>` sorted by **longitude**
- `List<IndexNode<Double, Station>>` sorted by **latitude**


Let:

- $ n $ = number of `Station` objects in memory
- $m_{\text{lon}}$ = number of distinct longitudes
- $m_{\text{lat}} $ = number of distinct latitudes

In the **worst case**, every station has a unique latitude and longitude, therefore:

$
m_{\text{lon}} = n \qquad\qquad m_{\text{lat}} = n
$

An **in-order traversal** of an AVL tree with $ m $ nodes takes: 

$ O(m) $

During traversal, each node is visited exactly once and appended to the resulting list, so building the list is also $ O(m) $.

Thus:

- Building `List<IndexNode<Double, Station>>` from `avlByLongitude`:   $ O(m_{\text{lon}}) $

- Building `List<IndexNode<Double, Station>>` from `avlByLatitude`: $O(m_{\text{lat}})$

Since in the worst case $ m_{\text{lon}}, m_{\text{lat}} \leq n $:

$
T_{\text{buildLists}}(n) = O(m_{\text{lon}} + m_{\text{lat}}) \leq O(n + n) = O(n)
$

### Bucketing stations by coordinates

To ensure proper balancing of the KD-Tree, stations with identical geographic coordinates 
(longitude and latitude) are grouped into buckets using a hash map:

#### Outer lopp

``````
For (IndexNode<Double, Station> node : avlByLongitude.inOrder()) {
``````
- Number of `IndexNode` elements in `avlByLongitude` = $m_{\text{lon}}$

- Therefore, the **outer loop** runs $m_{\text{lon}}$ times, which gives:
 $O(m_{\text{lon}})$


#### Inner lopp

``````
SortedSet<Station> vals = node.getValues();
if (vals != null && !vals.isEmpty()) {
    for (Station station : vals) {
        Point2D.Double p = station.getPoint();
        bucketByY.computeIfAbsent(p, k -> new LinkedList<>()).add(station);
    }
}    
```````

- For each longitude key, `vals` contains all stations having that longitude.
- Across all nodes, the total number of stations in all `vals` sets is exactly $n$ (each station belongs to exactly one longitude bucket).
- So, the inner `for (Station station : vals)` loops collectively visit **each station exactly once** over the whole algorithm, which corresponds to time complexity $O(n)$.


#### Inside the inner loop:
   - `station.getPoint()` $O(1)$
   - `computeIfAbsent(...)` on a `LinkedHashMap` is $O(1)$
   - `add(station)` on a `LinkedList` $O(1)$

Thus, the entire bucketing process runs in:

$
O_{\text{bucketByX}}(n) = O(m_{\text{lon}} + n)
$

Since in the worst case $m_{\text{lon}} \leq n $:

$
O_{\text{bucketByX}}(n) = O(n)
$

The same logic is applied when bucketing by Y, so:

$
O_{\text{bucketByY}}(n) = O(n)
$

Overall: $O_{\text{bucketing}}(n)$ = $O_{\text{bucketByX}}(n)$ + $O_{\text{bucketByY}}(n)$ = $O(n)$

### The balanced build algorithm:

```````

KDTree.bulkBuild(bucketByX, bucketByY);
```````

This calls for:

    public void bulkBuild(Map<Point2D.Double, LinkedList<E>> bucketByX, Map<Point2D.Double, LinkedList<E>> bucketByY) {
        ......
            root = bulkBuild(bucketByX, bucketByY, true); // start splitting on X
        .....
    }

which in turn uses the recursive method:

````````
   private KDNode<E> bulkBuild(Map<Point2D.Double, LinkedList<E>> bucketByX,
      Map<Point2D.Double, LinkedList<E>> bucketByY,
      boolean divX) {
   .....
   }
````````
Let:

$n$ = total number of elements `stations`

$c$ = number of distinct coordinate points
(the size of the initial `bucketByX` / `bucketByY`)

In the worst case, every station has a unique coordinate, so $c = n$.
In general, $c \leq n$.

At any call of bulkBuild, each map always contain the same set of keys, 
let $k = \lvert \text{bucketByX} \rvert = \lvert \text{bucketByY} \rvert$

We analyse the cost of a single call with $k$ distinct coordinate buckets.


#### Selecting the median bucket

When divX == true:

````````
   int n = bucketByX.size();
   int midIndex = n / 2;
   
   Map.Entry<Point2D.Double, LinkedList<E>> medianEntry = null;
   int i = 0;
   for (Map.Entry<Point2D.Double, LinkedList<E>> e : bucketByX.entrySet()) {
      if (i == midIndex) {
         medianEntry = e;
         break;
      }
      i++;
   }
   
````````

The loop over `bucketByX.entrySet()` runs up to midIndex, which is at most $k - 1$.

Therefore, selecting the median entry costs: $O(k)$

The same reasoning applies symmetrically when divX == false (median by Y).

#### Filling the node’s bucket

````````
   Point2D.Double midPoint = medianEntry.getKey();
   LinkedList<E> medianBucket = medianEntry.getValue();
   
   KDNode<E> node = new KDNode<>(medianBucket.getFirst(), divX);
   for (int k = 1; k < medianBucket.size(); k++) {
       node.addToBucket(medianBucket.get(k));
   }
````````

Let $b$ be the size of medianBucket for this node.

Creating the node and inserting the remaining elements of the bucket takes: $O(b)$

Across the entire recursion, each element appears in exactly one median bucket at some level and is copied into exactly one KD-node bucket. Therefore, summing across all nodes:

Total cost for all bucket-fill operations is: $O(n)$

This $O(n)$ term is additive and does not change the dominant $O(n \log n)$ behaviour derived below.

##### Partitioning the maps into left/right

````````
   Map<Point2D.Double, LinkedList<E>> leftX  = new LinkedHashMap<>();
   Map<Point2D.Double, LinkedList<E>> rightX = new LinkedHashMap<>();
   
   for (Map.Entry<Point2D.Double, LinkedList<E>> e : bucketByX.entrySet()) {
      Point2D.Double p = e.getKey();
      if (p.equals(midPoint)) {
         continue; // skip median; already used for this node
      }
      if (p.x < midPoint.x) {
         leftX.put(p, e.getValue());
      } else {
         rightX.put(p, e.getValue());
      }
   }
````````

This iterates over all $k$ entries of bucketByX, performing $O(1)$ work per entry.

Time: $O(k)$

Then we partition bucketByY based on the same X coordinate:

````````
   Map<Point2D.Double, LinkedList<E>> leftY  = new LinkedHashMap<>();
   Map<Point2D.Double, LinkedList<E>> rightY = new LinkedHashMap<>();
   
   for (Map.Entry<Point2D.Double, LinkedList<E>> e : bucketByY.entrySet()) {
      Point2D.Double p = e.getKey();
      if (p.equals(midPoint)) {
         continue;
      }
      if (p.x < midPoint.x) {
         leftY.put(p, e.getValue());
      } else {
         rightY.put(p, e.getValue());
      }
   }
````````
Again, we iterate all $k$ entries of bucketByY once.

Time complexity: $O(k)$

So, at one call:

Partitioning by primary map: $O(k)$

Partitioning by secondary map: $O(k)$

Total partition cost per call: $O(k)$

The same structure holds when divX == false (we partition by Y, then by X), so the asymptotic behaviour is identical.

#### Recurrence and Overall Time

Ignoring the $O(b)$ bucket-fill term (which sums to $O(n)$ overall), the work in a bulkBuild call with $k$ distinct coordinates is:

$O(k)$ to find the median and partition maps

Two recursive calls on subproblems of sizes $k_L$ and $k_R$, where:

$k_L + k_R = k - 1$

In the balanced case (which is the goal of the median-based construction), we have approximately:

$k_L \approx k_R \approx \dfrac{k}{2}$

The recurrence for the time on $k$ coordinate buckets is:

$T(k) = 2T(k/2) + O(k)$

By the Master Theorem:

$T(k) = O(k \log k)$

Initially $k = c$ (the number of distinct coordinates), so:

$T(c) = O(c \log c)$

In the worst case, $c = n$ (every station has unique coordinates), therefore:

$T(n) = O(n \log n)$

Adding the global $O(n)$ cost for distributing bucket elements into KD nodes does not change the asymptotic bound.

Final bulk KD-Tree build time complexity:
$O(n \log n)$

## 3. Output and Output Analysis

USEI07 output obtained running the following file:

[RUN USEI07 - Build 2D Tree](warehouseMngt/java/domain/ESINFQueries/BuildBalanced2DTree)


```console
=== Balanced 2D KD-Tree over Stations ===
Node count       : 61832
Tree height      : 16
Bucket sizes (distinct): [1, 2, 3, 4, 5, 7]
```

### Tree Size

#### **Node count: 61,832**

A KD-Node corresponds to a **unique (lat, lon)** coordinate.

If multiple stations share coordinates, they are stored inside the same node’s **bucket**, not as separate nodes.

---

#### Tree Height: 16

The theoretical height of a perfectly balanced tree with ~61k nodes is:

$
\log_2(61832) \approx 15.9
$

The measured height (**16**) confirms that the bulk-build procedure produced an perfectly balanced structure.

---

#### Distinct Bucket Sizes

Bucketing handles stations that share identical coordinates.

The following **bucket sizes** were observed:

`````
[1, 2, 3, 4, 5, 7]
`````

Most coordinates correspond to a single station (size = 1), but several locations contain between 2 and 7 stations.

All buckets maintain **sorted order by station name**.

---

## 4. Conclusion

This implementation fulfils all acceptance criteria of USEI07:

- Builds a **balanced** 2D KD-Tree via bulk median-based construction
- Handles duplicate coordinates using sorted buckets
- Produces a deterministic and efficient spatial index
- Achieves optimal tree height and good performance

### **Final metrics:**

- **Tree size:** 61,832 nodes
- **Height:** 16
- **Bucket sizes:** 1, 2, 3, 4, 5, 7
- **Build complexity:** $O(nlog n)$

The resulting KD-Tree supports fast, scalable geographic queries over the full European railway station dataset.
