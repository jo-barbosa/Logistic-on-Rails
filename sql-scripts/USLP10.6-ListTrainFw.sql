ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION list_train_freight_wagons(
    p_train_id IN NUMBER,
    p_at_date  IN DATE DEFAULT SYSDATE
) RETURN SYS_REFCURSOR
IS
    v_cur SYS_REFCURSOR;
    v_exists NUMBER;
BEGIN
    IF p_train_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20611, 'p_train_id is required.');
    END IF;

    IF p_at_date IS NULL THEN
        RAISE_APPLICATION_ERROR(-20612, 'p_at_date is required.');
    END IF;

    SELECT COUNT(*)
      INTO v_exists
      FROM Train
     WHERE TrainId = p_train_id;

    IF v_exists = 0 THEN
        RAISE_APPLICATION_ERROR(-20613, 'Train not found: ' || p_train_id);
    END IF;

    OPEN v_cur FOR
        SELECT DISTINCT
               fw.FreightWagonId   AS FreightWagonId,
               fw.FreightId        AS FreightId,
               fw.WagonId          AS WagonId,
               fw.StartDate        AS StartDate,
               fw.EndDate          AS EndDate,
               (wm.LengthMM)/1000          AS LengthM,
               wm.WeightT          AS WeightT,
               wm.MaxSpeed         AS MaxSpeed,
               wt.TypeName         AS WagonType
          FROM TrainFreight tf
          JOIN FreightWagon fw
            ON fw.FreightId = tf.FreightId
          JOIN Wagon w
            ON w.WagonId = fw.WagonId
          JOIN WagonModel wm
            ON wm.WagonModelId = w.WagonModelId
            JOIN WagonType wt
            ON wm.wagontypeid = wt.wagontypeid
         WHERE tf.TrainId = p_train_id
           -- freight is active on date
           AND tf.StartDate <= p_at_date
           AND (tf.EndDate IS NULL OR tf.EndDate > p_at_date)
           -- wagon is active on date
           AND fw.StartDate <= p_at_date
           AND (fw.EndDate IS NULL OR fw.EndDate > p_at_date)
         ORDER BY fw.FreightId, fw.FreightWagonId;

    RETURN v_cur;
END list_train_freight_wagons;
/