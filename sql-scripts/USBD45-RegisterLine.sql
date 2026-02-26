ALTER SESSION SET current_schema = G313;

/*---------------------------------------------------------------------
  Artifact: USBD45 - FUNCTION (Register Rail Line with 1st Segment)

  Description:
    Registers a new Rail Line AND its mandatory first segment.

  Error Codes Documentation:
  ---------------------------------------------------------------------
  Code      | Message
  ---------------------------------------------------------------------
  -20050    | Error: RailLine Name cannot be empty or whitespace only.
  -20051    | Error: A RailLine with this name already exists.
  -20052    | Error: The provided Line ID is already in use.
  -20053..56| Error: Foreign Keys (Nodes, Corp, Gauge) do not exist.
  -20060    | Error: Track Type does not exist.
  -20061    | Error: Segment parameters invalid (Length, Speed, etc <= 0).
  -20062    | Error: IsElectrified must be 0 (No) or 1 (Yes).
  -20063    | Error: The provided LineSegment ID is already in use.
  ---------------------------------------------------------------------*/
CREATE OR REPLACE FUNCTION register_rail_line(
    -- Line Parameters
    p_node_a_id      IN NUMBER,
    p_node_b_id      IN NUMBER,
    p_corp_id        IN NUMBER,
    p_gauge_id       IN NUMBER,
    p_line_name      IN VARCHAR2,
    p_line_id        IN NUMBER DEFAULT NULL,
    -- 1st Segment Parameters
    p_line_segment_id IN NUMBER DEFAULT NULL,
    p_track_type_id  IN NUMBER,
    p_is_electrified IN NUMBER,
    p_length_m       IN NUMBER,
    p_max_weight     IN NUMBER,
    p_speed_limit    IN NUMBER DEFAULT 180
) RETURN NUMBER IS
    v_new_line_id    NUMBER;
    v_new_seg_id     NUMBER;
    v_check          NUMBER;
    v_clean_name     VARCHAR2(255);
BEGIN
    -- 1: VALIDATE LINE INPUTS
    -- 1.1 Name Validation (Business Rule: No empty names)
    v_clean_name := TRIM(p_line_name);
    IF v_clean_name IS NULL OR LENGTH(v_clean_name) = 0 THEN
        RAISE_APPLICATION_ERROR(-20050, 'Error: RailLine Name cannot be empty or whitespace only.');
    END IF;

    -- 1.2 Check Duplicates (Case Insensitive)
    SELECT COUNT(*) INTO v_check FROM RailLine WHERE UPPER(Name) = UPPER(v_clean_name);
    IF v_check > 0 THEN RAISE_APPLICATION_ERROR(-20051, 'Error: A RailLine with this name already exists.'); END IF;

    -- 1.3 Validate FKs
    SELECT COUNT(*) INTO v_check FROM LineNode WHERE NodeId = p_node_a_id;
    IF v_check = 0 THEN RAISE_APPLICATION_ERROR(-20053, 'Error: Start Node (A) does not exist.'); END IF;

    SELECT COUNT(*) INTO v_check FROM LineNode WHERE NodeId = p_node_b_id;
    IF v_check = 0 THEN RAISE_APPLICATION_ERROR(-20054, 'Error: End Node (B) does not exist.'); END IF;

    SELECT COUNT(*) INTO v_check FROM Corporation WHERE CorporationId = p_corp_id;
    IF v_check = 0 THEN RAISE_APPLICATION_ERROR(-20055, 'Error: Corporation does not exist.'); END IF;

    SELECT COUNT(*) INTO v_check FROM Gauge WHERE GaugeId = p_gauge_id;
    IF v_check = 0 THEN RAISE_APPLICATION_ERROR(-20056, 'Error: Gauge does not exist.'); END IF;

    -- 2: VALIDATE SEGMENT INPUTS

    SELECT COUNT(*) INTO v_check FROM TrackType WHERE TrackTypeId = p_track_type_id;
    IF v_check = 0 THEN RAISE_APPLICATION_ERROR(-20060, 'Error: Track Type does not exist.'); END IF;

    IF p_length_m <= 0 OR p_max_weight <= 0 THEN
        RAISE_APPLICATION_ERROR(-20061, 'Error: Segment Length and Weight must be positive.');
    END IF;

    IF p_is_electrified NOT IN (0, 1) THEN
        RAISE_APPLICATION_ERROR(-20062, 'Error: IsElectrified must be 0 (No) or 1 (Yes).');
    END IF;

    -- 3: EXECUTION (ATOMIC)

    -- 3.1. Create Line Header ID
    IF p_line_id IS NOT NULL THEN
        SELECT COUNT(*) INTO v_check FROM RailLine WHERE LineId = p_line_id;
        IF v_check > 0 THEN RAISE_APPLICATION_ERROR(-20052, 'Error: The provided Line ID is already in use.'); END IF;
        v_new_line_id := p_line_id;
    ELSE
        SELECT NVL(MAX(LineId), 0) + 1 INTO v_new_line_id FROM RailLine;
    END IF;

    -- 3.2. Insert Line
    INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, GaugeId, Name)
    VALUES (v_new_line_id, p_node_a_id, p_node_b_id, p_corp_id, p_gauge_id, v_clean_name);

    -- 3.3. Segment ID Handling
    IF p_line_segment_id IS NOT NULL THEN
        SELECT COUNT(*) INTO v_check FROM LineSegment WHERE LineSegmentId = p_line_segment_id;
        IF v_check > 0 THEN RAISE_APPLICATION_ERROR(-20063, 'Error: The provided LineSegment ID is already in use.'); END IF;
        v_new_seg_id := p_line_segment_id;
    ELSE
        SELECT NVL(MAX(LineSegmentId), 0) + 1 INTO v_new_seg_id FROM LineSegment;
    END IF;

    -- 3.4. Insert First Segment
    INSERT INTO LineSegment (
        LineSegmentId, LineId, TrackTypeId, IsElectrified,
        LengthM, MaxWeightKgM, SpeedLimitKmH, SeqNo
    ) VALUES (
                 v_new_seg_id, v_new_line_id, p_track_type_id, p_is_electrified,
                 p_length_m, p_max_weight, p_speed_limit, 1
             );

    -- 4. Commit
    COMMIT;
    RETURN v_new_line_id;

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        RAISE;
END;
/

/*---------------------------------------------------------------------
  Artifact: ANONYMOUS BLOCK FOR TESTING USBD45

  Tests:
    1. Auto ID: Creates a valid RailLine with generated ID.
    2. Manual ID: Creates a valid RailLine with a specific ID.
    3. Duplicate Segment ID: Attempts to use an existing Segment ID (Expected Fail).
    4. Invalid Boolean: Attempts to use invalid 'is_electrified' value (Expected Fail).
    5. Invalid Name: Attempts to create a Line with empty/whitespace name (Expected Fail).
    6. Cleanup: Removes test data to leave the database state clean.
  ---------------------------------------------------------------------*/
DECLARE
    v_auto_id     NUMBER;
    v_manual_id   NUMBER;
    v_dummy_id    NUMBER;

    -- Variables for FK discovery
    v_node_a      NUMBER;
    v_node_b      NUMBER;
    v_corp_id     NUMBER;
    v_gauge_id    NUMBER;
    v_track_type  NUMBER;
    v_setup_ok    BOOLEAN := FALSE;

    -- Manual Test IDs
    c_manual_line_id CONSTANT NUMBER := 88888;
    c_manual_seg_id  CONSTANT NUMBER := 77777;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- STARTING USBD45 TESTS ---');

    -- 0. SETUP
    BEGIN
        SELECT NodeId INTO v_node_a FROM LineNode FETCH FIRST 1 ROWS ONLY;
        SELECT NodeId INTO v_node_b FROM LineNode WHERE NodeId != v_node_a FETCH FIRST 1 ROWS ONLY;
        SELECT CorporationId INTO v_corp_id FROM Corporation FETCH FIRST 1 ROWS ONLY;
        SELECT GaugeId INTO v_gauge_id FROM Gauge FETCH FIRST 1 ROWS ONLY;
        SELECT TrackTypeId INTO v_track_type FROM TrackType FETCH FIRST 1 ROWS ONLY;

        v_setup_ok := TRUE;
        DBMS_OUTPUT.PUT_LINE('Setup: FKs found. Ready.');
    EXCEPTION WHEN NO_DATA_FOUND THEN
        DBMS_OUTPUT.PUT_LINE('WARNING: Missing base data.');
    END;

    IF v_setup_ok THEN
        -- TEST 1: Auto IDs
        BEGIN
            v_auto_id := register_rail_line(
                    v_node_a, v_node_b, v_corp_id, v_gauge_id, 'Linha Auto Teste', NULL,
                    NULL, v_track_type, 1, 5000, 20, 120
                         );
            DBMS_OUTPUT.PUT_LINE('Test 1 (Auto): PASS. Line ID: ' || v_auto_id);
        EXCEPTION WHEN OTHERS THEN DBMS_OUTPUT.PUT_LINE('Test 1 Failed: ' || SQLERRM); END;

        -- TEST 2: Happy Path (MANUAL Line ID + MANUAL Segment ID)
        BEGIN
            v_manual_id := register_rail_line(
                    v_node_a, v_node_b, v_corp_id, v_gauge_id, 'Linha Manual Teste',
                    c_manual_line_id, -- Manual Line ID
                    c_manual_seg_id, v_track_type, 0, 3000, 25, 100
                           );

            -- Verify if Segment exists with correct ID
            DECLARE v_count NUMBER;
            BEGIN
                SELECT COUNT(*) INTO v_count FROM LineSegment WHERE LineSegmentId = c_manual_seg_id AND LineId = c_manual_line_id;
                IF v_count = 1 THEN
                    DBMS_OUTPUT.PUT_LINE('Test 2 (Manual): PASS. Line ID: ' || c_manual_line_id || ', Seg ID: ' || c_manual_seg_id);
                ELSE
                    DBMS_OUTPUT.PUT_LINE('Test 2 (Manual): FAIL. Segment not found with ID ' || c_manual_seg_id);
                END IF;
            END;
        EXCEPTION WHEN OTHERS THEN DBMS_OUTPUT.PUT_LINE('Test 2 Failed: ' || SQLERRM); END;

        -- TEST 3: Duplicate Segment ID
        BEGIN
            v_dummy_id := register_rail_line(
                    v_node_a, v_node_b, v_corp_id, v_gauge_id, 'Linha Dup Seg', NULL,
                    c_manual_seg_id, v_track_type, 1, 1000, 20, 100
                          );
            DBMS_OUTPUT.PUT_LINE('Test 3: FAILED - Accepted duplicate Segment ID!');
        EXCEPTION WHEN OTHERS THEN
            IF SQLCODE = -20063 THEN DBMS_OUTPUT.PUT_LINE('Test 3: PASS (Rejected duplicate Segment ID).');
            ELSE DBMS_OUTPUT.PUT_LINE('Test 3: FAIL (Wrong error: ' || SQLERRM || ')'); END IF;
        END;

        -- TEST 4: Invalid Electrified Value
        BEGIN
            v_dummy_id := register_rail_line(
                    v_node_a, v_node_b, v_corp_id, v_gauge_id, 'Linha Bad Bool', NULL,
                    NULL, v_track_type, 5, 1000, 20, 100
                          );
            DBMS_OUTPUT.PUT_LINE('Test 4: FAILED - Accepted invalid electrified bool value!');
        EXCEPTION WHEN OTHERS THEN
            IF SQLCODE = -20062 THEN DBMS_OUTPUT.PUT_LINE('Test 4: PASS (Caught invalid bool).');
            ELSE DBMS_OUTPUT.PUT_LINE('Test 4: FAIL (Wrong error: ' || SQLERRM || ')'); END IF;
        END;

        -- TEST 5: Invalid Name (Empty or Whitespace)
        BEGIN
            v_dummy_id := register_rail_line(
                    v_node_a, v_node_b, v_corp_id, v_gauge_id, '   ', NULL,
                    NULL, v_track_type, 1, 1000, 20, 100
                          );
            DBMS_OUTPUT.PUT_LINE('Test 5: FAILED - Accepted empty name!');
        EXCEPTION WHEN OTHERS THEN
            IF SQLCODE = -20050 THEN DBMS_OUTPUT.PUT_LINE('Test 5: PASS (Rejected empty/whitespace name).');
            ELSE DBMS_OUTPUT.PUT_LINE('Test 5: FAIL (Wrong error: ' || SQLERRM || ')'); END IF;
        END;
    END IF;

    -- CLEANUP
    IF v_auto_id IS NOT NULL THEN
        DELETE FROM LineSegment WHERE LineId = v_auto_id;
        DELETE FROM RailLine WHERE LineId = v_auto_id;
    END IF;

    DELETE FROM LineSegment WHERE LineId = c_manual_line_id;
    DELETE FROM RailLine WHERE LineId = c_manual_line_id;

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('--- END OF TESTS ---');
END;
/