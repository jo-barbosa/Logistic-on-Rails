ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION list_line_nodes
RETURN SYS_REFCURSOR
IS
    v_cur SYS_REFCURSOR;
BEGIN
    OPEN v_cur FOR
        SELECT ln.NodeId,
               ln.Name
          FROM LineNode ln
         ORDER BY ln.NodeId;

    RETURN v_cur;
END list_line_nodes;
/
