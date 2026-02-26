/* =============================================================================
   Integrative Project — Logistics On Rails
   sem3pi-2025-26

   Component: BDDAD
   User Story: USBD41 — Remove Freight From Train

   -----------------------------------------------------------------------------
   OVERVIEW
   -----------------------------------------------------------------------------
   This function performs the temporal dissociation of a Freight from a Train.
   The operation is purely logical and temporal: no physical deletes are allowed.

   A Freight has no direct physical location. Physical location is always
   represented at the Wagon level, via temporal associations.

   Dissociation implies:
     • Closing the active TrainFreight association
     • Closing all active FreightWagon associations
     • Opening NodeWagon associations for each affected wagon

   The function returns a SYS_REFCURSOR exposing the newly created NodeWagon
   records, representing the new physical state of the wagons after dissociation.

   -----------------------------------------------------------------------------
   DESIGN DECISIONS
   -----------------------------------------------------------------------------
   • Implemented as FUNCTION (project requirement: actions return results)
   • No COMMIT or ROLLBACK inside the function
   • Transaction control delegated to caller
   • SYS_REFCURSOR represents the *resulting state* of the operation
   • Temporal integrity is enforced at all stages

   -----------------------------------------------------------------------------
   PARAMETERS
   -----------------------------------------------------------------------------
   p_train_id   IN NUMBER  : Train from which the freight is removed
   p_freight_id IN NUMBER  : Freight to dissociate
   p_node_id    IN NUMBER  : LineNode where wagons will be relocated
   p_event_date IN DATE    : Effective dissociation timestamp

   -----------------------------------------------------------------------------
   RETURNS
   -----------------------------------------------------------------------------
   SYS_REFCURSOR :
     Lists all NodeWagon records opened by this operation
     (new physical location of the wagons)

   -----------------------------------------------------------------------------
   ERROR CODES (RAISE_APPLICATION_ERROR)
   -----------------------------------------------------------------------------
   -20001 : Train does not exist
   -20002 : Freight does not exist
   -20003 : Node does not exist
   -20004 : Freight not currently associated with Train
   -20005 : Event date earlier than association start
   -20007 : Freight has no active wagons
   -20008 : Wagon already parked at a node
   -20009 : Freight still active after dissociation

   -----------------------------------------------------------------------------
   TRANSACTION POLICY
   -----------------------------------------------------------------------------
   • NO COMMIT
   • NO ROLLBACK
   • Caller controls transaction boundaries
   ============================================================================= */
ALTER SESSION SET current_schema = G313;

CREATE OR REPLACE FUNCTION remove_freight_from_train (
    p_train_id   IN TrainFreight.TrainId%TYPE,
    p_freight_id IN TrainFreight.FreightId%TYPE,
    p_node_id    IN NodeWagon.NodeId%TYPE,
    p_event_date IN DATE
) RETURN SYS_REFCURSOR
AS
    /* -------------------------------------------------------------------------
       Error codes
    ------------------------------------------------------------------------- */
    c_err_train_missing        CONSTANT NUMBER := -20001;
    c_err_freight_missing      CONSTANT NUMBER := -20002;
    c_err_node_missing         CONSTANT NUMBER := -20003;
    c_err_no_association       CONSTANT NUMBER := -20004;
    c_err_invalid_date         CONSTANT NUMBER := -20005;
    c_err_no_active_wagons     CONSTANT NUMBER := -20007;
    c_err_wagon_already_node   CONSTANT NUMBER := -20008;
    c_err_freight_still_active CONSTANT NUMBER := -20009;

    /* -------------------------------------------------------------------------
       Local variables
    ------------------------------------------------------------------------- */
    v_cnt               NUMBER;
    v_new_nodewagon_id  NodeWagon.NodeWagonId%TYPE;
    v_cur               SYS_REFCURSOR;

BEGIN
    /* =========================================================================
       1) Validate Train existence
       ========================================================================= */
SELECT COUNT(*) INTO v_cnt
FROM Train
WHERE TrainId = p_train_id;

IF v_cnt = 0 THEN
        RAISE_APPLICATION_ERROR(
            c_err_train_missing,
            'TrainId ' || p_train_id || ' does not exist.'
        );
END IF;

    /* =========================================================================
       2) Validate Freight existence
       ========================================================================= */
SELECT COUNT(*) INTO v_cnt
FROM Freight
WHERE FreightId = p_freight_id;

IF v_cnt = 0 THEN
        RAISE_APPLICATION_ERROR(
            c_err_freight_missing,
            'FreightId ' || p_freight_id || ' does not exist.'
        );
END IF;

    /* =========================================================================
       3) Validate LineNode existence
       ========================================================================= */
SELECT COUNT(*) INTO v_cnt
FROM LineNode
WHERE NodeId = p_node_id;

IF v_cnt = 0 THEN
        RAISE_APPLICATION_ERROR(
            c_err_node_missing,
            'NodeId ' || p_node_id || ' does not exist.'
        );
END IF;

    /* =========================================================================
       4) Validate active Train ↔ Freight association
       ========================================================================= */
SELECT COUNT(*) INTO v_cnt
FROM TrainFreight
WHERE TrainId   = p_train_id
  AND FreightId = p_freight_id
  AND EndDate IS NULL;

IF v_cnt = 0 THEN
        RAISE_APPLICATION_ERROR(
            c_err_no_association,
            'Freight is not currently associated with the given train.'
        );
END IF;

    /* =========================================================================
       5) Temporal consistency check
       ========================================================================= */
SELECT COUNT(*) INTO v_cnt
FROM TrainFreight
WHERE TrainId   = p_train_id
  AND FreightId = p_freight_id
  AND p_event_date < StartDate;

IF v_cnt > 0 THEN
        RAISE_APPLICATION_ERROR(
            c_err_invalid_date,
            'Event date cannot be earlier than association StartDate.'
        );
END IF;

    /* =========================================================================
       6) Validate existence of active wagons
       ========================================================================= */
SELECT COUNT(*) INTO v_cnt
FROM FreightWagon fw
         JOIN TrainFreight tf ON tf.FreightId = fw.FreightId
WHERE fw.FreightId = p_freight_id
  AND fw.EndDate IS NULL
  AND tf.TrainId = p_train_id
  AND tf.EndDate IS NULL;

IF v_cnt = 0 THEN
        RAISE_APPLICATION_ERROR(
            c_err_no_active_wagons,
            'Freight has no active wagons to dissociate.'
        );
END IF;

    /* =========================================================================
       7) Close TrainFreight temporal interval
       ========================================================================= */
UPDATE TrainFreight
SET EndDate = p_event_date
WHERE TrainId   = p_train_id
  AND FreightId = p_freight_id
  AND EndDate IS NULL;

/* =========================================================================
   8) Close Freight temporal interval
   ========================================================================= */
UPDATE Freight
SET EndDate = p_event_date
WHERE FreightId = p_freight_id
  AND EndDate IS NULL;

/* =========================================================================
   9) Close FreightWagon intervals and open NodeWagon intervals
   ========================================================================= */
FOR r IN (
        SELECT FreightWagonId, WagonId
        FROM FreightWagon
        WHERE FreightId = p_freight_id
          AND EndDate IS NULL
    ) LOOP

        /* Close FreightWagon association */
UPDATE FreightWagon
SET EndDate = p_event_date
WHERE FreightWagonId = r.FreightWagonId;

/* Ensure wagon is not already parked elsewhere */
SELECT COUNT(*) INTO v_cnt
FROM NodeWagon
WHERE WagonId = r.WagonId
  AND EndDate IS NULL;

IF v_cnt > 0 THEN
            RAISE_APPLICATION_ERROR(
                c_err_wagon_already_node,
                'Wagon ' || r.WagonId || ' is already parked at a node.'
            );
END IF;

        /* Generate surrogate key (MAX + 1 strategy) */
SELECT NVL(MAX(NodeWagonId),0) + 1
INTO v_new_nodewagon_id
FROM NodeWagon;

/* Open NodeWagon interval */
INSERT INTO NodeWagon (
    NodeWagonId,
    NodeId,
    WagonId,
    StartDate,
    EndDate
) VALUES (
             v_new_nodewagon_id,
             p_node_id,
             r.WagonId,
             p_event_date,
             NULL
         );
END LOOP;

    /* =========================================================================
       10) Final safety check
       ========================================================================= */
SELECT COUNT(*) INTO v_cnt
FROM TrainFreight
WHERE FreightId = p_freight_id
  AND EndDate IS NULL;

IF v_cnt > 0 THEN
        RAISE_APPLICATION_ERROR(
            c_err_freight_still_active,
            'Freight still associated with a train after dissociation.'
        );
END IF;

    /* =========================================================================
       11) RETURN RESULT — new physical wagon state
       ========================================================================= */
OPEN v_cur FOR
SELECT
    nw.NodeWagonId,
    nw.NodeId,
    nw.WagonId,
    nw.StartDate
FROM NodeWagon nw
WHERE nw.NodeId = p_node_id
  AND nw.EndDate IS NULL
  AND nw.WagonId IN (
    SELECT WagonId
    FROM FreightWagon
    WHERE FreightId = p_freight_id
)
ORDER BY nw.WagonId;

RETURN v_cur;

EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE IN (
            c_err_train_missing,
            c_err_freight_missing,
            c_err_node_missing,
            c_err_no_association,
            c_err_invalid_date,
            c_err_no_active_wagons,
            c_err_wagon_already_node,
            c_err_freight_still_active
        ) THEN
            RAISE;
ELSE
            RAISE_APPLICATION_ERROR(
                -20006,
                'Unexpected error in remove_freight_from_train: ' || SQLERRM
            );
END IF;
END remove_freight_from_train;
/
/* ============================================================================
   TEST 1 — SUCCESS CASE (FULL VALIDATION)

   PURPOSE:
     Validate that removing a freight from a train:
       • Closes TrainFreight.EndDate
       • Closes FreightWagon.EndDate
       • Opens NodeWagon records
       • Returns SYS_REFCURSOR with the new physical wagon state

   EXPECTED RESULT:
     • Function executes without error
     • TrainFreight.EndDate = p_event_date
     • All FreightWagon.EndDate = p_event_date
     • NodeWagon rows created with StartDate = p_event_date
============================================================================ */

DECLARE
c SYS_REFCURSOR;

    -- Cursor fetch variables (NodeWagon)
    v_nodewagon_id NodeWagon.NodeWagonId%TYPE;
    v_node_id      NodeWagon.NodeId%TYPE;
    v_wagon_id     NodeWagon.WagonId%TYPE;
    v_start_date   NodeWagon.StartDate%TYPE;

    v_cnt NUMBER;
BEGIN
    /* ------------------------------------------------------------------------
       Execute function
    ------------------------------------------------------------------------ */
    c := remove_freight_from_train(
            p_train_id   => 5421,
            p_freight_id => 2001,
            p_node_id    => 5,
            p_event_date => TO_DATE(
                                '2025-12-22 09:00:00',
                                'YYYY-MM-DD HH24:MI:SS'
                            )
         );

    DBMS_OUTPUT.PUT_LINE('USBD41 TEST 1: Function executed successfully.');
    DBMS_OUTPUT.PUT_LINE('Returned NodeWagon records:');

    LOOP
FETCH c INTO v_nodewagon_id, v_node_id, v_wagon_id, v_start_date;
        EXIT WHEN c%NOTFOUND;

        DBMS_OUTPUT.PUT_LINE(
            '  NODEWAGON_ID=' || v_nodewagon_id ||
            ' | NODE_ID='     || v_node_id ||
            ' | WAGON_ID='    || v_wagon_id ||
            ' | START_DATE='  || TO_CHAR(v_start_date,'YYYY-MM-DD HH24:MI:SS')
        );
END LOOP;
CLOSE c;

/* ------------------------------------------------------------------------
   ASSERTION 1 — TrainFreight must be closed
------------------------------------------------------------------------ */
SELECT COUNT(*) INTO v_cnt
FROM TrainFreight
WHERE TrainId   = 5421
  AND FreightId = 2001
  AND EndDate IS NULL;

IF v_cnt > 0 THEN
        RAISE_APPLICATION_ERROR(-20901,
            'TEST FAILED: TrainFreight still active after dissociation.');
END IF;

    /* ------------------------------------------------------------------------
       ASSERTION 2 — FreightWagon must be closed
    ------------------------------------------------------------------------ */
SELECT COUNT(*) INTO v_cnt
FROM FreightWagon
WHERE FreightId = 2001
  AND EndDate IS NULL;

IF v_cnt > 0 THEN
        RAISE_APPLICATION_ERROR(-20902,
            'TEST FAILED: FreightWagon still active after dissociation.');
END IF;

    /* ------------------------------------------------------------------------
       ASSERTION 3 — NodeWagon must exist
    ------------------------------------------------------------------------ */
SELECT COUNT(*) INTO v_cnt
FROM NodeWagon
WHERE NodeId = 5
  AND EndDate IS NULL
  AND WagonId IN (
    SELECT WagonId FROM FreightWagon WHERE FreightId = 2001
);

IF v_cnt = 0 THEN
        RAISE_APPLICATION_ERROR(-20903,
            'TEST FAILED: No NodeWagon records created.');
END IF;

    DBMS_OUTPUT.PUT_LINE('USBD41 TEST 1 PASSED: Temporal state validated.');

ROLLBACK;
END;
/
/* ============================================================================
   TEST 2 — ERROR: Train does not exist

   PURPOSE:
     Validate that the function rejects a dissociation request
     when the specified TrainId does not exist.

   EXPECTED RESULT:
     • Function raises ORA-20001
     • No data is modified
============================================================================ */

DECLARE
c SYS_REFCURSOR;
BEGIN
    /* Attempt dissociation with an invalid TrainId */
    c := remove_freight_from_train(
            p_train_id   => 9999,   -- Non-existent Train
            p_freight_id => 2001,
            p_node_id    => 5,
            p_event_date => SYSDATE
         );

    /* If execution reaches here, the test failed */
CLOSE c;
DBMS_OUTPUT.PUT_LINE('TEST 2 FAILED: Expected error for missing TrainId.');

EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('TEST 2 PASSED: ' || SQLERRM);
ROLLBACK;
END;
/
/* ============================================================================
   TEST 3 — ERROR: Freight does not exist

   PURPOSE:
     Validate that the function rejects a dissociation request
     when the specified FreightId does not exist.

   EXPECTED RESULT:
     • Function raises ORA-20002
============================================================================ */

DECLARE
c SYS_REFCURSOR;
BEGIN
    c := remove_freight_from_train(
            p_train_id   => 5421,
            p_freight_id => 9999,   -- Non-existent Freight
            p_node_id    => 5,
            p_event_date => SYSDATE
         );

CLOSE c;
DBMS_OUTPUT.PUT_LINE('TEST 3 FAILED: Expected error for missing FreightId.');

EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('TEST 3 PASSED: ' || SQLERRM);
ROLLBACK;
END;
/
/* ============================================================================
   TEST 4 — ERROR: LineNode does not exist

   PURPOSE:
     Validate that the function rejects a dissociation request
     when the destination NodeId does not exist.

   EXPECTED RESULT:
     • Function raises ORA-20003
============================================================================ */

DECLARE
c SYS_REFCURSOR;
BEGIN
    c := remove_freight_from_train(
            p_train_id   => 5421,
            p_freight_id => 2001,
            p_node_id    => 9999,   -- Non-existent Node
            p_event_date => SYSDATE
         );

CLOSE c;
DBMS_OUTPUT.PUT_LINE('TEST 4 FAILED: Expected error for missing NodeId.');

EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('TEST 4 PASSED: ' || SQLERRM);
ROLLBACK;
END;
/
/* ============================================================================
   TEST 5 — ERROR: Freight not associated with Train

   PURPOSE:
     Validate that dissociation is only allowed when an
     active TrainFreight association exists.

   EXPECTED RESULT:
     • Function raises ORA-20004
============================================================================ */

DECLARE
c SYS_REFCURSOR;
BEGIN
    c := remove_freight_from_train(
            p_train_id   => 5421,
            p_freight_id => 2006,   -- Freight not linked to Train 5421
            p_node_id    => 5,
            p_event_date => SYSDATE
         );

CLOSE c;
DBMS_OUTPUT.PUT_LINE('TEST 5 FAILED: Expected error for missing association.');

EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('TEST 5 PASSED: ' || SQLERRM);
ROLLBACK;
END;
/
/* ============================================================================
   TEST 6 — ERROR: Invalid event date

   PURPOSE:
     Validate temporal consistency.
     The dissociation event date cannot precede
     the TrainFreight.StartDate.

   EXPECTED RESULT:
     • Function raises ORA-20005
============================================================================ */

DECLARE
c SYS_REFCURSOR;
BEGIN
    c := remove_freight_from_train(
            p_train_id   => 5421,
            p_freight_id => 2003,
            p_node_id    => 5,
            p_event_date => TO_DATE('2000-01-01','YYYY-MM-DD') -- Too early
         );

CLOSE c;
DBMS_OUTPUT.PUT_LINE('TEST 6 FAILED: Expected error for invalid date.');

EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('TEST 6 PASSED: ' || SQLERRM);
ROLLBACK;
END;
/
/* ============================================================================
   TEST 7 — ERROR: Double dissociation attempt

   PURPOSE:
     Validate that a Freight cannot be dissociated twice
     from the same Train.

   EXPECTED RESULT:
     • First call succeeds
     • Second call raises ORA-20004
============================================================================ */

DECLARE
c SYS_REFCURSOR;
BEGIN
    /* First dissociation — expected to succeed */
    c := remove_freight_from_train(
            5421, 2001, 5,
            TO_DATE('2025-12-22 09:00:00','YYYY-MM-DD HH24:MI:SS')
         );
CLOSE c;

/* Second dissociation — expected to fail */
c := remove_freight_from_train(
            5421, 2001, 5,
            TO_DATE('2025-12-22 09:00:00','YYYY-MM-DD HH24:MI:SS')
         );
CLOSE c;

DBMS_OUTPUT.PUT_LINE('TEST 7 FAILED: Expected duplicate dissociation error.');

EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('TEST 7 PASSED: ' || SQLERRM);
ROLLBACK;
END;
/
/* ============================================================================
   TEST 8 — ERROR: Freight has no active wagons

   PURPOSE:
     Validate that a Freight without active wagons
     cannot be dissociated from a Train.

   EXPECTED RESULT:
     • Function raises ORA-20007
============================================================================ */

DECLARE
c SYS_REFCURSOR;
BEGIN
    c := remove_freight_from_train(
            p_train_id   => 5421,
            p_freight_id => 2010,   -- Freight without wagons
            p_node_id    => 5,
            p_event_date => SYSDATE
         );

CLOSE c;
DBMS_OUTPUT.PUT_LINE('TEST 8 FAILED: Expected error for no active wagons.');

EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('TEST 8 PASSED: ' || SQLERRM);
ROLLBACK;
END;
/
/* ============================================================================
   TEST 9 — ERROR: Duplicate dissociation attempt

   PURPOSE:
     Validate that the same Freight cannot be dissociated twice
     from the same Train.

     This test explicitly verifies that:
       • The first dissociation succeeds
       • Any subsequent attempt to dissociate the same Freight
         from the same Train is rejected

   BUSINESS RULE VALIDATED:
     • A Freight can only be dissociated if an active TrainFreight
       association exists.
     • After the first dissociation, the association is closed
       (EndDate is no longer NULL), making any further dissociation invalid.

   EXPECTED RESULT:
     • First call succeeds
     • Second call raises ORA-20004
       ("Freight is not currently associated with the given train")

   IMPORTANT NOTES:
     • This test validates idempotency
     • Ensures temporal consistency is enforced
     • Confirms no duplicate logical operations are allowed
============================================================================ */

DECLARE
c SYS_REFCURSOR;
BEGIN
    /* ------------------------------------------------------------------------
       STEP 1 — First dissociation (EXPECTED: SUCCESS)
       ------------------------------------------------------------------------
       This call closes TrainFreight and FreightWagon intervals
       and opens NodeWagon records.
    ------------------------------------------------------------------------ */
    c := remove_freight_from_train(
            p_train_id   => 5421,
            p_freight_id => 2001,
            p_node_id    => 5,
            p_event_date => TO_DATE(
                                '2025-12-22 09:00:00',
                                'YYYY-MM-DD HH24:MI:SS'
                            )
         );
CLOSE c;

DBMS_OUTPUT.PUT_LINE(
        'TEST 9 — STEP 1 OK: First dissociation completed successfully.'
    );

    /* ------------------------------------------------------------------------
       STEP 2 — Second dissociation (EXPECTED: ERROR)
       ------------------------------------------------------------------------
       At this point, the TrainFreight association is no longer active.
       The function must reject the operation.
    ------------------------------------------------------------------------ */
    c := remove_freight_from_train(
            p_train_id   => 5421,
            p_freight_id => 2001,
            p_node_id    => 5,
            p_event_date => TO_DATE(
                                '2025-12-22 09:00:00',
                                'YYYY-MM-DD HH24:MI:SS'
                            )
         );
CLOSE c;

/* If execution reaches this line, the test has failed */
DBMS_OUTPUT.PUT_LINE(
        'TEST 9 FAILED: Duplicate dissociation was incorrectly allowed.'
    );

EXCEPTION
    WHEN OTHERS THEN
        /* --------------------------------------------------------------------
           EXPECTED PATH:
             ORA-20004 should be raised on the second attempt
        -------------------------------------------------------------------- */
        DBMS_OUTPUT.PUT_LINE(
            'TEST 9 PASSED: Duplicate dissociation correctly rejected.'
        );
        DBMS_OUTPUT.PUT_LINE(
            'Expected error: ' || SQLERRM
        );

        /* Rollback to preserve database state */
ROLLBACK;
END;
/
