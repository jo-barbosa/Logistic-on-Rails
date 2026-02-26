ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION list_routes
  RETURN SYS_REFCURSOR
IS
  v_cur SYS_REFCURSOR;
BEGIN
  OPEN v_cur FOR
    SELECT pr.RouteId,
           pr.Name
      FROM PLANNEDROUTE pr
     ORDER BY pr.RouteId;

  RETURN v_cur;
END list_routes;
/