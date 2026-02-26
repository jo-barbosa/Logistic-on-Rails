/* USBD35 - Register Facility
 * DESCRIPTION: Function to register a new facility in the system.
 *
 * BUSINESS RULES:
 * 1. Name Validation:
 * - Input "  Facility   A  " must be stored as "Facility A".
 * - Leading/trailing spaces removed, internal multiple spaces reduced to one.
 *
 * 2. Case Insensitive Duplicates:
 * - Comparison ignores case (e.g., "port" == "Port").
 *
 * 3. ID Generation if user does not provide one:
 * - If p_facility_id is NULL: Generate automatically (MAX + 1).
 * - If p_facility_id is PROVIDED: Validate uniqueness and use it.
 *
 * ERROR CODES DOCUMENTATION:
 * ----------------------------------------------------------------------------------------
 * Code      | Message
 * ----------------------------------------------------------------------------------------
 * -20001    | Error: The specified Node (Station) does not exist.
 * -20002    | Error: The specified Facility Type does not exist.
 * -20003    | Error: A facility with this name already exists at this location.
 * -20004    | Error: Facility name cannot be empty or contain only spaces.
 * -20005    | Error: The provided Facility ID is already in use.
 * -20099    | Error: Database is empty. Cannot run tests without USBD32 data.
 * ----------------------------------------------------------------------------------------
 */

ALTER SESSION SET current_schema = G313;

CREATE OR REPLACE FUNCTION register_facility(
    p_node_id     IN NUMBER,
    p_name        IN VARCHAR2,
    p_type_id     IN NUMBER,
    p_facility_id IN NUMBER DEFAULT NULL
) RETURN NUMBER IS
    v_new_id      Facility.FacilityId%TYPE;
    v_name_clean  Facility.Name%TYPE;
    v_check       NUMBER;
BEGIN
    -- 1. Reduce Multiple Spaces to One
    v_name_clean := TRIM(REGEXP_REPLACE(p_name, '\s+', ' '));

    -- Validation: Name cannot be empty
    IF v_name_clean IS NULL OR LENGTH(v_name_clean) = 0 THEN
        RAISE_APPLICATION_ERROR(-20004, 'Error: Facility name cannot be empty or contain only spaces.');
    END IF;

    -- 2. Validate Node Existence
    SELECT COUNT(*) INTO v_check FROM LineNode WHERE NodeId = p_node_id;
    IF v_check = 0 THEN
        RAISE_APPLICATION_ERROR(-20001, 'Error: The specified Node (Station) does not exist.');
    END IF;

    -- 3. Validate Type Existence
    SELECT COUNT(*) INTO v_check FROM FacilityType WHERE FacilityTypeId = p_type_id;
    IF v_check = 0 THEN
        RAISE_APPLICATION_ERROR(-20002, 'Error: The specified Facility Type does not exist.');
    END IF;

    -- 4. Validate case insensitive duplicates
    SELECT COUNT(*) INTO v_check
    FROM Facility
    WHERE NodeId = p_node_id
      AND UPPER(TRIM(REGEXP_REPLACE(Name, '\s+', ' '))) = UPPER(v_name_clean);

    IF v_check > 0 THEN
        RAISE_APPLICATION_ERROR(-20003, 'Error: A facility with this name already exists at this location.');
    END IF;

    -- 5. ID Handling
    IF p_facility_id IS NOT NULL THEN
        -- Case A: User provided a specific ID and checked it's uniqueness
        SELECT COUNT(*) INTO v_check FROM Facility WHERE FacilityId = p_facility_id;

        IF v_check > 0 THEN
            RAISE_APPLICATION_ERROR(-20005, 'Error: The provided Facility ID is already in use.');
        END IF;

        v_new_id := p_facility_id;
    ELSE
        -- Case B: Auto-generate ID (MAX + 1)
        SELECT NVL(MAX(FacilityId), 0) + 1 INTO v_new_id FROM Facility;
    END IF;

    -- 6. Insert Facility
    INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (v_new_id, p_node_id, v_name_clean, p_type_id);

    -- 7. Commit Transaction
    COMMIT;

    RETURN v_new_id;

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        RAISE;
END;
/


/* ANONYMOUS BLOCK FOR TESTING (USBD35) */
DECLARE
    v_auto_id     NUMBER;
    v_manual_id   NUMBER;
    v_valid_node  NUMBER;
    v_valid_type  NUMBER;
    v_stored_name VARCHAR2(255);
    v_test_id     NUMBER;

    -- Manual Test ID
    c_manual_test_id CONSTANT NUMBER := 999999;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- STARTING TESTS ---');

    -- Data Fetch: (existing dataset USBD32)
    BEGIN
        SELECT MIN(NodeId) INTO v_valid_node FROM LineNode;
        SELECT MIN(FacilityTypeId) INTO v_valid_type FROM FacilityType;

        IF v_valid_node IS NULL OR v_valid_type IS NULL THEN
            RAISE_APPLICATION_ERROR(-20099, 'Error: Database is empty. Cannot run tests without USBD32 data.');
        END IF;

        DBMS_OUTPUT.PUT_LINE('Setup: Using NodeId=' || v_valid_node || ' and TypeId=' || v_valid_type || ' for testing.');
    END;

    -- TEST 1: Happy Path (Auto ID) & Name cleanup (spaces)
    -- Input: "  Test   Facility   A   "
    -- Expected: Insert Success AND Name stored as "Test Facility A"
    BEGIN
        v_auto_id := register_facility(v_valid_node, '  Test   Facility   A   ', v_valid_type);

        -- Verification: Fetch what was stored
        SELECT Name INTO v_stored_name FROM Facility WHERE FacilityId = v_auto_id;

        DBMS_OUTPUT.PUT_LINE('Test 1 (Reduced Spaces):');
        DBMS_OUTPUT.PUT_LINE('   -> Input: "  Test   Facility   A   "');
        DBMS_OUTPUT.PUT_LINE('   -> Stored: "' || v_stored_name || '"');

        IF v_stored_name = 'Test Facility A' THEN
            DBMS_OUTPUT.PUT_LINE('   -> RESULT: PASS (Name cleaned correctly)');
        ELSE
            DBMS_OUTPUT.PUT_LINE('   -> RESULT: FAIL (Name not cleaned: "' || v_stored_name || '")');
        END IF;

    EXCEPTION WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Test 1 Failed: ' || SQLERRM);
    END;

    -- TEST 2: Duplicate Check
    -- Input: "test facility a" (lowercase, single spaces)
    -- Context: "Test Facility A" already exists from Test 1.
    -- Expected: Error -20003
    BEGIN
        v_test_id := register_facility(v_valid_node, 'test facility a', v_valid_type);
        DBMS_OUTPUT.PUT_LINE('Test 2 (Duplicate): FAILED - System accepted a duplicate!');
    EXCEPTION WHEN OTHERS THEN
        IF SQLCODE = -20003 THEN
            DBMS_OUTPUT.PUT_LINE('Test 2 (Duplicate): PASS (System rejected duplicate correctly)');
        ELSE
            DBMS_OUTPUT.PUT_LINE('Test 2 (Duplicate): FAIL (Wrong error code: ' || SQLERRM || ')');
        END IF;
    END;

    -- TEST 3: Happy Path (Manual ID)
    -- Input: ID = 999999
    -- Expected: Success
    BEGIN
        v_manual_id := register_facility(v_valid_node, 'Manual ID Fac', v_valid_type, c_manual_test_id);
        DBMS_OUTPUT.PUT_LINE('Test 3 (Manual ID): PASS. Created with ID: ' || v_manual_id);
    EXCEPTION WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Test 3 (Manual ID): FAIL. Error: ' || SQLERRM);
    END;

    -- TEST 4: Manual ID Duplicate
    -- Input: ID = 999999
    -- Expected: Error -20005
    BEGIN
        v_test_id := register_facility(v_valid_node, 'Duplicate ID Test', v_valid_type, c_manual_test_id);
        DBMS_OUTPUT.PUT_LINE('Test 4 (Dup ID): FAILED - System accepted duplicate ID!');
    EXCEPTION WHEN OTHERS THEN
        IF SQLCODE = -20005 THEN
            DBMS_OUTPUT.PUT_LINE('Test 4 (Dup ID): PASS (System rejected duplicate ID correctly)');
        ELSE
            DBMS_OUTPUT.PUT_LINE('Test 4 (Dup ID): FAIL (Wrong error code: ' || SQLERRM || ')');
        END IF;
    END;

    -- CLEANUP: Delete Test Data
    IF v_auto_id IS NOT NULL THEN
        DELETE FROM Facility WHERE FacilityId = v_auto_id;
    END IF;

    DELETE FROM Facility WHERE FacilityId = c_manual_test_id;

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('--- Cleanup: Test data removed. ---');
    DBMS_OUTPUT.PUT_LINE('--- END OF TESTS ---');
END;
/