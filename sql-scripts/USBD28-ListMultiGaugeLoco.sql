-- =====================================================================
-- Function: get_multi_gauge_locos
-- Purpose:  Returns a list of all locomotives of a given operator
--           that support multiple gauges, including the locomotive's
--           model name and gauge width in millimeters.
-- Input:    p_operator_id - Id of the Operator (Corporation)
-- Output:   SYS_REFCURSOR with Locomotive Name, Model Name, and Gauge Width
-- =====================================================================
CREATE OR REPLACE FUNCTION get_multi_gauge_locos(p_operator_id IN NUMBER)
    RETURN SYS_REFCURSOR
AS
    rc SYS_REFCURSOR;
BEGIN
OPEN rc FOR
    SELECT
        L.Name AS locomotive_name,
        LM.ModelName AS locomotive_model,
        G.WidthMm AS gauge_width

    FROM
        Locomotive L
            JOIN Corporation C ON L.CorporationId = C.CorporationId
            JOIN CorporationRole CR ON C.RoleId = CR.RoleId
            JOIN LocomotiveModel LM ON L.ModelId = LM.ModelId
            JOIN GAUGE G ON LM.GaugeId = G.GaugeId
    WHERE
      -- Filter by RoleId = 2 (Operator)
        CR.RoleId = 2
      -- Filter by Operator ID (Input Parameter)
      AND C.CorporationId = p_operator_id
      -- Filter for models that support multiple gauges
      AND LM.ModelName IN (
        SELECT ModelName
        FROM LocomotiveModel
        GROUP BY ModelName
        HAVING COUNT(DISTINCT GaugeId) > 1
    )
    ORDER BY
        LM.ModelName;
RETURN rc;
END;
/


-- ==================================================================================
-- Anonymous block to test get_multi_gauge_locos function
-- This block fetches and prints the locomotives for a given Operator (id=2 = Medway)
-- ==================================================================================
DECLARE
    rc SYS_REFCURSOR;
    v_loco_name   VARCHAR2(255);
    v_model_name  VARCHAR2(255);
    v_gauge_width NUMBER;
    v_target_operator_id NUMBER := 2;
BEGIN
    rc := get_multi_gauge_locos(v_target_operator_id);

    DBMS_OUTPUT.PUT_LINE('List of Multi-Gauge Locomotives:');

    -- Fetch and print results
    LOOP
        FETCH rc INTO
            v_loco_name,
            v_model_name,
            v_gauge_width;
        EXIT WHEN rc%NOTFOUND;

        DBMS_OUTPUT.PUT_LINE('Locomotive: ' || v_loco_name || ' | Model: ' || v_model_name || ' | Gauge: ' || v_gauge_width || 'mm');
    END LOOP;

CLOSE rc;
END;
/