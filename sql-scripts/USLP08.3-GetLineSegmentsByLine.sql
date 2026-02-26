ALTER SESSION SET current_schema = G313LAPR;

CREATE OR REPLACE FUNCTION list_line_segments_by_line(
    p_line_id IN NUMBER
) RETURN SYS_REFCURSOR
IS
    v_cur SYS_REFCURSOR;
    v_exists NUMBER;
BEGIN
    -- 1) basic validation
    IF p_line_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20001, 'p_line_id is required.');
    END IF;

    -- 2) line must exist
    SELECT COUNT(*)
      INTO v_exists
      FROM RailLine
     WHERE LineId = p_line_id;

    IF v_exists = 0 THEN
        RAISE_APPLICATION_ERROR(-20002, 'RailLine not found: ' || p_line_id);
    END IF;

    -- 3) return segments ordered by SeqNo
    OPEN v_cur FOR
        SELECT
            ls.LineSegmentId,
            ls.LineId,
            ls.SeqNo,
            ls.TrackTypeId,
            ls.IsElectrified,
            ls.LengthM,
            ls.MaxWeightKGM,
            ls.SpeedLimitKMH
        FROM LineSegment ls
        WHERE ls.LineId = p_line_id
        ORDER BY ls.SeqNo;

    RETURN v_cur;
END list_line_segments_by_line;
/

