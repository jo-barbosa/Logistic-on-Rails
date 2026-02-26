ALTER SESSION SET current_schema = U1232061;

-- USBD38: Add New Gauge
-- This script adds a new gauge to the Gauge table with a manually specified ID.
-- It ensures that the gauge width is unique and positive.
-- Function to add a new gauge with a specified ID
-- Assumes Gauge table has columns: GaugeId (PK), WidthMm (Unique, Positive), Name

CREATE OR REPLACE FUNCTION fnc_add_gauge(
    p_gauge_id IN Gauge.GaugeId%TYPE,
    p_width_mm IN Gauge.WidthMm%TYPE,
    p_name     IN Gauge.Name%TYPE
) RETURN NUMBER IS
BEGIN
    -- Insert the new gauge using the provided ID
    INSERT INTO Gauge (GaugeId, WidthMm, Name)
    VALUES (p_gauge_id, p_width_mm, p_name);

    -- If successful, return the ID
    RETURN p_gauge_id;

EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        -- Handle duplicate Primary Key or Duplicate Width constraint
        DBMS_OUTPUT.PUT_LINE('Error: A gauge with this ID or Width already exists.');
        RETURN NULL;

    WHEN OTHERS THEN
        -- Handle other errors (negative width check constraint)
        DBMS_OUTPUT.PUT_LINE('Unexpected Error: ' || SQLERRM);
        RETURN NULL;
END;
/
-- Test Suite for USBD38: Add New Gauge
DECLARE
    --save point for rollback


    v_result_id NUMBER;
    v_long_name VARCHAR2(300);

    -- Helper procedure to print test headers
    PROCEDURE print_header(p_test_name VARCHAR2) IS
    BEGIN
        DBMS_OUTPUT.PUT_LINE('--------------------------------------------------');
        DBMS_OUTPUT.PUT_LINE('TEST: ' || p_test_name);
    END;

BEGIN
    DBMS_OUTPUT.PUT_LINE('=== STARTING TEST SUITE FOR USBD38 ===');

    -- =================================================================
    -- TEST 1: SUCCESS SCENARIO
    -- Objective: Insert a valid gauge (e.g., 2140mm Brunel Gauge)
    -- =================================================================
    print_header('1. Insert Valid Gauge (2140mm)');

    v_result_id := fnc_add_gauge(p_gauge_id => 900, p_width_mm => 2140, p_name => 'Brunel Gauge');

    IF v_result_id IS NOT NULL THEN
        DBMS_OUTPUT.PUT_LINE('Result: [PASS] - Gauge created with ID: ' || v_result_id);
    ELSE
        DBMS_OUTPUT.PUT_LINE('Result: [FAIL] - Unexpected error.');
    END IF;

    -- =================================================================
    -- TEST 2: DUPLICATE WIDTH (UNIQUE CONSTRAINT)
    -- Objective: Try to insert 1668mm (Exists in DB)
    -- =================================================================
    print_header('2. Duplicate Width (1668mm)');

    -- Note: ID 901 is new, but width 1668 exists
    v_result_id := fnc_add_gauge(p_gauge_id => 901, p_width_mm => 1668, p_name => 'Duplicate Iberian');

    IF v_result_id IS NULL THEN
        DBMS_OUTPUT.PUT_LINE('Result: [PASS] - Correctly rejected duplicate width.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('Result: [FAIL] - Created duplicate width! ID: ' || v_result_id);
    END IF;

    -- =================================================================
    -- TEST 3: Duplicate ID (PRIMARY KEY)
    -- Objective: Try to insert ID 1  (Exists in DB)
    -- =================================================================
    print_header('3. Duplicate ID (ID=1)');

    -- Note: Width 5000 is new, but ID 1 exists
    v_result_id := fnc_add_gauge(p_gauge_id => 1, p_width_mm => 5000, p_name => 'Conflict ID');

    IF v_result_id IS NULL THEN
        DBMS_OUTPUT.PUT_LINE('Result: [PASS] - Correctly rejected duplicate ID.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('Result: [FAIL] - Created duplicate ID! ID: ' || v_result_id);
    END IF;

    -- =================================================================
    -- TEST 4: Invalid WIDTH (CHECK CONSTRAINT > 0)
    -- Objective: Try to insert 0 or negative width
    -- =================================================================
    print_header('4. Invalid Width (0 or Negative)');

    v_result_id := fnc_add_gauge(p_gauge_id => 902, p_width_mm => 0, p_name => 'Zero Gauge');

    IF v_result_id IS NULL THEN
        DBMS_OUTPUT.PUT_LINE('Result: [PASS] - Correctly rejected invalid width.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('Result: [FAIL] - Created invalid width! ID: ' || v_result_id);
    END IF;

    -- =================================================================
    -- TEST 5: NULL Name (NOT NULL CONSTRAINT)
    -- Objective: Try to insert a gauge without a name
    -- =================================================================
    print_header('5. Null Name');

    v_result_id := fnc_add_gauge(p_gauge_id => 903, p_width_mm => 3000, p_name => NULL);

    IF v_result_id IS NULL THEN
        DBMS_OUTPUT.PUT_LINE('Result: [PASS] - Correctly rejected NULL name.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('Result: [FAIL] - Created gauge with NULL name! ID: ' || v_result_id);
    END IF;

    DBMS_OUTPUT.PUT_LINE('--------------------------------------------------');
    -- =================================================================
    -- TEST 6: Null width (NOT NULL CONSTRAINT)
    -- Objective: Try to insert a gauge without a width
    -- =================================================================
    print_header('6. Null Width');
    v_result_id := fnc_add_gauge(p_gauge_id => 904, p_width_mm => NULL, p_name => 'No Width Gauge');
    IF v_result_id IS NULL THEN
        DBMS_OUTPUT.PUT_LINE('Result: [PASS] - Correctly rejected NULL width.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('Result: [FAIL] - Created gauge with NULL width! ID: ' || v_result_id);
    END IF;

    DBMS_OUTPUT.PUT_LINE('--------------------------------------------------');

    --==================================================================
    -- TEST 7: Id Null (NOT NULL CONSTRAINT)
    -- Objective: Try to insert a gauge without an ID
    --==================================================================
    print_header('7. Null ID');
    v_result_id := fnc_add_gauge(p_gauge_id => NULL, p_width_mm => 2500, p_name => 'No ID Gauge');
    IF v_result_id IS NULL THEN
        DBMS_OUTPUT.PUT_LINE('Result: [PASS] - Correctly rejected NULL ID.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('Result: [FAIL] - Created gauge with NULL ID! ID: ' || v_result_id);
    end if;
    DBMS_OUTPUT.PUT_LINE('--------------------------------------------------');
    --==================================================================
    -- TEST 8: Extremely Large Width
    -- Objective: Try to insert a gauge with an extremely large width
    --==================================================================
    print_header('8. Extremely Large Width (1,000,000mm)');
    v_result_id := fnc_add_gauge(p_gauge_id => 905, p_width_mm => 1000000, p_name => 'Mega Gauge');
    IF v_result_id
        IS NOT NULL THEN
        DBMS_OUTPUT.PUT_LINE('Result: [PASS] - Successfully created gauge with large width! ID: ' || v_result_id);
    ELSE
        DBMS_OUTPUT.PUT_LINE('Result: [FAIL] - Failed to create gauge with large width.');
    END IF;
    DBMS_OUTPUT.PUT_LINE('--------------------------------------------------');


    --==================================================================
    -- TEST 9: 1mm Width
    -- Objective: Try to insert a gauge with the minimum positive width
    --==================================================================
    print_header('9. Minimum Positive Width (1mm)');
    v_result_id := fnc_add_gauge(p_gauge_id => 906, p_width_mm => 1, p_name => 'Mini Gauge');
    IF v_result_id IS NOT NULL THEN
        DBMS_OUTPUT.PUT_LINE('Result: [PASS] - Successfully created gauge with minimum width! ID: ' || v_result_id);
    ELSE
        DBMS_OUTPUT.PUT_LINE('Result: [FAIL] - Failed to create gauge with minimum width.');
    END IF;



    DBMS_OUTPUT.PUT_LINE('--------------------------------------------------');

    --==================================================================
    -- TEST 10: All null parameters
    -- Objective: Try to insert a gauge with all null parameters
    --==================================================================
    print_header('10. All Null Parameters');
    v_result_id := fnc_add_gauge(p_gauge_id => NULL, p_width_mm => NULL, p_name => NULL);
    IF v_result_id IS NULL THEN
        DBMS_OUTPUT.PUT_LINE('Result: [PASS] - Correctly rejected all null parameters.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('Result: [FAIL] - Created gauge with all null parameters! ID: ' || v_result_id);
    END IF;
    DBMS_OUTPUT.PUT_LINE('--------------------------------------------------');


    --==================================================================
    -- TEST 11: Final test - Overflow name length
    -- Objective: Try to insert a gauge with a name exceeding the maximum length
    --==================================================================
    print_header('11. Overflow Name Length');
    v_long_name := LPAD('A', 300, 'A'); -- Assuming Name has a max length less than 300
    v_result_id := fnc_add_gauge(p_gauge_id => 907, p_width_mm => 2500, p_name => v_long_name);
    IF v_result_id IS NULL THEN
        DBMS_OUTPUT.PUT_LINE('Result: [PASS] - Correctly rejected overflow name length.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('Result: [FAIL] - Created gauge with overflow name length! ID: ' || v_result_id);
    END IF;
    DBMS_OUTPUT.PUT_LINE('--------------------------------------------------');

    -- ROLLBACK everything to keep the database clean after testing
    ROLLBACK;
    DBMS_OUTPUT.PUT_LINE('INFO: Transaction Rolled Back (Database Clean).');
END;
/