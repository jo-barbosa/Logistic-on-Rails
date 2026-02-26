ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION list_freights_dropoff_at_node (
    p_node_id IN NUMBER
) RETURN SYS_REFCURSOR
IS
    v_cur SYS_REFCURSOR;
BEGIN
    IF p_node_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20001, 'p_node_id is required.');
    END IF;

    OPEN v_cur FOR
        SELECT f.FreightId
          FROM Freight f
         WHERE f.NodeB = p_node_id
           AND NOT EXISTS (
                SELECT 1
                  FROM TrainFreight tf
                 WHERE tf.FreightId = f.FreightId
           )
         ORDER BY f.FreightId;

    RETURN v_cur;
END list_freights_dropoff_at_node;
/
