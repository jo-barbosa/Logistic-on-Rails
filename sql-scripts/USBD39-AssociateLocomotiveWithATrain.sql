/*
===============================================================================
USBD39 - Associate a locomotive with a planned train (Freight Manager).
FUNCTION: associate_locomotive_with_train
===============================================================================

PURPOSE
  Associates a locomotive with a planned train starting at a given date, enforcing
  business rules for existence, availability, gauge compatibility, and maximum
  train length. On success, creates a new TrainLocomotive record and returns a
  SYS_REFCURSOR containing the inserted assignment.

SIGNATURE
  associate_locomotive_with_train(
      p_locomotive_id IN NUMBER,
      p_train_id      IN NUMBER,
      p_start_date    IN DATE
  ) RETURN SYS_REFCURSOR;

RETURN VALUE
  SYS_REFCURSOR with exactly one row:
    - TrainLocomotiveId (generated id)
    - TrainId           (p_train_id)
    - LocoId            (p_locomotive_id)
    - StartDate         (p_start_date)


BUSINESS RULES / VALIDATIONS
  0) Input validation
     - p_start_date must be provided.

  1) Train existence
     - TrainId must exist; reads Train.MaxLength.

  2) Locomotive existence + length
     - LocoId must exist; reads its model length (LocomotiveModel.LengthM).

  3) Locomotive availability at p_start_date
     - The locomotive cannot already be assigned to ANY train active at that
       date (TrainLocomotive where StartDate <= p_start_date and
       (EndDate is NULL or EndDate > p_start_date)).

  4) Current train composition at p_start_date
     - Counts the number of active locomotives in the train.
     - Counts the number of wagons currently in the train via TrainFreight and
       FreightWagon active at p_start_date.

  5) Gauge compatibility (only if the train is not empty)
     - If the train already has locomotives and/or wagons at p_start_date, then
       there must exist at least one GaugeId that is supported by:
         a) the NEW locomotive, AND
         b) ALL active locomotives already in the train (if any), AND
         c) ALL wagons currently carried by the train (if any).
     - If the train has no active locomotives and no wagons at p_start_date,
       gauge validation is skipped.

  6) Maximum length validation
     - Computes:
         total_length =
            current_active_locomotive_length +
            new_locomotive_length +
            current_active_wagon_length
     - Raises an error if total_length > Train.MaxLength.

  7) Insert assignment
     - Inserts into TrainLocomotive using a MAX(id)+1 strategy.

ERRORS / EXCEPTIONS (RAISE_APPLICATION_ERROR)
  -20000  StartDate is required.
  -20001  Train not found.
  -20002  Locomotive not found.
  -20003  Locomotive already assigned to a train at the given date.
  -20004  Gauge incompatibility between new locomotive and current train composition.
  -20005  Train maximum length exceeded (capacity violation).
  -20099  Duplicate assignment detected (unique constraint violated).

    Author         /  ISEP ID / Date:
    Daniel Ribeiro / 1240688 / December 2025
  
===============================================================================
*/

ALTER SESSION SET current_schema = G313;

CREATE OR REPLACE FUNCTION associate_locomotive_with_train(
    p_locomotive_id         IN NUMBER,
    p_train_id              IN NUMBER,
    p_start_date            IN DATE
) RETURN SYS_REFCURSOR
IS 
    v_cur SYS_REFCURSOR;

    v_count NUMBER;

    -- train capacity
    v_train_maxlen NUMBER;

    -- current occupancy (meters)
    v_current_loco_length  NUMBER;
    v_current_wagon_length NUMBER;

    -- new loco length (meters)
    v_new_loco_length NUMBER;

    -- total (meters)
    v_total_len NUMBER;

    -- gauge counts
    v_num_locomotives NUMBER;
    v_num_wagons      NUMBER;

    -- new PK
    v_trainlocomotive_id NUMBER;

    BEGIN

    -- ==========================================================
    -- 0) BASIC INPUT
    -- ==========================================================
    
        IF p_start_date IS NULL THEN
            RAISE_APPLICATION_ERROR(-20000, 'StartDate is required.');
        END IF;
    
    -- ==========================================================
    -- 1) TRAIN EXISTS + GET MAX LENGTH
    -- ==========================================================
    BEGIN
        SELECT MaxLength
          INTO v_train_maxlen
          FROM Train
         WHERE TrainId = p_train_id;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20001, 'Train not found: ' || p_train_id);
    END;


    -- ==========================================================
    -- 2) LOCOMOTIVE EXISTS + GET NEW LOCO LENGTH
    -- ==========================================================
    BEGIN
        SELECT lm.LengthM
          INTO v_new_loco_length
          FROM Locomotive l
          JOIN LocomotiveModel lm
            ON lm.ModelId = l.ModelId
         WHERE l.LocoId = p_locomotive_id;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20002, 'Locomotive not found: ' || p_locomotive_id);
    END;

    
    -- ==========================================================
    -- 3) LOCOMOTIVE AVAILABLE AT START DATE 
    -- (must not be attached to another train at that date)
    -- ==========================================================   

    SELECT COUNT(*)
    INTO v_count
    FROM TrainLocomotive tl
    WHERE tl.locoId = p_locomotive_id
        AND tl.StartDate <= p_start_date
        AND (tl.EndDate IS NULL OR tl.EndDate > p_start_date);

    IF v_count > 0 THEN
        RAISE_APPLICATION_ERROR(-20003,
            'Locomotive ' || p_locomotive_id ||
            ' is already assigned to a train at ' || TO_CHAR(p_start_date,'YYYY-MM-DD')
        );
    END IF;


    -- ==========================================================
    -- 4) COUNT CURRENT ACTIVE LOCOS + CURRENT ACTIVE WAGONS IN TRAIN
    -- ==========================================================

    -- active locomotives in the train at start date
    SELECT COUNT(DISTINCT tl.LocoId)
      INTO v_num_locomotives
      FROM TrainLocomotive tl
     WHERE tl.TrainId = p_train_id
       AND tl.StartDate <= p_start_date
       AND (tl.EndDate IS NULL OR tl.EndDate > p_start_date);

    -- active wagons currently carried by the train at start date
    -- (Train -> TrainFreight -> FreightWagon)
    SELECT COUNT(DISTINCT fw.WagonId)
      INTO v_num_wagons
      FROM TrainFreight tf
      JOIN FreightWagon fw
        ON fw.FreightId = tf.FreightId
     WHERE tf.TrainId = p_train_id
       AND tf.StartDate <= p_start_date
       AND (tf.EndDate IS NULL OR tf.EndDate > p_start_date)
       AND fw.StartDate <= p_start_date
       AND (fw.EndDate IS NULL OR fw.EndDate > p_start_date);


    -- ==========================================================
    -- 5) GAUGE COMPATIBILITY
    -- Rule:
    --   If train already has wagons OR locomotives at p_start_date,
    --   then we must have at least one gauge that is compatible with:
    --     - the NEW locomotive, and
    --     - ALL existing active locomotives (if any), and
    --     - ALL wagons currently in the train (if any)
    -- If train is empty (no locos and no wagons), skip gauge validation.
    -- ==========================================================

    IF (v_num_locomotives > 0 OR v_num_wagons > 0) THEN
        IF v_num_locomotives > 0 AND v_num_wagons > 0 THEN
            -- need intersection: (common gauges of existing locos) ∩ (common gauges of wagons) ∩ (new loco gauges)
                    SELECT COUNT(*)
                    INTO v_count
                    FROM (
                            -- common gauges across ALL existing active locos
                            SELECT lg.GaugeId
                            FROM TrainLocomotive tl
                            JOIN Locomotive l ON l.LocoId = tl.LocoId
                            JOIN LocoGauge lg ON lg.LocomotiveModelId = l.ModelId
                            WHERE tl.TrainId = p_train_id
                            AND tl.StartDate <= p_start_date
                            AND (tl.EndDate IS NULL OR tl.EndDate > p_start_date)
                            GROUP BY lg.GaugeId
                            HAVING COUNT(DISTINCT tl.LocoId) = v_num_locomotives
                        ) loco_common
                    JOIN (
                            -- common gauges across ALL wagons currently in train
                            SELECT wg.GaugeId
                            FROM TrainFreight tf
                            JOIN FreightWagon fw ON fw.FreightId = tf.FreightId
                            JOIN Wagon w         ON w.WagonId = fw.WagonId
                            JOIN WagonGauge wg   ON wg.WagonModelId = w.WagonModelId
                            WHERE tf.TrainId = p_train_id
                            AND tf.StartDate <= p_start_date
                            AND (tf.EndDate IS NULL OR tf.EndDate > p_start_date)
                            AND fw.StartDate <= p_start_date
                            AND (fw.EndDate IS NULL OR fw.EndDate > p_start_date)
                            GROUP BY wg.GaugeId
                            HAVING COUNT(DISTINCT fw.WagonId) = v_num_wagons
                        ) wagon_common
                        ON wagon_common.GaugeId = loco_common.GaugeId
                    JOIN (
                            -- gauges supported by the NEW locomotive
                            SELECT lg.GaugeId
                            FROM Locomotive l
                            JOIN LocoGauge lg ON lg.LocomotiveModelId = l.ModelId
                            WHERE l.LocoId = p_locomotive_id
                        ) new_loco_g
                        ON new_loco_g.GaugeId = loco_common.GaugeId;

                ELSIF v_num_locomotives > 0 AND v_num_wagons = 0 THEN
                    -- only need common gauge between existing locos and new loco
                    SELECT COUNT(*)
                    INTO v_count
                    FROM (
                            SELECT lg.GaugeId
                            FROM TrainLocomotive tl
                            JOIN Locomotive l ON l.LocoId = tl.LocoId
                            JOIN LocoGauge lg ON lg.LocomotiveModelId = l.ModelId
                            WHERE tl.TrainId = p_train_id
                            AND tl.StartDate <= p_start_date
                            AND (tl.EndDate IS NULL OR tl.EndDate > p_start_date)
                            GROUP BY lg.GaugeId
                            HAVING COUNT(DISTINCT tl.LocoId) = v_num_locomotives
                        ) loco_common
                    JOIN (
                            SELECT lg.GaugeId
                            FROM Locomotive l
                            JOIN LocoGauge lg ON lg.LocomotiveModelId = l.ModelId
                            WHERE l.LocoId = p_locomotive_id
                        ) new_loco_g
                        ON new_loco_g.GaugeId = loco_common.GaugeId;

                ELSE
                    -- v_num_locomotives = 0 AND v_num_wagons > 0
                    -- only need common gauge between wagons and new loco
                    SELECT COUNT(*)
                    INTO v_count
                    FROM (
                            SELECT wg.GaugeId
                            FROM TrainFreight tf
                            JOIN FreightWagon fw ON fw.FreightId = tf.FreightId
                            JOIN Wagon w         ON w.WagonId = fw.WagonId
                            JOIN WagonGauge wg   ON wg.WagonModelId = w.WagonModelId
                            WHERE tf.TrainId = p_train_id
                            AND tf.StartDate <= p_start_date
                            AND (tf.EndDate IS NULL OR tf.EndDate > p_start_date)
                            AND fw.StartDate <= p_start_date
                            AND (fw.EndDate IS NULL OR fw.EndDate > p_start_date)
                            GROUP BY wg.GaugeId
                            HAVING COUNT(DISTINCT fw.WagonId) = v_num_wagons
                        ) wagon_common
                    JOIN (
                            SELECT lg.GaugeId
                            FROM Locomotive l
                            JOIN LocoGauge lg ON lg.LocomotiveModelId = l.ModelId
                            WHERE l.LocoId = p_locomotive_id
                        ) new_loco_g
                        ON new_loco_g.GaugeId = wagon_common.GaugeId;
                END IF;

                IF v_count = 0 THEN
                    RAISE_APPLICATION_ERROR(-20004,
                        'Gauge incompatibility: no common gauge for new locomotive and current train composition.'
                    );
                END IF;
            END IF;
    
    -- ==========================================================
    -- 6) LENGTH CHECK (meters)
    -- total = current_loco + new_loco + current_wagons
    -- ==========================================================

    -- current loco length
    SELECT NVL(SUM(lm.LengthM), 0)
      INTO v_current_loco_length
      FROM TrainLocomotive tl
      JOIN Locomotive l       ON l.LocoId = tl.LocoId
      JOIN LocomotiveModel lm ON lm.ModelId = l.ModelId
     WHERE tl.TrainId = p_train_id
       AND tl.StartDate <= p_start_date
       AND (tl.EndDate IS NULL OR tl.EndDate > p_start_date);

    -- current wagon length (wagons currently in train through TrainFreight)
    SELECT NVL(SUM(wm.LengthMM) / 1000, 0)
      INTO v_current_wagon_length
      FROM TrainFreight tf
      JOIN FreightWagon fw ON fw.FreightId = tf.FreightId
      JOIN Wagon w         ON w.WagonId = fw.WagonId
      JOIN WagonModel wm   ON wm.WagonModelId = w.WagonModelId
     WHERE tf.TrainId = p_train_id
       AND tf.StartDate <= p_start_date
       AND (tf.EndDate IS NULL OR tf.EndDate > p_start_date)
       AND fw.StartDate <= p_start_date
       AND (fw.EndDate IS NULL OR fw.EndDate > p_start_date);

    v_total_len := v_current_loco_length + v_new_loco_length + v_current_wagon_length;

    IF v_total_len > v_train_maxlen THEN
        RAISE_APPLICATION_ERROR(-20005,
            'Train maximum length exceeded. MaxLength=' || v_train_maxlen ||
            ' TotalLength=' || v_total_len
        );
    END IF;

    -- ==========================================================
    -- 7) INSERT TrainLocomotive
    -- ==========================================================

    SELECT NVL(MAX(tl.TrainLocomotiveId), 0) + 1
      INTO v_trainlocomotive_id
      FROM TrainLocomotive tl;

    INSERT INTO TrainLocomotive (
        TrainLocomotiveId,
        TrainId,
        LocoId,
        StartDate,
        EndDate
    ) VALUES (
        v_trainlocomotive_id,
        p_train_id,
        p_locomotive_id,
        p_start_date,
        NULL
    );

    -- ==========================================================
    -- 8) RETURN CURSOR
    -- ==========================================================
    OPEN v_cur FOR
        SELECT v_trainlocomotive_id AS TrainLocomotiveId,
               p_train_id          AS TrainId,
               p_locomotive_id     AS LocoId,
               p_start_date        AS StartDate
          FROM dual;

    RETURN v_cur;

EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        RAISE_APPLICATION_ERROR(-20099, 'Duplicate assignment detected (unique constraint violated).');
END associate_locomotive_with_train;
/

    --=========================
    -- TESTING ASSOCIATE LOCOMOTIVE WITH A TRAIN
    --=========================

    --=========================
    -- TEST 1: SUCCESS CASE/ HAPPY PATH
    --=========================

    DECLARE
    v_cur   SYS_REFCURSOR;
    v_trainlocomotive_id NUMBER;
    v_train_id  NUMBER;
    v_locomotive_id  NUMBER;
    v_start_date    DATE;

    v_rows  NUMBER := 0;
    BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 1 - HAPPY PATH: new train 9999 + attach new Locomotive 666');

    SAVEPOINT sp_test;

    -- 1) Insert a new train for this test
    INSERT INTO Train (TrainId, CorporationId, Code, MaxLength)
    VALUES (9999, 2, 'AAA', 100);

    INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Name)
    VALUES (666, 2, 1, 2025, 100, 'Test Loco 666');

    DBMS_OUTPUT.PUT_LINE('  Inserted TrainId=9999, MaxLength=100');
    DBMS_OUTPUT.PUT_LINE('  Inserted LocomotiveId=666, ModelId=1, Length 19,2m, compatible gauge: 1668/1000');

    -- 2) Call the function (attach locomotive)
    v_cur := associate_locomotive_with_train(
                p_locomotive_id => 666,
                p_train_id      => 9999,
                p_start_date    => TO_DATE('2025-12-25','YYYY-MM-DD')
            );

    -- 3) Assert cursor returns exactly 1 row
    LOOP
        FETCH v_cur INTO v_trainlocomotive_id, v_train_id, v_locomotive_id, v_start_date;
        EXIT WHEN v_cur%NOTFOUND;
        v_rows := v_rows + 1;

        IF v_train_id != 9999 OR v_locomotive_id != 666 THEN
        RAISE_APPLICATION_ERROR(-20998,
            'FAIL: returned unexpected ids. TrainId='||v_train_id||' LocoId='||v_locomotive_id);
        END IF;
    END LOOP;

    CLOSE v_cur;

    IF v_rows != 1 THEN
        RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected 1 row in cursor, got ' || v_rows);
    END IF;

    DBMS_OUTPUT.PUT_LINE('  PASS: cursor returned 1 row.');
    DBMS_OUTPUT.PUT_LINE('     TrainLocomotiveId='||v_trainlocomotive_id||' TrainId='||v_train_id||' LocoId='||v_locomotive_id||
                        ' StartDate='||TO_CHAR(v_start_date,'YYYY-MM-DD'));

    -- 4) Roll back everything (train insert + function insert)
    ROLLBACK TO sp_test;

    EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('  FAIL: ' || SQLERRM);
        BEGIN
        IF v_cur%ISOPEN THEN CLOSE v_cur; END IF;
        EXCEPTION WHEN OTHERS THEN NULL; END;
        ROLLBACK TO sp_test;
    END;
    /

    ---=========================
    -- TEST 2: FAIL CASE - TRAIN NOT FOUND
    --=========================

    DECLARE
    v_cur SYS_REFCURSOR;
    BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 2 - FAIL: train not found (expect ORA-20001)');

    SAVEPOINT sp_test;

    BEGIN
        v_cur := associate_locomotive_with_train(
                p_locomotive_id => 666, -- any value; train check happens first
                p_train_id      => 999999, -- non-existing train
                p_start_date    => TO_DATE('2025-12-25','YYYY-MM-DD')
                );

        -- If it returned a cursor, close it (unexpected)
        IF v_cur%ISOPEN THEN
        CLOSE v_cur;
        END IF;

        RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected -20001 but function succeeded');

    EXCEPTION
        WHEN OTHERS THEN
        IF SQLCODE = -20001 THEN
            DBMS_OUTPUT.PUT_LINE('  PASS: blocked as expected -> ' || SQLERRM);
        ELSE
            DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20001, got ' || SQLCODE);
            DBMS_OUTPUT.PUT_LINE('       ' || SQLERRM);
            RAISE;
        END IF;
    END;

    ROLLBACK TO sp_test;

    EXCEPTION
    WHEN OTHERS THEN
        BEGIN
        IF v_cur%ISOPEN THEN CLOSE v_cur; END IF;
        EXCEPTION WHEN OTHERS THEN NULL; END;
        ROLLBACK TO sp_test;
    END;
    /

    --=========================
    -- TEST 3: FAIL CASE - LOCOMOTIVE NOT FOUND
    --=========================

    DECLARE
    v_cur SYS_REFCURSOR;
    BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 3 - FAIL: locomotive not found (expect ORA-20002)');

    SAVEPOINT sp_test;

    -- create a valid train so we reach the locomotive validation
    INSERT INTO Train (TrainId, CorporationId, Code, MaxLength)
    VALUES (9998, 2, 'AAB', 100);

    BEGIN
        v_cur := associate_locomotive_with_train(
                p_locomotive_id => 999999, -- non-existing loco
                p_train_id      => 9998,   -- existing train
                p_start_date    => TO_DATE('2025-12-25','YYYY-MM-DD')
                );

        IF v_cur%ISOPEN THEN
        CLOSE v_cur;
        END IF;

        RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected -20002 but function succeeded');

    EXCEPTION
        WHEN OTHERS THEN
        IF SQLCODE = -20002 THEN
            DBMS_OUTPUT.PUT_LINE('  PASS: blocked as expected -> ' || SQLERRM);
        ELSE
            DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20002, got ' || SQLCODE);
            DBMS_OUTPUT.PUT_LINE('       ' || SQLERRM);
            RAISE;
        END IF;
    END;

    ROLLBACK TO sp_test;

    EXCEPTION
    WHEN OTHERS THEN
        BEGIN
        IF v_cur%ISOPEN THEN CLOSE v_cur; END IF;
        EXCEPTION WHEN OTHERS THEN NULL; END;
        ROLLBACK TO sp_test;
    END;
    /

    --=========================
    -- TEST 4: FAIL CASE - LOCOMOTIVE NOT AVAILABLE AT START DATE
    --=========================


DECLARE
  v_cur SYS_REFCURSOR;

  v_trainlocomotive_id NUMBER;
  v_train_id           NUMBER;
  v_locomotive_id      NUMBER;
  v_start_date         DATE;

  v_rows NUMBER;

  PROCEDURE close_cur IS
  BEGIN
    IF v_cur%ISOPEN THEN
      CLOSE v_cur;
    END IF;
  EXCEPTION
    WHEN OTHERS THEN NULL;
  END;

BEGIN
  DBMS_OUTPUT.PUT_LINE('TEST 4 - FAIL CASE: LOCOMOTIVE NOT AVAILABLE AT START DATE');
  SAVEPOINT sp_test;

  -- Setup
  INSERT INTO Train (TrainId, CorporationId, Code, MaxLength)
  VALUES (9101, 2, 'TST_A', 200);

  INSERT INTO Train (TrainId, CorporationId, Code, MaxLength)
  VALUES (9102, 2, 'TST_B', 200);

  INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Name, Nmber)
  VALUES (666, 2, 1, 2025, 100, 'Test Loco 666', 'T666');

  -- Step 1: attach (success)
  DBMS_OUTPUT.PUT_LINE('  Step 1: attach Loco 666 to Train 9101 at 2025-12-25 (expect SUCCESS)');
  v_rows := 0;

  v_cur := associate_locomotive_with_train(666, 9101, TO_DATE('2025-12-25','YYYY-MM-DD'));
  LOOP
    FETCH v_cur INTO v_trainlocomotive_id, v_train_id, v_locomotive_id, v_start_date;
    EXIT WHEN v_cur%NOTFOUND;
    v_rows := v_rows + 1;
  END LOOP;
  close_cur;

  IF v_rows != 1 THEN
    RAISE_APPLICATION_ERROR(-20998, 'FAIL step 1: expected 1 row, got '||v_rows);
  END IF;

  -- Step 2: attach again same day (fail -20003)
  DBMS_OUTPUT.PUT_LINE('  Step 2: attach same loco to Train 9102 at 2025-12-25 (expect ORA-20003)');
  BEGIN
    v_cur := associate_locomotive_with_train(666, 9102, TO_DATE('2025-12-25','YYYY-MM-DD'));
    close_cur;
    RAISE_APPLICATION_ERROR(-20998, 'FAIL step 2: expected -20003 but succeeded');
  EXCEPTION
    WHEN OTHERS THEN
      close_cur;
      IF SQLCODE = -20003 THEN
        DBMS_OUTPUT.PUT_LINE('    PASS step 2: blocked -> '||SQLERRM);
      ELSE
        DBMS_OUTPUT.PUT_LINE('    FAIL step 2: expected -20003 got '||SQLCODE||' '||SQLERRM);
        RAISE;
      END IF;
  END;

  -- Step 3: set EndDate (exclusive)
  DBMS_OUTPUT.PUT_LINE('  Step 3: set EndDate=2025-12-31 (exclusive, loco free starting 2025-12-31)');
  UPDATE TrainLocomotive
     SET EndDate = TO_DATE('2025-12-31','YYYY-MM-DD')
   WHERE TrainId = 9101
     AND LocoId  = 666
     AND StartDate = TO_DATE('2025-12-25','YYYY-MM-DD');

  IF SQL%ROWCOUNT != 1 THEN
    RAISE_APPLICATION_ERROR(-20998, 'FAIL step 3: expected update 1 row, updated '||SQL%ROWCOUNT);
  END IF;

  -- Step 4: try again at old start date (still fail)
  DBMS_OUTPUT.PUT_LINE('  Step 4: attach to Train 9102 at 2025-12-25 again (expect ORA-20003)');
  BEGIN
    v_cur := associate_locomotive_with_train(666, 9102, TO_DATE('2025-12-25','YYYY-MM-DD'));
    close_cur;
    RAISE_APPLICATION_ERROR(-20998, 'FAIL step 4: expected -20003 but succeeded');
  EXCEPTION
    WHEN OTHERS THEN
      close_cur;
      IF SQLCODE = -20003 THEN
        DBMS_OUTPUT.PUT_LINE('    PASS step 4: blocked -> '||SQLERRM);
      ELSE
        DBMS_OUTPUT.PUT_LINE('    FAIL step 4: expected -20003 got '||SQLCODE||' '||SQLERRM);
        RAISE;
      END IF;
  END;

  -- Step 5: try again exactly on EndDate (should allow now)
  DBMS_OUTPUT.PUT_LINE('  Step 5: attach to Train 9102 at 2025-12-31 (expect SUCCESS)');
  v_rows := 0;

  v_cur := associate_locomotive_with_train(666, 9102, TO_DATE('2025-12-31','YYYY-MM-DD'));
  LOOP
    FETCH v_cur INTO v_trainlocomotive_id, v_train_id, v_locomotive_id, v_start_date;
    EXIT WHEN v_cur%NOTFOUND;
    v_rows := v_rows + 1;
  END LOOP;
  close_cur;

  IF v_rows != 1 THEN
    RAISE_APPLICATION_ERROR(-20998, 'FAIL step 5: expected 1 row, got '||v_rows);
  END IF;

  DBMS_OUTPUT.PUT_LINE('    PASS step 5: succeeded on EndDate as expected');

  ROLLBACK TO sp_test;
  DBMS_OUTPUT.PUT_LINE('  DONE: rolled back.');

EXCEPTION
  WHEN OTHERS THEN
    close_cur;
    ROLLBACK TO sp_test;
    DBMS_OUTPUT.PUT_LINE('  TEST FAILED: '||SQLERRM);
    RAISE;
END;

/

    --=========================
    -- TEST 5: FAIL CASE - GAUGE INCOMPATIBILITY (because of existing locomotive)
    --=========================

    DECLARE
    v_cur SYS_REFCURSOR;

    v_tl_id NUMBER;
    v_t_id  NUMBER;
    v_l_id  NUMBER;
    v_sd    DATE;

    PROCEDURE close_cur IS
    BEGIN
        IF v_cur%ISOPEN THEN
        CLOSE v_cur;
        END IF;
    EXCEPTION
        WHEN OTHERS THEN NULL;
    END;

    BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 5 - FAIL: Gauge incompatibility due to existing locomotive (expect ORA-20004)');
    SAVEPOINT sp_test;

    --------------------------------------------------------------------
    -- 1) Insert train (like TEST 1)
    --------------------------------------------------------------------
    INSERT INTO Train (TrainId, CorporationId, Code, MaxLength)
    VALUES (9999, 2, 'AAA', 100);

    --------------------------------------------------------------------
    -- 2) Insert initial locomotive (like TEST 1): supports gaugeid 1 and 2, not 3
    --------------------------------------------------------------------
    INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Name, Nmber)
    VALUES (666, 2, 1, 2025, 100, 'Test Loco 666', 'T666');

    --------------------------------------------------------------------
    -- 3) Force ModelId=2 to ONLY allow GaugeId=3
    --    (remove gauge 1, ensure gauge 3 exists)
    --------------------------------------------------------------------
    DELETE FROM LocoGauge
    WHERE LocomotiveModelId = 2
        AND GaugeId = 1;

    --------------------------------------------------------------------
    -- 4) Insert new locomotive with ModelId=2 (now only GaugeId=3)
    --------------------------------------------------------------------
    INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Name, Nmber)
    VALUES (667, 2, 2, 2025, 100, 'Test Loco 667 (Model 2, only Gauge 3)', 'T667');

    --------------------------------------------------------------------
    -- 5) Associate initial locomotive to the train (train empty -> should succeed)
    --------------------------------------------------------------------
    DBMS_OUTPUT.PUT_LINE('  Step A: attach Loco 666 to Train 9999 (expect SUCCESS)');
    v_cur := associate_locomotive_with_train(666, 9999, TO_DATE('2025-12-25','YYYY-MM-DD'));
    close_cur;

    --------------------------------------------------------------------
    -- 6) Try to associate new locomotive to same train (should FAIL -20004)
    --------------------------------------------------------------------
    DBMS_OUTPUT.PUT_LINE('  Step B: attach Loco 667 to Train 9999 (expect ORA-20004)');
    BEGIN
        v_cur := associate_locomotive_with_train(667, 9999, TO_DATE('2025-12-25','YYYY-MM-DD'));
        close_cur;

        DBMS_OUTPUT.PUT_LINE('  FAIL: expected ORA-20004 but succeeded unexpectedly.');
        RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected gauge incompatibility but function succeeded');
    EXCEPTION
        WHEN OTHERS THEN
        close_cur;
        IF SQLCODE = -20004 THEN
            DBMS_OUTPUT.PUT_LINE('  PASS: blocked as expected -> ' || SQLERRM);
        ELSE
            DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20004, got ' || SQLCODE);
            DBMS_OUTPUT.PUT_LINE('       ' || SQLERRM);
            RAISE;
        END IF;
    END;

    ROLLBACK TO sp_test;
    DBMS_OUTPUT.PUT_LINE('  DONE: rolled back.');
    END;
    /

    --=========================
    -- TEST 6: FAIL CASE - GAUGE INCOMPATIBILITY (because of existing wagons)
    --=========================

-- insert the same train and locomotive as in TEST 1
-- remove gauge id 1 from wagonmodelid 1104
-- insert gauge id 3 to wagonmodelid 1104
-- associate freightid 2007 to train 9999 (which has wagons of models 14, 15 and 16)
-- try to associate locomotive id 666 to train 9999 (should fail incompatible gauge - locomotive supports gauge 1 and 2 only)

    DECLARE
    v_cur SYS_REFCURSOR;

    -- for reading result cursors safely (both functions return SYS_REFCURSOR)
    v1 NUMBER; v2 NUMBER; v3 NUMBER; v4 NUMBER;

    PROCEDURE close_cur IS
    BEGIN
        IF v_cur%ISOPEN THEN
        CLOSE v_cur;
        END IF;
    EXCEPTION
        WHEN OTHERS THEN NULL;
    END;

    BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 6 - FAILCASE: Gauge incompatibility due to existing wagons (expect ORA-20004)');
    SAVEPOINT sp_test;

    --------------------------------------------------------------------
    -- 1) Insert the same train as TEST 1
    --------------------------------------------------------------------
    INSERT INTO Train (TrainId, CorporationId, Code, MaxLength)
    VALUES (9999, 2, 'AAA', 100);

    --------------------------------------------------------------------
    -- 2) Insert the same locomotive as TEST 1 (ModelId=1 => gauges 1 and 2)
    --------------------------------------------------------------------
    INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Name, Nmber)
    VALUES (666, 2, 1, 2025, 100, 'Test Loco 666 (gauges 1/2)', 'T666');

    --------------------------------------------------------------------
    -- 3) Force wagon model 1104 to ONLY allow GaugeId=3
    --   
    --------------------------------------------------------------------
    DELETE FROM WagonGauge WHERE WagonModelId IN (1104);

    INSERT INTO WagonGauge (WagonModelId, GaugeId) VALUES (1104, 3);


    DBMS_OUTPUT.PUT_LINE('  Wagon model 1104 now only supports GaugeId=3');

    --------------------------------------------------------------------
    -- 4) Associate freight 2007 to train 9999 (loads wagons into train)
    --------------------------------------------------------------------
    DBMS_OUTPUT.PUT_LINE('  Step A: attach Freight 2007 to Train 9999 (expect SUCCESS)');
    v_cur := associate_freight_with_train(2007, 9999, TO_DATE('2025-12-25','YYYY-MM-DD'));

    -- consume/close cursor (it returns 1 row per wagon)
    LOOP
        FETCH v_cur INTO v1, v2, v3, v4;
        EXIT WHEN v_cur%NOTFOUND;
    END LOOP;
    close_cur;

    --------------------------------------------------------------------
    -- 5) Now try to associate locomotive 666 to the same train
    --    Expect failure: wagons only GaugeId=3, loco only GaugeId=1/2
    --------------------------------------------------------------------
    DBMS_OUTPUT.PUT_LINE('  Step B: attach Loco 666 to Train 9999 (expect ORA-20004)');
    BEGIN
        v_cur := associate_locomotive_with_train(666, 9999, TO_DATE('2025-12-25','YYYY-MM-DD'));

        -- if it succeeds unexpectedly, close and fail
        close_cur;
        DBMS_OUTPUT.PUT_LINE('  FAIL: expected ORA-20004 but succeeded unexpectedly.');
        RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected gauge incompatibility but function succeeded');

    EXCEPTION
        WHEN OTHERS THEN
        close_cur;
        IF SQLCODE = -20004 THEN
            DBMS_OUTPUT.PUT_LINE('  PASS: blocked as expected -> ' || SQLERRM);
        ELSE
            DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20004, got ' || SQLCODE);
            DBMS_OUTPUT.PUT_LINE('       ' || SQLERRM);
            RAISE;
        END IF;
    END;

    --------------------------------------------------------------------
    -- rollback everything
    --------------------------------------------------------------------
    ROLLBACK TO sp_test;
    DBMS_OUTPUT.PUT_LINE('  DONE: rolled back.');
    END;
    /

    --=========================
    -- TEST 7: FAIL CASE - TRAIN MAX LENGTH EXCEEDED (because of existing locomotives)
    --=========================

    -- Train 9999 MaxLength=30
    -- Loco 666 length=19.2
    -- Loco 667 length=19.2
    -- First attach 666 -> OK (19.2 <= 30)
    -- Then attach 667 -> FAIL -20005 (19.2 + 19.2 = 38.4 > 30)

    DECLARE
    v_cur SYS_REFCURSOR;

    -- dummy fetch vars for returned cursor (1 row)
    v_tl_id NUMBER;
    v_train NUMBER;
    v_loco  NUMBER;
    v_dt    DATE;

    PROCEDURE close_cur IS
    BEGIN
        IF v_cur%ISOPEN THEN CLOSE v_cur; END IF;
    EXCEPTION WHEN OTHERS THEN NULL;
    END;
    BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 7 - FAIL: Length exceeded due to existing locomotives (expect ORA-20005)');
    SAVEPOINT sp_test;

    -- Setup train with low max length
    INSERT INTO Train (TrainId, CorporationId, Code, MaxLength)
    VALUES (9999, 2, 'AAA', 30);

    -- Insert two locos (same model/gauges so gauge check will pass)
    INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Name, Nmber)
    VALUES (666, 2, 1, 2025, 100, 'Test Loco 666', 'T666');

    INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Name, Nmber)
    VALUES (667, 2, 1, 2025, 100, 'Test Loco 667', 'T667');

    -- Step A: attach first loco -> expect SUCCESS
    DBMS_OUTPUT.PUT_LINE('  Step A: attach Loco 666 (expect SUCCESS)');
    v_cur := associate_locomotive_with_train(666, 9999, TO_DATE('2025-12-25','YYYY-MM-DD'));
    FETCH v_cur INTO v_tl_id, v_train, v_loco, v_dt;
    close_cur;

    -- Step B: attach second loco -> expect FAIL -20005 (length exceeded)
    DBMS_OUTPUT.PUT_LINE('  Step B: attach Loco 667 (expect ORA-20005)');
    BEGIN
        v_cur := associate_locomotive_with_train(667, 9999, TO_DATE('2025-12-25','YYYY-MM-DD'));
        close_cur;

        DBMS_OUTPUT.PUT_LINE('  FAIL: expected ORA-20005 but succeeded unexpectedly.');
        RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected length error but function succeeded');
    EXCEPTION
        WHEN OTHERS THEN
        close_cur;
        IF SQLCODE = -20005 THEN
            DBMS_OUTPUT.PUT_LINE('  PASS: blocked as expected -> ' || SQLERRM);
        ELSE
            DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20005, got ' || SQLCODE);
            DBMS_OUTPUT.PUT_LINE('       ' || SQLERRM);
            RAISE;
        END IF;
    END;

    ROLLBACK TO sp_test;
    DBMS_OUTPUT.PUT_LINE('  DONE: rolled back.');
    END;
    /

    --------------------------------
    -- TEST 8: FAIL CASE - TRAIN MAX LENGTH EXCEEDED (because of existing wagons)
    --=========================
    -- Train 9999 MaxLength=60
    -- Freight 2007 loads wagons total ~42.12m
    -- New loco length=19.2m
    -- Total ~61.32m > 60 -> expect ORA-20005

    DECLARE
    v_cur SYS_REFCURSOR;


    PROCEDURE close_cur IS
    BEGIN
        IF v_cur%ISOPEN THEN CLOSE v_cur; END IF;
    EXCEPTION WHEN OTHERS THEN NULL;
    END;
    BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 8 - FAILCASE: Length exceeded due to existing wagons (expect ORA-20005)');
    SAVEPOINT sp_test;

    -- Train with maxlen 60
    INSERT INTO Train (TrainId, CorporationId, Code, MaxLength)
    VALUES (9999, 2, 'AAA', 60);

    -- Insert locomotive that would be added later
    INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Name, Nmber)
    VALUES (666, 2, 1, 2025, 100, 'Test Loco 666', 'T666');

    -- Step A: load wagons into train via freight 2007 -> expect SUCCESS
    DBMS_OUTPUT.PUT_LINE('  Step A: attach Freight 2007 to Train 9999 (expect SUCCESS)');
    v_cur := associate_freight_with_train(2007, 9999, TO_DATE('2025-12-25','YYYY-MM-DD'));

    -- consume cursor
    close_cur;

    -- Step B: now try adding locomotive -> expect -20005 because 42.12 + 19.2 > 60
    DBMS_OUTPUT.PUT_LINE('  Step B: attach Loco 666 to Train 9999 (expect ORA-20005)');
    BEGIN
        v_cur := associate_locomotive_with_train(666, 9999, TO_DATE('2025-12-25','YYYY-MM-DD'));
        close_cur;

        DBMS_OUTPUT.PUT_LINE('  FAIL: expected ORA-20005 but succeeded unexpectedly.');
        RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected length error but function succeeded');
    EXCEPTION
        WHEN OTHERS THEN
        close_cur;
        IF SQLCODE = -20005 THEN
            DBMS_OUTPUT.PUT_LINE('  PASS: blocked as expected -> ' || SQLERRM);
        ELSE
            DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20005, got ' || SQLCODE);
            DBMS_OUTPUT.PUT_LINE('       ' || SQLERRM);
            RAISE;
        END IF;
    END;

    ROLLBACK TO sp_test;
    DBMS_OUTPUT.PUT_LINE('  DONE: rolled back.');
    END;
    /

--=========================
-- TEST 9: FAIL CASE - START DATE IS NULL
--=========================

DECLARE
  v_cur SYS_REFCURSOR;
BEGIN
  DBMS_OUTPUT.PUT_LINE('TEST 9 - FAIL CASE: start date is NULL (expect ORA-20000)');
  SAVEPOINT sp_test;

  -- 1) Insert a new train for this test
  INSERT INTO Train (TrainId, CorporationId, Code, MaxLength)
  VALUES (9999, 2, 'AAA', 100);

  INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Name, Nmber)
  VALUES (666, 2, 1, 2025, 100, 'Test Loco 666', 'T666');

  BEGIN
    v_cur := associate_locomotive_with_train(666, 9999, NULL); -- null start date

    IF v_cur%ISOPEN THEN
      CLOSE v_cur;
    END IF;

    RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected -20000 but function succeeded');
  EXCEPTION
    WHEN OTHERS THEN
      IF SQLCODE = -20000 THEN
        DBMS_OUTPUT.PUT_LINE('  PASS: blocked as expected -> ' || SQLERRM);
      ELSE
        DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20000, got ' || SQLCODE);
        DBMS_OUTPUT.PUT_LINE('       ' || SQLERRM);
        RAISE;
      END IF;
  END;

  ROLLBACK TO sp_test;
END;
/

--=========================
-- END OF TESTS
--=========================
