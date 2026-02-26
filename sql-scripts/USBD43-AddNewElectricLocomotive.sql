/*
 * USBD43: As a Planner, I want to add a new Electric locomotive model.
 *
 * Description:
 * This function creates a new record in the LocomotiveModel table.
 *
 * Returns:
 * - 1: Success.
 * - -1: Integrity Error (Manufacturer/Make does not exist).
 * - -2: Integrity Error (Bogie Type does not exist).
 * - 0: Error (Duplicate ID or Unique Constraint violation).
 */

ALTER SESSION SET current_schema = U1232061;

CREATE OR REPLACE FUNCTION fn_CreateLocomotiveModel(
    p_ModelId             IN NUMBER,
    p_BogieTypeId         IN NUMBER,
    p_MakeId              IN NUMBER,
    p_ModelName           IN VARCHAR2,
    p_PowerKw             IN NUMBER,
    p_MaxSpeed            IN NUMBER,
    p_LengthM             IN NUMBER,
    p_WidthM              IN NUMBER,
    p_HeightM             IN NUMBER,
    p_WeightT             IN NUMBER,
    p_NumberOfBogies      IN NUMBER,
    p_OperationalSpeedKmH IN NUMBER,
    p_TractionKN          IN NUMBER
) RETURN NUMBER IS
    v_CheckMake  NUMBER;
    v_CheckBogie NUMBER;
BEGIN
    -- 1. Pre-validation: Check if Manufacturer (Make) exists
    SELECT COUNT(*) INTO v_CheckMake FROM Make WHERE MakeId = p_MakeId;
    IF v_CheckMake = 0 THEN
        DBMS_OUTPUT.PUT_LINE('Error: Manufacturer with ID ' || p_MakeId || ' does not exist.');
        RETURN -1;
    END IF;

    -- 2. Pre-validation: Check if Bogie Type exists
    SELECT COUNT(*) INTO v_CheckBogie FROM BogieType WHERE BogieTypeId = p_BogieTypeId;
    IF v_CheckBogie = 0 THEN
        DBMS_OUTPUT.PUT_LINE('Error: Bogie Type with ID ' || p_BogieTypeId || ' does not exist.');
        RETURN -2;
    END IF;

    -- 3. Insert the New Model
    INSERT INTO LocomotiveModel (
        ModelId,
        BogieTypeId,
        MakeId,
        ModelName,
        PowerKw,
        MaxSpeed,
        LengthM,
        WidthM,
        HeightM,
        WeightT,
        NumberOfBogies,
        OperationalSpeedKmH,
        TractionKN
    ) VALUES (
                 p_ModelId,
                 p_BogieTypeId,
                 p_MakeId,
                 p_ModelName,
                 p_PowerKw,
                 p_MaxSpeed,
                 p_LengthM,
                 p_WidthM,
                 p_HeightM,
                 p_WeightT,
                 p_NumberOfBogies,
                 p_OperationalSpeedKmH,
                 p_TractionKN
             );

    -- 4. Success Feedback
    DBMS_OUTPUT.PUT_LINE('Success: Model "' || p_ModelName || '" created with ID ' || p_ModelId || '.');
    RETURN 1;

EXCEPTION
    -- Error Handling: Primary Key or Unique Constraint violation
    WHEN DUP_VAL_ON_INDEX THEN
        DBMS_OUTPUT.PUT_LINE('Error: A model with ID ' || p_ModelId || ' or the same unique technical specs already exists.');
        RETURN 0;

    -- Generic Error Handling
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Unexpected Error in USBD43: ' || SQLERRM);
        RETURN NULL;
END;
/
/*
 * EXPANDED UNIT TESTS FOR fn_CreateLocomotiveModel
 *
 * Approach:
 * - Each test case calls the function directly.
 * - Explicit coverage for every NOT NULL constraint.
 * - Explicit coverage for every CHECK (>0) constraint.
 * - Tests for Foreign Keys and Uniqueness.
 */

DECLARE
    -- Variable to store function result
    v_Result NUMBER;

    -- Valid IDs for setup (Assumes existence of MakeId=1 and BogieTypeId=1)
    c_ValidMakeId  CONSTANT NUMBER := 1;
    c_ValidBogieId CONSTANT NUMBER := 1;

BEGIN
    SAVEPOINT BeforeTests;
    DBMS_OUTPUT.PUT_LINE('=======================================================');
    DBMS_OUTPUT.PUT_LINE('STARTING EXTENSIVE UNIT TESTS FOR LOCOMOTIVE MODEL');
    DBMS_OUTPUT.PUT_LINE('=======================================================');

    -- ========================================================================
    -- GROUP 1: INTEGRITY & BASIC FUNCTIONALITY
    -- ========================================================================

    -- Test 1.1: Invalid MakeId (Foreign Key Check)
    DBMS_OUTPUT.PUT_LINE('Test 1.1: Invalid MakeId (-999)');
    v_Result := fn_CreateLocomotiveModel(
            401, c_ValidBogieId, -999, 'TestLoco1', 5000, 200, 20, 3, 4, 80, 2, 180, 300
                );
    IF v_Result = -1 THEN
        DBMS_OUTPUT.PUT_LINE('Result: PASSED');
    ELSE
        DBMS_OUTPUT.PUT_LINE('Result: FAILED (Expected -1, Got ' || NVL(TO_CHAR(v_Result),'NULL') || ')');
    END IF;
    DBMS_OUTPUT.PUT_LINE('-------------------------------------------------------');

    -- Test 1.2: Invalid BogieTypeId (Foreign Key Check)
    DBMS_OUTPUT.PUT_LINE('Test 1.2: Invalid BogieTypeId (-999)');
    v_Result := fn_CreateLocomotiveModel(
            402, -999, c_ValidMakeId, 'TestLoco2', 5000, 200, 20, 3, 4, 80, 2, 180, 300
                );
    IF v_Result = -2 THEN
        DBMS_OUTPUT.PUT_LINE('Result: PASSED');
    ELSE
        DBMS_OUTPUT.PUT_LINE('Result: FAILED (Expected -2, Got ' || NVL(TO_CHAR(v_Result),'NULL') || ')');
    END IF;
    DBMS_OUTPUT.PUT_LINE('-------------------------------------------------------');

    -- Test 1.3: Success Case (Baseline for duplicates)
    DBMS_OUTPUT.PUT_LINE('Test 1.3: Insert Valid Record');
    v_Result := fn_CreateLocomotiveModel(
            403, c_ValidBogieId, c_ValidMakeId, 'UniqueModelX', 5000, 200, 20, 3, 4, 80, 2, 180, 300
                );
    IF v_Result = 1 THEN
        DBMS_OUTPUT.PUT_LINE('Result: PASSED');
    ELSE
        DBMS_OUTPUT.PUT_LINE('Result: FAILED (Expected 1, Got ' || NVL(TO_CHAR(v_Result),'NULL') || ')');
    END IF;
    DBMS_OUTPUT.PUT_LINE('-------------------------------------------------------');

    -- Test 1.4: Duplicate Entry (Unique Constraint/PK)
    DBMS_OUTPUT.PUT_LINE('Test 1.4: Insert Duplicate ID (403)');
    v_Result := fn_CreateLocomotiveModel(
            403, c_ValidBogieId, c_ValidMakeId, 'OtherName', 5000, 200, 20, 3, 4, 80, 2, 180, 300
                );
    IF v_Result = 0 THEN
        DBMS_OUTPUT.PUT_LINE('Result: PASSED');
    ELSE
        DBMS_OUTPUT.PUT_LINE('Result: FAILED (Expected 0, Got ' || NVL(TO_CHAR(v_Result),'NULL') || ')');
    END IF;
    DBMS_OUTPUT.PUT_LINE('-------------------------------------------------------');

    -- Test 1.5: String Overflow (ModelName > 255)
    DBMS_OUTPUT.PUT_LINE('Test 1.5: ModelName Length > 255 chars');
    v_Result := fn_CreateLocomotiveModel(
            404, c_ValidBogieId, c_ValidMakeId, RPAD('X', 300, 'X'), 5000, 200, 20, 3, 4, 80, 2, 180, 300
                );
    IF v_Result IS NULL THEN
        DBMS_OUTPUT.PUT_LINE('Result: PASSED (Caught OTHERS exception)');
    ELSE
        DBMS_OUTPUT.PUT_LINE('Result: FAILED (Expected NULL, Got ' || v_Result || ')');
    END IF;
    DBMS_OUTPUT.PUT_LINE('-------------------------------------------------------');


    -- ========================================================================
    -- GROUP 2: NULL VALUE TESTS (Mandatory Fields)
    -- Expectation: Return NULL (Exception caught in OTHERS)
    -- ========================================================================

    -- Test 2.1: NULL ModelName
    DBMS_OUTPUT.PUT_LINE('Test 2.1: NULL ModelName');
    v_Result := fn_CreateLocomotiveModel(
            410, c_ValidBogieId, c_ValidMakeId, NULL, 5000, 200, 20, 3, 4, 80, 2, 180, 300
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;

    -- Test 2.2: NULL PowerKw
    DBMS_OUTPUT.PUT_LINE('Test 2.2: NULL PowerKw');
    v_Result := fn_CreateLocomotiveModel(
            411, c_ValidBogieId, c_ValidMakeId, 'NullTest1', NULL, 200, 20, 3, 4, 80, 2, 180, 300
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;

    -- Test 2.3: NULL MaxSpeed
    DBMS_OUTPUT.PUT_LINE('Test 2.3: NULL MaxSpeed');
    v_Result := fn_CreateLocomotiveModel(
            412, c_ValidBogieId, c_ValidMakeId, 'NullTest2', 5000, NULL, 20, 3, 4, 80, 2, 180, 300
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;

    -- Test 2.4: NULL LengthM
    DBMS_OUTPUT.PUT_LINE('Test 2.4: NULL LengthM');
    v_Result := fn_CreateLocomotiveModel(
            413, c_ValidBogieId, c_ValidMakeId, 'NullTest3', 5000, 200, NULL, 3, 4, 80, 2, 180, 300
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;

    -- Test 2.5: NULL WidthM
    DBMS_OUTPUT.PUT_LINE('Test 2.5: NULL WidthM');
    v_Result := fn_CreateLocomotiveModel(
            414, c_ValidBogieId, c_ValidMakeId, 'NullTest4', 5000, 200, 20, NULL, 4, 80, 2, 180, 300
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;

    -- Test 2.6: NULL HeightM
    DBMS_OUTPUT.PUT_LINE('Test 2.6: NULL HeightM');
    v_Result := fn_CreateLocomotiveModel(
            415, c_ValidBogieId, c_ValidMakeId, 'NullTest5', 5000, 200, 20, 3, NULL, 80, 2, 180, 300
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;

    -- Test 2.7: NULL WeightT
    DBMS_OUTPUT.PUT_LINE('Test 2.7: NULL WeightT');
    v_Result := fn_CreateLocomotiveModel(
            416, c_ValidBogieId, c_ValidMakeId, 'NullTest6', 5000, 200, 20, 3, 4, NULL, 2, 180, 300
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;

    -- Test 2.8: NULL NumberOfBogies
    DBMS_OUTPUT.PUT_LINE('Test 2.8: NULL NumberOfBogies');
    v_Result := fn_CreateLocomotiveModel(
            417, c_ValidBogieId, c_ValidMakeId, 'NullTest7', 5000, 200, 20, 3, 4, 80, NULL, 180, 300
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;

    -- Test 2.9: NULL OperationalSpeedKmH
    DBMS_OUTPUT.PUT_LINE('Test 2.9: NULL OperationalSpeedKmH');
    v_Result := fn_CreateLocomotiveModel(
            418, c_ValidBogieId, c_ValidMakeId, 'NullTest8', 5000, 200, 20, 3, 4, 80, 2, NULL, 300
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;

    -- Test 2.10: NULL TractionKN
    DBMS_OUTPUT.PUT_LINE('Test 2.10: NULL TractionKN');
    v_Result := fn_CreateLocomotiveModel(
            419, c_ValidBogieId, c_ValidMakeId, 'NullTest9', 5000, 200, 20, 3, 4, 80, 2, 180, NULL
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;
    DBMS_OUTPUT.PUT_LINE('-------------------------------------------------------');


    -- ========================================================================
    -- GROUP 3: NEGATIVE VALUE TESTS (CHECK Constraints > 0)
    -- Expectation: Return NULL (Exception caught in OTHERS)
    -- ========================================================================

    -- Test 3.1: Negative PowerKw
    DBMS_OUTPUT.PUT_LINE('Test 3.1: Negative PowerKw');
    v_Result := fn_CreateLocomotiveModel(
            420, c_ValidBogieId, c_ValidMakeId, 'NegTest1', -5000, 200, 20, 3, 4, 80, 2, 180, 300
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;

    -- Test 3.2: Negative MaxSpeed
    DBMS_OUTPUT.PUT_LINE('Test 3.2: Negative MaxSpeed');
    v_Result := fn_CreateLocomotiveModel(
            421, c_ValidBogieId, c_ValidMakeId, 'NegTest2', 5000, -200, 20, 3, 4, 80, 2, 180, 300
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;

    -- Test 3.3: Negative LengthM
    DBMS_OUTPUT.PUT_LINE('Test 3.3: Negative LengthM');
    v_Result := fn_CreateLocomotiveModel(
            422, c_ValidBogieId, c_ValidMakeId, 'NegTest3', 5000, 200, -20, 3, 4, 80, 2, 180, 300
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;

    -- Test 3.4: Negative WidthM
    DBMS_OUTPUT.PUT_LINE('Test 3.4: Negative WidthM');
    v_Result := fn_CreateLocomotiveModel(
            423, c_ValidBogieId, c_ValidMakeId, 'NegTest4', 5000, 200, 20, -3, 4, 80, 2, 180, 300
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;

    -- Test 3.5: Negative HeightM
    DBMS_OUTPUT.PUT_LINE('Test 3.5: Negative HeightM');
    v_Result := fn_CreateLocomotiveModel(
            424, c_ValidBogieId, c_ValidMakeId, 'NegTest5', 5000, 200, 20, 3, -4, 80, 2, 180, 300
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;

    -- Test 3.6: Negative WeightT
    DBMS_OUTPUT.PUT_LINE('Test 3.6: Negative WeightT');
    v_Result := fn_CreateLocomotiveModel(
            425, c_ValidBogieId, c_ValidMakeId, 'NegTest6', 5000, 200, 20, 3, 4, -80, 2, 180, 300
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;

    -- Test 3.7: Negative NumberOfBogies
    DBMS_OUTPUT.PUT_LINE('Test 3.7: Negative NumberOfBogies');
    v_Result := fn_CreateLocomotiveModel(
            426, c_ValidBogieId, c_ValidMakeId, 'NegTest7', 5000, 200, 20, 3, 4, 80, -2, 180, 300
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;

    -- Test 3.8: Negative OperationalSpeedKmH
    DBMS_OUTPUT.PUT_LINE('Test 3.8: Negative OperationalSpeedKmH');
    v_Result := fn_CreateLocomotiveModel(
            427, c_ValidBogieId, c_ValidMakeId, 'NegTest8', 5000, 200, 20, 3, 4, 80, 2, -180, 300
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;

    -- Test 3.9: Negative TractionKN
    DBMS_OUTPUT.PUT_LINE('Test 3.9: Negative TractionKN');
    v_Result := fn_CreateLocomotiveModel(
            428, c_ValidBogieId, c_ValidMakeId, 'NegTest9', 5000, 200, 20, 3, 4, 80, 2, 180, -300
                );
    IF v_Result IS NULL THEN DBMS_OUTPUT.PUT_LINE('Result: PASSED'); ELSE DBMS_OUTPUT.PUT_LINE('Result: FAILED'); END IF;

    DBMS_OUTPUT.PUT_LINE('=======================================================');
    DBMS_OUTPUT.PUT_LINE('TEST SUITE COMPLETED');
    DBMS_OUTPUT.PUT_LINE('=======================================================');
    ROLLBACK TO BeforeTests;
END;
/
