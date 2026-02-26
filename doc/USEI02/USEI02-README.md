# USEI02 — Order Eligibility and Allocation
## Description
As a warehouse planner,
I want the system to examine current inventory and allocate quantities from boxes in FEFO (First-Expired-First-Out) order when I receive open orders,
so that I can determine which order lines can be fulfilled and generate a detailed allocation plan for dispatch.

## Acceptance Criteria
AC1: Orders must be processed in the following order: priority (ascending), dueDate (ascending), orderId (ascending).

AC2: Within each order, lines are processed by lineNo (ascending, as per input order).

AC3: For each order line:
The system must walk through the SKU’s boxes in FEFO/FIFO order.
For each visited bay, allocate the minimum of the remaining required quantity and the available quantity in the box.
Reduce the remaining required quantity accordingly and continue until the order line is satisfied or no more boxes are available.
Box quantities must never go below zero during planning.

AC4: The system must support two allocation modes:
Strict: A line is marked ELIGIBLE only if the entire requested quantity is allocated; otherwise, it is marked UNDISPATCHABLE and no allocations are kept for that line.
Partial: If some but not all of the requested quantity is allocated, the line is marked PARTIAL and the allocated portion is kept; if nothing is allocated, mark as UNDISPATCHABLE.

AC5: The output must include:
A list of order line statuses (ELIGIBLE, PARTIAL, UNDISPATCHABLE) with orderId, lineNo, SKU, requestedQty, allocatedQty, and status.
A list of allocation rows (one per allocation fragment) with orderId, lineNo, SKU, qty, boxId, aisle, and bay.

## From Client Clarification

#### Should the Warehouse planner use this functionality on a specific warehouse (the one he works on)?

    The warehouse planner should allocate the orders based on the inventory he has available at his warehouse.

#### Can the Warehouse planner specify which allocation mode he will use for each Order? or is the mode chosen for all the Orders?

    The mode is chosen for each order.

## Design

### Sequence Diagram

![USEI02 – Sequence Diagram](./USEI02-SD.svg)


### Class Diagram

![USEI02 – Class Diagram](./USEI02-CD.svg)
