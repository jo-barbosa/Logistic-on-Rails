ALTER SESSION SET current_schema = G313;

/*
 * USBD40 - FUNCTION (Register Freight)
 * Registers a new freight service and allocates wagons.
 *
 * ERROR CODES DOCUMENTATION:
 * ----------------------------------------------------------------------------------------
 * Code      | Message
 * ----------------------------------------------------------------------------------------
 * -20040    | Error: Origin Node does not exist.
 * -20041    | Error: Destination Node does not exist.
 * -20042    | Error: Wagon Type does not exist.
 * -20043    | Error: Insufficient wagons. Need X, found only Y.
 * -20044    | Error: The provided Freight ID is already in use.
 * ----------------------------------------------------------------------------------------
 */
CREATE OR REPLACE FUNCTION register_freight(
    p_origin_node_id IN NUMBER,
    p_dest_node_id   IN NUMBER,
    p_start_date     IN DATE,
    p_end_date       IN DATE,
    p_wagon_type_id  IN NUMBER,
    p_quantity       IN NUMBER,
    p_freight_id     IN NUMBER DEFAULT NULL -- ID: Optional parameter
) RETURN NUMBER IS
    v_new_freight_id  NUMBER;
    v_FreightWagon_id NUMBER;
    v_check           NUMBER;
    v_wagon_id        NUMBER;

    -- CURSOR: Find valid wagons one by one
    CURSOR c_available_wagons IS
        SELECT nw.WagonId
        FROM NodeWagon nw
                 JOIN Wagon w ON nw.WagonId = w.WagonId
        WHERE nw.NodeId = p_origin_node_id
          -- Currently parked at the origin node
          AND nw.EndDate IS NULL
          AND w.WagonTypeId = p_wagon_type_id
          -- Not allocated to a freight yet (Active Freight check)
          AND NOT EXISTS (
            SELECT 1
            FROM FreightWagon fw
                     JOIN Freight f ON fw.FreightId = f.FreightId
            WHERE fw.WagonId = w.WagonId
              AND f.EndDate IS NULL
        );

BEGIN
    -- 1. Validate Origin Node
    SELECT COUNT(*) INTO v_check FROM LineNode WHERE NodeId = p_origin_node_id;
    IF v_check = 0 THEN RAISE_APPLICATION_ERROR(-20040, 'Error: Origin Node does not exist.'); END IF;

    -- 2. Validate Destination Node
    SELECT COUNT(*) INTO v_check FROM LineNode WHERE NodeId = p_dest_node_id;
    IF v_check = 0 THEN RAISE_APPLICATION_ERROR(-20041, 'Error: Destination Node does not exist.'); END IF;

    -- 3. Validate Wagon Type
    SELECT COUNT(*) INTO v_check FROM WagonType WHERE WagonTypeId = p_wagon_type_id;
    IF v_check = 0 THEN RAISE_APPLICATION_ERROR(-20042, 'Error: Wagon Type does not exist.'); END IF;

    -- 4. ID Handling
    IF p_freight_id IS NOT NULL THEN
        -- Case A: User provided a specific ID and checked it's uniqueness
        SELECT COUNT(*) INTO v_check FROM Freight WHERE FreightId = p_freight_id;
        IF v_check > 0 THEN RAISE_APPLICATION_ERROR(-20044, 'Error: The provided Freight ID is already in use.'); END IF;
        v_new_freight_id := p_freight_id;
    ELSE
        -- Case B: Auto-generate ID (MAX + 1)
        SELECT NVL(MAX(FreightId), 0) + 1 INTO v_new_freight_id FROM Freight;
    END IF;

    -- 5. Insert Freight Header
    INSERT INTO Freight (FreightId, NodeA, NodeB, StartDate, EndDate)
    VALUES (v_new_freight_id, p_origin_node_id, p_dest_node_id, p_start_date, p_end_date);

    -- 6. RESOURCE ALLOCATION (loop over available wagons)
    OPEN c_available_wagons;

    -- Initialize the counter for FreightWagonId
    SELECT NVL(MAX(FreightWagonId), 0) INTO v_FreightWagon_id FROM FreightWagon;

    FOR i IN 1 .. p_quantity LOOP
            -- Fetch one wagon
            FETCH c_available_wagons INTO v_wagon_id;

            -- CHECK: if we ran out of wagons, raise an error
            IF c_available_wagons%NOTFOUND THEN
                CLOSE c_available_wagons;
                RAISE_APPLICATION_ERROR(-20043, 'Error: Insufficient wagons. Need ' || p_quantity || ', found only ' || (i-1));
            END IF;

            -- Generate next FreightWagonId manually
            v_FreightWagon_id := v_FreightWagon_id + 1;

            -- Insert FreightWagon Link
            INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate, EndDate)
            VALUES (v_FreightWagon_id, v_new_freight_id, v_wagon_id, p_start_date, NULL);

        END LOOP;

    CLOSE c_available_wagons;

    -- 7. Commit Transaction
    COMMIT;
    RETURN v_new_freight_id;

EXCEPTION
    WHEN OTHERS THEN
        IF c_available_wagons%ISOPEN THEN CLOSE c_available_wagons; END IF;
        ROLLBACK;
        RAISE;
END;
/

/*
 * ANONYMOUS BLOCK FOR TESTING USBD40
 * ----------------------------------------------------------------------------------
 * TEST:
 * 1. Auto ID: Creates freight with generated ID + verifies child rows.
 * 2. Manual ID: Creates freight with specific ID.
 * 3. Attempts to use a Duplicate ID (Expected Fail).
 * 4. Attempts to book more wagons than available (Expected Fail).
 * ----------------------------------------------------------------------------------
 */
DECLARE
    v_auto_id       NUMBER;
    v_manual_id     NUMBER;
    v_test_origin   NUMBER;
    v_test_dest     NUMBER;
    v_test_type     NUMBER;
    v_dummy_id      NUMBER;
    v_check_count   NUMBER;
    v_qty_needed    NUMBER := 1;
    v_found_setup   BOOLEAN := FALSE;
    c_test_date     CONSTANT DATE := TO_DATE('2025-12-14', 'YYYY-MM-DD');
    c_manual_test_id CONSTANT NUMBER := 888888;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- STARTING USBD40 TESTS ---');

    -- Setup (Find existing resources)
    BEGIN
        SELECT nw.NodeId, w.WagonTypeId
        INTO v_test_origin, v_test_type
        FROM NodeWagon nw
                 JOIN Wagon w ON nw.WagonId = w.WagonId
        WHERE nw.EndDate IS NULL
        GROUP BY nw.NodeId, w.WagonTypeId
        HAVING COUNT(*) >= v_qty_needed
            FETCH FIRST 1 ROWS ONLY;

        SELECT NodeId INTO v_test_dest FROM LineNode WHERE NodeId != v_test_origin FETCH FIRST 1 ROWS ONLY;
        v_found_setup := TRUE;
        DBMS_OUTPUT.PUT_LINE('Setup: Found resources at Node ' || v_test_origin || ' (Type ' || v_test_type || ').');
    EXCEPTION WHEN NO_DATA_FOUND THEN
        DBMS_OUTPUT.PUT_LINE('WARNING: No wagons found in NodeWagon. Cannot run SUCCESS tests.');
    END;

    IF v_found_setup THEN
        -- TEST 1: Auto ID
        BEGIN
            v_auto_id := register_freight(v_test_origin, v_test_dest, c_test_date, c_test_date + 2, v_test_type, v_qty_needed);

            -- Verify if FreightWagon rows were actually created
            SELECT COUNT(*) INTO v_check_count FROM FreightWagon WHERE FreightId = v_auto_id;

            IF v_check_count = v_qty_needed THEN
                DBMS_OUTPUT.PUT_LINE('Test 1 (Auto ID): PASS. ID: ' || v_auto_id || '. Wagons reserved: ' || v_check_count);
            ELSE
                DBMS_OUTPUT.PUT_LINE('Test 1 (Auto ID): FAIL. Created ID ' || v_auto_id || ' but FreightWagon is empty!');
            END IF;

        EXCEPTION WHEN OTHERS THEN DBMS_OUTPUT.PUT_LINE('Test 1 Failed: ' || SQLERRM); END;

        -- TEST 2: Manual ID
        BEGIN
            v_manual_id := register_freight(v_test_origin, v_test_dest, c_test_date, c_test_date + 2, v_test_type, v_qty_needed, c_manual_test_id);
            DBMS_OUTPUT.PUT_LINE('Test 2 (Manual ID): PASS. Used ID: ' || v_manual_id);
        EXCEPTION WHEN OTHERS THEN DBMS_OUTPUT.PUT_LINE('Test 2 Failed: ' || SQLERRM); END;

        -- TEST 3: Duplicate Manual ID
        BEGIN
            v_dummy_id := register_freight(v_test_origin, v_test_dest, c_test_date, c_test_date + 2, v_test_type, v_qty_needed, c_manual_test_id);
            DBMS_OUTPUT.PUT_LINE('Test 3: FAILED - System accepted duplicate ID!');
        EXCEPTION WHEN OTHERS THEN
            IF SQLCODE = -20044 THEN DBMS_OUTPUT.PUT_LINE('Test 3: PASS (Rejected duplicate correctly).');
            ELSE DBMS_OUTPUT.PUT_LINE('Test 3: FAIL (Wrong error: ' || SQLERRM || ')'); END IF;
        END;
    END IF;

    -- TEST 4: Insufficient Resources
    BEGIN
        v_dummy_id := register_freight(NVL(v_test_origin, 1), NVL(v_test_dest, 2), c_test_date, c_test_date+1, NVL(v_test_type, 1), 99999);
        DBMS_OUTPUT.PUT_LINE('Test 4: FAILED - Allowed impossible quantity!');
    EXCEPTION WHEN OTHERS THEN
        IF SQLCODE = -20043 THEN DBMS_OUTPUT.PUT_LINE('Test 4: PASS (Insufficient stock rejected).');
        ELSE DBMS_OUTPUT.PUT_LINE('Test 4: FAIL (Wrong error: ' || SQLERRM || ')'); END IF;
    END;

    -- CLEANUP
    IF v_auto_id IS NOT NULL THEN
        DELETE FROM FreightWagon WHERE FreightId = v_auto_id;
        DELETE FROM Freight WHERE FreightId = v_auto_id;
    END IF;

    DELETE FROM FreightWagon WHERE FreightId = c_manual_test_id;
    DELETE FROM Freight WHERE FreightId = c_manual_test_id;

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('--- END OF TESTS ---');
END;
/