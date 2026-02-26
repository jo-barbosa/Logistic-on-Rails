ALTER SESSION SET current_schema = G313LAPR

/

CREATE OR REPLACE FUNCTION list_free_trains
RETURN SYS_REFCURSOR
IS
    v_cur SYS_REFCURSOR;
BEGIN
    OPEN v_cur FOR
        SELECT
            t.TrainId   AS TrainId,
            t.Code      AS Code,
            t.MaxLength AS MaxLength
        FROM Train t
        WHERE NOT EXISTS (
            SELECT 1
              FROM Schedule s
             WHERE s.TrainId = t.TrainId
               AND s.RouteId IS NOT NULL
               AND s.DEPARTURETIME <= SYSDATE
              AND (s.ARRIVALTIME IS NULL OR s.ARRIVALTIME > SYSDATE)
        )
        ORDER BY t.TrainId;

    RETURN v_cur;
END list_free_trains;
/
