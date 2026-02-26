# Railway System — Database Setup (USBD31)

**Scope:** Logical model update and physical instantiation of the Oracle schema required for **Sprint 3 (v3.2+)**.
**Related User Stories (US):** USBD31 (this README), USBD32 (data load), USBD33 (implemented trigger).

---

## 1) Repository map

```
doc/
  ├─ model/
  │   ├─ CD.svg
  │   └─ ERD.svg
  └─  USBD21/
     └─ RelationalModel.vpp
sqlscripts/ 
  ├─ USBD03-CreateDatabase.sql
  ├─ USBD03-DropTables.sql
  ├─ USBD04-ImportData.sql
  ├─ USBD05-ListSegments.sql
  ├─ USBD10-ListWagons.sql
  ├─ USBD16-MinLengthDoubleTrackSegments.sql
  ├─ USBD21-CreateDatabase.sql     
  ├─ USBD21-DropTables.sql          
  ├─ USBD22-InsertData.sql          
  ├─ USBD23-ListSegmentsRoute.sql          
  ├─ USBD24-ListEndpointsRoute.sql          
  ├─ USBD26-WagonsNotUsed.sql          
  ├─ USBD28-ListMultiGaugeLoco.sql          
  ├─ USBD31-CreateDatabase.sql                      
  ├─ USBD31-DropTables.sql                     
  ├─ USBD32-InsertData.sql                      
  ├─ USBD33-USBD33-TrainLengthEnforcement.sql 
  ├─ USBD34-AssociateFreightWithATrain.sql  
  ├─ USBD35-RegisterFacility.sql  
  ├─ USBD36-AddBuilding.sql  
  ├─ USBD37-RegisterWagon.sql                      
  ├─ USBD38-AddNewGauge.sql                      
  ├─ USBD39-AssociateLocomotiveWithATrain.sql                      
  ├─ USBD40-RegisterFreight.sql                      
  ├─ USBD41-RemoveFreightTrain.sql                      
  ├─ USBD42-RegisterTrainMovement.sql                     
  ├─ USBD43-AddNewElectricLocomotive.sql                     
  ├─ USBD44-AddSegmentToExistingLine.sql                     
  ├─ USBD22-ETLData.py
  ├─ USBD32-ETLData.py
  └─ README.md                   
```

---

## 2) Prerequisites

- **Oracle**: Oracle DB (XE/ATP/Local) with a user for this project  
  - User: `RAILWAY_APP` (example)  
  - Tablespace/quota sufficient for seed data (USBD32)  
- **Client**: SQL*Plus / SQLcl / Oracle LiveSQL (for demo)  
- **Permissions**: Create/alter table, sequence, view, trigger, type, and grant

---

## 3) Quick start (local Oracle)

> Adjust credentials and `ORA_TNS` as needed. For LiveSQL, paste each script’s content in the order below.

This sequence executes a full Sprint 3 deployment, including DDL, Data, and PL/SQL functions.

```bash
# 1) Environment (example)
export ORA_USER=RAILWAY_APP
export ORA_PWD=********
export ORA_TNS=localhost/XEPDB1

# 2) Full Sprint 2 Schema Deployment (DDL & Data)
# 2.1) Drop Existing Objects (Idempotent Cleanup)
sqlplus $ORA_USER/$ORA_PWD@$ORA_TNS @sqlscripts/USBD31-DropTables.sql

# 2.2) Create Tables, Constraints, Indexes, etc.
sqlplus $ORA_USER/$ORA_PWD@$ORA_TNS @sqlscripts/USBD31-CreateDatabase.sql

# 2.3) Load Data (USBD32)
sqlplus $ORA_USER/$ORA_PWD@$ORA_TNS @sqlscripts/USBD32-InsertData.sql

# 3) Deploy Business Logic (USBD33)
sqlplus $ORA_USER/$ORA_PWD@$ORA_TNS @sqlscripts/USBD33.sql


```

---

## 4) What changed in the logical model
## (Sprint 2)

### Facility / FacilityType
- Added support for **facility classification** and **operational flags**.
- Each `Facility` is now linked to a `FacilityType` (e.g. *Warehouse*, *Grain Silo*).
- This enables queries such as:
    - “facilities with silos but no warehouses”.

### Train
- New entity introduced to represent **complete train compositions**.
- Each `Train` aggregates multiple **locomotives** and **wagons** through linking tables.

### Train–Locomotive / Train–Freight
- Many-to-many relationships implemented:
    - `TrainLocomotive`
    - `TrainFreight`
- These tables record which locomotives and wagons are assigned to each train at a given time.
- Enables:
    - Composition tracking
    - Historical queries

### Route / RouteSegment
- Introduced to describe **planned routes** and their **ordered path segments**.
- `Route` defines the overall journey.
- `RouteSegment` links each route to the underlying network (`LineSegment`), preserving:
    - Sequence
    - Direction
    - Stops (planning-oriented flags).

## (Sprint 3)

### Multi-Gauge Support
- Added support for multiple gauges for traction and freight assets.
- Implementation of `Many-to-Many (M:N)` relationships:
    - `WagonGauge:` Links Wagons to one or more Gauges they can operate on.
    - `LocomotiveGauge:` Links Locomotives to one or more Gauges they can operate on.

### Actual Route Tracking
- New entities introduced to record the actual route taken, enabling auditing and comparison against the planned route.
- `RealRoute`: Defines the actual journey, linked to the `Schedule`.
- `RealRouteSegment`: Links the `RealRoute` to the underlying network (`RailLine`), recording the sequence and actual time/events.
- **Purpose:** Enables queries to compare the planned route (`Route/RouteSegment` from Sprint 2) with the actual path.

### Train Entity Update
- Addition of the attribute `maxLength` (Maximum Allowed Length) to the Train entity.
- **Purpose:** To support operational validation where the total composition length must be $\leq$ maxLength.

### ERD
- Full ERD available at: `model/ERD_S3.svg`  
  (exported from Visual Paradigm / PlantUML).


---

### 5) Sprint 2 Logical & Physical Entities (Full Schema) 🚂

The following tables comprise the full Sprint 3 physical schema, including core entities, scheduling, and cargo management:

### **5.1 Logical → Physical Mapping**

| Logical Entity (Concept)       | Physical Table (Exact Name) | Description                                               |
|--------------------------------|-----------------------------|-----------------------------------------------------------|
| Endpoint / Node                | `LINENODE`                  | Stations, stops, or line nodes.                           |
| Rail Line                      | `RAILLINE`                  | A railway line.                                           |
| Line Segment                   | `LINESEGMENT`               | A specific physical segment of a rail line.               |
| Facility Type                  | `FACILITYTYPE`              | Type/category of a Facility.                              |
| Train                          | `TRAIN`                     | The running train, composed of freights and locomotives.  |
| Train Schedule                 | `SCHEDULE`                  | Planned times and operational events for trains.          |
| Freight / Cargo                | `FREIGHT`                   | A unit of transported cargo/goods.                        |
| Train–Locomotive Link          | `TRAINLOCOMOTIVE`           | M:N link between TRAIN and LOCOMOTIVE.                    |
| Train–Freight Link             | `TRAINFREIGHT`              | M:N link between TRAIN and FREIGHT.                       |
| Route Segments                 | `ROUTESEGMENT`              | Ordered sequence of RAILLINEs in a ROUTE.                 |
| Planned Train                  | `TRAIN`                     | Instance of a train following a ROUTE.                    |
| **NEW:** Wagon-Gauge Link      | `WAGONGAUGE`                | M:N link between WAGON and GAUGE.                         |
| **NEW:** Locomotive-Gauge Link | `LOCOMOTIVEGAUGE`           | M:N link between LOCOMOTIVE and GAUGE.                    |
| **NEW:** Actual Route          | `REALROUTE`                 | The route the train actually took, linked to the SCHEDULE. |
| **NEW:** Actual Route Segments | `REALROUTESEGMENT`          | Ordered sequence of RAILLINEs used in the actual route. |

---

## 5.2 Object creation order & rationale

1. **Tables**  
   Core entities:  
   `LINENODE`, `RAILLINE`, `LINESEGMENT`, `FACILITY`, `LOCOMOTIVE`, `WAGON`,  
   `OPERATOR`, `ROUTE`, `PLANNEDTRAIN`, `SCHEDULE`, `FREIGHT`, **`GAUGE`, `WAGONGAUGE`, `LOCOMOTIVEGAUGE`, `REALROUTE`, `REALROUTESEGMENT`**, …


2. **Constraints & Indexes**
    - Primary, Foreign and Unique Keys

3. **Grants / Synonyms**
    - To expose functions/cursors to the application schema
    - This step is necessary only if the application connects as a user **different from the schema owner (`G313`)**.

---
## 6) Query Function Implementation (USBDs) 
### Sprint 2 (USBD23–USBD30)

All business logic is implemented as **Direct Functions** returning `SYS_REFCURSOR`, without the use of Packages.

| USBD   | Function Name (File)                                   | Parameters                           | Description                                           |
|--------|----------------------------------------------------------|----------------------------------------|-------------------------------------------------------|
| USBD23 | `get_route_segments`<br>*(USBD23-ListSegmentsRoute.sql)* | `p_route_id IN NUMBER`                 | Lists all segments for a given route.                 |
| USBD24 | `get_route_endpoints`<br>*(USBD24-ListEndpointsRoute.sql)* | `p_route_id IN NUMBER`                 | Lists the pass-through endpoints of a route.          |
| USBD26 | `get_unused_wagons`<br>*(USBD26-WagonsNotUsed.sql)*       | `p_start_date`, `p_end_date`           | Wagons not used within the specified period.          |
| USBD28 | `get_multi_gauge_locos`<br>*(USBD28-ListMultiGaugeLoco.sql)* | `p_operator_id IN NUMBER`              | Locomotives that support multiple gauges.             |
| USBD30 | `get_stations_with_grain_silos_not_warehouse`<br>*(USDB30-FacilitiesWithGrainSilosNotWarehouse.sql)* | *(None)*                               | Stations with grain silos but no warehouses.          |


### Sprint 3 (USBD33–USBD45)

All Sprint 3 business logic is implemented as **Direct PL/SQL Functions**, each returning a `SYS_REFCURSOR`, without packages, and each including a full anonymous block for testing.

This section summarizes the purpose, processing logic, constraints, and expected outputs of all Sprint 3 user stories.

---


### USBD33 — Train Length Constraint Enforcement

This user story enforces that a train can **never exceed its configured maximum length** (`Train.MaxLength`).  
The rule is implemented using **two helper functions** and **two BEFORE triggers** that validate train capacity on every composition change.

---

### Functions Involved

| Function | Parameters | Description |
|---------|------------|-------------|
| `train_current_length_m` *(USBD33-TrainLengthConstraint.sql)* | `p_train_id IN NUMBER` | Returns the current total active wagon length (in meters) already assigned to a train. |
| `freight_length_m` *(USBD33-TrainLengthConstraint.sql)* | `p_freight_id IN NUMBER` | Returns the total active wagon length for a given freight (in meters). |

---

### Triggers Involved

| Trigger | Table | Purpose |
|--------|--------|---------|
| `trainfreight_len_guard` | `TrainFreight` | Prevents attaching a freight to a train if total wagon length would exceed `MaxLength`. Raises **-20071**. |
| `freightwagon_len_guard` | `FreightWagon` | Prevents adding a wagon to a freight already attached to a train if doing so exceeds capacity. Raises **-20072**. |

---

### Logic Summary

- Wagon lengths come from `WagonModel.LengthMM` (millimeters → converted to meters).
- Only **active** assignments are counted (`EndDate IS NULL`).
- The system computes:
    - Current total wagon length already on the train
    - Additional length contributed by the freight or wagon being added
- If:

```
current_length + incoming_length > Train.MaxLength
```

the trigger immediately aborts the operation with an error.

- The validation runs automatically:
    - When attaching a freight to a train
    - When reactivating a freight assignment
    - When adding or reactivating a wagon inside a freight already on a train

---

### Error Codes

| Code | Meaning |
|------|---------|
| **-20071** | Attaching a freight would exceed the train’s maximum capacity |
| **-20072** | Adding a wagon to a freight already on a train would exceed capacity |

---

### Outcome

USBD33 guarantees that **any operation** that could modify train composition is automatically validated, preventing over-capacity states and ensuring consistent, safe data integrity.

---

## USBD34–USBD45 — Sprint 3 Action Functions
| USBD       | Type       | Name                          | File                                  | Parameters                                                                                                                                                                                       | Description                                                                                               |
| ---------- | ---------- | ----------------------------- | ------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | --------------------------------------------------------------------------------------------------------- |
| **USBD34** | Function   | `associate_freight_with_train` | `USBD34-AssociateFreightWithATrain.sql` | `p_freight_id`, `p_train_id`, `p_start_date`                                                                                                                                                     | Associates a freight with a train by opening a temporal TrainFreight interval.                            |
| **USBD35** | Function   | `register_facility`           | `USBD35-RegisterFacility.sql`         | `p_node_id`, `p_name`, `p_type_id`, `p_facility_id` *(OUT)*                                                                                                                                      | Registers a new facility at a given node.                                                                 |
| **USBD36** | Function   | `f_add_building_to_facility`  | `USBD36-AddBuilding.sql`              | `p_facility_id`, `p_node_id`, `p_name`, `p_facility_type_id`                                                                                                                                     | Adds a building to an existing facility.                                                                  |
| **USBD37** | Function   | `f_register_wagon`            | `USBD37-RegisterWagon.sql`            | `p_wagon_id`, `p_length_m`, `p_weight_t`, `p_type_id`, `p_number`, `p_year_in_service`, `p_supported_gauges`                                                                                     | Registers a wagon and its supported gauges.                                                               |
| **USBD38** | Function   | `fnc_add_gauge`               | `USBD38-AddNewGauge.sql`              | `p_gauge_id`, `p_width_mm`, `p_name`                                                                                                                                                             | Creates a new gauge entry.                                                                                |
| **USBD39** | Function   | `associate_locomotive_with_train` | `USBD39-AssociateLocomotiveWithATrain.sql` | `p_locomotive_id`, `p_train_id`, `p_start_date`                                                                                                                                                  | Assigns a locomotive to a train with gauge compatibility validation.                                      |
| **USBD40** | Function   | `register_freight`            | `USBD40-RegisterFreight.sql`          | `p_origin_node_id`, `p_destination_node_id`, `p_start_date`, `p_end_date`, `p_wagon_type_id`, `p_quantity`, `p_freight_id` *(OUT)*                                                               | Registers a freight and allocates free wagons from the origin facility.                                   |
| **USBD41** | Function | `remove_freight_from_train`   | `USBD41-RemoveFreightTrain.sql`       | `p_train_id`, `p_freight_id`, `p_node_id`, `p_event_date`                                                                                                                                      | Removes a freight from a train by closing temporal associations and returns the resulting NodeWagon state.|
| **USBD42** | Function   | `register_train_movement`     | `USBD42-RegisterTrainMovement.sql`    | `p_schedule_id`, `p_line_id`, `p_direction`, `p_tsa`, `p_tsb`, `p_stop_at_nodb`, `p_departure_time`, `p_next_line_id`                                                                            | Registers train movements and returns the updated RealRouteSegment ledger.                                |
| **USBD43** | Function   | `fn_CreateLocomotiveModel`    | `USBD43-AddNewElectricLocomotive.sql` | `p_ModelId`, `p_BogieTypeId`, `p_MakeId`, `p_ModelName`, `p_PowerKw`, `p_MaxSpeed`, `p_LengthM`, `p_WidthM`, `p_HeightM`, `p_WeightT`, `p_NumberOfBogies`, `p_OperationalSpeedKmH`, `p_TractionKN` | Registers a new electric locomotive model.                                                                |
| **USBD44** | Function   | `add_segment_to_existing_line` | `USBD44-AddSegmentToExistingLine.sql` | `p_line_id`, `p_seqno`, `p_is_electrified`, `p_length_m`, `p_max_weight_kgm`, `p_speed_limit_kmh`, `p_has_siding`, `p_siding_start`, `p_siding_extent`                                           | Adds a new segment to an existing rail line.                                                              |
| **USBD45** | Function   | `register_rail_line`          | `USBD45-RegisterLine.sql`             | `p_node_a`, `p_node_b`, `p_is_electrified`, `p_length_m`, `p_max_weight`, `p_speed_limit`                                                                                                        | Registers a new rail line between two nodes.                                                              |

---

## General Processing Rules

### 1. Input Validation
- Check referenced IDs exist.
- Validate gauge compatibility.
- Validate track, line, freight, or facility constraints.
- Validate timestamps for USBD42.

### 2. Business Rule Execution
- Perform INSERT/UPDATE/DELETE operations.
- Maintain integrity in WAGON_GAUGE, LOCOMOTIVE_GAUGE, TRAIN_COMPOSITION, REALROUTE, REALROUTESEGMENT.

### 3. Trigger Enforcement
- Any composition change calls `validate_train_length`.
- Invalid states are rejected automatically.

### 4. SYS_REFCURSOR Output
Each function returns:
- A result set describing affected records.
- Confirmation of applied operations.
- Updated entity state.

### 5. Anonymous Block Testing
Each script includes:
- A success scenario.
- An error scenario.
- Cursor output inspection.

### 6. Deterministic Behaviour
- No `SYSDATE` inside functions.
- All timestamps passed explicitly.

---

## 7) Naming and Code Conventions
````
- **Tables:**  
  Use *CamelCase* or *PascalCase* in singular form  
  *Examples:* `Train`, `Corporation`.

- **Columns:**  
  Use *camelCase*  
  *Examples:* `trainId`, `startDate`.

- **Primary Keys (PK):**  
  Follow the pattern: `<TABLE>NameId`  
  *Example:* `trainId`, `lineSegmentId`.

- **Foreign Keys (FK):**  
  No specific prefix required.

- **Functions:**  
  Use `snake_case` format  
  *Example:* `get_function_description`.

- **Packages:**  
  Business logic is implemented through **Direct Functions** only (no package prefix).

````

## 9) Sign-off Checklist

### Sprint 2
- [x] Logical model updated with new Sprint 3 entities.
- [x] Final DDL (`USBD21-CreateDatabase.sql`) created and functional.
- [x] `USBD23`, `USBD24`, `USBD26`, `USBD28`, `USBD30` functions created as Direct Functions.
- [x] Data load script (`USBD22-InsertData.sql`) created and tested.

### Sprint 3
#### **Model**
- [x] ERD updated with Multi-Gauge, RealRoute, maxLength
- [x] Logical → physical mapping updated
- [x] CD_S3.svg & ERD_S3.svg generated

#### **DDL & Data**
- [x] USBD31 CreateDatabase.sql working
- [x] USBD32 InsertData.sql populated with multi-gauge & real routes

### **Functions**
- [x] USBD33–USBD45 implemented as standalone functions
- [x] All functions return `SYS_REFCURSOR`
- [x] Each function has an anonymous block
- [x] No `SYSDATE` used

### **Git Rules**
- [x] All commits reference issues
- [x] Only the assigned author commits their USBD34–45
- [x] No duplicated US within team


_Last updated: 2025-01-03_
