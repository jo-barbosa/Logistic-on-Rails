/* =========================================================
Integrative Project — Logistics On Rails
sem3pi-2025-26

Component: BDDAD
User Story:
As a Planner, I want to add a building to an existing facility.

IMPORTANT MODEL CLARIFICATION (based on G313):

* LineNode represents the physical facility / location.
* Facility represents a building located at a LineNode.
* Therefore:
  → "facility exists" = LineNode exists
  → "add building"   = insert into Facility

Acceptance Criteria:

* Facility existence validated before insert
* Building information stored correctly
* Anonymous PL/SQL test block included

Tables involved:

* LineNode(NodeId)
* Facility(FacilityId, NodeId, Name, FacilityTypeId)
* FacilityType(FacilityTypeId)

Notes:

* No implicit COMMIT inside the function
* Errors handled explicitly
  ========================================================= */

ALTER SESSION SET current_schema = G313;

/* =========================================================
Function: f_add_building_to_facility

Purpose:
Adds a new building (Facility) to an existing
physical facility (LineNode).

Validations:
1) LineNode (facility) must exist
2) FacilityType must exist
3) FacilityId must be unique
4) Facility Name must be unique within the same Node
   (case-insensitive, space-normalized)

Returns:
FacilityId of the inserted building
========================================================= */
CREATE OR REPLACE FUNCTION f_add_building_to_facility (
p_facility_id      IN Facility.FacilityId%TYPE,
p_node_id          IN Facility.NodeId%TYPE,
p_name             IN Facility.Name%TYPE,
p_facility_type_id IN Facility.FacilityTypeId%TYPE
) RETURN NUMBER
AS
/* ---------- Custom error codes ---------- */
c_err_node_missing CONSTANT NUMBER := -20001;
c_err_type_missing CONSTANT NUMBER := -20002;
c_err_dup_facility CONSTANT NUMBER := -20003;
c_err_dup_name_node  CONSTANT NUMBER := -20004;

v_cnt NUMBER;

BEGIN
/* =====================================================
1) Validate existence of LineNode (facility)
===================================================== */
SELECT COUNT(*)
INTO v_cnt
FROM LineNode
WHERE NodeId = p_node_id;

IF v_cnt = 0 THEN
    RAISE_APPLICATION_ERROR(
        c_err_node_missing,
        'LineNode with NodeId ' || p_node_id || ' does not exist.'
    );
END IF;

/* =====================================================
   2) Validate existence of FacilityType
   ===================================================== */
SELECT COUNT(*)
INTO v_cnt
FROM FacilityType
WHERE FacilityTypeId = p_facility_type_id;

IF v_cnt = 0 THEN
    RAISE_APPLICATION_ERROR(
        c_err_type_missing,
        'FacilityTypeId ' || p_facility_type_id || ' does not exist.'
    );
END IF;

/* =====================================================
   3) Prevent duplicate FacilityId
   ===================================================== */
SELECT COUNT(*)
INTO v_cnt
FROM Facility
WHERE FacilityId = p_facility_id;

IF v_cnt > 0 THEN
    RAISE_APPLICATION_ERROR(
        c_err_dup_facility,
        'FacilityId ' || p_facility_id || ' already exists.'
    );
END IF;

/* =====================================================
   4) Prevent duplicate Facility Name within same Node
    (case-insensitive, space-normalized)
   ===================================================== */
SELECT COUNT(*)
INTO v_cnt
FROM Facility
WHERE NodeId = p_node_id
  AND UPPER(
              REGEXP_REPLACE(TRIM(Name), '\s+', ' ')
      ) =
      UPPER(
              REGEXP_REPLACE(TRIM(p_name), '\s+', ' ')
      );

IF v_cnt > 0 THEN
    RAISE_APPLICATION_ERROR(
        c_err_dup_name_node,
        'A Facility with name "' || p_name ||
        '" already exists for NodeId ' || p_node_id || '.'
    );
END IF;

/* =====================================================
   5) Insert building (Facility)
   ===================================================== */
INSERT INTO Facility (
    FacilityId,
    NodeId,
    Name,
    FacilityTypeId
)
VALUES (
           p_facility_id,
           p_node_id,
           p_name,
           p_facility_type_id
       );

/* =====================================================
   6) Return inserted FacilityId
   ===================================================== */
RETURN p_facility_id;


EXCEPTION
WHEN OTHERS THEN
IF SQLCODE IN (
    c_err_node_missing,
    c_err_type_missing,
    c_err_dup_facility,
    c_err_dup_name_node
) THEN
    RAISE;
ELSE
RAISE_APPLICATION_ERROR(
    -20005,
    'Unexpected error in f_add_building_to_facility: ' || SQLERRM
);
END IF;
END;
/

/* =========================================================
Anonymous PL/SQL Tests
========================================================= */

/* ---------- TEST 1: Success (facility exists) ---------- */
DECLARE
v_id NUMBER;
BEGIN
DBMS_OUTPUT.PUT_LINE('TEST 1: Successful building insertion');


v_id := f_add_building_to_facility(
    p_facility_id      => 1001,
    p_node_id          => 10,  -- MUST exist in LineNode
    p_name             => 'Main Operations Building',
    p_facility_type_id => 2
);

DBMS_OUTPUT.PUT_LINE('Inserted FacilityId = ' || v_id);


END;
/

/* ---------- TEST 2: Error (facility / LineNode does not exist) ---------- */
BEGIN
DBMS_OUTPUT.PUT_LINE('TEST 2: Facility (LineNode) does not exist');


DECLARE
v_id NUMBER;
BEGIN
    v_id := f_add_building_to_facility(
        p_facility_id      => 1002,
        p_node_id          => 9999, -- invalid NodeId
        p_name             => 'Ghost Building',
        p_facility_type_id => 2
    );
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Expected error: ' || SQLERRM);
END;


END;
/

/* ---------- TEST 3: Error (duplicate FacilityId) ---------- */
BEGIN
DBMS_OUTPUT.PUT_LINE('TEST 3: Duplicate FacilityId');

DECLARE
v_id NUMBER;
BEGIN
    v_id := f_add_building_to_facility(
        p_facility_id      => 1001, -- already used in TEST 1
        p_node_id          => 10,
        p_name             => 'Duplicate Building',
        p_facility_type_id => 2
    );
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Expected error: ' || SQLERRM);
END;


END;
/
/* ---------- TEST 4: Error (FacilityType does not exist) ---------- */
BEGIN
DBMS_OUTPUT.PUT_LINE('TEST 4: FacilityType does not exist');

DECLARE
v_id NUMBER;
BEGIN
    v_id := f_add_building_to_facility(
        p_facility_id      => 1003,
        p_node_id          => 10,   -- Node válido
        p_name             => 'Invalid Type Building',
        p_facility_type_id => 9999  -- INVALID FacilityTypeId
    );
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Expected error: ' || SQLERRM);
END;

END;
/

/* ---------- TEST 5: Duplicate Facility Name for same Node with name normalization ---------- */
BEGIN
DBMS_OUTPUT.PUT_LINE('TEST: Facility name normalization');

DECLARE
v_id NUMBER;
BEGIN
    v_id := f_add_building_to_facility(
        p_facility_id      => 1004,
        p_node_id          => 10,
        p_name             => '  MAIN   Operations   Building ',
        p_facility_type_id => 2
    );
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Expected error: ' || SQLERRM);
END;

END;
/

/* =========================================================
Cleanup (for re-running tests)
========================================================= */
BEGIN
DELETE FROM Facility
WHERE FacilityId IN (1001, 1002,1003,1004);
END;
/
COMMIT;
