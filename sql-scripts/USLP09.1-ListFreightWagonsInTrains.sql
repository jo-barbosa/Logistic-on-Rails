ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION list_in_transit_freight_wagons
RETURN SYS_REFCURSOR
IS
    v_cur SYS_REFCURSOR;
BEGIN
    OPEN v_cur FOR
        SELECT DISTINCT
               fw.FreightWagonId                       AS FreightWagonId,
               CASE
                 WHEN last_rs.Direction = 'A2B' THEN rl.NodeIdB
                 WHEN last_rs.Direction = 'B2A' THEN rl.NodeIdA
                 ELSE NULL
               END                                     AS DestinationNodeId
          FROM Schedule s
          JOIN TrainFreight tf
            ON tf.TrainId = s.TrainId
           AND tf.EndDate IS NULL
          JOIN FreightWagon fw
            ON fw.FreightId = tf.FreightId
           AND fw.EndDate IS NULL
          JOIN (
                SELECT rs.RouteId, rs.LineId, rs.Direction
                  FROM RouteSegment rs
                 WHERE rs.SeqNo = (
                        SELECT MAX(rs2.SeqNo)
                          FROM RouteSegment rs2
                         WHERE rs2.RouteId = rs.RouteId
                 )
          ) last_rs
            ON last_rs.RouteId = s.RouteId
          JOIN RailLine rl
            ON rl.LineId = last_rs.LineId
         WHERE s.RouteId IS NOT NULL
           AND (last_rs.Direction IN ('A2B','B2A')); 

    RETURN v_cur;
END list_in_transit_freight_wagons;
/

        SELECT DISTINCT
               fw.FreightWagonId                       AS FreightWagonId,
               CASE
                 WHEN last_rs.Direction = 'A2B' THEN rl.NodeIdB
                 WHEN last_rs.Direction = 'B2A' THEN rl.NodeIdA
                 ELSE NULL
               END                                     AS DestinationNodeId
          FROM Schedule s
          JOIN TrainFreight tf
            ON tf.TrainId = s.TrainId
           AND tf.EndDate IS NULL
          JOIN FreightWagon fw
            ON fw.FreightId = tf.FreightId
           AND fw.EndDate IS NULL
          JOIN (
                SELECT rs.RouteId, rs.LineId, rs.Direction
                  FROM RouteSegment rs
                 WHERE rs.SeqNo = (
                        SELECT MAX(rs2.SeqNo)
                          FROM RouteSegment rs2
                         WHERE rs2.RouteId = rs.RouteId
                 )
          ) last_rs
            ON last_rs.RouteId = s.RouteId
          JOIN RailLine rl
            ON rl.LineId = last_rs.LineId
         WHERE s.RouteId IS NOT NULL
           AND (last_rs.Direction IN ('A2B','B2A')); 
