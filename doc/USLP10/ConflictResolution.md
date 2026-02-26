# USLP10 - Multi-Train Dispatch & Conflict Management

## 1. Overview
This document describes the technical rationale behind the **Multi-Train Dispatch** module. The goal of this module is to simulate the simultaneous operation of multiple trains on the railway network, detect physical occupation conflicts (same segment, same time), and resolve these conflicts by applying operational delays.

## 2. Architecture and Separation of Concerns

The solution was designed with a strict separation between **Physics** (what the train *can* do) and **Traffic** (what the train *is allowed* to do).

### A. Physics Layer (`TrainDispatchService`)
* **Responsibility:** Calculate the ideal travel time for a *single train*, ignoring other vehicles.
* **Inputs:** Track topology, gradients, locomotive power, towed load.
* **Output:** A `SimulationTimeline`, indicating when the train would reach each point if the track were empty.

### B. Traffic Layer (`MultiTrainDispatchService`)
* **Responsibility:** Orchestrate all trains, detect temporal collisions, and enforce waiting times.
* **Logic:** Does not recalculate physics. It only alters entry/exit times (`startTime`, `endTime`) by adding "Delays".

## 3. Data Model: The `TrafficSegment`

To make conflict detection efficient, we convert the continuous physical simulation into discrete blocks called **Traffic Segments**.

Each segment represents the occupation of a track section by a specific train during a time interval:

```java
class TrafficSegment {
    int trainId;
    int segmentId;       // Physical Line/Segment ID
    LocalDateTime start; // Entry Time
    LocalDateTime end;   // Exit Time
    int routeIndex;      // Sequence in the route (for sorting)
}
```

**Design Decision (1:1 Mapping):** Each step of the physical simulation (TimelineStep) is mapped directly to a TrafficSegment. This ensures that the granularity of conflict detection is identical to the granularity of the physical simulation.

## 4. Conflict Detection Algorithm

### 4.1. Chronological Sorting

Before checking for conflicts, all segments from all trains are placed in a single list and sorted by:

1. Physical Segment ID (Group by location).

2. Start Time (Group by time).

### 4.2. Overlap Logic (overlaps)

Two trains ($A$ and $B$) are in conflict on segment $S$ if and only if:

1. Both occupy segment S.

2. The time interval of A overlaps with that of B.

The boolean formula used is: $$ Overlap = (Start_A \le End_B) \land (End_A \ge Start_B) $$

Note on Dates: To ensure the simulation detects conflicts between schedules occurring on different days (but at the same time of day), the system internally normalizes all dates to a common "Simulation Day" before verification.

## 5. Resolution Algorithm (Priority & Delay)
The system uses a F**IFO (First-In, First-Out)** strategy based on the planned schedule. The train that arrives at the segment first gets priority. The second train must wait.

**Delay Calculation**

If Train A occupies the segment until `10:15` and Train B tries to enter at `10:10`, a conflict exists.

1. Safety Margin: A `SAFETY_MARGIN` is defined (e.g., 60 seconds).

2. Required Wait Time: $$ WaitTime = (End_A + SafetyMargin) - Start_B $$

3. Applying the Delay:
   * `Start_B` becomes `End_A + SafetyMargin`.
   * The calculated delay is propagated to all future segments of Train B (cascade effect).

## 6. Execution Flow

The execution of the multi-train dispatch process follows a well-defined pipeline:

### 6.1 Loading
The system loads all active schedules or a subset explicitly selected by the user.

### 6.2 Physical Simulation
For each train, the `TrainDispatchService` is executed independently to compute the ideal physical timeline, assuming an empty railway network.

### 6.3 Segment Construction
Each physical timeline is converted into a list of `TrafficSegment` instances, representing the temporal occupation of track segments by trains.

### 6.4 Conflict Resolution
The system iterates over the ordered list of `TrafficSegment` objects:

1. Segments are checked pairwise for temporal overlap using the `overlaps(...)` logic.
2. When a conflict is detected, a delay is applied to the train with lower priority.
3. The delay is propagated to all subsequent segments of the affected train (cascade effect).
4. The accumulated delay and the conflict reason are recorded in the corresponding `TrafficSegment`.

### 6.5 Report Reconstruction
Finally, the system merges:
- the original physical simulation data, and
- the calculated operational delays

to produce a `GlobalTrafficReportDTO`, which is then consumed by the UI layer.

## 7. Practical Example

### 7.1 Scenario
- **Train 5421** occupies **Line 5** from **10:42** to **10:51**.
- **Train 5437** attempts to enter **Line 5** at **10:45**.

### 7.2 Conflict Detection
- Interval A (Train 5421): `[10:42, 10:51]`
- Interval B (Train 5437): `[10:45, …]`

Since `10:45 < 10:51`, a temporal overlap exists and a conflict is detected.

### 7.3 Conflict Resolution
* A predefined **Safety Margin** is applied (e.g., 60 seconds).
* The new entry time for Train 5437 is calculated as:
   New Start = `10:51` + `00:01` = `10:52`
* The resulting delay is: `10:52` - `10:45` = `00:07`

### 7.4 Impact
- Train 5437 waits before entering the segment.
- All subsequent segments and stations of Train 5437 are shifted by **+7 minutes**.
- Train 5421 proceeds unaffected, as it had priority.

## 8. Main Classes Involved
* `MultiTrainDispatchService`: Controller logic for conflicts.

* `TrafficSegment: Domain entity representing temporal occupation.

* `TrainDispatchService`: Physics engine.

* `SimulationTimelineStepDTO`: DTO carrying the final state to the UI.

## 9. Modeling Assumptions & Constraints

### 9.1. Single Track / Fixed Block Model
The system relies on a **Single Track Fixed Block** model.
**No Mid-Segment Sidings:** We do not contemplate sidings *inside* the same segment ID. The conflict detection logic (`current.getSegmentId() == next.getSegmentId()`) assumes that a physical segment is an atomic resource: either Train A passes, or Train B passes. They cannot share the segment simultaneously.

### 9.2. Network Level Crossings
While segments are atomic, **network-level crossings** are fully supported:
* **Mechanism:** The calculated delay (`applyDelayToTrain`) effectively retains the waiting train at the *previous* segment (or at the origin station) until the contested track becomes free.
* **Result:** Crossing operations occur naturally at the Nodes (Stations) connecting the segments, which represents realistic railway operations where trains wait at stations for the line to clear.