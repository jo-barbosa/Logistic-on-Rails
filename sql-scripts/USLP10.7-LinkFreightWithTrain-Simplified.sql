
ALTER SESSION SET current_schema = G313LAPR;
/

CREATE OR REPLACE FUNCTION link_freight_with_train(
    p_freight_id   IN NUMBER,
    p_train_id     IN NUMBER,
    p_start_date   IN DATE DEFAULT SYSDATE
) RETURN SYS_REFCURSOR

IS
    v_cur                    SYS_REFCURSOR;

    -- IDs / counters
    v_trainfreight_id        NUMBER;
    v_count                  NUMBER;

    -- Train capacity & length checks (meters)
    v_train_maxlen           NUMBER;
    v_current_wagons_len     NUMBER;
    v_current_loco_len       NUMBER;
    v_new_wagons_len         NUMBER;
    v_total_len              NUMBER;

    -- Freight validity window
    v_freight_start          DATE;
    v_freight_end            DATE;

    -- Gauge compatibility
    v_num_locomotives        NUMBER;
    v_num_train_wagons       NUMBER;
    v_num_wagons             NUMBER;
    v_num_new_wagons         NUMBER;

BEGIN
    --------------------------------------------------------------------
    -- 0) BASIC INPUT
    --------------------------------------------------------------------
    IF p_start_date IS NULL THEN
        RAISE_APPLICATION_ERROR(-20000, 'StartDate is required.');
    END IF;

    --------------------------------------------------------------------
    -- 1) TRAIN EXISTS + GET TRAIN MAX LENGTH
    --------------------------------------------------------------------
    BEGIN
        SELECT t.MaxLength
          INTO v_train_maxlen
          FROM Train t
         WHERE t.TrainId = p_train_id;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20001, 'Train not found: ' || p_train_id);
    END;

    --------------------------------------------------------------------
    -- 7) INSERT TrainFreight (StartDate = p_start_date, EndDate = NULL)
    --------------------------------------------------------------------
    SELECT NVL(MAX(tf.TrainFreightId), 0) + 1
      INTO v_trainfreight_id
      FROM TrainFreight tf;

    INSERT INTO TrainFreight (
        TrainFreightId,
        TrainId,
        FreightId,
        StartDate,
        EndDate
    ) VALUES (
        v_trainfreight_id,
        p_train_id,
        p_freight_id,
        p_start_date,
        NULL
    );

    --------------------------------------------------------------------
    -- 8) RETURN CURSOR (one row per wagon in the freight at p_start_date)
    --------------------------------------------------------------------
    OPEN v_cur FOR
        SELECT v_trainfreight_id AS TrainFreightId,
               p_train_id        AS TrainId,
               p_freight_id      AS FreightId,
               fw.WagonId        AS WagonId
          FROM FreightWagon fw
         WHERE fw.FreightId = p_freight_id
           AND fw.StartDate <= p_start_date
           AND (fw.EndDate IS NULL OR fw.EndDate > p_start_date)
         ORDER BY fw.WagonId;

    RETURN v_cur;

EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        RAISE_APPLICATION_ERROR(-20099, 'Duplicate association detected (unique constraint violated).');
END link_freight_with_train;
/