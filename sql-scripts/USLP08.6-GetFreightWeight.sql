ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION get_freight_weight_t (
    p_freight_id IN NUMBER
) RETURN NUMBER
IS
    v_exists NUMBER;
    v_weight NUMBER;
BEGIN
    IF p_freight_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20001, 'p_freight_id is required.');
    END IF;

    -- Freight must exist
    SELECT COUNT(*)
      INTO v_exists
      FROM Freight f
     WHERE f.FreightId = p_freight_id;

    IF v_exists = 0 THEN
        RAISE_APPLICATION_ERROR(-20002, 'Freight not found: ' || p_freight_id);
    END IF;

    -- Sum WagonModel.WeightT for all wagons associated to this freight
    SELECT NVL(SUM(wm.WeightT), 0)
      INTO v_weight
      FROM FreightWagon fw
      JOIN Wagon w
        ON w.WagonId = fw.WagonId
      JOIN WagonModel wm
        ON wm.WagonModelId = w.WagonModelId
     WHERE fw.FreightId = p_freight_id;

    RETURN v_weight;
END get_freight_weight_t;
/