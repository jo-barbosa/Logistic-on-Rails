/* =========================================================
   Integrative Project — Logistics On Rails
   sem3pi-2025-26 — version 3.2 (Dec 2, 2025)

   Component: BDDAD — Sprint 3
   USBD37: "As a Planner, I want to register a new wagon in the database.
            All supported gauges must also be registered."

   Inputs & Context:
   - USBD31-CreateDatabase.sql (base schema & constraints)
   - USBD32-InsertData.sql (sample data)

   Notes:
   - Relationship change: multiple gauges per LocomotiveModel and WagonModel
     via intermediary tables LocomotiveModelGauge / WagonModelGauge.
   - USBD37 auto-registers model↔gauge links.
   - Transactions are controlled via a wrapper function with SAVEPOINT.
   - Atomicity: the wrapper uses a SAVEPOINT and rolls back on any error, so either everything (gauge links + wagon row) is persisted or nothing is.
   - Concurrency: duplicates are prevented by the PK on (WagonModelId, GaugeId); the “TRY” variant cleanly ignores duplicate inserts.
   - Error handling with RAISE_APPLICATION_ERROR and custom codes.
   - Two function variants are provided for model↔gauge auto-registration:
     one using SELECT+INSERT, the other using INSERT + catching DUP_VAL_ON_INDEX.
   - Default strategy: TRY (Variant B), because it’s leaner and robust against race conditions.
     How to switch: via the transactional wrapper parameter p_strategy => 'SELECT' | 'TRY'
   - Performance:
     SELECT+INSERT: +readability, −extra SELECT per gauge
     TRY‑INSERT: +fewer statements, handles racing inserts via PK, −relies on exception for "exists"
   - Test cases are provided at the end of the script.
   - No implicit COMMIT inside functions; the caller controls transaction boundaries.
   - Gauge IDs are passed as comma-separated string (e.g., '1,2,3')
   ========================================================= */


ALTER SESSION SET current_schema = G313;


/* =========================================================
   Variant A: SELECT+INSERT to auto-register model↔gauge links
   Business rules:
    - Reject duplicate WagonId (clear error)
    - Validate WagonModel/Corporation/WagonType exist
    - Validate non-empty gauge list; each GaugeId must exist
    - Insert (WagonModelId, GaugeId) only if not present
    - Insert Wagon record
   No implicit COMMIT; caller controls transaction.
   Gauges passed as comma-separated string (e.g., '1,2,3')
   ========================================================= */
CREATE OR REPLACE FUNCTION f_register_wagon (
    p_wagon_id         IN Wagon.WagonId%TYPE,
    p_wagon_model_id   IN Wagon.WagonModelId%TYPE,
    p_corporation_id   IN Wagon.CorporationId%TYPE,
    p_wagon_type_id    IN Wagon.WagonTypeId%TYPE,
    p_number           IN Wagon.Nmber%TYPE,
    p_year_in_service  IN Wagon.YearInService%TYPE,
    p_supported_gauges IN VARCHAR2
) RETURN NUMBER
AS
    c_err_dup_id      CONSTANT NUMBER := -20037;
    c_err_missing_ref CONSTANT NUMBER := -20038;
    c_err_bad_gauges  CONSTANT NUMBER := -20039;
    c_err_empty_glist CONSTANT NUMBER := -20040;
    v_cnt NUMBER;
    v_gauge_id NUMBER;
    v_gauge_str VARCHAR2(4000);
    v_pos NUMBER;
BEGIN
    -- 1) Duplicate WagonId?
    SELECT COUNT(*) INTO v_cnt FROM Wagon WHERE WagonId = p_wagon_id;
    IF v_cnt > 0 THEN
        RAISE_APPLICATION_ERROR(c_err_dup_id, 'WagonId '||p_wagon_id||' already exists.');
    END IF;

    -- 2) Validate refs
    SELECT COUNT(*) INTO v_cnt FROM WagonModel WHERE WagonModelId = p_wagon_model_id;
    IF v_cnt = 0 THEN RAISE_APPLICATION_ERROR(c_err_missing_ref, 'WagonModelId '||p_wagon_model_id||' not found.'); END IF;

    SELECT COUNT(*) INTO v_cnt FROM Corporation WHERE CorporationId = p_corporation_id;
    IF v_cnt = 0 THEN RAISE_APPLICATION_ERROR(c_err_missing_ref, 'CorporationId '||p_corporation_id||' not found.'); END IF;

    SELECT COUNT(*) INTO v_cnt FROM WagonType WHERE WagonTypeId = p_wagon_type_id;
    IF v_cnt = 0 THEN RAISE_APPLICATION_ERROR(c_err_missing_ref, 'WagonTypeId '||p_wagon_type_id||' not found.'); END IF;

    -- 3) Validate gauge list
    IF p_supported_gauges IS NULL OR TRIM(p_supported_gauges) IS NULL THEN
        RAISE_APPLICATION_ERROR(c_err_empty_glist, 'Supported gauge list is empty.');
    END IF;

    -- 4) Parse and validate gauges, then auto-register (SELECT+INSERT)
    v_gauge_str := p_supported_gauges || ',';
    WHILE LENGTH(v_gauge_str) > 0 LOOP
        v_pos := INSTR(v_gauge_str, ',');
        EXIT WHEN v_pos = 0;

        v_gauge_id := TO_NUMBER(TRIM(SUBSTR(v_gauge_str, 1, v_pos - 1)));
        v_gauge_str := SUBSTR(v_gauge_str, v_pos + 1);

        -- Validate gauge exists
        SELECT COUNT(*) INTO v_cnt FROM Gauge WHERE GaugeId = v_gauge_id;
        IF v_cnt = 0 THEN
            RAISE_APPLICATION_ERROR(c_err_bad_gauges, 'GaugeId '||v_gauge_id||' not found.');
        END IF;

        -- Auto-register if not present
        SELECT COUNT(*) INTO v_cnt
        FROM WagonGauge
        WHERE WagonModelId = p_wagon_model_id
          AND GaugeId      = v_gauge_id;
        IF v_cnt = 0 THEN
            INSERT INTO WagonGauge(WagonModelId, GaugeId)
                VALUES (p_wagon_model_id, v_gauge_id);
        END IF;
    END LOOP;

    -- 5) Insert wagon
    INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
        VALUES (p_wagon_id, p_wagon_model_id, p_corporation_id, p_wagon_type_id, p_number, p_year_in_service);

    RETURN p_wagon_id;

EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE IN (c_err_dup_id, c_err_missing_ref, c_err_bad_gauges, c_err_empty_glist) THEN RAISE;
        ELSE RAISE_APPLICATION_ERROR(-20041, 'Unexpected error: '||SQLERRM);
        END IF;
END;
/


/* =========================================================
   Variant B: try INSERT for each (Model, Gauge) and swallow DUP_VAL_ON_INDEX
   Gauges passed as comma-separated string (e.g., '1,2,3')
   ========================================================= */
CREATE OR REPLACE FUNCTION f_register_wagon2 (
    p_wagon_id         IN Wagon.WagonId%TYPE,
    p_wagon_model_id   IN Wagon.WagonModelId%TYPE,
    p_corporation_id   IN Wagon.CorporationId%TYPE,
    p_wagon_type_id    IN Wagon.WagonTypeId%TYPE,
    p_number           IN Wagon.Nmber%TYPE,
    p_year_in_service  IN Wagon.YearInService%TYPE,
    p_supported_gauges IN VARCHAR2
) RETURN NUMBER
AS
    c_err_dup_id      CONSTANT NUMBER := -20037;
    c_err_missing_ref CONSTANT NUMBER := -20038;
    c_err_bad_gauges  CONSTANT NUMBER := -20039;
    c_err_empty_glist CONSTANT NUMBER := -20040;
    v_cnt NUMBER;
    v_gauge_id NUMBER;
    v_gauge_str VARCHAR2(4000);
    v_pos NUMBER;
BEGIN
    -- Duplicate WagonId?
    SELECT COUNT(*) INTO v_cnt FROM Wagon WHERE WagonId = p_wagon_id;
    IF v_cnt > 0 THEN
        RAISE_APPLICATION_ERROR(c_err_dup_id, 'WagonId '||p_wagon_id||' already exists.');
    END IF;

    -- Validate refs
    SELECT COUNT(*) INTO v_cnt FROM WagonModel WHERE WagonModelId = p_wagon_model_id;
    IF v_cnt = 0 THEN RAISE_APPLICATION_ERROR(c_err_missing_ref, 'WagonModelId '||p_wagon_model_id||' not found.'); END IF;

    SELECT COUNT(*) INTO v_cnt FROM Corporation WHERE CorporationId = p_corporation_id;
    IF v_cnt = 0 THEN RAISE_APPLICATION_ERROR(c_err_missing_ref, 'CorporationId '||p_corporation_id||' not found.'); END IF;

    SELECT COUNT(*) INTO v_cnt FROM WagonType WHERE WagonTypeId = p_wagon_type_id;
    IF v_cnt = 0 THEN RAISE_APPLICATION_ERROR(c_err_missing_ref, 'WagonTypeId '||p_wagon_type_id||' not found.'); END IF;

    -- Gauges list
    IF p_supported_gauges IS NULL OR TRIM(p_supported_gauges) IS NULL THEN
        RAISE_APPLICATION_ERROR(c_err_empty_glist, 'Supported gauge list is empty.');
    END IF;

    -- Parse, validate gauges & try to insert mapping
    v_gauge_str := p_supported_gauges || ',';
    WHILE LENGTH(v_gauge_str) > 0 LOOP
        v_pos := INSTR(v_gauge_str, ',');
        EXIT WHEN v_pos = 0;

        v_gauge_id := TO_NUMBER(TRIM(SUBSTR(v_gauge_str, 1, v_pos - 1)));
        v_gauge_str := SUBSTR(v_gauge_str, v_pos + 1);

        -- Validate gauge exists
        SELECT COUNT(*) INTO v_cnt FROM Gauge WHERE GaugeId = v_gauge_id;
        IF v_cnt = 0 THEN
            RAISE_APPLICATION_ERROR(c_err_bad_gauges, 'GaugeId '||v_gauge_id||' not found.');
        END IF;

        -- Try to insert mapping
        BEGIN
            INSERT INTO WagonGauge (WagonModelId, GaugeId)
                VALUES (p_wagon_model_id, v_gauge_id);
        EXCEPTION
            WHEN DUP_VAL_ON_INDEX THEN NULL; -- already registered, OK
        END;
    END LOOP;

    -- Insert wagon
    INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
        VALUES (p_wagon_id, p_wagon_model_id, p_corporation_id, p_wagon_type_id, p_number, p_year_in_service);

    RETURN p_wagon_id;
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE IN (c_err_dup_id, c_err_missing_ref, c_err_bad_gauges, c_err_empty_glist) THEN RAISE;
        ELSE RAISE_APPLICATION_ERROR(-20041, 'Unexpected error: '||SQLERRM);
        END IF;
END;
/


/* =========================================================
   Transactional wrapper
   Controls transaction boundaries.
   Params:
     p_strategy: 'SELECT' => uses Variant A (SELECT+INSERT)
                 'TRY'    => uses Variant B (INSERT + catch DUP) [default]
     p_commit  : 'Y'/'YES'/'TRUE' to COMMIT inside; 'N'/'NO'/'FALSE' to leave it to the caller
   Returns: The registered WagonId
   ========================================================= */
CREATE OR REPLACE FUNCTION f_register_wagon_tx (
    p_wagon_id         IN Wagon.WagonId%TYPE,
    p_wagon_model_id   IN Wagon.WagonModelId%TYPE,
    p_corporation_id   IN Wagon.CorporationId%TYPE,
    p_wagon_type_id    IN Wagon.WagonTypeId%TYPE,
    p_number           IN Wagon.Nmber%TYPE,
    p_year_in_service  IN Wagon.YearInService%TYPE,
    p_supported_gauges IN VARCHAR2,
    p_strategy         IN VARCHAR2 DEFAULT 'TRY',
    p_commit           IN VARCHAR2 DEFAULT 'Y'
) RETURN NUMBER
AS
    v_wagon_id NUMBER;
BEGIN
    SAVEPOINT usbd37_start;

    IF UPPER(p_strategy) = 'SELECT' THEN
        v_wagon_id := f_register_wagon(
                p_wagon_id, p_wagon_model_id, p_corporation_id,
                p_wagon_type_id, p_number, p_year_in_service, p_supported_gauges);
    ELSE
        v_wagon_id := f_register_wagon2(
                p_wagon_id, p_wagon_model_id, p_corporation_id,
                p_wagon_type_id, p_number, p_year_in_service, p_supported_gauges);
    END IF;

    IF UPPER(p_commit) IN ('Y', 'YES', 'TRUE') THEN
        COMMIT;
    END IF;

    RETURN v_wagon_id;

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK TO usbd37_start;
        RAISE;
END;
/


/* =========================================================
   Tests
   ========================================================= */

/* ---------- 1. Success + COMMIT w/ 3 gauges (default strategy TRY) ---------- */
DECLARE
    v_id NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 1: Success + COMMIT');
    v_id := f_register_wagon_tx(
            p_wagon_id         => 9501,
            p_wagon_model_id   => 1212,
            p_corporation_id   => 2,
            p_wagon_type_id    => 5,
            p_number           => '333 0 051', -- >= 9 chars per CHECK
            p_year_in_service  => 2016,
            p_supported_gauges => '1,2,3',
            p_strategy         => 'TRY',
            p_commit           => 'Y'
    );
    DBMS_OUTPUT.PUT_LINE('Committed wagonId='||v_id);
END;
/
-- Quick verification (TEST 1): show the inserted wagon and its registered gauges
-- Purpose:
--   - Verify that the wagon was inserted correctly (Wagon table)
--   - Verify that the WagonModel↔Gauge links were auto-registered (WagonGauge)
-- Query explanation:
--   - Start from Wagon (alias w)
--   - Join to WagonModel (wm) to access the model's WagonModelId
--   - Join to WagonGauge (wg) to get the GaugeId(s) registered for that model
--   - Join to Gauge (g) to obtain human-friendly gauge names
-- Columns returned:
--   WagonId    => primary key of the wagon
--   Nmber      => the wagon number/identifier string
--   GaugeId    => numeric id of the gauge registered for the wagon's model
--   GaugeName  => descriptive name of the gauge
SELECT w.WagonId, w.Nmber, wg.GaugeId, g.Name AS GaugeName
    FROM Wagon w
    JOIN WagonModel wm ON w.WagonModelId = wm.WagonModelId -- ensure wagon's model matches
    JOIN WagonGauge wg ON wm.WagonModelId = wg.WagonModelId -- find gauges for that model
    JOIN Gauge g ON wg.GaugeId = g.GaugeId -- get gauge names
    WHERE w.WagonId = 9501; -- restrict to the test wagon


/* ---------- 2. Failure → ROLLBACK TO SAVEPOINT (duplicate Nmber from dataset: '356 3 077') ---------- */
DECLARE
    v_id NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 2: Failure → ROLLBACK TO SAVEPOINT (duplicate Nmber from dataset');
    v_id := f_register_wagon_tx(
            p_wagon_id         => 9502,
            p_wagon_model_id   => 1212,
            p_corporation_id   => 2,
            p_wagon_type_id    => 5,
            p_number           => '356 3 077', -- already in USBD22
            p_year_in_service  => 2017,
            p_supported_gauges => '1,3',
            p_strategy         => 'SELECT',
            p_commit           => 'Y'
    );
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('As expected, failed & rolled back: '||SQLERRM);
END;
/
SELECT COUNT(*) AS cnt FROM Wagon WHERE WagonId = 9502;  -- expect 0



/* ---------- 3. Deferred decision (no commit inside; caller commits) ---------- */
DECLARE
    v_id NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 3: Deferred decision');
    v_id := f_register_wagon_tx(
            p_wagon_id         => 9503,
            p_wagon_model_id   => 1212,
            p_corporation_id   => 2,
            p_wagon_type_id    => 5,
            p_number           => '333 0 052',
            p_year_in_service  => 2018,
            p_supported_gauges => '1',
            p_strategy         => 'TRY',
            p_commit           => 'N'
    );
    DBMS_OUTPUT.PUT_LINE('Registered wagonId='||v_id||' without commit.');
    COMMIT;
END;
/


/* ---------- 4. Negative: Empty gauge list ---------- */
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 4: Empty gauge list');
    DECLARE
        v_id NUMBER;
    BEGIN
        v_id := f_register_wagon_tx(
                p_wagon_id         => 9504,
                p_wagon_model_id   => 1212,
                p_corporation_id   => 2,
                p_wagon_type_id    => 5,
                p_number           => '333 0 064',
                p_year_in_service  => 2023,
                p_supported_gauges => '', -- empty
                p_strategy         => 'TRY',
                p_commit           => 'Y'
        );
    EXCEPTION
        WHEN OTHERS THEN
            DBMS_OUTPUT.PUT_LINE('Expected error: '||SQLERRM);
    END;
END;
/

/* ---------- 5. Negative: Invalid gauge ID ---------- */
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 5: Invalid gauge ID');
    DECLARE
        v_id NUMBER;
    BEGIN
        v_id := f_register_wagon_tx(
                p_wagon_id         => 9505,
                p_wagon_model_id   => 1212,
                p_corporation_id   => 2,
                p_wagon_type_id    => 5,
                p_number           => '333 0 065',
                p_year_in_service  => 2024,
                p_supported_gauges => '999', -- does not exist
                p_strategy         => 'SELECT',
                p_commit           => 'Y'
        );
    EXCEPTION
        WHEN OTHERS THEN
            DBMS_OUTPUT.PUT_LINE('Expected error: '||SQLERRM);
    END;
END;
/

/* ---------- 6. Negative: Invalid WagonModelId ---------- */
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 6: Invalid WagonModelId');
    DECLARE
        v_id NUMBER;
    BEGIN
        v_id := f_register_wagon_tx(
                p_wagon_id         => 9506,
                p_wagon_model_id   => 9999, -- invalid
                p_corporation_id   => 2,
                p_wagon_type_id    => 5,
                p_number           => '333 0 066',
                p_year_in_service  => 2025,
                p_supported_gauges => '1',
                p_strategy         => 'TRY',
                p_commit           => 'Y'
        );
    EXCEPTION
        WHEN OTHERS THEN
            DBMS_OUTPUT.PUT_LINE('Expected error: '||SQLERRM);
    END;
END;
/

/* ---------- 7. Transaction rollback on Nmber duplicate ---------- */
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 7: Nmber duplicate triggers rollback');
    DECLARE
        v_id NUMBER;
    BEGIN
        v_id := f_register_wagon_tx(
                p_wagon_id         => 9507,
                p_wagon_model_id   => 1212,
                p_corporation_id   => 2,
                p_wagon_type_id    => 5,
                p_number           => '356 3 077', -- already exists in USBD22
                p_year_in_service  => 2026,
                p_supported_gauges => '1,3',
                p_strategy         => 'TRY',
                p_commit           => 'Y'
        );
    EXCEPTION
        WHEN OTHERS THEN
            DBMS_OUTPUT.PUT_LINE('Expected rollback: '||SQLERRM);
            -- Verify no partial insert
            DECLARE v_cnt NUMBER;
            BEGIN
                SELECT COUNT(*) INTO v_cnt FROM Wagon WHERE WagonId = 9507;
                DBMS_OUTPUT.PUT_LINE('Wagon count after rollback='||v_cnt);
            END;
    END;
END;
/

/* ---------- 8. Deferred commit ---------- */
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 8: Deferred commit');
    DECLARE
        v_id NUMBER;
    BEGIN
        v_id := f_register_wagon_tx(
                p_wagon_id         => 9508,
                p_wagon_model_id   => 1212,
                p_corporation_id   => 2,
                p_wagon_type_id    => 5,
                p_number           => '333 0 067',
                p_year_in_service  => 2027,
                p_supported_gauges => '1',
                p_strategy         => 'TRY',
                p_commit           => 'N'
        );
        DBMS_OUTPUT.PUT_LINE('Inserted wagonId='||v_id||' (not committed yet)');
        COMMIT; -- finalize
    END;
END;
/


/* =========================================================
   Cleanup after tests

   Purpose:
     Remove test data to restore database to pre-test state.
     Ensures tests can be re-run without conflicts.

   Actions:
     - Delete test wagons (IDs 9501, 9502, 9503, 9508)
     - Remove test gauge registrations for WagonModelId 1212
     - Note: 9502, 9504-9507 should not exist (failed tests)
========================================================= */
BEGIN
    -- Clean up successfully inserted test wagons
    DELETE FROM Wagon WHERE WagonId IN (9501, 9502, 9503, 9508);
    -- Clean up any gauge mappings created during tests
    DELETE FROM WagonGauge WHERE WagonModelId = 1212 AND GaugeId IN (2,3);
END;
/
-- Finalize cleanup
COMMIT;
