-- =====================================================================
-- Function: get_unused_wagons
-- Purpose:  Returns all wagons that have not been used in the specified
--           date range, along with their details.
-- Input:    p_start_date - start of the date range
--           p_end_date   - end of the date range
-- Output:   SYS_REFCURSOR with details of unused wagons
-- =====================================================================

-- SELECT
--     w.WagonId,
--     l.name as at_Station,
--     w.Nmber as WagonNumber,
--     wt.TypeName as WagonType,
--     wm.WagonModelName as WagonModel,
--     c.name as OwnerCorporation
--
-- FROM Wagon w
-- LEFT JOIN WagonType wt ON w.WagonTypeId = wt.WagonTypeId
-- LEFT JOIN WagonModel wm ON w.WagonModelId = wm.WagonModelId
-- LEFT JOIN Corporation c ON w.CorporationId = c.CorporationId
-- LEFT JOIN NodeWagon nw ON w.WagonId = nw.WagonId
-- LEFT JOIN LineNode l ON nw.NodeId = l.NodeId
-- WHERE nw.StartDate > TO_DATE('2025-11-19 07:00:00', 'YYYY-MM-DD HH24:MI:SS')
--   AND (nw.EndDate IS NULL OR nw.EndDate >= TO_DATE('2025-11-21 09:00:00', 'YYYY-MM-DD HH24:MI:SS'))
-- ORDER BY w.WagonId;

CREATE OR REPLACE FUNCTION get_unused_wagons(
    p_start_date IN VARCHAR2,
    p_end_date IN VARCHAR2
)
    RETURN SYS_REFCURSOR
    IS
    v_cursor SYS_REFCURSOR;
BEGIN
    OPEN v_cursor FOR
        SELECT
            w.WagonId,
            (SELECT l.name FROM LineNode l, NodeWagon nw
             WHERE l.NodeId = nw.NodeId
               AND nw.WagonId = w.WagonId
               AND nw.StartDate > TO_DATE(p_start_date, 'YYYY-MM-DD HH24:MI:SS')
               AND (nw.EndDate IS NULL OR nw.EndDate >= TO_DATE(p_end_date, 'YYYY-MM-DD HH24:MI:SS'))
                 FETCH FIRST 1 ROW ONLY) as at_Station,
            w.Nmber as WagonNumber,
            (SELECT wt.TypeName FROM WagonType wt WHERE wt.WagonTypeId = w.WagonTypeId) as WagonType,
            (SELECT wm.WagonModelName FROM WagonModel wm WHERE wm.WagonModelId = w.WagonModelId) as WagonModel,
            (SELECT c.name FROM Corporation c WHERE c.CorporationId = w.CorporationId) as OwnerCorporation
        FROM Wagon w
        WHERE EXISTS (
            SELECT 1
            FROM NodeWagon nw
            WHERE nw.WagonId = w.WagonId
              AND nw.StartDate > TO_DATE(p_start_date, 'YYYY-MM-DD HH24:MI:SS')
              AND (nw.EndDate IS NULL OR nw.EndDate >= TO_DATE(p_end_date, 'YYYY-MM-DD HH24:MI:SS'))
        )
        ORDER BY w.WagonId;

    RETURN v_cursor;
END get_unused_wagons;
/

-- =====================================================================
-- Anonymous block to test get_unused_wagons function
-- This block fetches and prints all unused wagons in a given period
-- =====================================================================
DECLARE
    rc SYS_REFCURSOR;
    v_WagonId NUMBER;
    v_at_Station VARCHAR2(255);
    v_WagonNumber VARCHAR2(255);
    v_WagonType VARCHAR2(255);
    v_WagonModel VARCHAR2(255);
    v_OwnerCorporation VARCHAR2(255);
BEGIN
    -- Call the function for the specified date range
    rc := get_unused_wagons('2025-11-19 07:00:00', '2025-11-21 09:00:00');

    -- Fetch each row from the cursor and print details
    DBMS_OUTPUT.PUT_LINE('Wagon Id | At Station     | Wagon Number | Wagon Type                    | Wagon Model         | Owner Corporation');
    DBMS_OUTPUT.PUT_LINE('-' || LPAD('-', 120, '-'));
    LOOP
        FETCH rc INTO v_WagonId,
            v_at_Station,
            v_WagonNumber,
            v_WagonType,
            v_WagonModel,
            v_OwnerCorporation;
        EXIT WHEN rc%NOTFOUND;

        --         DBMS_OUTPUT.PUT_LINE('WagonId | at_Station | WagonNumber | WagonType | WagonModel | OwnerCorporation');
--         DBMS_OUTPUT.PUT_LINE('-' || LPAD('-', 120, '-'));

        DBMS_OUTPUT.PUT_LINE(
                RPAD(v_WagonId, 9) || '| ' ||
                RPAD(NVL(v_at_Station, 'N/A'), 15) || '| ' ||
                RPAD(NVL(v_WagonNumber, 'N/A'), 13) || '| ' ||
                RPAD(NVL(v_WagonType, 'N/A'), 30) || '| ' ||
                RPAD(NVL(v_WagonModel, 'N/A'), 20) || '| ' ||
                RPAD(NVL(v_OwnerCorporation, 'N/A'), 75)
        );
    END LOOP;

    CLOSE rc;
end;
