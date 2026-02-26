ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION list_train_locomotives(
    p_train_id IN NUMBER,
    p_at_date  IN DATE DEFAULT SYSDATE
) RETURN SYS_REFCURSOR
IS
    v_cur SYS_REFCURSOR;
    v_exists NUMBER;
BEGIN
    IF p_train_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20601, 'p_train_id is required.');
    END IF;

    IF p_at_date IS NULL THEN
        RAISE_APPLICATION_ERROR(-20602, 'p_at_date is required.');
    END IF;

    SELECT COUNT(*)
      INTO v_exists
      FROM Train
     WHERE TrainId = p_train_id;

    IF v_exists = 0 THEN
        RAISE_APPLICATION_ERROR(-20603, 'Train not found: ' || p_train_id);
    END IF;

    OPEN v_cur FOR
        SELECT
            l.LocoId                        AS LocomotiveId,
            l.Name                          AS Name,
            l.TotalWeightT                  AS TotalWeightT,
            lm.PowerKW                      AS PowerKW,
            lm.MaxSpeed                     AS MaxSpeed,
            lm.LengthM                      AS LengthM,
            lm.WidthM                       AS WidthM,
            lm.HeightM                      AS HeightM,
            lm.OperationalSpeedKmH          AS OperationalSpeedKmH,
            lm.TractionKN                   AS TractionKN
        FROM TrainLocomotive tl
        JOIN Locomotive l
          ON l.LocoId = tl.LocoId
        JOIN LocomotiveModel lm
          ON lm.ModelId = l.ModelId
        WHERE tl.TrainId = p_train_id
          AND tl.StartDate <= p_at_date
          AND (tl.EndDate IS NULL OR tl.EndDate > p_at_date)
        ORDER BY tl.StartDate, l.LocoId;

    RETURN v_cur;
END list_train_locomotives;
/