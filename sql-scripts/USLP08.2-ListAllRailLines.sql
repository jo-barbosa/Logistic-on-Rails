ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION list_rail_lines
RETURN SYS_REFCURSOR
IS
    v_cur SYS_REFCURSOR;
BEGIN
    OPEN v_cur FOR
        SELECT rl.LineId,
               rl.NodeIdA,
               rl.NodeIdB,
               rl.Name,
               NVL(SUM(ls.LengthM), 0) AS LengthM
          FROM RailLine rl
          LEFT JOIN LineSegment ls
            ON ls.LineId = rl.LineId
         GROUP BY rl.LineId, rl.NodeIdA, rl.NodeIdB, rl.Name
         ORDER BY rl.LineId;

    RETURN v_cur;
END list_rail_lines;
/