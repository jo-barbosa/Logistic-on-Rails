-- =====================================================================
-- Function: get_route_endpoints
-- Purpose:  Returns all line endpoints for a given route, including
--           station names (endpoints)
--           and whether the train stops at the end station (NodeB).
-- Input:    p_route_id - the RouteId to query
-- Output:   SYS_REFCURSOR with detailed segment info for the route
-- =====================================================================
CREATE OR REPLACE FUNCTION get_route_endpoints(p_route_id IN NUMBER)
    RETURN SYS_REFCURSOR
AS
    rc SYS_REFCURSOR;
BEGIN
OPEN rc FOR
SELECT
    -- Sequence of the line in the route
    rs.SeqNo              AS route_seq,
    -- Line identifier
    rl.LineId             AS line_id,
    -- Name of the rail line
    rl.Name               AS line_name,
    -- Name of the first endpoint station of the line (respecting direction)
    CASE
        WHEN rs.Direction = 'A2B' THEN lnA.Name
        ELSE lnB.Name
        END                   AS station_a,
    -- Name of the second endpoint station of the line (respecting direction)
    CASE
        WHEN rs.Direction = 'A2B' THEN lnB.Name
        ELSE lnA.Name
        END                   AS station_b,
    -- Stops at Station B
    CASE
        WHEN rs.stopAtNodB = 1 THEN 'YES'
        ELSE 'NO'
        END                   AS is_stop_at_station_b
-- Gauge name (e.g., Iberian, Standard)
--g.Name                AS gauge,
-- Name of the corporation that owns the line
--c.Name                AS corporation,
-- Direction of travel for this segment (A2B / B2A)
--rs.Direction          AS direction
FROM
    RouteSegment rs
        JOIN RailLine    rl ON rs.LineId    = rl.LineId
        JOIN LineNode    lnA ON rl.NodeIdA = lnA.NodeId
        JOIN LineNode    lnB ON rl.NodeIdB = lnB.NodeId
--JOIN Gauge       g   ON rl.GaugeId = g.GaugeId
-- JOIN Corporation c   ON rl.CorporationId = c.CorporationId
WHERE
    -- Only segments for the requested route
    rs.RouteId = p_route_id
-- Order by route sequence
ORDER BY
    rs.SeqNo;

RETURN rc;
END;
/


-- =====================================================================
-- Anonymous block to test get_route_endpoints function
-- This block fetches and prints all endpoints for a given RouteId
-- =====================================================================
DECLARE
rc                SYS_REFCURSOR;

    v_route_seq       NUMBER;
    v_line_id         NUMBER;
    v_line_name       VARCHAR2(255);
    v_station_a       VARCHAR2(255);
    v_station_b       VARCHAR2(255);
    v_is_stop_b       VARCHAR2(10);
    --v_gauge           VARCHAR2(255);
    --v_corporation     VARCHAR2(255);
    --v_direction       VARCHAR2(10);
BEGIN
    -- Call the function for a specific RouteId (change as needed)
    rc := get_route_endpoints(1);

    -- Fetch each row from the cursor and print details
    LOOP
FETCH rc INTO
              v_route_seq,
              v_line_id,
              v_line_name,
              v_station_a,
              v_station_b,
              v_is_stop_b;
              --v_gauge,
              --v_corporation,
              --v_direction;
        EXIT WHEN rc%NOTFOUND;

        DBMS_OUTPUT.PUT_LINE(
              'Seq: '      || v_route_seq
           || ' | LineId: ' || v_line_id
           || ' | Line: '   || v_line_name
           || ' | From: '   || v_station_a
           || ' -> '        || v_station_b
           || ' | Stop@B: ' || v_is_stop_b
          -- || ' | Gauge: '  || v_gauge
          -- || ' | Corp: '   || v_corporation
          -- || ' | Dir: '    || v_direction
        );
END LOOP;

CLOSE rc;
END;
/
