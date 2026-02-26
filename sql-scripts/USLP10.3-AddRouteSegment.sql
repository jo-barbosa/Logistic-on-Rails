ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION add_route_segment (
    p_route_id        IN NUMBER,
    p_line_id         IN NUMBER,
    p_direction       IN VARCHAR2,
    p_stop_at_nodeb   IN NUMBER
) RETURN SYS_REFCURSOR
IS
    v_cur           SYS_REFCURSOR;
    v_exists        NUMBER;
    v_seqno         NUMBER;
    v_route_segment_id NUMBER;
BEGIN
    -- Required checks
    IF p_route_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20201, 'p_route_id is required.');
    ELSIF p_line_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20202, 'p_line_id is required.');
    ELSIF p_direction IS NULL THEN
        RAISE_APPLICATION_ERROR(-20203, 'p_direction is required.');
    END IF;

    IF p_direction NOT IN ('A2B','B2A') THEN
        RAISE_APPLICATION_ERROR(-20204, 'p_direction must be A2B or B2A.');
    END IF;

    IF p_stop_at_nodeb NOT IN (0,1) THEN
        RAISE_APPLICATION_ERROR(-20205, 'p_stop_at_nodeb must be 0 or 1.');
    END IF;

    -- Route must exist
    SELECT COUNT(*)
      INTO v_exists
      FROM PlannedRoute
     WHERE RouteId = p_route_id;

    IF v_exists = 0 THEN
        RAISE_APPLICATION_ERROR(-20206, 'Route not found: ' || p_route_id);
    END IF;

    -- RailLine must exist
    SELECT COUNT(*)
      INTO v_exists
      FROM RailLine
     WHERE LineId = p_line_id;

    IF v_exists = 0 THEN
        RAISE_APPLICATION_ERROR(-20207, 'RailLine not found: ' || p_line_id);
    END IF;

    -- Next seqno for this route
    SELECT NVL(MAX(SeqNo), 0) + 1
      INTO v_seqno
      FROM RouteSegment
     WHERE RouteId = p_route_id;

    -- Next RouteSegmentId globally
    SELECT NVL(MAX(RouteSegmentId), 0) + 1
      INTO v_route_segment_id
      FROM RouteSegment;

    -- Insert
    INSERT INTO RouteSegment (RouteSegmentId, RouteId, SeqNo, LineId, Direction, StopAtNodB)
    VALUES (v_route_segment_id, p_route_id, v_seqno, p_line_id, p_direction, p_stop_at_nodeb);

    -- Return inserted row
    OPEN v_cur FOR
        SELECT RouteId, SeqNo, LineId, Direction, StopAtNodB
          FROM RouteSegment
         WHERE RouteId = p_route_id
           AND SeqNo   = v_seqno;

    RETURN v_cur;

EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        RAISE_APPLICATION_ERROR(-20299, 'Duplicate detected (unique constraint violated).');
END add_route_segment;
/

SELECT *
FROM RouteSegment;