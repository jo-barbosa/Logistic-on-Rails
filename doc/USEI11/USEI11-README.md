### USEI11: Directed Line Upgrade Plan

The goal of this User Story is to compute an upgrade sequence for Belgian railway stations based on directed track dependencies.

#### 1.1 Implementation Strategy: Depth-First Search (DFS)

To satisfy the requirements for ordering and cycle detection, the system employs a **DFS-based Topological Sort**.

- **State Tracking**: Each station is tracked using three states: `UNVISITED`, `VISITING`, and `VISITED`
- **Topological Ordering**: Stations are added to a stack after all their neighbors (dependencies) have been explored
- **Cycle Detection**: If the algorithm encounters a station currently in the `VISITING` state, a dependency loop (cycle) is identified

**Complexity**: The algorithm runs in **O(V + E)** time, where V is the number of stations and E is the number of links, as each element is visited once.

#### 1.2 Expected Returns

- **Acyclic Graphs**: A complete, ordered list of all vertices for the upgrade schedule
- **Cyclic Graphs**: Identification of stations and links involved in cycles, halting the schedule

## 2. Results for the Belgian Network

When executed against the Belgian railway dataset, the system correctly identifies that the network contains significant circular dependencies.

**System Output Summary:**
- **Status**: `[ERROR] Circular dependencies detected!`
- **Stations Involved**: Stations like AALST, GENT-ST-P, and ANTWERPEN-C are identified as part of dependency loops
- **Links Involved**: Specific edges (e.g., AALST → LEDE and EREMBODEGEM → AALST) are flagged as the cause of circularity

**Conclusion**: The DFS-based approach effectively detects cycles and provides insights into the problematic areas of the network, guiding future upgrade planning efforts.
