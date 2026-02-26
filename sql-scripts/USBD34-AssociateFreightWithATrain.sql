/*==============================================================================
  USBD34-AssociateFreightWithATrain.sql
  ------------------------------------------------------------------------------
  Function : associate_freight_with_train
  Schema   : G313
  Purpose  :
    Associates a freight to a planned train on a given date by inserting a row
    into TrainFreight, after validating the business constraints.

  Business rules enforced (evaluated at p_start_date):
    1) Train must exist.
    2) Freight must exist AND be active at p_start_date:
         Freight.StartDate <= p_start_date
         AND (Freight.EndDate IS NULL OR Freight.EndDate > p_start_date)
    3) Freight must be available at p_start_date (no collision with TrainFreight):
         The function inserts TrainFreight with EndDate = NULL (open-ended),
         so the new interval is [p_start_date, +∞).
         It is NOT allowed to create this interval if there is any existing
         TrainFreight row for the same FreightId whose interval overlaps
         [p_start_date, +∞), i.e. any row where:
             (EndDate IS NULL OR EndDate > p_start_date)
         (this blocks both:
            - an existing assignment starting before p_start_date and still active, and
            - an assignment that starts after p_start_date and is open-ended or extends beyond it)
    4) Freight must have at least one wagon active at p_start_date.
    5) Gauge compatibility:
        - If train has active locomotives OR already has wagons in train,
        -- require at least one GaugeId common to:
        -- (ALL active train locos, if any)
        -- AND (ALL active wagons already in train, if any)
        -- AND (ALL active wagons in the new freight)
        -- If train has no locos and no wagons -> skip.
    6) Maximum length (meters):
       (existing train wagons length at p_start_date)
       + (existing train locomotives length at p_start_date)
       + (new freight wagons length at p_start_date)
       must be <= Train.MaxLength.

  Parameters:
    p_freight_id  (IN NUMBER) - Freight identifier to associate.
    p_train_id    (IN NUMBER) - Train identifier to receive the freight.
    p_start_date  (IN DATE)   - Start date to plan the association (stored in TrainFreight.StartDate).

  Returns:
    SYS_REFCURSOR with one row per wagon in the freight (active at p_start_date),
    returning:
      TrainFreightId, TrainId, FreightId, WagonId

  Side effects:
    - Inserts one row into TrainFreight with StartDate = p_start_date and EndDate = NULL.
    - Locks the Freight row (SELECT ... FOR UPDATE) to reduce concurrent race conditions.

  Exceptions / error codes:
    -20000 : StartDate is required
    -20001 : Train not found
    -20002 : Freight not found or not active at p_start_date
    -20003 : Freight not available due to collision with an existing TrainFreight interval
    -20004 : Freight has no active wagons at p_start_date
    -20005 : Gauge incompatibility (no common gauge across required entities)
    -20006 : Train maximum length exceeded
    -20099 : Duplicate association detected (unique constraint violated)

 Author         / ISEP ID  / Date:
 Daniel Ribeiro / 1240688 / December 2025
==============================================================================*/


ALTER SESSION SET current_schema = G313;
/

CREATE OR REPLACE FUNCTION associate_freight_with_train(
    p_freight_id   IN NUMBER,
    p_train_id     IN NUMBER,
    p_start_date   IN DATE
) RETURN SYS_REFCURSOR
IS
    v_cur                    SYS_REFCURSOR;

    -- IDs / counters
    v_trainfreight_id        NUMBER;
    v_count                  NUMBER;

    -- Train capacity & length checks (meters)
    v_train_maxlen           NUMBER;
    v_current_wagons_len     NUMBER;
    v_current_loco_len       NUMBER;
    v_new_wagons_len         NUMBER;
    v_total_len              NUMBER;

    -- Freight validity window
    v_freight_start          DATE;
    v_freight_end            DATE;

    -- Gauge compatibility
    v_num_locomotives        NUMBER;
    v_num_train_wagons       NUMBER;
    v_num_wagons             NUMBER;
    v_num_new_wagons         NUMBER;

BEGIN
    --------------------------------------------------------------------
    -- 0) BASIC INPUT
    --------------------------------------------------------------------
    IF p_start_date IS NULL THEN
        RAISE_APPLICATION_ERROR(-20000, 'StartDate is required.');
    END IF;

    --------------------------------------------------------------------
    -- 1) TRAIN EXISTS + GET TRAIN MAX LENGTH
    --------------------------------------------------------------------
    BEGIN
        SELECT t.MaxLength
          INTO v_train_maxlen
          FROM Train t
         WHERE t.TrainId = p_train_id;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20001, 'Train not found: ' || p_train_id);
    END;

    --------------------------------------------------------------------
    -- 2) FREIGHT EXISTS + IS ACTIVE AT p_start_date
    --    Active means: Freight.StartDate <= p_start_date AND (EndDate IS NULL OR EndDate > p_start_date)
    --------------------------------------------------------------------
    BEGIN
        SELECT f.StartDate, f.EndDate
          INTO v_freight_start, v_freight_end
          FROM Freight f
         WHERE f.FreightId = p_freight_id
           AND f.StartDate <= p_start_date
           AND (f.EndDate IS NULL OR f.EndDate > p_start_date)
         FOR UPDATE;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20002,
                'Freight not found or not active at ' || TO_CHAR(p_start_date,'YYYY-MM-DD') ||
                ': ' || p_freight_id
            );
    END;

    --------------------------------------------------------------------
    -- 3) FREIGHT AVAILABILITY (NO COLLISION WITH EXISTING TrainFreight)
    --    Since we insert EndDate = NULL, the new interval is [p_start_date, +infinity).
    --    Collision exists if ANY existing interval for the same freight extends beyond p_start_date:
    --      EndDate IS NULL OR EndDate > p_start_date
    --------------------------------------------------------------------
    SELECT COUNT(*)
      INTO v_count
      FROM TrainFreight tf
     WHERE tf.FreightId = p_freight_id
       AND (tf.EndDate IS NULL OR tf.EndDate > p_start_date);

    IF v_count > 0 THEN
        RAISE_APPLICATION_ERROR(
            -20003,
            'Freight ' || p_freight_id || ' is already scheduled/assigned to a train overlapping date ' ||
            TO_CHAR(p_start_date,'YYYY-MM-DD')
        );
    END IF;

    --------------------------------------------------------------------
    -- 4) FREIGHT MUST HAVE AT LEAST 1 ACTIVE WAGON AT p_start_date
    --------------------------------------------------------------------
    SELECT COUNT(DISTINCT fw.WagonId)
      INTO v_num_wagons
      FROM FreightWagon fw
     WHERE fw.FreightId = p_freight_id
       AND fw.StartDate <= p_start_date
       AND (fw.EndDate IS NULL OR fw.EndDate > p_start_date);

    IF v_num_wagons = 0 THEN
        RAISE_APPLICATION_ERROR(-20004, 'No wagons associated with freight ' || p_freight_id || ' at that date.');
    END IF;

    --------------------------------------------------------------------
    -- 5) GAUGE COMPATIBILITY (train locomotives vs freight wagons) at p_start_date
    --   - If train has active locomotives OR already has wagons in train,
    --     require at least one GaugeId common to:
    --        (ALL active train locos, if any)
    --        AND (ALL active wagons already in train, if any)
    --        AND (ALL active wagons in the new freight)
    --   - If train has no locos and no wagons -> skip.
    --------------------------------------------------------------------
    
    -- Count active locomotives in the train at p_start_date
    SELECT COUNT(DISTINCT tl.LocoId)
        INTO v_num_locomotives
        FROM TrainLocomotive tl
    WHERE tl.TrainId = p_train_id
        AND tl.StartDate <= p_start_date
        AND (tl.EndDate IS NULL OR tl.EndDate > p_start_date);

    -- Count active wagons already in the train at p_start_date
    SELECT COUNT(DISTINCT fw_train.FreightWagonId)
        INTO v_num_train_wagons
        FROM TrainFreight tf_train
    JOIN FreightWagon fw_train
        ON fw_train.FreightId = tf_train.FreightId
        WHERE tf_train.TrainId = p_train_id
        AND tf_train.StartDate <= p_start_date
        AND (tf_train.EndDate IS NULL OR tf_train.EndDate > p_start_date)
        AND fw_train.StartDate <= p_start_date
        AND (fw_train.EndDate IS NULL OR fw_train.EndDate > p_start_date);

        SELECT COUNT(DISTINCT fw.FreightWagonId)
  INTO v_num_new_wagons
  FROM FreightWagon fw
 WHERE fw.FreightId = p_freight_id
   AND fw.StartDate <= p_start_date
   AND (fw.EndDate IS NULL OR fw.EndDate > p_start_date);

    IF v_num_locomotives > 0 OR v_num_train_wagons > 0 THEN

    WITH train_loco_common AS (
        SELECT lg.GaugeId
          FROM TrainLocomotive tl
          JOIN Locomotive l  ON l.LocoId = tl.LocoId
          JOIN LocoGauge lg  ON lg.LocomotiveModelId = l.ModelId
         WHERE tl.TrainId = p_train_id
           AND tl.StartDate <= p_start_date
           AND (tl.EndDate IS NULL OR tl.EndDate > p_start_date)
         GROUP BY lg.GaugeId
        HAVING COUNT(DISTINCT tl.LocoId) = v_num_locomotives
    ),

    train_wagon_common AS (
        SELECT wg.GaugeId
          FROM TrainFreight tf_train
          JOIN FreightWagon fw_train ON fw_train.FreightId = tf_train.FreightId
          JOIN Wagon w_train         ON w_train.WagonId = fw_train.WagonId
          JOIN WagonGauge wg         ON wg.WagonModelId = w_train.WagonModelId
         WHERE tf_train.TrainId = p_train_id
           AND tf_train.StartDate <= p_start_date
           AND (tf_train.EndDate IS NULL OR tf_train.EndDate > p_start_date)
           AND fw_train.StartDate <= p_start_date
           AND (fw_train.EndDate IS NULL OR fw_train.EndDate > p_start_date)
         GROUP BY wg.GaugeId
        HAVING COUNT(DISTINCT fw_train.FreightWagonId) = v_num_train_wagons
    ),
    freight_common AS (
        SELECT wg.GaugeId
          FROM FreightWagon fw
          JOIN Wagon w       ON w.WagonId = fw.WagonId
          JOIN WagonGauge wg ON wg.WagonModelId = w.WagonModelId
         WHERE fw.FreightId = p_freight_id
           AND fw.StartDate <= p_start_date
           AND (fw.EndDate IS NULL OR fw.EndDate > p_start_date)
         GROUP BY wg.GaugeId
        HAVING COUNT(DISTINCT fw.FreightWagonId) = v_num_new_wagons
    )
    SELECT COUNT(*)
      INTO v_count
      FROM freight_common fc
     WHERE (v_num_locomotives = 0 OR EXISTS (
              SELECT 1 FROM train_loco_common tlc
               WHERE tlc.GaugeId = fc.GaugeId
           ))
       AND (v_num_train_wagons = 0 OR EXISTS (
              SELECT 1 FROM train_wagon_common twc
               WHERE twc.GaugeId = fc.GaugeId
           ));

    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(
            -20005,
            'Gauge incompatibility: no gauge supports train (locos/wagons) and freight wagons at ' ||
            TO_CHAR(p_start_date,'YYYY-MM-DD')
        );
    END IF;

END IF;

    --------------------------------------------------------------------
    -- 6) LENGTH CHECK (meters)
    --    total = current train wagons + current train locos + new freight wagons
    --------------------------------------------------------------------

    -- Current wagons already in the train at p_start_date (through TrainFreight -> FreightWagon)
    SELECT NVL(SUM(wm.LengthMM) / 1000, 0)
      INTO v_current_wagons_len
      FROM TrainFreight tf
      JOIN FreightWagon fw ON fw.FreightId = tf.FreightId
      JOIN Wagon w         ON w.WagonId = fw.WagonId
      JOIN WagonModel wm   ON wm.WagonModelId = w.WagonModelId
     WHERE tf.TrainId = p_train_id
       AND tf.StartDate <= p_start_date
       AND (tf.EndDate IS NULL OR tf.EndDate > p_start_date)
       AND fw.StartDate <= p_start_date
       AND (fw.EndDate IS NULL OR fw.EndDate > p_start_date);

    -- Current locomotives already in the train at p_start_date
    SELECT NVL(SUM(lm.LengthM), 0)
      INTO v_current_loco_len
      FROM TrainLocomotive tl
      JOIN Locomotive l       ON l.LocoId = tl.LocoId
      JOIN LocomotiveModel lm ON lm.ModelId = l.ModelId
     WHERE tl.TrainId = p_train_id
       AND tl.StartDate <= p_start_date
       AND (tl.EndDate IS NULL OR tl.EndDate > p_start_date);

    -- New wagons being added with this freight (freight wagons active at p_start_date)
    SELECT NVL(SUM(wm.LengthMM) / 1000, 0)
      INTO v_new_wagons_len
      FROM FreightWagon fw
      JOIN Wagon w       ON w.WagonId = fw.WagonId
      JOIN WagonModel wm ON wm.WagonModelId = w.WagonModelId
     WHERE fw.FreightId = p_freight_id
       AND fw.StartDate <= p_start_date
       AND (fw.EndDate IS NULL OR fw.EndDate > p_start_date);

    v_total_len := v_current_wagons_len + v_current_loco_len + v_new_wagons_len;

    IF v_total_len > v_train_maxlen THEN
        RAISE_APPLICATION_ERROR(
            -20006,
            'Train maximum length exceeded. MaxLength=' || v_train_maxlen ||
            ' TotalLength=' || v_total_len ||
            ' (CurrentLocos=' || v_current_loco_len ||
            ', CurrentWagons=' || v_current_wagons_len ||
            ', NewWagons=' || v_new_wagons_len || ')'
        );
    END IF;

    --------------------------------------------------------------------
    -- 7) INSERT TrainFreight (StartDate = p_start_date, EndDate = NULL)
    --------------------------------------------------------------------
    SELECT NVL(MAX(tf.TrainFreightId), 0) + 1
      INTO v_trainfreight_id
      FROM TrainFreight tf;

    INSERT INTO TrainFreight (
        TrainFreightId,
        TrainId,
        FreightId,
        StartDate,
        EndDate
    ) VALUES (
        v_trainfreight_id,
        p_train_id,
        p_freight_id,
        p_start_date,
        NULL
    );

    --------------------------------------------------------------------
    -- 8) RETURN CURSOR (one row per wagon in the freight at p_start_date)
    --------------------------------------------------------------------
    OPEN v_cur FOR
        SELECT v_trainfreight_id AS TrainFreightId,
               p_train_id        AS TrainId,
               p_freight_id      AS FreightId,
               fw.WagonId        AS WagonId
          FROM FreightWagon fw
         WHERE fw.FreightId = p_freight_id
           AND fw.StartDate <= p_start_date
           AND (fw.EndDate IS NULL OR fw.EndDate > p_start_date)
         ORDER BY fw.WagonId;

    RETURN v_cur;

EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        RAISE_APPLICATION_ERROR(-20099, 'Duplicate association detected (unique constraint violated).');
END associate_freight_with_train;
/


    --=========================
    -- TESTING ASSOCIATE FREIGHT WITH A TRAIN
    --=========================

    --=========================
    -- TEST 1: SUCCESS CASE/ HAPPY PATH
    --=========================
    -- freightid 2007, with 3 wagons of the same model, with 14.04 lenghth each, and support 1668 gauge
    -- freight id 2007 free (no train associated yet)
    -- trainid 5421, with 1 locomotive with 19.2 m length, and support 1668/1000 gauge, with max length 750 m
    -- trainid with no freight associated yet


    DECLARE
    v_cur   SYS_REFCURSOR;
    v_tf    NUMBER;
    v_t     NUMBER;
    v_f     NUMBER;
    v_w     NUMBER;
    v_cnt   NUMBER := 0;
    v_start_date DATE;
    BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 1 - HAPPY PATH (expect 3 wagons)');

    SAVEPOINT sp_test;

    v_cur := associate_freight_with_train(2007, 5421, TO_DATE('2025-12-25','YYYY-MM-DD'));

    LOOP
        FETCH v_cur INTO v_tf, v_t, v_f, v_w;
        EXIT WHEN v_cur%NOTFOUND;
        v_cnt := v_cnt + 1;
    END LOOP;

    CLOSE v_cur;

    IF v_cnt != 3 THEN
        RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected 3 rows (wagons), got ' || v_cnt);
    END IF;


    DBMS_OUTPUT.PUT_LINE('  PASS: got 3 rows as expected');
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

    --=========================
    -- TEST 1A: HAPPY PATH
    -- TEST 1B: SAME FREIGHT TWICE (should fail on second call)
    --=========================

    DECLARE
    v_cur   SYS_REFCURSOR;
    v_tf    NUMBER;
    v_t     NUMBER;
    v_f     NUMBER;
    v_w     NUMBER;
    v_cnt   NUMBER;
    v_date  DATE := TO_DATE('2025-12-25','YYYY-MM-DD');

    PROCEDURE close_cur IS
    BEGIN
        IF v_cur%ISOPEN THEN
        CLOSE v_cur;
        END IF;
    EXCEPTION
        WHEN OTHERS THEN NULL;
    END;

    BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 1A - HAPPY PATH (expect 3 wagons)');
    SAVEPOINT sp_test;

    -- 1st insertion should succeed
    v_cur := associate_freight_with_train(2007, 5421, v_date);

    v_cnt := 0;
    LOOP
        FETCH v_cur INTO v_tf, v_t, v_f, v_w;
        EXIT WHEN v_cur%NOTFOUND;
        v_cnt := v_cnt + 1;

        -- basic field assertions for the returned cursor
        IF v_t <> 5421 OR v_f <> 2007 THEN
        RAISE_APPLICATION_ERROR(-20998,
            'FAIL: cursor returned unexpected ids. TrainId='||v_t||' FreightId='||v_f);
        END IF;
    END LOOP;
    close_cur;

    IF v_cnt != 3 THEN
        RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected 3 rows (wagons), got ' || v_cnt);
    END IF;

    DBMS_OUTPUT.PUT_LINE('  PASS: first insert OK, returned 3 wagons.');


    --=========================
    -- TEST 1B: try to insert SAME freight again (must fail)
    --=========================
    DBMS_OUTPUT.PUT_LINE('TEST 1B - SAME FREIGHT TWICE (expect ORA-20003)');

    BEGIN
        v_cur := associate_freight_with_train(2007, 5421, v_date);

        -- If it returns a cursor, it succeeded unexpectedly
        close_cur;
        RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected -20003 but second call succeeded');
    EXCEPTION
        WHEN OTHERS THEN
        close_cur;
        IF SQLCODE = -20003 THEN
            DBMS_OUTPUT.PUT_LINE('  PASS: blocked as expected -> ' || SQLERRM);
        ELSE
            DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20003, got ' || SQLCODE);
            DBMS_OUTPUT.PUT_LINE('       ' || SQLERRM);
            RAISE;
        END IF;
    END;

    -- cleanup
    ROLLBACK TO sp_test;
    DBMS_OUTPUT.PUT_LINE('DONE: rolled back.');

    EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('UNEXPECTED FAIL: ' || SQLERRM);
        close_cur;
        ROLLBACK TO sp_test;
    END;
    /


    --=========================
    -- TEST 2: FAIL CASE - FREIGHT ALREADY ATTACHED TO A TRAIN
    --=========================
    -- freightid 2001 already associated with trainid 5421


    DECLARE
    v_cur SYS_REFCURSOR;
    BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 2 - FAIL CASE: freight already attached (expect ORA-20003)');

    SAVEPOINT sp_test;

    BEGIN
        v_cur := associate_freight_with_train(2001, 5421, TO_DATE('2025-10-07','YYYY-MM-DD'));

        -- If we got here, it unexpectedly succeeded
        IF v_cur%ISOPEN THEN
        CLOSE v_cur;
        END IF;

        RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected -20003 but function succeeded');

    EXCEPTION
        WHEN OTHERS THEN
        IF SQLCODE = -20003 THEN
            DBMS_OUTPUT.PUT_LINE('  PASS: blocked as expected -> ' || SQLERRM);
        ELSE
            DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20003, got ' || SQLCODE);
            DBMS_OUTPUT.PUT_LINE('       ' || SQLERRM);
            RAISE;
        END IF;
    END;

    ROLLBACK TO sp_test;

    EXCEPTION
    WHEN OTHERS THEN
        -- ensure cleanup even if we re-raise
        BEGIN
        IF v_cur%ISOPEN THEN CLOSE v_cur; END IF;
        EXCEPTION WHEN OTHERS THEN NULL; END;
        ROLLBACK TO sp_test;
    END;
    /

    --=========================
    -- TEST 3: FAIL CASE - FREIGHT ID NOT FOUND
    --=========================
    -- freightid 9999 does not exist

    DECLARE
    v_cur SYS_REFCURSOR;
    BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 3 - FAIL CASE: freight not found (expect ORA-20002)');

    SAVEPOINT sp_test;

    BEGIN
        v_cur := associate_freight_with_train(9999, 5421, TO_DATE('2025-12-25','YYYY-MM-DD')); -- use any existing train id

        -- If it returned a cursor, close it (unexpected)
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
    END;
/

    --=========================
    -- TEST 4: FAIL CASE - TRAIN ID NOT FOUND
    --=========================
    -- trainid 9999 does not exist

    DECLARE
    v_cur SYS_REFCURSOR;
    BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 4 - FAIL CASE: train not found (expect ORA-20001)');

    SAVEPOINT sp_test;

    BEGIN
        v_cur := associate_freight_with_train(2007, 9999, TO_DATE('2025-12-25','YYYY-MM-DD')); -- use any existing freight id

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
    DBMS_OUTPUT.PUT_LINE('TEST 5 - FAIL: Gauge incompatibility due to existing locomotive (expect ORA-20005)');
    SAVEPOINT sp_test;

    --------------------------------------------------------------------
    -- 1) Insert train (like TEST 1)
    --------------------------------------------------------------------
    INSERT INTO Train (TrainId, CorporationId, Code, MaxLength)
    VALUES (9999, 2, 'AAA', 100);

    --------------------------------------------------------------------
    -- 2) Insert initial locomotive: supports gaugeid 1 and 2, not 3
    --------------------------------------------------------------------
    INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Name, Nmber)
    VALUES (666, 2, 1, 2025, 100, 'Test Loco 666', 'T666');

   --------------------------------------------------------------------
    -- 3) Force wagon model 1104 to ONLY allow GaugeId=3 
    --------------------------------------------------------------------
    DELETE FROM WagonGauge WHERE WagonModelId IN (1104);

    INSERT INTO WagonGauge (WagonModelId, GaugeId) VALUES (1104, 3);


    DBMS_OUTPUT.PUT_LINE('  Wagon model 1104 now only supports GaugeId=3');

    --------------------------------------------------------------------
    -- 4) Associate initial locomotive to the train (train empty -> should succeed)
    --------------------------------------------------------------------
    DBMS_OUTPUT.PUT_LINE('  Step A: attach Loco 666 to Train 9999 (expect SUCCESS)');
    v_cur := associate_locomotive_with_train(666, 9999, TO_DATE('2025-12-25','YYYY-MM-DD'));
    close_cur;

    --------------------------------------------------------------------
    -- 5) Now try to associate freight 2007 to the same train
    --    Expect failure: wagons only GaugeId=3, loco only GaugeId=1/2
    --------------------------------------------------------------------
    DBMS_OUTPUT.PUT_LINE('  Step B: attach Freight 2007 to Train 9999 (expect ORA-20005)');
    BEGIN
        v_cur := associate_freight_with_train(2007, 9999, TO_DATE('2025-12-25','YYYY-MM-DD'));
        close_cur;

        DBMS_OUTPUT.PUT_LINE('  FAIL: expected ORA-20005 but succeeded unexpectedly.');
        RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected gauge incompatibility but function succeeded');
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
    -- TEST 6: FAIL CASE - GAUGE INCOMPATIBILITY (because of existing wagons)
    --=========================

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
    DBMS_OUTPUT.PUT_LINE('TEST 6 - FAILCASE: Gauge incompatibility due to existing wagons (expect ORA-20005)');
    SAVEPOINT sp_test;

    --------------------------------------------------------------------
    -- 1) Insert the train
    --------------------------------------------------------------------
    INSERT INTO Train (TrainId, CorporationId, Code, MaxLength)
    VALUES (9999, 2, 'AAA', 100);

    --------------------------------------------------------------------
    -- 2) Force wagon model 1212 to ONLY allow GaugeId=3 
    --------------------------------------------------------------------
    DELETE FROM WagonGauge WHERE WagonModelId IN (1212);

    INSERT INTO WagonGauge (WagonModelId, GaugeId) VALUES (1212, 3);

    DBMS_OUTPUT.PUT_LINE('  Wagon model 1212 now only supports GaugeId=3');

    --------------------------------------------------------------------
    -- 3) Associate freight 2007 to train 9999 (loads wagons into train) - only 1104 models (with gauge id 1)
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
    -- 5) Fabricate freight 888 with 5 wagons (id 1212) 
    --    Now try to associate freight 888 to to the same train
    --    Expect failure: freight 888 only has wagons with GaugeId=3, loco only GaugeId=1/2 and previous freight already in train only 1
    --------------------------------------------------------------------

    INSERT INTO Freight (FreightId, NodeA, NodeB, StartDate, EndDate) VALUES (888, 50, 5, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL);
    INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate) VALUES (199, 888, 32, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
    INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate) VALUES (299, 888, 33, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
    INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate) VALUES (399, 888, 35, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
    INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate) VALUES (499, 888, 36, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));

    DBMS_OUTPUT.PUT_LINE('  Step B: attach freight 888 to Train 9999 (expect ORA-20005)');
    BEGIN
        v_cur := associate_freight_with_train(888, 9999, TO_DATE('2025-12-25','YYYY-MM-DD'));

        -- if it succeeds unexpectedly, close and fail
        close_cur;
        DBMS_OUTPUT.PUT_LINE('  FAIL: expected ORA-20005 but succeeded unexpectedly.');
        RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected gauge incompatibility but function succeeded');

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
    -- Freigth 2007 length=14.04 x 3 = 42.12
    -- Then attach freigth 2007 -> FAIL -20006 (19.2 + 42.12 = 61.32 > 30)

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
    DBMS_OUTPUT.PUT_LINE('TEST 7 - FAIL: Length exceeded due to existing locomotives (expect ORA-20006)');
    SAVEPOINT sp_test;

    -- Setup train with low max length
    INSERT INTO Train (TrainId, CorporationId, Code, MaxLength)
    VALUES (9999, 2, 'AAA', 30);
    

    -- Insert loco
    INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Name, Nmber)
    VALUES (666, 2, 1, 2025, 100, 'Test Loco 666', 'T666');

    -- Step A: attach first loco -> expect SUCCESS
    DBMS_OUTPUT.PUT_LINE('  Step A: attach Loco 666 (expect SUCCESS)');
    v_cur := associate_locomotive_with_train(666, 9999, TO_DATE('2025-12-25','YYYY-MM-DD'));
    FETCH v_cur INTO v_tl_id, v_train, v_loco, v_dt;
    close_cur;

    -- Step B: attach freight -> expect FAIL -20006 (length exceeded)
    DBMS_OUTPUT.PUT_LINE('  Step B: attach freight 2007 (expect ORA-20006)');
    BEGIN
        v_cur := associate_freight_with_train(2007, 9999, TO_DATE('2025-12-25','YYYY-MM-DD'));
        close_cur;

        DBMS_OUTPUT.PUT_LINE('  FAIL: expected ORA-20006 but succeeded unexpectedly.');
        RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected length error but function succeeded');
    EXCEPTION
        WHEN OTHERS THEN
        close_cur;
        IF SQLCODE = -20006 THEN
            DBMS_OUTPUT.PUT_LINE('  PASS: blocked as expected -> ' || SQLERRM);
        ELSE
            DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20006, got ' || SQLCODE);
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
    -- Freigth 888 loads wagons total ~14,02x3=42.06m
    -- Total wagons length = 42.12 + 42.06 = 84.18 > 60


    DECLARE
    v_cur SYS_REFCURSOR;
    v_cnt NUMBER;
    v_tf    NUMBER;
    v_t     NUMBER;
    v_f     NUMBER;
    v_w     NUMBER;


    PROCEDURE close_cur IS
    BEGIN
        IF v_cur%ISOPEN THEN CLOSE v_cur; END IF;
    EXCEPTION WHEN OTHERS THEN NULL;
    END;
    BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 8 - FAILCASE: Length exceeded due to existing wagons (expect ORA-20006)');
    SAVEPOINT sp_test;

    -- Train with maxlen 60
    INSERT INTO Train (TrainId, CorporationId, Code, MaxLength)
    VALUES (9999, 2, 'AAA', 60);

    -- Fabricate freight 888 with 3 wagons (id 1212) 

    INSERT INTO Freight (FreightId, NodeA, NodeB, StartDate, EndDate) VALUES (888, 50, 5, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL);
    INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate) VALUES (199, 888, 32, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
    INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate) VALUES (299, 888, 33, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
    INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate) VALUES (399, 888, 35, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));    --------------------------------------------------------------------

    -- Step A: load wagons into train via freight 2007 -> expect SUCCESS
    DBMS_OUTPUT.PUT_LINE('  Step A: attach Freight 2007 to Train 9999 (expect SUCCESS)');
    v_cur := associate_freight_with_train(2007, 9999, TO_DATE('2025-12-25','YYYY-MM-DD'));

       LOOP
        FETCH v_cur INTO v_tf, v_t, v_f, v_w;
        EXIT WHEN v_cur%NOTFOUND;
        v_cnt := v_cnt + 1;
    END LOOP;

    CLOSE v_cur;

    IF v_cnt != 3 THEN
        RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected 3 rows (wagons), got ' || v_cnt);
    END IF;

    -- Step B: now try adding freight 888 -> expect -20006 because 42.12 + 19.2 > 60
    DBMS_OUTPUT.PUT_LINE('  Step B: attach Freight 888 to Train 9999 (expect ORA-20006)');
    BEGIN
        v_cur := associate_freight_with_train(888, 9999, TO_DATE('2025-12-25','YYYY-MM-DD'));
        close_cur;

        DBMS_OUTPUT.PUT_LINE('  FAIL: expected ORA-20006 but succeeded unexpectedly.');
        RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected length error but function succeeded');
    EXCEPTION
        WHEN OTHERS THEN
        close_cur;
        IF SQLCODE = -20006 THEN
            DBMS_OUTPUT.PUT_LINE('  PASS: blocked as expected -> ' || SQLERRM);
        ELSE
            DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20006, got ' || SQLCODE);
            DBMS_OUTPUT.PUT_LINE('       ' || SQLERRM);
            RAISE;
        END IF;
    END;

    ROLLBACK TO sp_test;
    DBMS_OUTPUT.PUT_LINE('  DONE: rolled back.');
    END;
    /

    -- =========================
    -- TEST 9: FAIL CASE - FREIGHT HAS NO ACTIVE WAGONS AT p_start_date
    -- =========================

    DECLARE
    v_cur SYS_REFCURSOR;
    BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 9 - FAIL CASE: freight has no active wagons (expect ORA-20004)');
    SAVEPOINT sp_test;

    -- Fabricate freight 888 with 0 wagons

    INSERT INTO Freight (FreightId, NodeA, NodeB, StartDate, EndDate) VALUES (888, 50, 5, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL);
    
    BEGIN
        v_cur := associate_freight_with_train(888, 5421, TO_DATE('2025-12-25','YYYY-MM-DD')); -- freight 888 has no wagons at that date

        IF v_cur%ISOPEN THEN
        CLOSE v_cur;
        END IF;

        RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected -20004 but function succeeded');
    EXCEPTION
        WHEN OTHERS THEN
        IF SQLCODE = -20004 THEN
            DBMS_OUTPUT.PUT_LINE('  PASS: blocked as expected -> ' || SQLERRM
);        ELSE
            DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20004, got ' || SQLCODE);
            DBMS_OUTPUT.PUT_LINE('       ' || SQLERRM);
            RAISE;
        END IF;
    END;

    ROLLBACK TO sp_test;
    END;
    /

    --=========================
    -- TEST 10: FAIL CASE - START DATE IS NULL
    --=========================

    DECLARE
    v_cur SYS_REFCURSOR;
    BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 10 - FAIL CASE: start date is NULL (expect ORA-20000)');
    SAVEPOINT sp_test;
    BEGIN
        v_cur := associate_freight_with_train(2007, 5421, NULL); -- null start date

        IF v_cur%ISOPEN THEN
        CLOSE v_cur;
        END IF;

        RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected -20000 but function succeeded');
    EXCEPTION
        WHEN OTHERS THEN
        IF SQLCODE = -20000 THEN
            DBMS_OUTPUT.PUT_LINE('  PASS: blocked as expected -> ' || SQLERRM
);        ELSE
            DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20000, got ' || SQLCODE);
            DBMS_OUTPUT.PUT_LINE('       ' || SQLERRM);
            RAISE;
        END IF;
    END;
    ROLLBACK TO sp_test;
    END;
    /   

    -------------------------=
    -- END OF TESTS
    -------------------------=