ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION list_all_freights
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
         ORDER BY f.FreightId;

    RETURN v_cur;
END list_all_freights;
/