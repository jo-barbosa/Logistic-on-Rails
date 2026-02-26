# USEI03 — Picking Plans
## Description
As a **planner**, I want to pack the allocation rows produced by USEI02 into trolleys with defined weight capacities, using different packing heuristics, so that pickers can efficiently collect items without exceeding trolley limits and optimize warehouse operations.

## Acceptance Criteria
AC1: The system must allow the planner to define the weight capacity for each trolley.

AC2: There is no limit on the number of trolleys that can be used.

AC3: The system must support the following packing heuristics:
First Fit (FF): Place each item in the first available trolley where it fits, following the input order of allocation rows.
First Fit Decreasing (FFD): Sort allocation rows by weight (largest to smallest) and place each item in the first available trolley where it fits.
Best Fit Decreasing (BFD): Sort allocation rows by weight (largest to smallest) and place each item in the trolley that will result in the smallest remaining unused capacity.

AC4: If a single order line does not fit in the remaining capacity of a trolley:
The system must either split the line (allocate part in the current trolley and the remainder in the next) or defer it entirely to the next trolley, logging the action accordingly.

AC5: For each packing heuristic, the system must display:
The total number of trolleys required to dispatch the orders.
The utilization of each trolley (usedWeight/capacityWeight, e.g., 85% full).
The picking plan for each trolley, including order ID, line number, aisle, bay number, boxId, SKU, and quantity.

## From Client Clarification

#### Should the Warehouse planner use this functionality on a specific warehouse (the one he works on)?

    Packing is constrained only by trolley weight capacity.
    Do not split below one unit: if a single unit’s unitWeight exceeds the trolley’s capacity (even when empty), it’s unfit and must not be packed.

## Design

### Sequence Diagram

![USEI03 – Sequence Diagram](./svg/USEI03-SD.svg)


### Class Diagram

![USEI03 – Class Diagram](./svg/USEI03-CD.svg)
