ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION create_schedule(
    p_train_id        IN NUMBER,
    p_route_id        IN NUMBER,
    p_departure_time  IN DATE,
    p_arrival_time    IN DATE DEFAULT NULL
) RETURN SYS_REFCURSOR
IS
    v_cur        SYS_REFCURSOR;

    v_exists     NUMBER;
    v_schedule_id NUMBER;

    v_conflicts  NUMBER;
BEGIN
    -- ==========================================================
    -- 0) REQUIRED FIELDS
    -- ==========================================================
    IF p_train_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20621, 'p_train_id is required.');
    END IF;

    IF p_route_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20622, 'p_route_id is required.');
    END IF;

    IF p_departure_time IS NULL THEN
        RAISE_APPLICATION_ERROR(-20623, 'p_departure_time is required.');
    END IF;

    -- ==========================================================
    -- 1) TRAIN EXISTS
    -- ==========================================================
    SELECT COUNT(*)
      INTO v_exists
      FROM Train
     WHERE TrainId = p_train_id;

    IF v_exists = 0 THEN
        RAISE_APPLICATION_ERROR(-20625, 'Train not found: ' || p_train_id);
    END IF;

    -- ==========================================================
    -- 2) ROUTE EXISTS
    -- ==========================================================
    SELECT COUNT(*)
      INTO v_exists
      FROM PlannedRoute
     WHERE RouteId = p_route_id;

    IF v_exists = 0 THEN
        RAISE_APPLICATION_ERROR(-20626, 'Route not found: ' || p_route_id);
    END IF;

    -- ==========================================================
    -- 4) NEW ID (MAX+1)
    -- ==========================================================
    SELECT NVL(MAX(ScheduleId), 0) + 1
      INTO v_schedule_id
      FROM Schedule;

    -- ==========================================================
    -- 5) INSERT
    -- ==========================================================
    INSERT INTO Schedule (
        ScheduleId,
        TrainId,
        RouteId,
        DepartureTime,
        MovingStatusId
    ) VALUES (
        v_schedule_id,
        p_train_id,
        p_route_id,
        p_departure_time,
        1
    );

    -- ==========================================================
    -- 6) RETURN INSERTED ROW
    -- ==========================================================
    OPEN v_cur FOR
        SELECT s.ScheduleId,
               s.TrainId,
               s.RouteId,
               s.DepartureTime,
               s.MovingStatusId
          FROM Schedule s
         WHERE s.ScheduleId = v_schedule_id;

    RETURN v_cur;

EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        RAISE_APPLICATION_ERROR(-20699, 'Duplicate detected (unique constraint violated).');
END create_schedule;
/