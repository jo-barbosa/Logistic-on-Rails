-- =====================================================================
-- Function: get_route_segments
-- Purpose:  Returns all line segments for a given route, including
--           station names (endpoints), gauge, corporation, and other details.
-- Input:    p_route_id - the RouteId to query
-- Output:   SYS_REFCURSOR with detailed segment info for the route
-- =====================================================================
CREATE OR REPLACE FUNCTION get_route_segments(p_route_id IN NUMBER)
    RETURN SYS_REFCURSOR
AS
    rc SYS_REFCURSOR;
BEGIN
    OPEN rc FOR
        SELECT
            -- Sequence of the line in the route
            rs.SeqNo AS route_seq,
            -- Name of the rail line
            rl.Name AS line_name,
            -- Unique identifier of the line segment
            ls.LineSegmentId,
            -- Sequence of the segment within the line
            ls.SeqNo AS segment_seq --,
            -- Name of the first endpoint station of the line
            --lnA.Name AS station_a,
            -- Name of the second endpoint station of the line
            --lnB.Name AS station_b,
            -- Length of the segment in meters
            --ls.LengthM,
            -- Speed limit for the segment (km/h)
            --ls.SpeedLimitKmH,
            -- 1 if electrified, 0 otherwise
            --ls.IsElectrified,
            -- Track type (e.g., Single, Double)
            --tt.TypeName AS track_type,
            -- Gauge name (e.g., Iberian, Standard)
            --g.Name AS gauge,
            -- Name of the corporation that owns the line
            --c.Name AS corporation
        FROM
            -- RouteSegment links a route to its lines, with order
            RouteSegment rs
                -- RailLine gives endpoints, gauge, and corporation for each line
                JOIN RailLine rl ON rs.LineId = rl.LineId
                -- LineSegment gives the physical segments of each line
                JOIN LineSegment ls ON rl.LineId = ls.LineId
                -- LineNode gives the names of the endpoints (stations)
                --JOIN LineNode lnA ON rl.NodeIdA = lnA.NodeId
                --JOIN LineNode lnB ON rl.NodeIdB = lnB.NodeId
                -- TrackType gives the type of track (single/double)
                --JOIN TrackType tt ON ls.TrackTypeId = tt.TrackTypeId
                -- Gauge gives the gauge name for the line
                --JOIN Gauge g ON rl.GaugeId = g.GaugeId
                -- Corporation gives the owner/operator name
                --JOIN Corporation c ON rl.CorporationId = c.CorporationId
        WHERE
            -- Only segments for the requested route
            rs.RouteId = p_route_id
        -- Order by route sequence, then by segment sequence within each line
        ORDER BY
            rs.SeqNo, ls.SeqNo;
    RETURN rc;
END;
/


-- =====================================================================
-- Anonymous block to test get_route_segments function
-- This block fetches and prints all segments for RouteId = 1
-- =====================================================================
DECLARE
    rc SYS_REFCURSOR;
    v_route_seq NUMBER;
    v_line_name VARCHAR2(255);
    v_line_segment_id NUMBER;
    v_segment_seq NUMBER;
    --v_station_a VARCHAR2(255);
    --v_station_b VARCHAR2(255);
    --v_length NUMBER;
    --v_speed NUMBER;
    --v_electrified NUMBER;
    --v_track_type VARCHAR2(255);
    --v_gauge VARCHAR2(255);
    --v_corporation VARCHAR2(255);
BEGIN
    -- Call the function for RouteId = 1 (change as needed)
    rc := get_route_segments(1);

    -- Fetch each row from the cursor and print details
    LOOP
        FETCH rc INTO v_route_seq
                    , v_line_name
                    , v_line_segment_id
                    , v_segment_seq
                    --, v_station_a
                    --, v_station_b
                    --, v_length
                    --, v_speed
                    --, v_electrified
                    --, v_track_type
                    --, v_gauge
                    --, v_corporation
        ;
        EXIT WHEN rc%NOTFOUND;
        DBMS_OUTPUT.PUT_LINE(
                --'RouteSeq: ' || v_route_seq ||
                'Line: ' || v_line_name ||
                ', SegmentId: ' || v_line_segment_id --||
                --', SegmentSeq: ' || v_segment_seq --||
                --', From: ' || v_station_a ||
                --', To: ' || v_station_b ||
                --', Length(m): ' || v_length ||
                --', SpeedLimit: ' || v_speed ||
                --', Electrified: ' || v_electrified ||
                --', TrackType: ' || v_track_type ||
                --', Gauge: ' || v_gauge ||
                --', Corporation: ' || v_corporation
        );
    END LOOP;
    CLOSE rc;
END;
/