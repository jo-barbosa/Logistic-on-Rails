# USEI15 - Risk-aware shortest path

## Description
As a **Route Planner**, I want to calculate the shortest path between a source and a destination station, considering edge costs that reflect distance and potential risks (which may include negative costs/bonuses), so that I can optimize the fleet's movement even in complex network conditions.

## Acceptance Criteria
* Given a network of stations where edges have associated costs (distances, risks, or bonuses/negative weights),
* When I select a Source Station and a Destination Station,
* Then the system returns the sequence of stations representing the path with the minimum total cost.
* And if a Negative Cycle exists (infinite cost reduction loop), the system must detect it and warn the user instead of entering an infinite loop.
* And if the destination is unreachable, the system must inform the user.

## Design

The solution utilizes the **Bellman-Ford algorithm** to handle graphs with negative edge weights, which Dijkstra's algorithm cannot handle correctly.

### Sequence Diagram

![USEI15 – Sequence Diagram](./svg/USEI15-SD.svg)

### Class Diagram

![USEI15 – Class Diagram](./svg/USEI15-CD.svg)

## Temporal analysis complexity

[USEI15 – Temporal analysis complexity](USEI15-tComplexityAnalysis.md)

> **Summary:** The core algorithm is Bellman-Ford, which has a time complexity of **O(V × E)**, where V is the number of vertices and E is the number of edges. This is necessary to ensure correctness in the presence of negative weights and to detect negative cycles.

## Output Example

### Scenario 1: Optimized Path Found
**Query:**
- Source: `1145` (TIELT)
- Destination: `1272` (ZINGEM)

**Output:**
```text
=== Risk-Aware Path Calculation ===
Source: 1145 | Target: 1272
Total Cost (Distance + Penalty): 80,40
Path: TIELT -> LICHTERVELDE -> ROESELARE -> IZEGEM -> INGELMUNSTER -> KORTRIJK -> HARELBEKE -> WAREGEM -> DEINZE -> DE PINTE -> EKE-NAZARETH -> GAVERE-ASPER -> ZINGEM
```

### Scenario 2: Path with Negative Edge (Bonus)

**Query:**

- Source: `259` (CHARL-CENTR)
- Destination: `258` (CHARL-OUEST)

Output:

```text
=== Risk-Aware Path Calculation ===
Source: 259 | Target: 258
Total Cost (Distance + Penalty): -3,42
Path: CHARL-CENTR -> CHARL-OUEST
```

### Scenario 3: Unreachable Destination

**Query:**

- Source: `331` (DOLHAIN-GIL)
- Destination: `203` (BRAINE-L'ALL)

Output:

```text
=== Risk-Aware Path Calculation ===
Source: 331 | Target: 203
No path found (Unreachable).
```