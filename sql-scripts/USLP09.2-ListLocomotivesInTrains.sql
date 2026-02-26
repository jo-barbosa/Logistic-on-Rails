ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION list_locomotives_in_transit
RETURN SYS_REFCURSOR
IS
    v_cur SYS_REFCURSOR;
BEGIN
    OPEN v_cur FOR
        WITH active_tl AS (
            SELECT DISTINCT tl.LocoId, tl.TrainId
              FROM TrainLocomotive tl
             WHERE tl.StartDate <= SYSDATE
               AND (tl.EndDate IS NULL OR tl.EndDate > SYSDATE)
        ),
        train_routes AS (
            SELECT atl.LocoId, atl.TrainId, s.RouteId
              FROM active_tl atl
              JOIN Schedule s
                ON s.TrainId = atl.TrainId
             WHERE s.RouteId IS NOT NULL
        ),
        last_route_segment AS (
            SELECT rs.RouteId, rs.SeqNo, rs.LineId, rs.Direction
              FROM RouteSegment rs
              JOIN (
                    SELECT RouteId, MAX(SeqNo) AS MaxSeqNo
                      FROM RouteSegment
                     GROUP BY RouteId
                   ) mx
                ON mx.RouteId = rs.RouteId
               AND mx.MaxSeqNo = rs.SeqNo
        ),
        destination AS (
            SELECT tr.LocoId,
                   tr.TrainId,
                   tr.RouteId,
                   CASE
                     WHEN lrs.Direction = 'A2B' THEN rl.NodeIdB
                     WHEN lrs.Direction = 'B2A' THEN rl.NodeIdA
                     ELSE rl.NodeIdB
                   END AS EndNodeId
              FROM train_routes tr
              JOIN last_route_segment lrs
                ON lrs.RouteId = tr.RouteId
              JOIN RailLine rl
                ON rl.LineId = lrs.LineId
        )
        SELECT
            l.LocoId                    AS LocomotiveId,
            l.Name                      AS Name,
            l.TotalWeightT              AS TotalWeightT,

            lm.PowerKW                  AS PowerKW,
            lm.MaxSpeed                 AS MaxSpeed,
            lm.LengthM                  AS LengthM,
            lm.WidthM                   AS WidthM,
            lm.HeightM                  AS HeightM,
            lm.OperationalSpeedKMH      AS OperationalSpeedKmH,
            lm.TractionKN               AS TractionKN,

            d.EndNodeId                 AS EndNodeId
        FROM destination d
        JOIN Locomotive l
          ON l.LocoId = d.LocoId
        JOIN LocomotiveModel lm
          ON lm.ModelId = l.ModelId
        ORDER BY l.LocoId;

    RETURN v_cur;
END list_locomotives_in_transit;
/