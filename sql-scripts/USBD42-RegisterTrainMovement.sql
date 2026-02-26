ALTER SESSION SET current_schema = G313;

/* ============================================================================================
   Function:      register_train_movement
   Author:        (Carlos Bernardino / Team G313)
   Sprint:        BDDAD – Sprint 3
   User Story:    USBD42 — As a Freight Manager, I want to register a train movement
                  in the database. If the train stopped at the facility, the departure
                  time shall also be registered.

   Overview:
     Registers one actual movement segment for a scheduled train run, using the RealRoute
     / RealRouteSegment tables. If the train stopped at the facility and a departure time
     is known, the function also records the departure, either:
       (a) as the start time of the next segment on a known next line (preferred), OR
       (b) as a zero-length “depart event” on the same line (fallback), when the next line
           is not yet determined.

   Schema dependencies:
     - Schedule(ScheduleId, MovingStatusId, TrainId, RouteId, DepartureTime)
     - RealRoute(RealRouteId, ScheduleId UNIQUE)
     - RealRouteSegment(RealRouteSegmentId, LineId, RealRouteId, SeqNo,
                        StopAtNodB, Direction, TimeStampNodeA, TimeStampNodeB)
     - RailLine(LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId)
     - Facility(FacilityId, NodeId, Name, FacilityTypeId)

   Parameters:
     p_schedule_id    IN NUMBER   : Existing ScheduleId of the train run (unique RealRoute per schedule)
     p_line_id        IN NUMBER   : RailLine where the movement occurred
     p_direction      IN VARCHAR2 : 'A2B' or 'B2A' (case-insensitive; trimmed & validated)
     p_tsa            IN DATE     : Timestamp at Node A (segment start)
     p_tsb            IN DATE     : Timestamp at Node B (arrival / pass-through; may be NULL)
     p_stop_at_nodb   IN NUMBER   : 0 (no stop) or 1 (stopped at facility)
     p_departure_time IN DATE     : If stopped: departure timestamp from the facility (optional)
     p_next_line_id   IN NUMBER   : Optional next line; if provided, departure is recorded
                                    as the start of the next segment on this line.

   Returns:
     SYS_REFCURSOR    : Lists all RealRouteSegment rows for the RealRoute bound to p_schedule_id,
                        ordered by SeqNo, so the caller can verify changes immediately.

   Error handling (RAISE_APPLICATION_ERROR):
     -20010 : Schedule does not exist
     -20011 : RailLine does not exist
     -20012 : Direction must be 'A2B' or 'B2A'
     -20013 : TimeStampNodeB < TimeStampNodeA (chronology violation)
     -20014 : Next RailLine does not exist
     -20015 : Stop node has no facilities (if you want a hard rule instead of soft warning)

   Transaction considerations:
     - The function does NOT commit; callers can wrap calls in explicit COMMIT/ROLLBACK blocks.
       This is friendlier to unit testing (TDD) and aligns with PL/SQL best practices.

   Key invariants & sequencing:
     - One RealRoute per ScheduleId (created lazily if absent).
     - SeqNo is computed as (max existing SeqNo for the RealRoute) + 1.
     - RealRouteSegmentId is generated as (global max) + 1 (simple strategy adequate for classroom use).
     - Direction is normalized to upper-case.
     - When p_stop_at_nodb=1 and p_departure_time is provided:
         * If p_next_line_id IS NOT NULL → insert next segment row with TSA=departure_time (TSB=NULL).
         * Else → insert “DEPART” event on current line with TSA=departure_time (TSB=NULL).

   Performance notes (scope-appropriate):
     - MAX()+1 id generation uses full scans; acceptable for small teaching datasets.
     - Lookups are selective by PK / unique fields; performance is fine for the current scale.

   Auditing & traceability:
     - The returned cursor provides immediate visibility of the current movement ledger
       for the given ScheduleId (ordered by SeqNo).
   ============================================================================================ */

CREATE OR REPLACE FUNCTION register_train_movement(
    p_schedule_id      IN NUMBER,
    p_line_id          IN NUMBER,
    p_direction        IN VARCHAR2,   -- allowed values: 'A2B', 'B2A'
    p_tsa              IN DATE,       -- TimeStampNodeA (segment start)
    p_tsb              IN DATE,       -- TimeStampNodeB (arrival or pass-through; may be NULL)
    p_stop_at_nodb     IN NUMBER,     -- 0 (no stop) / 1 (stopped at facility)
    p_departure_time   IN DATE DEFAULT NULL,
    p_next_line_id     IN NUMBER DEFAULT NULL
) RETURN SYS_REFCURSOR
AS
    /* ========== Local variables ========== */

    /* RealRoute ID for this schedule; lazily created if not present */
    v_real_route_id    REALROUTE.REALROUTEID%TYPE;

    /* New segment ID and sequence number */
    v_rr_seg_id        REALROUTESEGMENT.REALROUTESEGMENTID%TYPE;
    v_seq_no           REALROUTESEGMENT.SEQNO%TYPE;

    /* Returned cursor with the updated movement ledger for this schedule */
    v_cur              SYS_REFCURSOR;

    /* Validation counters */
    v_exists_schedule  NUMBER;
    v_exists_line      NUMBER;
    v_next_line_exists NUMBER;

    /* Stop node (A or B depending on direction) and facility counter (optional soft check) */
    v_stop_node        NUMBER;
    v_facilities_cnt   NUMBER;
BEGIN
    /* ------------------------------------------------------------------------------------------
       VALIDATIONS: Ensure inputs refer to existing entities and basic chronology is respected.
       ------------------------------------------------------------------------------------------ */

    /* Validate Schedule existence */
    SELECT COUNT(*) INTO v_exists_schedule
    FROM Schedule
    WHERE ScheduleId = p_schedule_id;

    IF v_exists_schedule = 0 THEN
        RAISE_APPLICATION_ERROR(-20010, 'Schedule does not exist: '||p_schedule_id);
    END IF;

    /* Validate RailLine existence */
    SELECT COUNT(*) INTO v_exists_line
    FROM RailLine
    WHERE LineId = p_line_id;

    IF v_exists_line = 0 THEN
        RAISE_APPLICATION_ERROR(-20011, 'RailLine does not exist: '||p_line_id);
    END IF;

    /* Normalize & validate direction */
    IF UPPER(TRIM(p_direction)) NOT IN ('A2B','B2A') THEN
        RAISE_APPLICATION_ERROR(-20012, 'Direction must be A2B or B2A');
    END IF;

    /* Chronology guard: TSB must be >= TSA when provided */
    IF p_tsb IS NOT NULL AND p_tsb < p_tsa THEN
        RAISE_APPLICATION_ERROR(-20013, 'TimeStampNodeB must be >= TimeStampNodeA');
    END IF;

    /* ------------------------------------------------------------------------------------------
       REALROUTE: Fetch the RealRoute for this schedule or create it if absent (lazy init).
       ------------------------------------------------------------------------------------------ */
    BEGIN
        SELECT RealRouteId INTO v_real_route_id
        FROM RealRoute
        WHERE ScheduleId = p_schedule_id;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            /* Create a new RealRoute ID and bind it to this Schedule */
            SELECT NVL(MAX(RealRouteId),0)+1 INTO v_real_route_id FROM RealRoute;

            INSERT INTO RealRoute(RealRouteId, ScheduleId)
            VALUES (v_real_route_id, p_schedule_id);
    END;

    /* ------------------------------------------------------------------------------------------
       SEQUENCING: Compute next SeqNo for this RealRoute and a new RealRouteSegmentId (global).
       ------------------------------------------------------------------------------------------ */
    SELECT NVL(MAX(SeqNo),0)+1
    INTO v_seq_no
    FROM RealRouteSegment
    WHERE RealRouteId = v_real_route_id;

    SELECT NVL(MAX(RealRouteSegmentId),0)+1
    INTO v_rr_seg_id
    FROM RealRouteSegment;

    /* ------------------------------------------------------------------------------------------
       INSERT MOVEMENT: Record movement on the provided line with timestamps & stop flag.
       StopAtNodB=1 means the train stopped after reaching NodeB of the segment.
       ------------------------------------------------------------------------------------------ */
    INSERT INTO RealRouteSegment(
        RealRouteSegmentId, LineId, RealRouteId, SeqNo,
        StopAtNodB, Direction, TimeStampNodeA, TimeStampNodeB
    )
    VALUES (
               v_rr_seg_id,   -- new segment id
               p_line_id,                   -- current line
               v_real_route_id,       -- bound to this schedule's real route
               v_seq_no,                   -- incremental segment sequence
               p_stop_at_nodb,        -- 0=no stop; 1=stopped at facility
               UPPER(TRIM(p_direction)), -- normalize direction
               p_tsa,             -- timestamp at Node A (segment start)
               p_tsb              -- timestamp at Node B (arrival / pass-through)
           );

    /* ------------------------------------------------------------------------------------------
       DEPARTURE (optional): If stopped (p_stop_at_nodb=1) and a departure time is provided,
       register the departure either:
         - as the start of the next segment on p_next_line_id (preferred), OR
         - as a zero-length "DEPART" event on the same line when p_next_line_id is NULL.
       ------------------------------------------------------------------------------------------ */
    IF p_stop_at_nodb = 1 AND p_departure_time IS NOT NULL THEN
        /* Determine the stop node (A or B) based on movement direction; optional facility check */
        IF UPPER(TRIM(p_direction)) = 'A2B' THEN
            SELECT NodeIdB INTO v_stop_node FROM RailLine WHERE LineId = p_line_id;
        ELSE
            SELECT NodeIdA INTO v_stop_node FROM RailLine WHERE LineId = p_line_id;
        END IF;

        /* (Soft) confirm that the stop node has at least one facility registered. */
        SELECT COUNT(*) INTO v_facilities_cnt
        FROM Facility
        WHERE NodeId = v_stop_node;
--         IF v_facilities_cnt = 0 THEN
--             RAISE_APPLICATION_ERROR(-20015, 'Stop node has no facilities: '||v_stop_node);
--         END IF;

        /* Prepare next SeqNo and a new segment id for the departure record */
        SELECT NVL(MAX(SeqNo),0)+1
        INTO v_seq_no
        FROM RealRouteSegment
        WHERE RealRouteId = v_real_route_id;

        SELECT NVL(MAX(RealRouteSegmentId),0)+1
        INTO v_rr_seg_id
        FROM RealRouteSegment;

        IF p_next_line_id IS NOT NULL THEN
            /* Validate next line existence */
            SELECT COUNT(*) INTO v_next_line_exists
            FROM RailLine
            WHERE LineId = p_next_line_id;

            IF v_next_line_exists = 0 THEN
                RAISE_APPLICATION_ERROR(-20014, 'Next RailLine does not exist: '||p_next_line_id);
            END IF;

            /* Register the departure as the start of the next segment (TSB=NULL to denote start) */
            INSERT INTO RealRouteSegment(
                RealRouteSegmentId, LineId, RealRouteId, SeqNo,
                StopAtNodB, Direction, TimeStampNodeA, TimeStampNodeB
            )
            VALUES (
                       v_rr_seg_id,
                       p_next_line_id,               -- next line known: depart into it
                       v_real_route_id,
                       v_seq_no,
                       0,                      -- it's a start, no stop here
                       UPPER(TRIM(p_direction)),  -- keep direction consistent
                       p_departure_time,   -- departure moment becomes the TSA of next segment
                       NULL                -- no arrival yet
                   );

        ELSE
            /* No next line known: create a zero-length “DEPART” event on the same line.
               This preserves the departure timestamp without introducing a fake arrival. */
            INSERT INTO RealRouteSegment(
                RealRouteSegmentId, LineId, RealRouteId, SeqNo,
                StopAtNodB, Direction, TimeStampNodeA, TimeStampNodeB
            )
            VALUES (
                       v_rr_seg_id,
                       p_line_id,                    -- current line; we only mark the depart event
                       v_real_route_id,
                       v_seq_no,
                       0,                      -- no stop at this synthetic event
                       'DEPART',                  -- explicit marker differentiating from travel segments
                       p_departure_time,   -- the departure instant
                       NULL
                   );
        END IF;
    END IF;

    /* ------------------------------------------------------------------------------------------
       RETURN: Open a cursor over all segments for this Schedule's RealRoute (ordered by SeqNo)
       to allow the caller to verify the movement ledger immediately.
       ------------------------------------------------------------------------------------------ */
    OPEN v_cur FOR
        SELECT
            r.RealRouteId,
            r.ScheduleId,
            rs.RealRouteSegmentId,
            rs.LineId,
            rs.SeqNo,
            rs.Direction,
            rs.StopAtNodB,
            rs.TimeStampNodeA,
            rs.TimeStampNodeB
        FROM RealRoute r
                 JOIN RealRouteSegment rs
                      ON rs.RealRouteId = r.RealRouteId
        WHERE r.ScheduleId = p_schedule_id
        ORDER BY rs.SeqNo;

    RETURN v_cur;

EXCEPTION
    WHEN OTHERS THEN
        /* Bubble up the exact error; callers decide COMMIT/ROLLBACK in their test harness. */
        RAISE;
END register_train_movement;
/

/* ===========================
   TESTS
   =========================== */

/* ============================================================================================
   Test 1: movement with stop + departure (recorded as DEPART event on same line)
   ============================================================================================ */
DECLARE
    c SYS_REFCURSOR;
    -- Variables matching the cursor output columns
    v_rrid NUMBER;
    v_sched NUMBER;
    v_seg_id NUMBER;
    v_line_id NUMBER;
    v_seq_no NUMBER;
    v_direction VARCHAR2(10);
    v_stop_at_nodb NUMBER;
    v_tsa DATE;
    v_tsb DATE;
BEGIN
    /* Register movement on Line 10: depart Alpha at 09:00, arrive Beta at 09:30, stop, depart at 09:45 */
    c := register_train_movement(
            p_schedule_id    => 1,
            p_line_id        => 9,
            p_direction      => 'A2B',
            p_tsa            => TO_DATE('2025-11-22 09:00:00','YYYY-MM-DD HH24:MI:SS'),
            p_tsb            => TO_DATE('2025-11-22 09:30:00','YYYY-MM-DD HH24:MI:SS'),
            p_stop_at_nodb   => 1,
            p_departure_time => TO_DATE('2025-11-22 09:45:00','YYYY-MM-DD HH24:MI:SS'),
            p_next_line_id   => NULL  -- next line unknown; will create a DEPART event
         );

    DBMS_OUTPUT.PUT_LINE('=== Test 1: Movements for Schedule 1 ===');
    LOOP
        FETCH c INTO v_rrid, v_sched, v_seg_id, v_line_id, v_seq_no,
            v_direction, v_stop_at_nodb, v_tsa, v_tsb;
        EXIT WHEN c%NOTFOUND;
        DBMS_OUTPUT.PUT_LINE(
                'RR='||v_rrid||
                ' SEG_ID='||v_seg_id||
                ' LINE='||v_line_id||
                ' SEQ='||v_seq_no||
                ' DIR='||v_direction||
                ' STOP='||v_stop_at_nodb||
                ' TSA='||TO_CHAR(v_tsa,'YYYY-MM-DD HH24:MI:SS')||
                ' TSB='||COALESCE(TO_CHAR(v_tsb,'YYYY-MM-DD HH24:MI:SS'),'NULL')
        );
    END LOOP;
    CLOSE c;
END;
/


/* ============================================================================================
   Test 2: movement with stop + departure (recorded as next segment start)
   ============================================================================================ */
DECLARE
    c SYS_REFCURSOR;
    -- Variables matching the cursor output columns
    v_rrid NUMBER;
    v_sched NUMBER;
    v_seg_id NUMBER;
    v_line_id NUMBER;
    v_seq_no NUMBER;
    v_direction VARCHAR2(10);
    v_stop_at_nodb NUMBER;
    v_tsa DATE;
    v_tsb DATE;
BEGIN
    c := register_train_movement(
            p_schedule_id    => 1,
            p_line_id        => 1,
            p_direction      => 'B2A',
            p_tsa            => TO_DATE('2025-11-22 09:52:00','YYYY-MM-DD HH24:MI:SS'),
            p_tsb            => TO_DATE('2025-11-22 10:00:00','YYYY-MM-DD HH24:MI:SS'),
            p_stop_at_nodb   => 1,
            p_departure_time => TO_DATE('2025-11-22 10:15:00','YYYY-MM-DD HH24:MI:SS'),
            p_next_line_id   => 2   -- record departure as TSA of next segment on line 10
         );
    DBMS_OUTPUT.PUT_LINE('=== Test 2: Movements for Schedule 1 ===');
    LOOP
        FETCH c INTO v_rrid, v_sched, v_seg_id, v_line_id, v_seq_no,
            v_direction, v_stop_at_nodb, v_tsa, v_tsb;
        EXIT WHEN c%NOTFOUND;
        DBMS_OUTPUT.PUT_LINE(
                'RR='||v_rrid||
                ' SEG_ID='||v_seg_id||
                ' LINE='||v_line_id||
                ' SEQ='||v_seq_no||
                ' DIR='||v_direction||
                ' STOP='||v_stop_at_nodb||
                ' TSA='||TO_CHAR(v_tsa,'YYYY-MM-DD HH24:MI:SS')||
                ' TSB='||COALESCE(TO_CHAR(v_tsb,'YYYY-MM-DD HH24:MI:SS'),'NULL')
        );
    END LOOP;
    CLOSE c;
END;
/

/* ============================================================================================
   Test 3: Basic movement without stop
   ============================================================================================ */

DECLARE
    c SYS_REFCURSOR;
BEGIN
    -- Register a movement with no stop and no departure time
    c := register_train_movement(
            p_schedule_id    => 1,
            p_line_id        => 1,
            p_direction      => 'A2B',
            p_tsa            => TO_DATE('2025-12-09 08:00:00','YYYY-MM-DD HH24:MI:SS'),
            p_tsb            => TO_DATE('2025-12-09 08:30:00','YYYY-MM-DD HH24:MI:SS'),
            p_stop_at_nodb   => 0,
            p_departure_time => NULL,
            p_next_line_id   => NULL
         );
    CLOSE c;
    DBMS_OUTPUT.PUT_LINE('Test 3 passed: Basic movement without stop');
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Test 3 failed: '||SQLERRM);
END;
/

/* ============================================================================================
   Test 4: Movement with stop and departure (next line known)
   ============================================================================================ */

DECLARE
    c SYS_REFCURSOR;
BEGIN
    -- Register a movement with a stop and departure to a known next line
    c := register_train_movement(
            p_schedule_id    => 1,
            p_line_id        => 1,
            p_direction      => 'A2B',
            p_tsa            => TO_DATE('2025-12-09 09:00:00','YYYY-MM-DD HH24:MI:SS'),
            p_tsb            => TO_DATE('2025-12-09 09:30:00','YYYY-MM-DD HH24:MI:SS'),
            p_stop_at_nodb   => 1,
            p_departure_time => TO_DATE('2025-12-09 09:45:00','YYYY-MM-DD HH24:MI:SS'),
            p_next_line_id   => 2
         );
    CLOSE c;
    DBMS_OUTPUT.PUT_LINE('Test 4 passed: Movement with stop and departure to next line');
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Test 4 failed: '||SQLERRM);
END;
/

/* ============================================================================================
   Test 5: Error: Non-existent schedule
   ============================================================================================ */

DECLARE
    c SYS_REFCURSOR;
BEGIN
    -- Should fail: schedule does not exist
    c := register_train_movement(
            p_schedule_id    => 9999, -- invalid
            p_line_id        => 1,
            p_direction      => 'A2B',
            p_tsa            => TO_DATE('2025-12-09 10:00:00','YYYY-MM-DD HH24:MI:SS'),
            p_tsb            => TO_DATE('2025-12-09 10:30:00','YYYY-MM-DD HH24:MI:SS'),
            p_stop_at_nodb   => 0,
            p_departure_time => NULL,
            p_next_line_id   => NULL
         );
    CLOSE c;
    DBMS_OUTPUT.PUT_LINE('Test 5 failed: Expected error for non-existent schedule');
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Test 5 passed: '||SQLERRM);
END;
/

/* ============================================================================================
   Test 6: Error: Invalid direction
   ============================================================================================ */

DECLARE
    c SYS_REFCURSOR;
BEGIN
    -- Should fail: invalid direction
    c := register_train_movement(
            p_schedule_id    => 1,
            p_line_id        => 1,
            p_direction      => 'INVALID',
            p_tsa            => TO_DATE('2025-12-09 11:00:00','YYYY-MM-DD HH24:MI:SS'),
            p_tsb            => TO_DATE('2025-12-09 11:30:00','YYYY-MM-DD HH24:MI:SS'),
            p_stop_at_nodb   => 0,
            p_departure_time => NULL,
            p_next_line_id   => NULL
         );
    CLOSE c;
    DBMS_OUTPUT.PUT_LINE('Test 6 failed: Expected error for invalid direction');
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Test 6 passed: '||SQLERRM);
END;
/

/* ============================================================================================
   Test 7: Error: Chronology violation (TSB < TSA)
   ============================================================================================ */

DECLARE
    c SYS_REFCURSOR;
BEGIN
    -- Should fail: TSB before TSA
    c := register_train_movement(
            p_schedule_id    => 1,
            p_line_id        => 1,
            p_direction      => 'A2B',
            p_tsa            => TO_DATE('2025-12-09 12:00:00','YYYY-MM-DD HH24:MI:SS'),
            p_tsb            => TO_DATE('2025-12-09 11:30:00','YYYY-MM-DD HH24:MI:SS'), -- earlier than TSA
            p_stop_at_nodb   => 0,
            p_departure_time => NULL,
            p_next_line_id   => NULL
         );
    CLOSE c;
    DBMS_OUTPUT.PUT_LINE('Test 7 failed: Expected error for TSB before TSA');
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Test 7 passed: '||SQLERRM);
END;
/

/* ============================================================================================
   Test 8: Movement with stop but no departure time
   ============================================================================================ */

DECLARE
    c SYS_REFCURSOR;
BEGIN
    -- Register a movement with a stop but no departure time
    c := register_train_movement(
            p_schedule_id    => 1,
            p_line_id        => 1,
            p_direction      => 'A2B',
            p_tsa            => TO_DATE('2025-12-09 13:00:00','YYYY-MM-DD HH24:MI:SS'),
            p_tsb            => TO_DATE('2025-12-09 13:30:00','YYYY-MM-DD HH24:MI:SS'),
            p_stop_at_nodb   => 2,
            p_departure_time => NULL,
            p_next_line_id   => NULL
         );
    CLOSE c;
    DBMS_OUTPUT.PUT_LINE('Test 8 passed: Movement with stop but no departure time');
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Test 8 failed: '||SQLERRM);
END;
/

/* ============================================================================================
   Test 9: Error: Non-existent line
   ============================================================================================ */

DECLARE
    c SYS_REFCURSOR;
BEGIN
    -- Should fail: line does not exist
    c := register_train_movement(
            p_schedule_id    => 1,
            p_line_id        => 9999, -- invalid
            p_direction      => 'A2B',
            p_tsa            => TO_DATE('2025-12-09 14:00:00','YYYY-MM-DD HH24:MI:SS'),
            p_tsb            => TO_DATE('2025-12-09 14:30:00','YYYY-MM-DD HH24:MI:SS'),
            p_stop_at_nodb   => 0,
            p_departure_time => NULL,
            p_next_line_id   => NULL
         );
    CLOSE c;
    DBMS_OUTPUT.PUT_LINE('Test 9 failed: Expected error for non-existent line');
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Test 9 passed: '||SQLERRM);
END;
/

/* ============================================================================================
   Test 10: Error: Non-existent next line
   ============================================================================================ */

DECLARE
    c SYS_REFCURSOR;
BEGIN
    -- Should fail: next line does not exist
    c := register_train_movement(
            p_schedule_id    => 1,
            p_line_id        => 1,
            p_direction      => 'A2B',
            p_tsa            => TO_DATE('2025-12-09 15:00:00','YYYY-MM-DD HH24:MI:SS'),
            p_tsb            => TO_DATE('2025-12-09 15:30:00','YYYY-MM-DD HH24:MI:SS'),
            p_stop_at_nodb   => 1,
            p_departure_time => TO_DATE('2025-12-09 15:45:00','YYYY-MM-DD HH24:MI:SS'),
            p_next_line_id   => 9999 -- invalid
         );
    CLOSE c;
    DBMS_OUTPUT.PUT_LINE('Test 10 failed: Expected error for non-existent next line');
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Test 10 passed: '||SQLERRM);
END;
/

/* ============================================================================================
   Test 11: Multiple sequential movements
   ============================================================================================ */

DECLARE
    c SYS_REFCURSOR;
BEGIN
    -- Register two sequential movements for the same schedule
    c := register_train_movement(
            p_schedule_id    => 1,
            p_line_id        => 1,
            p_direction      => 'A2B',
            p_tsa            => TO_DATE('2025-12-09 16:00:00','YYYY-MM-DD HH24:MI:SS'),
            p_tsb            => TO_DATE('2025-12-09 16:30:00','YYYY-MM-DD HH24:MI:SS'),
            p_stop_at_nodb   => 0,
            p_departure_time => NULL,
            p_next_line_id   => NULL
         );
    CLOSE c;

    c := register_train_movement(
            p_schedule_id    => 1,
            p_line_id        => 1,
            p_direction      => 'B2A',
            p_tsa            => TO_DATE('2025-12-09 17:00:00','YYYY-MM-DD HH24:MI:SS'),
            p_tsb            => TO_DATE('2025-12-09 17:30:00','YYYY-MM-DD HH24:MI:SS'),
            p_stop_at_nodb   => 0,
            p_departure_time => NULL,
            p_next_line_id   => NULL
         );
    CLOSE c;
    DBMS_OUTPUT.PUT_LINE('Test 11 passed: Multiple sequential movements');
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Test 11 failed: '||SQLERRM);
END;
/


/* ============================================================================================
   CLEANUP: Remove test data to restore database to pre-test state

   Purpose:
     - Removes all test movements and routes for Schedule 1
     - Ensures tests can be re-run without conflicts
     - Maintains referential integrity (delete segments before route)
   ============================================================================================ */
DELETE FROM RealRouteSegment
WHERE RealRouteId IN (SELECT RealRouteId FROM RealRoute WHERE ScheduleId = 1);

DELETE FROM RealRoute WHERE ScheduleId = 1;

COMMIT;
