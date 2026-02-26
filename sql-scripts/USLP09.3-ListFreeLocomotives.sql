ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION list_free_locomotives
RETURN SYS_REFCURSOR
IS
    v_cur SYS_REFCURSOR;
BEGIN
    OPEN v_cur FOR
        SELECT
            l.LocoId               AS LocomotiveId,
            l.Name                 AS Name,
            l.TotalWeightT         AS TotalWeightT,

            lm.PowerKW             AS PowerKW,
            lm.MaxSpeed            AS MaxSpeed,
            lm.LengthM             AS LengthM,
            lm.WidthM              AS WidthM,
            lm.HeightM             AS HeightM,
            lm.OperationalSpeedKMH AS OperationalSpeedKmH,
            lm.TractionKN          AS TractionKN
        FROM Locomotive l
        JOIN LocomotiveModel lm
          ON lm.ModelId = l.ModelId
        WHERE NOT EXISTS (
            SELECT 1
              FROM TrainLocomotive tl
             WHERE tl.LocoId = l.LocoId
               AND tl.StartDate <= SYSDATE
               AND (tl.EndDate IS NULL OR tl.EndDate > SYSDATE)
        )
        ORDER BY l.LocoId;

    RETURN v_cur;
END list_free_locomotives;
/