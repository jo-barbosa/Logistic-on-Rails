ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION list_unassigned_freights
RETURN SYS_REFCURSOR
IS
    v_cur SYS_REFCURSOR;
BEGIN
    OPEN v_cur FOR
        SELECT f.FreightId,
               f.nodeA,
               f.nodeB,
               f.StartDate,
               f.EndDate
          FROM Freight f
         WHERE NOT EXISTS (
                SELECT 1
                  FROM TrainFreight tf
                 WHERE tf.FreightId = f.FreightId
           )
         ORDER BY f.FreightId;

    RETURN v_cur;
END list_unassigned_freights;
/