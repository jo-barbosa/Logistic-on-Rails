ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION link_locomotive_with_train(
    p_locomotive_id         IN NUMBER,
    p_train_id              IN NUMBER,
    p_start_date            IN DATE
) RETURN SYS_REFCURSOR
IS 
    v_cur SYS_REFCURSOR;

    v_count NUMBER;

    -- train capacity
    v_train_maxlen NUMBER;

    -- current occupancy (meters)
    v_current_loco_length  NUMBER;
    v_current_wagon_length NUMBER;

    -- new loco length (meters)
    v_new_loco_length NUMBER;

    -- total (meters)
    v_total_len NUMBER;

    -- gauge counts
    v_num_locomotives NUMBER;
    v_num_wagons      NUMBER;

    -- new PK
    v_trainlocomotive_id NUMBER;

    BEGIN

    -- ==========================================================
    -- 0) BASIC INPUT
    -- ==========================================================
    
        IF p_start_date IS NULL THEN
            RAISE_APPLICATION_ERROR(-20000, 'StartDate is required.');
        END IF;
    
    -- ==========================================================
    -- 1) TRAIN EXISTS + GET MAX LENGTH
    -- ==========================================================
    BEGIN
        SELECT MaxLength
          INTO v_train_maxlen
          FROM Train
         WHERE TrainId = p_train_id;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20001, 'Train not found: ' || p_train_id);
    END;


    -- ==========================================================
    -- 2) LOCOMOTIVE EXISTS + GET NEW LOCO LENGTH
    -- ==========================================================
    BEGIN
        SELECT lm.LengthM
          INTO v_new_loco_length
          FROM Locomotive l
          JOIN LocomotiveModel lm
            ON lm.ModelId = l.ModelId
         WHERE l.LocoId = p_locomotive_id;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20002, 'Locomotive not found: ' || p_locomotive_id);
    END;


    -- ==========================================================
    -- 7) INSERT TrainLocomotive
    -- ==========================================================

    SELECT NVL(MAX(tl.TrainLocomotiveId), 0) + 1
      INTO v_trainlocomotive_id
      FROM TrainLocomotive tl;

    INSERT INTO TrainLocomotive (
        TrainLocomotiveId,
        TrainId,
        LocoId,
        StartDate,
        EndDate
    ) VALUES (
        v_trainlocomotive_id,
        p_train_id,
        p_locomotive_id,
        p_start_date,
        NULL
    );

    -- ==========================================================
    -- 8) RETURN CURSOR
    -- ==========================================================
    OPEN v_cur FOR
        SELECT v_trainlocomotive_id AS TrainLocomotiveId,
               p_train_id          AS TrainId,
               p_locomotive_id     AS LocoId,
               p_start_date        AS StartDate
          FROM dual;

    RETURN v_cur;

EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        RAISE_APPLICATION_ERROR(-20099, 'Duplicate assignment detected (unique constraint violated).');
END link_locomotive_with_train;
/