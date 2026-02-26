ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION list_freight_wagons(
    p_freight_id IN NUMBER
) RETURN SYS_REFCURSOR
IS
    v_cur SYS_REFCURSOR;
BEGIN
    IF p_freight_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20001, 'p_freight_id is required.');
    END IF;

    OPEN v_cur FOR
        SELECT
            fw.FreightWagonId                         AS FreightWagonId,
            fw.FreightId                               AS FreightId,
            fw.WagonId                                 AS WagonId,
            fw.StartDate                               AS StartDate,
            fw.EndDate                                 AS EndDate,

            -- Length in meters
            (wm.LengthMM / 1000)                       AS LengthM,

            -- Weight in tons
            wm.WeightT                                 AS WeightT,

            -- MaxSpeed
            wm.MaxSpeed                                  AS MaxSpeed,

            -- WagonType name
            wt.TypeName                                    AS WagonType

        FROM FreightWagon fw
        JOIN Wagon w
          ON w.WagonId = fw.WagonId
        JOIN WagonModel wm
          ON wm.WagonModelId = w.WagonModelId
        LEFT JOIN WagonType wt
          ON wt.WagonTypeId = wm.WagonTypeId
        WHERE fw.FreightId = p_freight_id
        ORDER BY fw.FreightWagonId;

    RETURN v_cur;
END list_freight_wagons;
/