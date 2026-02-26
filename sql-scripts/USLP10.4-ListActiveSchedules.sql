ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION list_active_schedules(
    p_at_date IN DATE DEFAULT SYSDATE
) RETURN SYS_REFCURSOR
IS
    v_cur SYS_REFCURSOR;
BEGIN
    IF p_at_date IS NULL THEN
        RAISE_APPLICATION_ERROR(-20501, 'p_at_date is required.');
    END IF;

    OPEN v_cur FOR
        SELECT s.ScheduleId,
               s.TrainId,
               s.RouteId,
               s.DepartureTime,
               s.ArrivalTime
          FROM Schedule s
         WHERE s.RouteId IS NOT NULL
           AND s.DepartureTime <= p_at_date
           AND (s.ArrivalTime IS NULL)
         ORDER BY s.ScheduleId;

    RETURN v_cur;
END list_active_schedules;
/
