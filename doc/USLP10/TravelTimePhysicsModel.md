# Technical Specification: USLP10 Physics & Travel Time Calculation

## 1. Context and Requirement
This document specifies the algorithm for calculating train travel times as required by User Story **USLP10**. The acceptance criteria state:

> *"The speed of travel should be calculated based on the limitations of the track, the combined power of the locomotives in the train, and the weight of the wagons (which can be loaded or not)."*

To ensure realistic planning, we apply Dynamic Weight Simulation.
The train's total mass ($W_{train}$) changes dynamically along the route as freight is loaded or unloaded at specific stations. Consequently, the train's performance (Power-to-Weight ratio, acceleration, and top speed) is recalculated for every segment based on its current payload.

The movement model is based on standard kinematics, calculating the area under the Velocity-Time Graph to determine travel duration assuming constant acceleration at the start and end of train motion.

---

## 2. Variables and Inputs

For a given **Train** $T$ traversing a **Line Segment** $S$ at a specific step in the route, we define:

| Symbol | Description | Unit | Source |
| :--- | :--- | :--- | :--- |
| $P_{total}$ | Total power of all locomotives | kW | `LocomotiveModel.PowerKw` |
| $W_{current}$ | Current total weight of the train | Tonnes (t) | Dynamic Sum |
| $V_{track}$ | Maximum speed allowed on the segment | km/h | `LineSegment.SpeedLimit` |
| $V_{loco}$ | Maximum design speed of the leader locomotive | km/h | `LocomotiveModel.MaxSpeed` |
| $d$ | Length of the segment | meters (m) | `LineSegment.LengthM` |
| $a_{base}$ | Standard acceleration constant | $0.5 \, m/s^2$ | Constant |

---

## 3. Calculation Steps

### Step 0: Infrastructure Constraint Check (Linear Density)
Before calculating speed, we verify if the train physically fits the structural limits of the segment.

$$
\text{TrainLinearDensity} = \frac{W_{current} \times 1000}{L_{total}} \quad (kg/m)
$$

**Condition:**
If $\text{TrainLinearDensity} > \text{Segment.MaxWeight}$, the passage is **impossible**. The system raises an alert or blocks the schedule.

### Step 1: Determine Current Train Weight ($W_{current}$)
The weight is not static. It is initialized with the locomotives and updated at each station node based on the **Route Steps** (actions defined in the Planned Route).

**A. Initialization (Start of Route):**
$$W_{current} = \sum W_{loco}$$

**B. Dynamic Update (At each Station Node):**
Before entering a segment, we check if the starting node has an associated Action (`LOAD` or `UNLOAD`).

We define the **Freight Block Weight** ($W_{block}$) as the combined weight of the goods and the tare weight of the wagons carrying it:
$$W_{block}(Freight_i) = W_{payload}(Freight_i) + \sum W_{tare}(AssignedWagons)$$

The weight update logic is:
* **Action LOAD:** The train picks up the freight and its wagons.
  $$W_{current} \leftarrow W_{current} + W_{block}$$
* **Action UNLOAD:** The train drops off the freight and its wagons.
  $$W_{current} \leftarrow W_{current} - W_{block}$$
* **No Action (Pass-through):** Weight remains unchanged.

### Step 2: Calculate Power-to-Weight Ratio ($R_{pw}$)
This ratio is recalculated for every segment using the updated $W_{current}$.

$$R_{pw} = \frac{P_{total}}{W_{current}} \quad (\text{kW/ton}) $$

### Step 3: Determine the Physics Penalty Factor ($\alpha$)
We apply a penalty factor $\alpha$ based on the $R_{pw}$. This heuristically models resistance, drag, and grade capability.

$$
\alpha =
\begin{cases}
0.3 & \text{if } R_{pw} < 1.5 \quad (\text{Critical/Underpowered}) \\
0.6 + (R_{pw} - 1.5) \times 0.12 & \text{if } 1.5 \le R_{pw} < 5.0 \quad (\text{Linear Interpolation}) \\
1.0 & \text{if } R_{pw} \ge 5.0 \quad (\text{Agile/Passenger})
\end{cases}
$$

### Step 4: Calculate Effective Target Speed ($V_{target}$)
The train's target speed is constrained by the track limit, the locomotive limit, and the physics factor.

$$V_{limit\_kmh} = \min(V_{track}, V_{loco})$$
$$V_{target\_kmh} = V_{limit\_kmh} \times \alpha$$

> **Safety Constraint:** If $V_{target\_kmh} < 5.0$, it is clamped to $5.0$ km/h to ensure convergence.

**Unit Conversion:**
$$V_{target} = \frac{V_{target\_kmh}}{3.6} \quad (m/s)$$

### Step 5: Determine Effective Acceleration ($a_{eff}$)
Heavier trains accelerate slower. We scale the base acceleration by the physics factor.

$$a_{eff} = a_{base} \times \alpha \quad (m/s^2)$$

---

## 4. Geometric Time Calculation (Kinematics)

We calculate the time by analyzing the velocity profile required to traverse distance $d$. The profile consists of an **Acceleration Phase**, a **Cruising Phase**, and a **Braking Phase**.

**Inputs:**
* `isStarting`: True if the train starts from a stop (velocity 0) at the beginning of this segment.
* `isStopping`: True if the train must stop (velocity 0) at the end of this segment.

### Phase A: Calculate Ramp Constraints
We calculate the distance required to accelerate from 0 to $V_{target}$ (or brake from $V_{target}$ to 0). This corresponds to the area of the acceleration triangle.

$$d_{ramp} = \frac{V_{target}^2}{2 \times a_{eff}}$$

* Distance required for acceleration: $d_{acc} = d_{ramp}$ (if `isStarting`) else $0$.
* Distance required for braking: $d_{brake} = d_{ramp}$ (if `isStopping`) else $0$.
* **Total Required Distance:** $d_{required} = d_{acc} + d_{brake}$.

### Phase B: Select Velocity Profile

#### Scenario 1: Trapezoidal Profile (Long Segment)
**Condition:** $d \ge d_{required}$

The segment is long enough for the train to accelerate, reach cruising speed, and then brake.

1.  **Acceleration Time:**
    $$t_{acc} = \frac{V_{target}}{a_{eff}} \quad (\text{if starting, else } 0)$$

2.  **Braking Time:**
    $$t_{brake} = \frac{V_{target}}{a_{eff}} \quad (\text{if stopping, else } 0)$$

3.  **Cruising Time:**
    The remaining distance is covered at constant velocity $V_{target}$.
    $$d_{cruise} = d - d_{required}$$
    $$t_{cruise} = \frac{d_{cruise}}{V_{target}}$$

**Total Time:**
$$t_{total} = t_{acc} + t_{cruise} + t_{brake}$$

---

#### Scenario 2: Triangular Profile (Short Segment)
**Condition:** $d < d_{required}$ (Typically occurs when `isStarting` AND `isStopping` are true).

The segment is too short to reach $V_{target}$. The train accelerates to a peak velocity $V_{peak}$ (where $V_{peak} < V_{target}$) and immediately begins to brake.

1.  **Calculate Peak Velocity:**
    Based on the area of a symmetric triangle (acceleration = deceleration):
    $$V_{peak} = \sqrt{a_{eff} \times d}$$

2.  **Calculate Total Time:**
    $$t_{total} = 2 \times \frac{V_{peak}}{a_{eff}}$$

*(Note: In this scenario, the reported speed for the segment should be $V_{peak}$ converted back to km/h).*