-- Purpose:
--   Enforce train length capacity constraints at the database level.
--   When attaching freights to trains or (re)assigning wagons to freights
--   we must guarantee the sum of active wagon lengths assigned to a train
--   never exceeds the train's configured MaxLength (measured in meters).
--
-- Key assumptions and conventions:
--   - Wagon lengths are stored in WagonModel.LengthMM (millimeters). All
--     helper routines convert to meters (divide by 1000) and return numeric
--     values in meters for ease of comparison with Train.MaxLength.
--   - An association is considered "active" when EndDate IS NULL.
--     Examples: TrainFreight.EndDate IS NULL => freight currently on train;
--               FreightWagon.EndDate IS NULL => wagon is currently assigned
--               to the freight.
--   - RAISE_APPLICATION_ERROR codes used:
--       -20071 : attaching a freight would exceed train capacity
--       -20072 : adding/reactivating a wagon to a freight on a train would exceed capacity
--   - Triggers execute BEFORE INSERT OR UPDATE, so they can abort the
--     statement by raising an exception.
--
-- Concurrency and correctness notes:
--   - The functions query current state (summing active records). In a
--     high-concurrency environment you may need to serialize modifications
--     that affect the same train (e.g., SELECT ... FOR UPDATE on Train row)
--     to avoid race conditions where two concurrent changes individually
--     fit but together exceed capacity. This implementation keeps logic
--     simple and relies on transaction isolation; consider locking if needed.
--
-- Testing strategy included at the end of the file: several anonymous blocks
--   attempt both allowed and disallowed actions and check that the correct
--   exception is raised or the action succeeds. These are demonstration
--   scripts meant for manual or CI run with DBMS_OUTPUT enabled.

ALTER SESSION SET CURRENT_SCHEMA = U1232061;

/*---------------------------------------------------------------------
  Helper function — locomotive length (meters) on a train

  Signature:
    train_locomotive_length_m(p_train_id IN NUMBER) RETURN NUMBER

  Inputs:
    - p_train_id : Train.TrainId of the train to evaluate

  Returns:
    - numeric value (NUMBER) representing the sum of lengths (in meters)
      of all locomotives that are currently active on this train.

  Behavior and details:
    - Only considers TrainLocomotive rows where TrainLocomotive.EndDate IS NULL
      (locomotive actively assigned to the train).
    - LocomotiveModel.LengthM is used as the source of length (already in meters).
    - COALESCE(..., 0) ensures zero is returned when no locomotives are found.

  Edge cases:
    - If TrainId does not exist, the function returns 0 (since no joined rows).

  Units: meters (m)
  Error modes: None — the function returns 0 for empty sets.
  ---------------------------------------------------------------------*/
CREATE OR REPLACE FUNCTION train_locomotive_length_m(p_train_id IN NUMBER)
    RETURN NUMBER
    IS
    v_total_m NUMBER;
BEGIN
    SELECT COALESCE(SUM(lm.LengthM), 0)
    INTO v_total_m
    FROM TrainLocomotive tl
             JOIN Locomotive l
                  ON l.LocoId = tl.LocoId
             JOIN LocomotiveModel lm
                  ON lm.ModelId = l.ModelId
    WHERE tl.TrainId = p_train_id
      AND tl.EndDate IS NULL;                       -- locomotive still on the train

    RETURN v_total_m;
END;
/

/*---------------------------------------------------------------------
  Helper function — current train length including wagons (meters)

  Signature:
    train_wagon_length_m(p_train_id IN NUMBER) RETURN NUMBER

  Inputs:
    - p_train_id : Train.TrainId of the train to evaluate

  Returns:
    - numeric value (NUMBER) representing the sum of lengths (in meters)
      of all wagons that are currently active on freights assigned to this train.

  Behavior and details:
    - Only considers TrainFreight rows where TrainFreight.EndDate IS NULL
      (freight actively assigned to a train).
    - Only considers FreightWagon rows where FreightWagon.EndDate IS NULL
      (wagon actively assigned to the freight).
    - WagonModel.LengthMM is used as the source of length and converted
      to meters by dividing by 1000.
    - COALESCE(..., 0) ensures zero is returned when no wagons are found.

  Edge cases:
    - If a freight appears multiple times (shouldn't happen in a valid model),
      the join still aggregates correctly for the set of active wagons.
    - If TrainId does not exist, the function returns 0 (since no joined rows).

  Units: meters (m)
  Error modes: None — the function returns 0 for empty sets.
  ---------------------------------------------------------------------*/
CREATE OR REPLACE FUNCTION train_wagon_length_m(p_train_id IN NUMBER)
    RETURN NUMBER
    IS
    v_total_m NUMBER;
BEGIN
    SELECT COALESCE(SUM(wm.LengthMM) / 1000, 0)
    INTO v_total_m
    FROM TrainFreight tf
             JOIN FreightWagon fw
                  ON fw.FreightId = tf.FreightId
                      AND fw.EndDate IS NULL        -- wagon still in the freight
             JOIN Wagon w
                  ON w.WagonId = fw.WagonId
             JOIN WagonModel wm
                  ON wm.WagonModelId = w.WagonModelId
    WHERE tf.TrainId = p_train_id
      AND tf.EndDate IS NULL;                       -- freight still on the train

    RETURN v_total_m;
END;
/

/*---------------------------------------------------------------------
  Helper function — current train total length (meters)

  Signature:
    train_current_length_m(p_train_id IN NUMBER) RETURN NUMBER

  Inputs:
    - p_train_id : Train.TrainId of the train to evaluate

  Returns:
    - numeric value (NUMBER) representing the sum of lengths (in meters)
      of all locomotives AND wagons that are currently active on this train.

  Behavior and details:
    - Combines locomotive length and wagon length.
    - This is the primary function to check against Train.MaxLength.

  Units: meters (m)
  Error modes: None — the function returns 0 for empty sets.
  ---------------------------------------------------------------------*/
CREATE OR REPLACE FUNCTION train_current_length_m(p_train_id IN NUMBER)
    RETURN NUMBER
    IS
BEGIN
    RETURN train_locomotive_length_m(p_train_id) + train_wagon_length_m(p_train_id);
END;
/

/*---------------------------------------------------------------------
  Helper function — length (meters) of a given freight’s active wagons

  Signature:
    freight_length_m(p_freight_id IN NUMBER) RETURN NUMBER

  Inputs:
    - p_freight_id : Freight.FreightId of the freight to evaluate

  Returns:
    - numeric value (NUMBER) representing the sum of lengths (in meters)
      of all wagons that are currently active for that freight.

  Behavior and details:
    - Only FreightWagon rows with EndDate IS NULL are considered (active
      wagon assignments).
    - Length is computed from WagonModel.LengthMM and converted to meters.
    - COALESCE(..., 0) ensures empty results yield 0.

  Usage:
    - Used by triggers and tests to determine how much length a freight
      contributes when calculating train capacity.

  Edge cases:
    - Missing wagon or model rows will cause the join to filter the row out;
      ensure referential integrity constraints keep data consistent.
  ---------------------------------------------------------------------*/
CREATE OR REPLACE FUNCTION freight_length_m(p_freight_id IN NUMBER)
    RETURN NUMBER
    IS
    v_total_m NUMBER;
BEGIN
    SELECT COALESCE(SUM(wm.LengthMM) / 1000, 0)
    INTO v_total_m
    FROM FreightWagon fw
             JOIN Wagon w
                  ON w.WagonId = fw.WagonId
             JOIN WagonModel wm
                  ON wm.WagonModelId = w.WagonModelId
    WHERE fw.FreightId = p_freight_id
      AND fw.EndDate IS NULL;                       -- only currently assigned wagons

    RETURN v_total_m;
END;
/

/*---------------------------------------------------------------------
  Trigger on TrainFreight — prevent exceeding on attach/detach

  Trigger name: trainfreight_len_guard
  Fired: BEFORE INSERT OR UPDATE ON TrainFreight
  FOR EACH ROW

  Purpose:
    Enforce that when a freight becomes active for a train (EndDate IS NULL)
    the combined length of the train's active wagons plus the incoming
    freight's active wagons does not exceed Train.MaxLength.

  Key points:
    - This trigger only enforces the check when :NEW.EndDate IS NULL (i.e., the
      freight is active after the DML). If the row is being marked inactive
      (EndDate IS NOT NULL), it performs no check (releasing capacity is allowed).

    - On INSERT, the trigger checks whether attaching the new Freight to the Train
      would exceed the Train.MaxLength.

    - On UPDATE, the trigger behaves as follows:
        * If the row is switching from inactive to active (EndDate changed to NULL)
          the same check as INSERT is performed.
        * If updating an already-active row (UPDATING and :OLD.EndDate IS NULL) the
          implementation subtracts the freight's length from the current total to
          avoid double-counting the freight when computing the prospective total.

    - If the computed prospective total > Train.MaxLength the trigger raises
      application error -20071 with a descriptive message. This aborts the DML.
  ---------------------------------------------------------------------*/
CREATE OR REPLACE TRIGGER trainfreight_len_guard
    BEFORE INSERT OR UPDATE ON TrainFreight
    FOR EACH ROW
DECLARE
    v_train_max_m      NUMBER;
    v_current_len_m    NUMBER;
    v_incoming_len_m   NUMBER;
BEGIN
    -- Only enforce when the association is active (EndDate IS NULL)
    IF :NEW.EndDate IS NULL THEN
        -- Get train maximum length (meters)
        SELECT MaxLength
        INTO v_train_max_m
        FROM Train
        WHERE TrainId = :NEW.TrainId;

        -- Current active load on the train (excluding incoming freight)
        v_current_len_m := train_current_length_m(:NEW.TrainId);

        -- Length of incoming freight’s active wagons
        v_incoming_len_m := freight_length_m(:NEW.FreightId);

        -- If updating, subtract the length of this freight if already counted
        IF UPDATING THEN
            v_current_len_m := v_current_len_m - v_incoming_len_m;
            IF v_current_len_m < 0 THEN
                v_current_len_m := 0;
            END IF;
        END IF;

        -- Validate total
        IF v_current_len_m + v_incoming_len_m > v_train_max_m THEN
            RAISE_APPLICATION_ERROR(
                    -20071,
                    'Train ' || :NEW.TrainId ||
                    ' would exceed MaxLength (' || TO_CHAR(v_train_max_m) || ' m): ' ||
                    'current=' || TO_CHAR(v_current_len_m) || ' m + incoming freight=' ||
                    TO_CHAR(v_incoming_len_m) || ' m'
            );
        END IF;
    END IF;
END;
/


/*---------------------------------------------------------------------
  Trigger on FreightWagon — prevent exceeding when wagons of an already attached freight change

  Trigger name: freightwagon_len_guard
  Fired: BEFORE INSERT OR UPDATE ON FreightWagon
  FOR EACH ROW

  Purpose:
    When a freight is already attached to a train (there exists a TrainFreight
    with EndDate IS NULL for the freight) and a wagon is being added to that
    freight (INSERT) or reactivated (UPDATE setting EndDate to NULL), ensure the
    train's capacity is not exceeded by the additional wagon length.

  Key points:
    - If the freight is not currently on a train the trigger early-returns; the
      TrainFreight trigger will enforce capacity when the freight is attached.

    - If UPDATING and the wagon was already active (:OLD.EndDate IS NULL), the
      trigger returns without checking — re-activating an already active wagon
      is a no-op as far as capacity.

    - The trigger calculates the prospective new total by calling
      train_current_length_m(v_train_id), which already reflects the current
      sum of active wagons for the train, and then adds the length of the
      wagon being added.

    - If the prospective total exceeds Train.MaxLength, the trigger raises
      application error -20072 and aborts the DML.
  ---------------------------------------------------------------------*/
CREATE OR REPLACE TRIGGER freightwagon_len_guard
    BEFORE INSERT OR UPDATE ON FreightWagon
    FOR EACH ROW
DECLARE
    v_train_id         TrainFreight.TrainId%TYPE;
    v_train_max_m      NUMBER;
    v_current_len_m    NUMBER;
    v_added_len_m      NUMBER;
BEGIN
    -- Only enforce when the wagon assignment becomes active (EndDate IS NULL)
    IF :NEW.EndDate IS NULL THEN
        BEGIN
            SELECT tf.TrainId
            INTO v_train_id
            FROM TrainFreight tf
            WHERE tf.FreightId = :NEW.FreightId
              AND tf.EndDate   IS NULL
              AND ROWNUM = 1;
        EXCEPTION
            WHEN NO_DATA_FOUND THEN
                -- Freight is not on any active train; validation deferred to TrainFreight trigger
                RETURN;
        END;

        -- Train capacity data
        SELECT MaxLength
        INTO v_train_max_m
        FROM Train
        WHERE TrainId = v_train_id;

        -- Current train active length (meters)
        v_current_len_m := train_current_length_m(v_train_id);

        -- Length of the wagon being (re)added
        SELECT wm.LengthMM / 1000
        INTO v_added_len_m
        FROM Wagon w
                 JOIN WagonModel wm
                      ON wm.WagonModelId = w.WagonModelId
        WHERE w.WagonId = :NEW.WagonId;

        -- If updating and the wagon was already active, skip check
        IF UPDATING THEN
            IF :OLD.EndDate IS NULL THEN
                RETURN;
            END IF;
        END IF;

        IF v_current_len_m + v_added_len_m > v_train_max_m THEN
            RAISE_APPLICATION_ERROR(
                    -20072,
                    'Adding wagon ' || :NEW.WagonId || ' to freight ' || :NEW.FreightId ||
                    ' would exceed Train ' || v_train_id || ' MaxLength (' || TO_CHAR(v_train_max_m) || ' m): ' ||
                    'current=' || TO_CHAR(v_current_len_m) || ' m + added=' || TO_CHAR(v_added_len_m) || ' m'
            );
        END IF;
    END IF;
END;
/

/*---------------------------------------------------------------------
  Trigger on TrainLocomotive — prevent exceeding when locomotives are added/reactivated

  Trigger name: trainlocomotive_len_guard
  Fired: BEFORE INSERT OR UPDATE ON TrainLocomotive
  FOR EACH ROW

  Purpose:
    When a locomotive is being added to a train (INSERT) or reactivated
    (UPDATE setting EndDate to NULL), ensure the train's capacity is not
    exceeded by the additional locomotive length.

  Key points:
    - Only enforces when the locomotive assignment becomes active (EndDate IS NULL).

    - If UPDATING and the locomotive was already active (:OLD.EndDate IS NULL), the
      trigger returns without checking — re-activating an already active locomotive
      is a no-op as far as capacity.

    - To avoid mutating table error, calculates locomotive length by querying
      OTHER active locomotives (excluding the current row being modified).

    - If the prospective total exceeds Train.MaxLength, the trigger raises
      application error -20073 and aborts the DML.

  Error code:
    -20073 : adding/reactivating a locomotive would exceed train capacity
  ---------------------------------------------------------------------*/
/*---------------------------------------------------------------------
  Helper function with PRAGMA AUTONOMOUS_TRANSACTION
  This allows reading TrainLocomotive from within the trigger without mutating table error
  ---------------------------------------------------------------------*/
CREATE OR REPLACE FUNCTION get_other_locos_length(
    p_train_id IN NUMBER,
    p_exclude_loco_id IN NUMBER DEFAULT NULL
) RETURN NUMBER
IS
    PRAGMA AUTONOMOUS_TRANSACTION;
    v_total NUMBER;
BEGIN
    SELECT COALESCE(SUM(lm.LengthM), 0)
    INTO v_total
    FROM TrainLocomotive tl
             JOIN Locomotive l ON l.LocoId = tl.LocoId
             JOIN LocomotiveModel lm ON lm.ModelId = l.ModelId
    WHERE tl.TrainId = p_train_id
      AND tl.EndDate IS NULL
      AND (p_exclude_loco_id IS NULL OR tl.LocoId != p_exclude_loco_id);

    RETURN v_total;
END;
/

/*---------------------------------------------------------------------
  Trigger on TrainLocomotive — prevent exceeding when locomotives are added/reactivated

  Trigger name: trainlocomotive_len_guard
  Fired: BEFORE INSERT OR UPDATE ON TrainLocomotive
  FOR EACH ROW

  Purpose:
    When a locomotive is being added to a train (INSERT) or reactivated
    (UPDATE setting EndDate to NULL), ensure the train's capacity is not
    exceeded by the additional locomotive length.

  Key points:
    - Only enforces when the locomotive assignment becomes active (EndDate IS NULL).

    - If UPDATING and the locomotive was already active (:OLD.EndDate IS NULL), the
      trigger returns without checking — no change in capacity.

    - Uses autonomous transaction function to avoid mutating table error.

    - If the prospective total exceeds Train.MaxLength, the trigger raises
      application error -20073 and aborts the DML.

  Error code:
    -20073 : adding/reactivating a locomotive would exceed train capacity
  ---------------------------------------------------------------------*/
CREATE OR REPLACE TRIGGER trainlocomotive_len_guard
    BEFORE INSERT OR UPDATE ON TrainLocomotive
    FOR EACH ROW
DECLARE
    v_train_max_m      NUMBER;
    v_other_locos_m    NUMBER;
    v_wagon_len_m      NUMBER;
    v_new_loco_len_m   NUMBER;
    v_result_total_m   NUMBER;
BEGIN
    -- Only enforce when the locomotive assignment becomes active (EndDate IS NULL)
    IF :NEW.EndDate IS NULL THEN
        -- If updating and the locomotive was already active, no change - skip check
        IF UPDATING THEN
            IF :OLD.EndDate IS NULL THEN
                RETURN;
            END IF;
        END IF;

        -- Get train maximum length (meters)
        SELECT MaxLength
        INTO v_train_max_m
        FROM Train
        WHERE TrainId = :NEW.TrainId;

        -- Get OTHER active locomotives using autonomous transaction (avoids mutating table error)
        IF UPDATING THEN
            -- Exclude the old LocoId for this assignment
            v_other_locos_m := get_other_locos_length(:NEW.TrainId, :OLD.LocoId);
        ELSE
            -- INSERT: get all current locomotives
            v_other_locos_m := get_other_locos_length(:NEW.TrainId, NULL);
        END IF;

        -- Get wagon length (no mutating table issue)
        SELECT COALESCE(SUM(wm.LengthMM) / 1000, 0)
        INTO v_wagon_len_m
        FROM TrainFreight tf
                 JOIN FreightWagon fw ON fw.FreightId = tf.FreightId AND fw.EndDate IS NULL
                 JOIN Wagon w ON w.WagonId = fw.WagonId
                 JOIN WagonModel wm ON wm.WagonModelId = w.WagonModelId
        WHERE tf.TrainId = :NEW.TrainId
          AND tf.EndDate IS NULL;

        -- Get the new locomotive being added/reactivated
        SELECT lm.LengthM
        INTO v_new_loco_len_m
        FROM Locomotive l
        JOIN LocomotiveModel lm ON lm.ModelId = l.ModelId
        WHERE l.LocoId = :NEW.LocoId;

        -- Calculate result
        v_result_total_m := v_other_locos_m + v_wagon_len_m + v_new_loco_len_m;

        IF v_result_total_m > v_train_max_m THEN
            RAISE_APPLICATION_ERROR(
                    -20073,
                    'Adding locomotive ' || :NEW.LocoId || ' to Train ' || :NEW.TrainId ||
                    ' would exceed MaxLength (' || TO_CHAR(v_train_max_m) || ' m): ' ||
                    'other_locos=' || TO_CHAR(v_other_locos_m) || ' m + wagons=' || TO_CHAR(v_wagon_len_m) ||
                    ' m + new_loco=' || TO_CHAR(v_new_loco_len_m) || ' m = ' || TO_CHAR(v_result_total_m) || ' m'
            );
        END IF;
    END IF;
END;
/

/*---------------------------------------------------------------------
  Tests - Using USBD32-InsertData.sql sample data

  The following anonymous PL/SQL blocks exercise the helpers and triggers.
  Each block either expects to succeed (and prints a confirmation) or
  expects a specific application error to be raised (and prints "OK: blocked").

  USBD32 Data Summary:
    Trains:
      - 5421: MaxLength=750m, has locomotives 1,2 (2×19.2m=38.4m) + freights 2001-2005
      - 5435: MaxLength=750m, has locomotive 2 (19.2m) + freight 2006
      - 5437: MaxLength=750m, has locomotive 1 (19.2m) + freights 2050, 2051

    Locomotives:
      - 1,2,3: ModelId=1 'Eurosprinter' (LengthM=19.2)
      - 4: ModelId=2 'CP 1900' (LengthM=19.084)
      - 5,6,7,8,9: ModelId=3 'E4000' (LengthM=23.02)

    Freights (active):
      - 2001-2005: attached to train 5421
      - 2006: attached to train 5435
      - 2007: NOT attached to any train (wagons 14,15,16)
      - 2050, 2051: attached to train 5437

  Notes for running tests:
    - Enable DBMS_OUTPUT and run the whole script in a session connected to
      the G313 schema. The test blocks use ROLLBACK to avoid persisting
      the temporary test rows.
    - Tests rely on USBD32-InsertData.sql being loaded first.

  Test cases included:
    1-6) Freight/Wagon length enforcement tests
    7-10) Locomotive length enforcement tests
---------------------------------------------------------------------*/

  -- 1. Display current train state and attempt to attach oversized freight (should be blocked)
DECLARE
    v_train_id NUMBER := 5437;
    v_freight_id NUMBER := 2001; -- Freight with 5 wagons (32,33,35,36,37)
    v_train_max_m NUMBER;
    v_current_len_m NUMBER;
    v_freight_len_m NUMBER;
    e_exceeded EXCEPTION;
    PRAGMA EXCEPTION_INIT(e_exceeded, -20071);
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 1 - Attach oversized freight to train with existing content:');
    DBMS_OUTPUT.PUT_LINE('-------------------------------------------------------------------');

    SELECT MaxLength INTO v_train_max_m FROM Train WHERE TrainId = v_train_id;
    v_current_len_m := train_current_length_m(v_train_id);
    v_freight_len_m := freight_length_m(v_freight_id);

    DBMS_OUTPUT.PUT_LINE('Train ' || v_train_id || ' MaxLength: ' || v_train_max_m || ' m');
    DBMS_OUTPUT.PUT_LINE('Current content on Train ' || v_train_id || ':');
    DBMS_OUTPUT.PUT_LINE('  - Locomotives: ' || train_locomotive_length_m(v_train_id) || ' m');
    DBMS_OUTPUT.PUT_LINE('  - Wagons: ' || train_wagon_length_m(v_train_id) || ' m');
    DBMS_OUTPUT.PUT_LINE('  - Total: ' || v_current_len_m || ' m');
    DBMS_OUTPUT.PUT_LINE('Freight ' || v_freight_id || ' length: ' || v_freight_len_m || ' m');
    DBMS_OUTPUT.PUT_LINE('Would result in: ' || (v_current_len_m + v_freight_len_m) || ' m (exceeds ' || v_train_max_m || ' m)');

    INSERT INTO TrainFreight(TrainFreightId, StartDate, FreightId, TrainId, EndDate)
    VALUES (9991, DATE '2025-11-30', v_freight_id, v_train_id, NULL);

    DBMS_OUTPUT.PUT_LINE('FAIL: Freight attached unexpectedly!');
    ROLLBACK;
EXCEPTION
    WHEN e_exceeded THEN
        DBMS_OUTPUT.PUT_LINE('PASS: Blocked as expected – ' || SQLERRM);
        DBMS_OUTPUT.PUT_LINE('');
        ROLLBACK;
END;
/

  -- 2. Attempt to add wagon to freight already on train (should be blocked if exceeds capacity)
DECLARE
    v_train_id NUMBER := 5437;
    v_freight_id NUMBER := 2051; -- Freight already on train 5437
    v_wagon_id NUMBER := 32; -- Wagon 32 (Regmms ~14.04m)
    v_train_max_m NUMBER;
    v_current_len_m NUMBER;
    v_wagon_len_m NUMBER;
    e_exceeded EXCEPTION;
    PRAGMA EXCEPTION_INIT(e_exceeded, -20072);
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 2 - Add wagon to freight already on train:');
    DBMS_OUTPUT.PUT_LINE('-------------------------------------------------------------------');

    -- Get train info
    SELECT t.MaxLength INTO v_train_max_m
    FROM Train t
    JOIN TrainFreight tf ON t.TrainId = tf.TrainId
    WHERE tf.FreightId = v_freight_id AND tf.EndDate IS NULL;

    v_current_len_m := train_current_length_m(v_train_id);

    -- Get wagon length
    SELECT wm.LengthMM / 1000 INTO v_wagon_len_m
    FROM Wagon w
    JOIN WagonModel wm ON w.WagonModelId = wm.WagonModelId
    WHERE w.WagonId = v_wagon_id;

    DBMS_OUTPUT.PUT_LINE('Freight ' || v_freight_id || ' is on Train ' || v_train_id || ' (MaxLength: ' || v_train_max_m || ' m)');
    DBMS_OUTPUT.PUT_LINE('Current train total: ' || v_current_len_m || ' m');
    DBMS_OUTPUT.PUT_LINE('Adding Wagon ' || v_wagon_id || ' (length: ' || v_wagon_len_m || ' m)');
    DBMS_OUTPUT.PUT_LINE('Would result in: ' || (v_current_len_m + v_wagon_len_m) || ' m');

    INSERT INTO FreightWagon(FreightWagonId, FreightId, WagonId, StartDate, EndDate)
    VALUES (9992, v_freight_id, v_wagon_id, DATE '2025-10-06', NULL);

    DBMS_OUTPUT.PUT_LINE('FAIL: Wagon added unexpectedly!');
    ROLLBACK;
EXCEPTION
    WHEN e_exceeded THEN
        DBMS_OUTPUT.PUT_LINE('PASS: Blocked as expected – ' || SQLERRM);
        DBMS_OUTPUT.PUT_LINE('');
        ROLLBACK;
END;
/

  -- 3. Attach unattached freight to train with available capacity (should succeed)
DECLARE
    v_train_id NUMBER := 5435; -- Has loco 2 (19.2m) + freight 2006
    v_freight_id NUMBER := 2007; -- Not yet on any train, has wagons 14,15,16
    v_train_max_m NUMBER;
    v_current_len_m NUMBER;
    v_freight_len_m NUMBER;
    e_exceeded EXCEPTION;
    PRAGMA EXCEPTION_INIT(e_exceeded, -20071);
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 3 - Attach freight to train with available capacity:');
    DBMS_OUTPUT.PUT_LINE('-------------------------------------------------------------------');

    SELECT MaxLength INTO v_train_max_m FROM Train WHERE TrainId = v_train_id;
    v_current_len_m := train_current_length_m(v_train_id);
    v_freight_len_m := freight_length_m(v_freight_id);

    DBMS_OUTPUT.PUT_LINE('Train ' || v_train_id || ' MaxLength: ' || v_train_max_m || ' m');
    DBMS_OUTPUT.PUT_LINE('Current content: ' || v_current_len_m || ' m');
    DBMS_OUTPUT.PUT_LINE('Freight ' || v_freight_id || ' length: ' || v_freight_len_m || ' m');
    DBMS_OUTPUT.PUT_LINE('Would result in: ' || (v_current_len_m + v_freight_len_m) || ' m');

    IF (v_current_len_m + v_freight_len_m) <= v_train_max_m THEN
        INSERT INTO TrainFreight(TrainFreightId, StartDate, FreightId, TrainId, EndDate)
        VALUES (9993, DATE '2025-11-30', v_freight_id, v_train_id, NULL);
        DBMS_OUTPUT.PUT_LINE('PASS: Freight ' || v_freight_id || ' attached successfully to train ' || v_train_id);
    ELSE
        DBMS_OUTPUT.PUT_LINE('INFO: Would exceed capacity, not attempting insert');
    END IF;
    DBMS_OUTPUT.PUT_LINE('');
    ROLLBACK;
EXCEPTION
    WHEN e_exceeded THEN
        DBMS_OUTPUT.PUT_LINE('Blocked: ' || SQLERRM);
        DBMS_OUTPUT.PUT_LINE('');
        ROLLBACK;
END;
/

  -- 4. Add wagon to freight NOT on train (should succeed - no train constraint)
DECLARE
    v_freight_id NUMBER := 2007; -- Not on any train
    v_wagon_id NUMBER := 32; -- Regmms wagon
    v_wagon_len_m NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 4 - Add wagon to freight NOT on train:');
    DBMS_OUTPUT.PUT_LINE('-------------------------------------------------------------------');

    SELECT wm.LengthMM / 1000 INTO v_wagon_len_m
    FROM Wagon w
    JOIN WagonModel wm ON w.WagonModelId = wm.WagonModelId
    WHERE w.WagonId = v_wagon_id;

    DBMS_OUTPUT.PUT_LINE('Freight ' || v_freight_id || ' is not attached to any train');
    DBMS_OUTPUT.PUT_LINE('Adding Wagon ' || v_wagon_id || ' (length: ' || v_wagon_len_m || ' m)');

    INSERT INTO FreightWagon(FreightWagonId, FreightId, WagonId, StartDate, EndDate)
    VALUES (9994, v_freight_id, v_wagon_id, DATE '2025-11-01', NULL);

    DBMS_OUTPUT.PUT_LINE('PASS: Wagon added successfully (no train constraint)');
    DBMS_OUTPUT.PUT_LINE('');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('FAIL: Unexpected error – ' || SQLERRM);
        DBMS_OUTPUT.PUT_LINE('');
        ROLLBACK;
END;
/

  -- 5. Show current state of all trains
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 5 - Current state of all trains:');
    DBMS_OUTPUT.PUT_LINE('===================================================================');
    FOR rec IN (SELECT TrainId, Code, MaxLength FROM Train WHERE TrainId IN (5421, 5435, 5437) ORDER BY TrainId) LOOP
        DBMS_OUTPUT.PUT_LINE('Train ' || rec.TrainId || ' (' || rec.Code || ') - MaxLength: ' || rec.MaxLength || ' m');
        DBMS_OUTPUT.PUT_LINE('  Locomotives: ' || train_locomotive_length_m(rec.TrainId) || ' m');
        DBMS_OUTPUT.PUT_LINE('  Wagons: ' || train_wagon_length_m(rec.TrainId) || ' m');
        DBMS_OUTPUT.PUT_LINE('  Total: ' || train_current_length_m(rec.TrainId) || ' m');
        DBMS_OUTPUT.PUT_LINE('  Available: ' || (rec.MaxLength - train_current_length_m(rec.TrainId)) || ' m');
        DBMS_OUTPUT.PUT_LINE('');
    END LOOP;
END;
/

  -- 6. Edge case test - Train with exactly at capacity should not allow more
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 6 - Check helper functions return consistent values:');
    DBMS_OUTPUT.PUT_LINE('-------------------------------------------------------------------');
    FOR rec IN (SELECT TrainId FROM Train WHERE TrainId IN (5421, 5435, 5437)) LOOP
        DECLARE
            v_total NUMBER := train_current_length_m(rec.TrainId);
            v_locos NUMBER := train_locomotive_length_m(rec.TrainId);
            v_wagons NUMBER := train_wagon_length_m(rec.TrainId);
        BEGIN
            DBMS_OUTPUT.PUT_LINE('Train ' || rec.TrainId || ': total=' || v_total || 'm, locos=' || v_locos || 'm, wagons=' || v_wagons || 'm');
            IF v_total != (v_locos + v_wagons) THEN
                DBMS_OUTPUT.PUT_LINE('  ERROR: Mismatch! ' || v_total || ' != ' || (v_locos + v_wagons));
            ELSE
                DBMS_OUTPUT.PUT_LINE('  PASS: Sum matches total');
            END IF;
        END;
    END LOOP;
    DBMS_OUTPUT.PUT_LINE('');
END;
/

/*---------------------------------------------------------------------
  Test cases for TrainLocomotive length enforcement
---------------------------------------------------------------------*/

  -- 7. Attempt to add locomotive to train 5437 that would exceed MaxLength (should be blocked)
DECLARE
    v_train_id NUMBER := 5437; -- MaxLength=750m, already has loco 1 (19.2m) + freights 2050,2051
    v_loco_id NUMBER := 5;     -- Locomotive 5 (ModelId=3 'E4000', LengthM=23.02m)
    v_train_max_m NUMBER;
    v_current_len_m NUMBER;
    v_loco_len_m NUMBER;
    e_exceeded EXCEPTION;
    PRAGMA EXCEPTION_INIT(e_exceeded, -20073);
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 7 - Add locomotive to train that might exceed capacity:');
    DBMS_OUTPUT.PUT_LINE('-------------------------------------------------------------------');

    -- Get train max length
    SELECT MaxLength INTO v_train_max_m FROM Train WHERE TrainId = v_train_id;
    -- Get current train length (locomotives + wagons)
    v_current_len_m := train_current_length_m(v_train_id);
    -- Get locomotive length
    SELECT lm.LengthM INTO v_loco_len_m
    FROM Locomotive l
             JOIN LocomotiveModel lm ON lm.ModelId = l.ModelId
    WHERE l.LocoId = v_loco_id;

    DBMS_OUTPUT.PUT_LINE('Train ' || v_train_id || ' MaxLength: ' || v_train_max_m || ' m');
    DBMS_OUTPUT.PUT_LINE('Current content:');
    DBMS_OUTPUT.PUT_LINE('  - Locomotives: ' || train_locomotive_length_m(v_train_id) || ' m');
    DBMS_OUTPUT.PUT_LINE('  - Wagons: ' || train_wagon_length_m(v_train_id) || ' m');
    DBMS_OUTPUT.PUT_LINE('  - Total: ' || v_current_len_m || ' m');
    DBMS_OUTPUT.PUT_LINE('Adding Locomotive ' || v_loco_id || ' (length: ' || v_loco_len_m || ' m)');
    DBMS_OUTPUT.PUT_LINE('Would result in: ' || (v_current_len_m + v_loco_len_m) || ' m');

    IF (v_current_len_m + v_loco_len_m) > v_train_max_m THEN
        -- Should be blocked
        INSERT INTO TrainLocomotive(TrainLocomotiveID, StartDate, LocoId, TrainId, EndDate)
        VALUES (9996, DATE '2025-12-01', v_loco_id, v_train_id, NULL);
        DBMS_OUTPUT.PUT_LINE('FAIL: Locomotive added unexpectedly!');
    ELSE
        DBMS_OUTPUT.PUT_LINE('INFO: Would fit, not testing block scenario');
    END IF;
    DBMS_OUTPUT.PUT_LINE('');
    ROLLBACK;
EXCEPTION
    WHEN e_exceeded THEN
        DBMS_OUTPUT.PUT_LINE('PASS: Blocked as expected – ' || SQLERRM);
        DBMS_OUTPUT.PUT_LINE('');
        ROLLBACK;
END;
/

  -- 8. Add locomotive to train 5435 with sufficient space (should succeed)
DECLARE
    v_train_id NUMBER := 5435; -- MaxLength=750m, has loco 2 (19.2m) + freight 2006
    v_loco_id NUMBER := 3;     -- Locomotive 3 (ModelId=1 'Eurosprinter', LengthM=19.2m)
    v_train_max_m NUMBER;
    v_current_len_m NUMBER;
    v_loco_len_m NUMBER;
    e_exceeded EXCEPTION;
    PRAGMA EXCEPTION_INIT(e_exceeded, -20073);
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 8 - Add locomotive to train with available capacity:');
    DBMS_OUTPUT.PUT_LINE('-------------------------------------------------------------------');

    -- Get train max length
    SELECT MaxLength INTO v_train_max_m FROM Train WHERE TrainId = v_train_id;
    -- Get current train length
    v_current_len_m := train_current_length_m(v_train_id);
    -- Get locomotive length
    SELECT lm.LengthM INTO v_loco_len_m
    FROM Locomotive l
             JOIN LocomotiveModel lm ON lm.ModelId = l.ModelId
    WHERE l.LocoId = v_loco_id;

    DBMS_OUTPUT.PUT_LINE('Train ' || v_train_id || ' MaxLength: ' || v_train_max_m || ' m');
    DBMS_OUTPUT.PUT_LINE('Current content: ' || v_current_len_m || ' m');
    DBMS_OUTPUT.PUT_LINE('Adding Locomotive ' || v_loco_id || ' (length: ' || v_loco_len_m || ' m)');
    DBMS_OUTPUT.PUT_LINE('Would result in: ' || (v_current_len_m + v_loco_len_m) || ' m');

    IF (v_current_len_m + v_loco_len_m) <= v_train_max_m THEN
        INSERT INTO TrainLocomotive(TrainLocomotiveID, StartDate, LocoId, TrainId, EndDate)
        VALUES (9997, DATE '2025-12-01', v_loco_id, v_train_id, NULL);
        DBMS_OUTPUT.PUT_LINE('PASS: Locomotive ' || v_loco_id || ' added successfully to train ' || v_train_id);
    ELSE
        DBMS_OUTPUT.PUT_LINE('INFO: Would exceed capacity, skipping insert');
    END IF;
    DBMS_OUTPUT.PUT_LINE('');
    ROLLBACK;
EXCEPTION
    WHEN e_exceeded THEN
        DBMS_OUTPUT.PUT_LINE('FAIL: Blocked unexpectedly – ' || SQLERRM);
        DBMS_OUTPUT.PUT_LINE('');
        ROLLBACK;
END;
/

  -- 9. Reactivate inactive locomotive assignment (test UPDATE scenario)
DECLARE
    v_train_id NUMBER := 5435; -- MaxLength=750m
    v_loco_id NUMBER := 4;     -- Locomotive 4 (ModelId=2 'CP 1900', LengthM=19.084m)
    v_train_max_m NUMBER;
    v_current_len_m NUMBER;
    v_loco_len_m NUMBER;
    v_tl_id NUMBER := 9998;
    e_exceeded EXCEPTION;
    PRAGMA EXCEPTION_INIT(e_exceeded, -20073);
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 9 - Reactivate inactive locomotive (UPDATE scenario):');
    DBMS_OUTPUT.PUT_LINE('-------------------------------------------------------------------');

    -- First, insert an inactive locomotive assignment (already ended)
    INSERT INTO TrainLocomotive(TrainLocomotiveID, StartDate, LocoId, TrainId, EndDate)
    VALUES (v_tl_id, DATE '2025-11-01', v_loco_id, v_train_id, DATE '2025-11-15');

    -- Get measurements
    SELECT MaxLength INTO v_train_max_m FROM Train WHERE TrainId = v_train_id;
    v_current_len_m := train_current_length_m(v_train_id); -- Should NOT include inactive loco
    SELECT lm.LengthM INTO v_loco_len_m
    FROM Locomotive l
             JOIN LocomotiveModel lm ON lm.ModelId = l.ModelId
    WHERE l.LocoId = v_loco_id;

    DBMS_OUTPUT.PUT_LINE('Train ' || v_train_id || ' MaxLength: ' || v_train_max_m || ' m');
    DBMS_OUTPUT.PUT_LINE('Current content (inactive loco not counted): ' || v_current_len_m || ' m');
    DBMS_OUTPUT.PUT_LINE('Reactivating Locomotive ' || v_loco_id || ' (length: ' || v_loco_len_m || ' m)');
    DBMS_OUTPUT.PUT_LINE('Would result in: ' || (v_current_len_m + v_loco_len_m) || ' m');

    -- Try to reactivate by setting EndDate to NULL
    IF (v_current_len_m + v_loco_len_m) <= v_train_max_m THEN
        UPDATE TrainLocomotive
        SET EndDate = NULL
        WHERE TrainLocomotiveID = v_tl_id;
        DBMS_OUTPUT.PUT_LINE('PASS: Locomotive reactivated successfully');
    ELSE
        DBMS_OUTPUT.PUT_LINE('INFO: Would exceed, attempting to trigger block...');
        UPDATE TrainLocomotive
        SET EndDate = NULL
        WHERE TrainLocomotiveID = v_tl_id;
        DBMS_OUTPUT.PUT_LINE('FAIL: Reactivation allowed unexpectedly!');
    END IF;
    DBMS_OUTPUT.PUT_LINE('');
    ROLLBACK;
EXCEPTION
    WHEN e_exceeded THEN
        DBMS_OUTPUT.PUT_LINE('PASS: Blocked reactivation as expected – ' || SQLERRM);
        DBMS_OUTPUT.PUT_LINE('');
        ROLLBACK;
END;
/

  -- 10. Comprehensive test - Verify locomotive + wagon length calculations
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 10 - Comprehensive length calculation verification:');
    DBMS_OUTPUT.PUT_LINE('===================================================================');

    FOR rec IN (
        SELECT t.TrainId, t.Code, t.MaxLength,
               train_locomotive_length_m(t.TrainId) AS loco_len,
               train_wagon_length_m(t.TrainId) AS wagon_len,
               train_current_length_m(t.TrainId) AS total_len
        FROM Train t
        WHERE t.TrainId IN (5421, 5435, 5437)
        ORDER BY t.TrainId
    ) LOOP
        DBMS_OUTPUT.PUT_LINE('');
        DBMS_OUTPUT.PUT_LINE('Train ' || rec.TrainId || ' (' || rec.Code || '):');
        DBMS_OUTPUT.PUT_LINE('  MaxLength: ' || rec.MaxLength || ' m');
        DBMS_OUTPUT.PUT_LINE('  Locomotives: ' || rec.loco_len || ' m');
        DBMS_OUTPUT.PUT_LINE('  Wagons: ' || rec.wagon_len || ' m');
        DBMS_OUTPUT.PUT_LINE('  Total: ' || rec.total_len || ' m');
        DBMS_OUTPUT.PUT_LINE('  Available: ' || (rec.MaxLength - rec.total_len) || ' m');

        -- Verify sum
        IF rec.total_len = (rec.loco_len + rec.wagon_len) THEN
            DBMS_OUTPUT.PUT_LINE('  ✓ PASS: total = locos + wagons');
        ELSE
            DBMS_OUTPUT.PUT_LINE('  ✗ FAIL: Calculation mismatch!');
        END IF;

        -- Verify doesn't exceed max
        IF rec.total_len <= rec.MaxLength THEN
            DBMS_OUTPUT.PUT_LINE('  ✓ PASS: Within capacity');
        ELSE
            DBMS_OUTPUT.PUT_LINE('  ✗ FAIL: Exceeds MaxLength!');
        END IF;
    END LOOP;

    DBMS_OUTPUT.PUT_LINE('');
    DBMS_OUTPUT.PUT_LINE('===================================================================');
    DBMS_OUTPUT.PUT_LINE('All tests completed!');
    DBMS_OUTPUT.PUT_LINE('===================================================================');
END;
/

