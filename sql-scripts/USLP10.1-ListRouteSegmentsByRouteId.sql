ALTER SESSION SET current_schema = G313LAPR;
/

CREATE OR REPLACE FUNCTION list_route_segments_by_route(
    p_route_id IN NUMBER
    
) RETURN SYS_REFCURSOR
IS
    v_cur SYS_REFCURSOR;
    v_exists NUMBER;
BEGIN
    IF p_route_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20001, 'p_route_id is required.');
    END IF;

    SELECT COUNT(*)
      INTO v_exists
      FROM PlannedRoute
     WHERE RouteId = p_route_id;

    IF v_exists = 0 THEN
        RAISE_APPLICATION_ERROR(-20002, 'Route not found: ' || p_route_id);
    END IF;

    OPEN v_cur FOR
        SELECT rs.RouteSegmentId,
               rs.RouteId,
               rs.SeqNo,
               rs.LineId,
               rs.Direction,
               rs.StopAtNodB
          FROM RouteSegment rs
         WHERE rs.RouteId = p_route_id
         ORDER BY rs.SeqNo;

    RETURN v_cur;
END list_route_segments_by_route;
/