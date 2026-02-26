ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION create_route (
    p_route_name IN VARCHAR2
) RETURN NUMBER
IS
    v_route_id NUMBER;
BEGIN
    IF p_route_name IS NULL OR TRIM(p_route_name) IS NULL THEN
        RAISE_APPLICATION_ERROR(-20101, 'p_route_name is required.');
    END IF;

    SELECT NVL(MAX(RouteId), 0) + 1
      INTO v_route_id
      FROM PlannedRoute;

    INSERT INTO PlannedRoute (RouteId, Name)
    VALUES (v_route_id, p_route_name);

    RETURN v_route_id;

EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        RAISE_APPLICATION_ERROR(-20199, 'Duplicate detected (unique constraint violated).');
END create_route;
/
