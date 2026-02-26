/*==============================================================================
  USBD44-AddSegmentToExistingLine.sql
  ------------------------------------------------------------------------------
  Function : add_segment_to_existing_line
  User Story:
    USBD44 - As a Planner, I want to add a segment to an existing line.
    If the segment has a siding, then it must also be added.

  Purpose:
    Inserts a new segment into an existing rail line at a given SeqNo position.
    If the new segment includes a siding, the function splits the requested
    segment into 1, 2, or 3 LineSegment rows:
      - Single track parts use TrackTypeId = 1
      - Siding (double track) part uses TrackTypeId = 2
    Existing LineSegments of the same LineId with SeqNo >= p_seqno are shifted
    forward by the number of inserted segments to preserve ordering.

  Behavior (no siding):
    - Inserts exactly 1 LineSegment at p_seqno with TrackTypeId = 1.
    - Shifts existing segments where SeqNo >= p_seqno by +1.

  Behavior (with siding):
    The segment is split according to (p_siding_start, p_siding_extent):
      - FULL  : siding covers whole segment (start=0 and start+extent=length)
               -> inserts 1 segment (TrackTypeId=2)
      - BEGIN : siding starts at 0 and ends before length
               -> inserts 2 segments: [SIDING double] + [AFTER single]
      - END   : siding starts after 0 and ends at length
               -> inserts 2 segments: [BEFORE single] + [SIDING double]
      - MID   : siding starts after 0 and ends before length
               -> inserts 3 segments: [BEFORE single] + [SIDING double] + [AFTER single]
    - Shifts existing segments where SeqNo >= p_seqno by +insert_count.

  Siding position returned:
    The returned cursor includes a computed SidingPosition value:
      'FULL', 'BEGIN', 'MID', 'END', or NULL when p_has_siding = 0.

  Parameters:
    p_line_id           IN NUMBER  - Target RailLine identifier.
    p_seqno             IN NUMBER  - Insertion position within the line.
    p_is_electrified    IN NUMBER  - 0/1 flag applied to inserted segment(s).
    p_length_m          IN FLOAT   - Total length of the segment to be inserted (>0).
    p_max_weight_kgm    IN FLOAT   - Max allowed weight (>0).
    p_speed_limit_kmh   IN NUMBER   - Speed limit (>0).
    p_has_siding        IN NUMBER  - 0=no siding, 1=has siding.
    p_siding_start      IN FLOAT   - Start offset of siding within segment (required if siding).
    p_siding_extent     IN FLOAT   - Length of siding within segment (required if siding).

  Validations:
    - Required (NOT NULL): p_line_id, p_seqno, p_is_electrified, p_length_m,
      p_max_weight_kgm, p_speed_limit_kmh, p_has_siding.
    - Numeric: p_length_m > 0, p_max_weight_kgm > 0, p_speed_limit_kmh > 0.
    - Boolean flags: p_is_electrified in (0,1), p_has_siding in (0,1).
    - If p_has_siding = 0:
        p_siding_start and p_siding_extent must be NULL.
    - If p_has_siding = 1:
        p_siding_start must be in [0, p_length_m)
        p_siding_extent must be in (0, p_length_m]
        p_siding_start + p_siding_extent <= p_length_m
    - RailLine must exist.
    - p_seqno must be in [1 .. max(SeqNo)+1] for that line.

  Return:
    SYS_REFCURSOR returning the inserted segment rows (1..3 rows), ordered by SeqNo:
      LineSegmentId, LineId, SeqNo, TrackTypeId, LengthM, IsElectrified,
      MaxWeightKGM, SpeedLimitKMH, SidingPosition

  Side effects:
    - Updates existing LineSegment.SeqNo values for the given line to open space.
    - Inserts 1..3 rows into LineSegment.
    - Uses a temporary offset strategy to avoid unique collisions while shifting SeqNo.

  Exceptions / error codes:
    -20001 : p_line_id is required
    -20002 : p_seqno is required
    -20003 : p_is_electrified is required
    -20004 : p_length_m is required
    -20005 : p_max_weight_kgm is required
    -20006 : p_speed_limit_kmh is required
    -20007 : p_has_siding is required
    -20008 : p_length_m must be > 0
    -20009 : p_max_weight_kgm must be > 0
    -20010 : p_speed_limit_kmh must be > 0
    -20011 : p_has_siding must be 0 or 1
    -20012 : p_is_electrified must be 0 or 1
    -20013 : siding params must be NULL when p_has_siding=0
    -20014 : p_siding_start required when p_has_siding=1
    -20015 : p_siding_extent required when p_has_siding=1
    -20016 : p_siding_start out of allowed range
    -20017 : p_siding_extent out of allowed range
    -20018 : p_siding_start + p_siding_extent must be <= p_length_m
    -20019 : Line not found
    -20020 : p_seqno out of allowed range
    -20099 : Duplicate detected (unique constraint violated)

  Notes:
    - FLOAT columns may not preserve decimal values exactly;

    Author         / ISEP ID / Date:
    Daniel Ribeiro / 1240688 / December 2025
==============================================================================*/

ALTER SESSION SET current_schema = G313;

CREATE OR REPLACE FUNCTION add_segment_to_existing_line(
    p_line_id          IN   NUMBER,
    p_seqno            IN   NUMBER,
    p_is_electrified   IN   NUMBER,
    p_length_m         IN   FLOAT,
    p_max_weight_kgm   IN   FLOAT,
    p_speed_limit_kmh  IN   NUMBER,
    p_has_siding       IN   NUMBER,
    p_siding_start     IN   FLOAT,
    p_siding_extent    IN   FLOAT
) RETURN                    SYS_REFCURSOR
IS
    v_cur                SYS_REFCURSOR;
    v_line_exists           NUMBER;
    v_max_seqno             NUMBER;

    v_before_len            NUMBER := 0;
    v_siding_len            NUMBER := 0;
    v_after_len             NUMBER := 0;

    v_insert_count          NUMBER := 0;
    v_tmp_offset            NUMBER := 1000000;

    v_next_id               NUMBER;

    v_id1                   NUMBER := NULL;
    v_id2                   NUMBER := NULL;
    v_id3                   NUMBER := NULL;

    v_pos                   VARCHAR2(10) := NULL;
BEGIN
    -- ==========================================================
    -- 0) REQUIRED FIELDS (NOT NULL)
    -- ==========================================================
    IF p_line_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20001, 'p_line_id is required.');
    ELSIF p_seqno IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'p_seqno is required.');
    ELSIF p_is_electrified IS NULL THEN
        RAISE_APPLICATION_ERROR(-20003, 'p_is_electrified is required.');
    ELSIF p_length_m IS NULL THEN
        RAISE_APPLICATION_ERROR(-20004, 'p_length_m is required.');
    ELSIF p_max_weight_kgm IS NULL THEN
        RAISE_APPLICATION_ERROR(-20005, 'p_max_weight_kgm is required.');
    ELSIF p_speed_limit_kmh IS NULL THEN
        RAISE_APPLICATION_ERROR(-20006, 'p_speed_limit_kmh is required.');
    ELSIF p_has_siding IS NULL THEN
        RAISE_APPLICATION_ERROR(-20007, 'p_has_siding is required.');
    END IF;

    -- ==========================================================
    -- 1) BASIC NUMERIC CONSTRAINTS
    -- ==========================================================
    IF p_length_m <= 0 THEN
        RAISE_APPLICATION_ERROR(-20008, 'p_length_m must be > 0.');
    END IF;

    IF p_max_weight_kgm <= 0 THEN
        RAISE_APPLICATION_ERROR(-20009, 'p_max_weight_kgm must be > 0.');
    END IF;

    IF p_speed_limit_kmh <= 0 THEN
        RAISE_APPLICATION_ERROR(-20010, 'p_speed_limit_kmh must be > 0.');
    END IF;

    -- Optional but recommended: constrain booleans
    IF p_has_siding NOT IN (0, 1) THEN
        RAISE_APPLICATION_ERROR(-20011, 'p_has_siding must be 0 (no) or 1 (yes).');
    END IF;

    IF p_is_electrified NOT IN (0, 1) THEN
        RAISE_APPLICATION_ERROR(-20012, 'p_is_electrified must be 0 (no) or 1 (yes).');
    END IF;

    -- ==========================================================
    -- 2) SIDING VALIDATIONS
    -- ==========================================================
    IF p_has_siding = 0 THEN
        IF p_siding_start IS NOT NULL OR p_siding_extent IS NOT NULL THEN
            RAISE_APPLICATION_ERROR(-20013,
                'If p_has_siding = 0, then p_siding_start and p_siding_extent must be NULL.'
            );
        END IF;

    ELSE
        -- p_has_siding = 1
        IF p_siding_start IS NULL THEN
            RAISE_APPLICATION_ERROR(-20014, 'p_siding_start is required when p_has_siding = 1.');
        END IF;

        IF p_siding_extent IS NULL THEN
            RAISE_APPLICATION_ERROR(-20015, 'p_siding_extent is required when p_has_siding = 1.');
        END IF;

        -- start in [0, p_length_m) (practically; start=p_length_m would force extent=0)
        IF p_siding_start < 0 OR p_siding_start >= p_length_m THEN
            RAISE_APPLICATION_ERROR(-20016,
                'p_siding_start must be in [0, p_length_m). Given=' || p_siding_start
            );
        END IF;

        -- extent in (0, p_length_m]
        IF p_siding_extent <= 0 OR p_siding_extent > p_length_m THEN
            RAISE_APPLICATION_ERROR(-20017,
                'p_siding_extent must be in (0, p_length_m]. Given=' || p_siding_extent
            );
        END IF;

        IF (p_siding_start + p_siding_extent) > p_length_m THEN
            RAISE_APPLICATION_ERROR(-20018,
                'p_siding_start + p_siding_extent must be <= p_length_m.'
            );
        END IF;
    END IF;

    -- ==========================================================
    -- 3) LINE EXISTS
    -- ==========================================================
    SELECT COUNT(*)
      INTO v_line_exists
      FROM RailLine
     WHERE LineId = p_line_id;

    IF v_line_exists = 0 THEN
        RAISE_APPLICATION_ERROR(-20019, 'Line not found: ' || p_line_id);
    END IF;

    -- ==========================================================
    -- 4) SEQNO RANGE: [1 .. max(seqno)+1] FOR THAT LINE
    -- ==========================================================
    SELECT NVL(MAX(ls.SeqNo), 0)
      INTO v_max_seqno
      FROM LineSegment ls
     WHERE ls.LineId = p_line_id;

    IF p_seqno < 1 OR p_seqno > (v_max_seqno + 1) THEN
        RAISE_APPLICATION_ERROR(-20020,
            'p_seqno out of range. Allowed [1..' || (v_max_seqno + 1) ||
            '] for LineId=' || p_line_id || '. Given=' || p_seqno
        );
    END IF;

    -- ==========================================================
    -- 5) COMPUTE SPLIT LENGTHS + INSERT COUNT + SIDING POSITION
    -- ==========================================================
    IF p_has_siding = 0 THEN
        v_insert_count := 1;
        v_pos := NULL;
    ELSE
        v_before_len := p_siding_start;
        v_siding_len := p_siding_extent;
        v_after_len  := p_length_m - (p_siding_start + p_siding_extent);

        IF v_before_len = 0 AND v_after_len = 0 THEN
            v_pos := 'FULL';
            v_insert_count := 1;  -- single segment, double track
        ELSIF v_before_len = 0 AND v_after_len > 0 THEN
            v_pos := 'BEGIN';
            v_insert_count := 2;  -- siding + after
        ELSIF v_before_len > 0 AND v_after_len = 0 THEN
            v_pos := 'END';
            v_insert_count := 2;  -- before + siding
        ELSE
            v_pos := 'MID';
            v_insert_count := 3;  -- before + siding + after
        END IF;
    END IF;

    -- ==========================================================
    -- 6) SHIFT EXISTING SEGMENTS (SeqNo >= p_seqno)
    --    Shift by v_insert_count, using a temporary offset to avoid
    --    unique constraint collisions on (LineId, SeqNo).
    -- ==========================================================
    -- Step A: move away to avoid collisions
    UPDATE LineSegment
       SET SeqNo = SeqNo + v_tmp_offset
     WHERE LineId = p_line_id
       AND SeqNo >= p_seqno;

    -- Step B: bring back, shifted by insert_count
    UPDATE LineSegment
       SET SeqNo = (SeqNo - v_tmp_offset) + v_insert_count
     WHERE LineId = p_line_id
       AND SeqNo >= p_seqno + v_tmp_offset;

    -- ==========================================================
    -- 7) GET NEW IDs (manual MAX+1 strategy)
    -- ==========================================================
    SELECT NVL(MAX(LineSegmentId), 0) + 1
      INTO v_next_id
      FROM LineSegment;

    -- ==========================================================
    -- 8) INSERT NEW SEGMENT(S)
    -- ==========================================================
    IF p_has_siding = 0 THEN
        v_id1 := v_next_id;

        INSERT INTO LineSegment(
            LineSegmentId, LineId, SeqNo, TrackTypeId,
            IsElectrified, LengthM, MaxWeightKGM, SpeedLimitKMH
        ) VALUES (
            v_id1, p_line_id, p_seqno, 1,
            p_is_electrified, p_length_m, p_max_weight_kgm, p_speed_limit_kmh
        );

    ELSE
        -- With siding: insert 1 (FULL) or 2 or 3 segments
        IF v_pos = 'FULL' THEN
            v_id1 := v_next_id;

            INSERT INTO LineSegment(
                LineSegmentId, LineId, SeqNo, TrackTypeId,
                IsElectrified, LengthM, MaxWeightKGM, SpeedLimitKMH
            ) VALUES (
                v_id1, p_line_id, p_seqno, 2,
                p_is_electrified, p_length_m, p_max_weight_kgm, p_speed_limit_kmh
            );

        -- With siding: insert 2 or 3 segments
        ELSIF v_pos = 'BEGIN' THEN
            -- [SIDING(double)] + [AFTER(single)]
            v_id1 := v_next_id;
            v_id2 := v_next_id + 1;

                INSERT INTO LineSegment(
                    LineSegmentId, LineId, SeqNo, TrackTypeId,
                    IsElectrified, LengthM, MaxWeightKGM, SpeedLimitKMH
                ) VALUES (
                    v_id1, p_line_id, p_seqno, 2,
                    p_is_electrified, v_siding_len, p_max_weight_kgm, p_speed_limit_kmh
                );

                INSERT INTO LineSegment(
                    LineSegmentId, LineId, SeqNo, TrackTypeId,
                    IsElectrified, LengthM, MaxWeightKGM, SpeedLimitKMH
                ) VALUES (
                    v_id2, p_line_id, p_seqno + 1, 1,
                    p_is_electrified, v_after_len, p_max_weight_kgm, p_speed_limit_kmh
                );

        ELSIF v_pos = 'END' THEN
            -- [BEFORE(single)] + [SIDING(double)]
            v_id1 := v_next_id;
            v_id2 := v_next_id + 1;

                INSERT INTO LineSegment(
                    LineSegmentId, LineId, SeqNo, TrackTypeId,
                    IsElectrified, LengthM, MaxWeightKGM, SpeedLimitKMH
                ) VALUES (
                    v_id1, p_line_id, p_seqno, 1,
                    p_is_electrified, v_before_len, p_max_weight_kgm, p_speed_limit_kmh
                );

                INSERT INTO LineSegment(
                    LineSegmentId, LineId, SeqNo, TrackTypeId,
                    IsElectrified, LengthM, MaxWeightKGM, SpeedLimitKMH
                ) VALUES (
                    v_id2, p_line_id, p_seqno + 1, 2,
                    p_is_electrified, v_siding_len, p_max_weight_kgm, p_speed_limit_kmh
                );
        ELSE
            -- MID: [BEFORE(single)] + [SIDING(double)] + [AFTER(single)]
            v_id1 := v_next_id;
            v_id2 := v_next_id + 1;
            v_id3 := v_next_id + 2;

                INSERT INTO LineSegment(
                    LineSegmentId, LineId, SeqNo, TrackTypeId,
                    IsElectrified, LengthM, MaxWeightKGM, SpeedLimitKMH
                ) VALUES (
                    v_id1, p_line_id, p_seqno, 1,
                    p_is_electrified, v_before_len, p_max_weight_kgm, p_speed_limit_kmh
                );

                INSERT INTO LineSegment(
                    LineSegmentId, LineId, SeqNo, TrackTypeId,
                    IsElectrified, LengthM, MaxWeightKGM, SpeedLimitKMH
                ) VALUES (
                    v_id2, p_line_id, p_seqno + 1, 2,
                    p_is_electrified, v_siding_len, p_max_weight_kgm, p_speed_limit_kmh
                );

                INSERT INTO LineSegment(
                    LineSegmentId, LineId, SeqNo, TrackTypeId,
                    IsElectrified, LengthM, MaxWeightKGM, SpeedLimitKMH
                ) VALUES (
                    v_id3, p_line_id, p_seqno + 2, 1,
                    p_is_electrified, v_after_len, p_max_weight_kgm, p_speed_limit_kmh
                );

        END IF;
    END IF;

    -- ==========================================================
    -- 9) RETURN CURSOR WITH INSERTED ROWS
    -- ==========================================================
    OPEN v_cur FOR
        SELECT ls.LineSegmentId,
               ls.LineId,
               ls.SeqNo,
               ls.TrackTypeId,
               ls.LengthM,
               ls.IsElectrified,
               ls.MaxWeightKGM,
               ls.SpeedLimitKMH,
               v_pos AS SidingPosition
          FROM LineSegment ls
         WHERE ls.LineSegmentId IN (v_id1, v_id2, v_id3)
         ORDER BY ls.SeqNo;

    RETURN v_cur;

EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        RAISE_APPLICATION_ERROR(-20099, 'Duplicate detected (unique constraint violated).');
END add_segment_to_existing_line;
/

--=========================
-- TESTING ADD_SEGMENT_TO_EXISTING_LINE (USBD44)
-- Schema: G313
-- Assumption: LineId=8 exists and currently has 3 segments with SeqNo 1,2,3
--=========================

ALTER SESSION SET current_schema = G313;

--==========================================================
-- TEST 1: SUCCESS / HAPPY PATH (NO SIDING)
-- Inserts 1 segment at SeqNo=2 and shifts old SeqNo>=2 by +1
--==========================================================
DECLARE
  v_cur SYS_REFCURSOR;

  v_id   NUMBER;
  v_line NUMBER;
  v_seq  NUMBER;
  v_track NUMBER;
  v_len  NUMBER;
  v_elec NUMBER;
  v_mw   NUMBER;
  v_spd  NUMBER;
  v_pos  VARCHAR2(10);

  v_rows NUMBER := 0;

  v_before_cnt NUMBER;
  v_after_cnt  NUMBER;
  v_before_max NUMBER;
  v_after_max  NUMBER;

  PROCEDURE close_cur IS
  BEGIN
    IF v_cur%ISOPEN THEN CLOSE v_cur; END IF;
  EXCEPTION WHEN OTHERS THEN NULL;
  END;
BEGIN
  DBMS_OUTPUT.PUT_LINE('TEST 1 - SUCCESS CASE: insert 1 segment (no siding) at line 8 seqno 2');
  SAVEPOINT sp_test;

  SELECT COUNT(*), NVL(MAX(SeqNo),0)
    INTO v_before_cnt, v_before_max
    FROM LineSegment
   WHERE LineId = 8;

  IF v_before_cnt != 3 OR v_before_max != 3 THEN
    RAISE_APPLICATION_ERROR(-20998,
      'Precondition failed: expected 3 segments and max seqno=3 for line 8, got cnt='||
      v_before_cnt||' max='||v_before_max);
  END IF;

  v_cur := add_segment_to_existing_line(
    p_line_id         => 8,
    p_seqno           => 2,
    p_is_electrified  => 1,
    p_length_m        => 10,
    p_max_weight_kgm  => 25000,
    p_speed_limit_kmh => 90,
    p_has_siding      => 0,
    p_siding_start    => NULL,
    p_siding_extent   => NULL
  );

  LOOP
    FETCH v_cur INTO v_id, v_line, v_seq, v_track, v_len, v_elec, v_mw, v_spd, v_pos;
    EXIT WHEN v_cur%NOTFOUND;
    v_rows := v_rows + 1;

    -- Assert returned row correctness
    IF v_line != 8 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: returned wrong LineId='||v_line);
    END IF;
    IF v_seq != 2 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: returned wrong SeqNo='||v_seq||' expected 2');
    END IF;
    IF v_track != 1 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: expected TrackTypeId=1, got '||v_track);
    END IF;
    IF v_len != 10 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: expected LengthM=10, got '||v_len);
    END IF;
    IF v_pos IS NOT NULL THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: expected SidingPosition NULL for no-siding, got '||v_pos);
    END IF;
  END LOOP;
  close_cur;

  IF v_rows != 1 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected cursor to return 1 row, got '||v_rows);
  END IF;

  -- Assert line now has 4 segments and seqnos go to 4
  SELECT COUNT(*), NVL(MAX(SeqNo),0)
    INTO v_after_cnt, v_after_max
    FROM LineSegment
   WHERE LineId = 8;

  IF v_after_cnt != 4 OR v_after_max != 4 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: after insert expected cnt=4,maxseq=4 got cnt='||
      v_after_cnt||' max='||v_after_max);
  END IF;

  -- Assert our inserted segment exists exactly once at seqno=2
  SELECT COUNT(*)
    INTO v_after_cnt
    FROM LineSegment
   WHERE LineId = 8
     AND SeqNo = 2
     AND TrackTypeId = 1
     AND LengthM = 10;

  IF v_after_cnt != 1 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected exactly 1 inserted segment at seqno=2');
  END IF;

  DBMS_OUTPUT.PUT_LINE('  PASS: inserted 1 segment and shifted seqnos correctly.');
  ROLLBACK TO sp_test;
EXCEPTION
  WHEN OTHERS THEN
    close_cur;
    ROLLBACK TO sp_test;
    DBMS_OUTPUT.PUT_LINE('  FAIL: '||SQLERRM);
    RAISE;
END;
/

--==========================================================
-- TEST 2: SUCCESS / HAPPY PATH (SIDING MID -> 3 segments)
-- length=10, siding_start=2, extent=3 => before=2, siding=3, after=5
-- inserts at seqno 2,3,4 with track 1/2/1, position=MID
-- shifts old seqno>=2 by +3
--==========================================================
DECLARE
  v_cur SYS_REFCURSOR;

  v_id   NUMBER;
  v_line NUMBER;
  v_seq  NUMBER;
  v_track NUMBER;
  v_len  NUMBER;
  v_elec NUMBER;
  v_mw   NUMBER;
  v_spd  NUMBER;
  v_pos  VARCHAR2(10);

  v_rows NUMBER := 0;

  v_before_cnt NUMBER;
  v_after_cnt  NUMBER;
  v_after_max  NUMBER;

  -- for checking returned lengths/tracktypes by seqno
  v_seen_seq2 NUMBER := 0;
  v_seen_seq3 NUMBER := 0;
  v_seen_seq4 NUMBER := 0;

  PROCEDURE close_cur IS
  BEGIN
    IF v_cur%ISOPEN THEN CLOSE v_cur; END IF;
  EXCEPTION WHEN OTHERS THEN NULL;
  END;
BEGIN
  DBMS_OUTPUT.PUT_LINE('TEST 2 - SUCCESS CASE: insert siding MID (3 segments) at line 8 seqno 2');
  SAVEPOINT sp_test;

  SELECT COUNT(*) INTO v_before_cnt
    FROM LineSegment
   WHERE LineId = 8;

  IF v_before_cnt != 3 THEN
    RAISE_APPLICATION_ERROR(-20998,'Precondition failed: expected 3 segments on line 8, got '||v_before_cnt);
  END IF;

  v_cur := add_segment_to_existing_line(
    p_line_id         => 8,
    p_seqno           => 2,
    p_is_electrified  => 1,
    p_length_m        => 10,
    p_max_weight_kgm  => 25000,
    p_speed_limit_kmh => 90,
    p_has_siding      => 1,
    p_siding_start    => 2,
    p_siding_extent   => 3
  );

  LOOP
    FETCH v_cur INTO v_id, v_line, v_seq, v_track, v_len, v_elec, v_mw, v_spd, v_pos;
    EXIT WHEN v_cur%NOTFOUND;
    v_rows := v_rows + 1;

    IF v_line != 8 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: wrong LineId in cursor='||v_line);
    END IF;

    IF v_pos != 'MID' THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: expected SidingPosition=MID, got '||NVL(v_pos,'NULL'));
    END IF;

    -- Validate each piece by seqno
    IF v_seq = 2 THEN
      v_seen_seq2 := 1;
      IF v_track != 1 OR v_len != 2 THEN
        RAISE_APPLICATION_ERROR(-20998,'FAIL: seq2 expected track=1 len=2 got track='||v_track||' len='||v_len);
      END IF;
    ELSIF v_seq = 3 THEN
      v_seen_seq3 := 1;
      IF v_track != 2 OR v_len != 3 THEN
        RAISE_APPLICATION_ERROR(-20998,'FAIL: seq3 expected track=2 len=3 got track='||v_track||' len='||v_len);
      END IF;
    ELSIF v_seq = 4 THEN
      v_seen_seq4 := 1;
      IF v_track != 1 OR v_len != 5 THEN
        RAISE_APPLICATION_ERROR(-20998,'FAIL: seq4 expected track=1 len=5 got track='||v_track||' len='||v_len);
      END IF;
    ELSE
      RAISE_APPLICATION_ERROR(-20998,'FAIL: unexpected SeqNo returned='||v_seq);
    END IF;
  END LOOP;
  close_cur;

  IF v_rows != 3 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected 3 rows in cursor, got '||v_rows);
  END IF;
  IF v_seen_seq2=0 OR v_seen_seq3=0 OR v_seen_seq4=0 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected returned seqno 2,3,4 all present');
  END IF;

  -- After insert: line should have 6 segments total; max seqno should be 6
  SELECT COUNT(*), NVL(MAX(SeqNo),0)
    INTO v_after_cnt, v_after_max
    FROM LineSegment
   WHERE LineId = 8;

  IF v_after_cnt != 6 OR v_after_max != 6 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected cnt=6 maxseq=6, got cnt='||v_after_cnt||' max='||v_after_max);
  END IF;

  DBMS_OUTPUT.PUT_LINE('  PASS: inserted 3 segments (MID) and shifted seqnos correctly.');
  ROLLBACK TO sp_test;
EXCEPTION
  WHEN OTHERS THEN
    close_cur;
    ROLLBACK TO sp_test;
    DBMS_OUTPUT.PUT_LINE('  FAIL: '||SQLERRM);
    RAISE;
END;
/
--==========================================================
-- TEST 3: SUCCESS / HAPPY PATH (SIDING FULL -> 1 segment, tracktype=2)
-- length=10, start=0, extent=10 => FULL, insert_count=1
--==========================================================
DECLARE
  v_cur SYS_REFCURSOR;

  v_id   NUMBER;
  v_line NUMBER;
  v_seq  NUMBER;
  v_track NUMBER;
  v_len  NUMBER;
  v_elec NUMBER;
  v_mw   NUMBER;
  v_spd  NUMBER;
  v_pos  VARCHAR2(10);

  v_rows NUMBER := 0;

  PROCEDURE close_cur IS
  BEGIN
    IF v_cur%ISOPEN THEN CLOSE v_cur; END IF;
  EXCEPTION WHEN OTHERS THEN NULL;
  END;
BEGIN
  DBMS_OUTPUT.PUT_LINE('TEST 3 - SUCCESS CASE: insert siding FULL (1 segment, double track) at line 8 seqno 2');
  SAVEPOINT sp_test;

  v_cur := add_segment_to_existing_line(
    p_line_id         => 8,
    p_seqno           => 2,
    p_is_electrified  => 0,
    p_length_m        => 10,
    p_max_weight_kgm  => 30000,
    p_speed_limit_kmh => 80,
    p_has_siding      => 1,
    p_siding_start    => 0,
    p_siding_extent   => 10
  );

  LOOP
    FETCH v_cur INTO v_id, v_line, v_seq, v_track, v_len, v_elec, v_mw, v_spd, v_pos;
    EXIT WHEN v_cur%NOTFOUND;
    v_rows := v_rows + 1;

    IF v_pos != 'FULL' THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: expected FULL got '||NVL(v_pos,'NULL'));
    END IF;
    IF v_track != 2 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: expected TrackTypeId=2 for FULL siding, got '||v_track);
    END IF;
    IF v_len != 10 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: expected LengthM=10 got '||v_len);
    END IF;
  END LOOP;
  close_cur;

  IF v_rows != 1 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected 1 row, got '||v_rows);
  END IF;

  DBMS_OUTPUT.PUT_LINE('  PASS: FULL siding inserted 1 double-track segment.');
  ROLLBACK TO sp_test;
EXCEPTION
  WHEN OTHERS THEN
    close_cur;
    ROLLBACK TO sp_test;
    DBMS_OUTPUT.PUT_LINE('  FAIL: '||SQLERRM);
    RAISE;
END;
/

--==========================================================
-- TEST 4: SUCCESS / SIDING BEGIN -> 2 segments
-- length=10, siding_start=0, extent=3 => BEGIN
-- inserts at seqno 2,3:
--   seqno 2: track=2 len=3
--   seqno 3: track=1 len=7
-- shifts old seqno>=2 by +2  (so old 2->4, old 3->5)
--==========================================================

DECLARE
  v_cur SYS_REFCURSOR;

  v_id   NUMBER;
  v_line NUMBER;
  v_seq  NUMBER;
  v_track NUMBER;
  v_len  NUMBER;
  v_elec NUMBER;
  v_mw   NUMBER;
  v_spd  NUMBER;
  v_pos  VARCHAR2(10);

  v_rows NUMBER := 0;

  v_before_cnt NUMBER;
  v_before_max NUMBER;
  v_after_cnt  NUMBER;
  v_after_max  NUMBER;

  v_seen2 NUMBER := 0;
  v_seen3 NUMBER := 0;

  PROCEDURE close_cur IS
  BEGIN
    IF v_cur%ISOPEN THEN CLOSE v_cur; END IF;
  EXCEPTION WHEN OTHERS THEN NULL;
  END;

BEGIN
  DBMS_OUTPUT.PUT_LINE('TEST 4 - SUCCESS CASE: siding BEGIN (2 segments) at line 8 seqno 2');
  SAVEPOINT sp_test;

  -- precondition check
  SELECT COUNT(*), NVL(MAX(SeqNo),0)
    INTO v_before_cnt, v_before_max
    FROM LineSegment
   WHERE LineId = 8;

  IF v_before_cnt != 3 OR v_before_max != 3 THEN
    RAISE_APPLICATION_ERROR(-20998,
      'Precondition failed: expected cnt=3 max=3 for line 8, got cnt='||
      v_before_cnt||' max='||v_before_max);
  END IF;

  v_cur := add_segment_to_existing_line(
    p_line_id         => 8,
    p_seqno           => 2,
    p_is_electrified  => 1,
    p_length_m        => 10,
    p_max_weight_kgm  => 25000,
    p_speed_limit_kmh => 90,
    p_has_siding      => 1,
    p_siding_start    => 0,
    p_siding_extent   => 3
  );

  LOOP
    FETCH v_cur INTO v_id, v_line, v_seq, v_track, v_len, v_elec, v_mw, v_spd, v_pos;
    EXIT WHEN v_cur%NOTFOUND;
    v_rows := v_rows + 1;

    IF v_line != 8 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: wrong LineId='||v_line);
    END IF;

    IF v_pos != 'BEGIN' THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: expected SidingPosition=BEGIN got '||NVL(v_pos,'NULL'));
    END IF;

    IF v_seq = 2 THEN
      v_seen2 := 1;
      IF v_track != 2 OR v_len != 3 THEN
        RAISE_APPLICATION_ERROR(-20998,'FAIL: seq2 expected track=2 len=3 got track='||v_track||' len='||v_len);
      END IF;
    ELSIF v_seq = 3 THEN
      v_seen3 := 1;
      IF v_track != 1 OR v_len != 7 THEN
        RAISE_APPLICATION_ERROR(-20998,'FAIL: seq3 expected track=1 len=7 got track='||v_track||' len='||v_len);
      END IF;
    ELSE
      RAISE_APPLICATION_ERROR(-20998,'FAIL: unexpected SeqNo returned='||v_seq||' expected 2 or 3');
    END IF;
  END LOOP;
  close_cur;

  IF v_rows != 2 OR v_seen2 = 0 OR v_seen3 = 0 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected 2 returned rows (seq2+seq3). got rows='||v_rows);
  END IF;

  -- after insert: expect 5 segments total, max seqno 5
  SELECT COUNT(*), NVL(MAX(SeqNo),0)
    INTO v_after_cnt, v_after_max
    FROM LineSegment
   WHERE LineId = 8;

  IF v_after_cnt != 5 OR v_after_max != 5 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected cnt=5 max=5 after insert got cnt='||
      v_after_cnt||' max='||v_after_max);
  END IF;

  -- assert old segments shifted: original seqno 2 and 3 should now be 4 and 5
  SELECT COUNT(*)
    INTO v_after_cnt
    FROM LineSegment
   WHERE LineId = 8
     AND SeqNo IN (4,5);

  IF v_after_cnt != 2 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected 2 shifted segments at seqno 4 and 5');
  END IF;

  DBMS_OUTPUT.PUT_LINE('  PASS: BEGIN siding inserted 2 segments and shifted existing seqnos.');
  ROLLBACK TO sp_test;

EXCEPTION
  WHEN OTHERS THEN
    close_cur;
    ROLLBACK TO sp_test;
    DBMS_OUTPUT.PUT_LINE('  FAIL: '||SQLERRM);
    RAISE;
END;
/

--==========================================================
-- TEST 5: SUCCESS / SIDING END -> 2 segments
-- length=10, siding_start=7, extent=3 => END
-- inserts at seqno 2,3:
--   seqno 2: track=1 len=7
--   seqno 3: track=2 len=3
-- shifts old seqno>=2 by +2  (so old 2->4, old 3->5)
--==========================================================

DECLARE
  v_cur SYS_REFCURSOR;

  v_id   NUMBER;
  v_line NUMBER;
  v_seq  NUMBER;
  v_track NUMBER;
  v_len  NUMBER;
  v_elec NUMBER;
  v_mw   NUMBER;
  v_spd  NUMBER;
  v_pos  VARCHAR2(10);

  v_rows NUMBER := 0;

  v_before_cnt NUMBER;
  v_before_max NUMBER;
  v_after_cnt  NUMBER;
  v_after_max  NUMBER;

  v_seen2 NUMBER := 0;
  v_seen3 NUMBER := 0;

  PROCEDURE close_cur IS
  BEGIN
    IF v_cur%ISOPEN THEN CLOSE v_cur; END IF;
  EXCEPTION WHEN OTHERS THEN NULL;
  END;

BEGIN
  DBMS_OUTPUT.PUT_LINE('TEST 5 - SUCCESS CASE: siding END (2 segments) at line 8 seqno 2');
  SAVEPOINT sp_test;

  -- precondition check
  SELECT COUNT(*), NVL(MAX(SeqNo),0)
    INTO v_before_cnt, v_before_max
    FROM LineSegment
   WHERE LineId = 8;

  IF v_before_cnt != 3 OR v_before_max != 3 THEN
    RAISE_APPLICATION_ERROR(-20998,
      'Precondition failed: expected cnt=3 max=3 for line 8, got cnt='||
      v_before_cnt||' max='||v_before_max);
  END IF;

  v_cur := add_segment_to_existing_line(
    p_line_id         => 8,
    p_seqno           => 2,
    p_is_electrified  => 1,
    p_length_m        => 10,
    p_max_weight_kgm  => 25000,
    p_speed_limit_kmh => 90,
    p_has_siding      => 1,
    p_siding_start    => 7,
    p_siding_extent   => 3
  );

  LOOP
    FETCH v_cur INTO v_id, v_line, v_seq, v_track, v_len, v_elec, v_mw, v_spd, v_pos;
    EXIT WHEN v_cur%NOTFOUND;
    v_rows := v_rows + 1;

    IF v_line != 8 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: wrong LineId='||v_line);
    END IF;

    IF v_pos != 'END' THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: expected SidingPosition=END got '||NVL(v_pos,'NULL'));
    END IF;

    IF v_seq = 2 THEN
      v_seen2 := 1;
      IF v_track != 1 OR v_len != 7 THEN
        RAISE_APPLICATION_ERROR(-20998,'FAIL: seq2 expected track=1 len=7 got track='||v_track||' len='||v_len);
      END IF;
    ELSIF v_seq = 3 THEN
      v_seen3 := 1;
      IF v_track != 2 OR v_len != 3 THEN
        RAISE_APPLICATION_ERROR(-20998,'FAIL: seq3 expected track=2 len=3 got track='||v_track||' len='||v_len);
      END IF;
    ELSE
      RAISE_APPLICATION_ERROR(-20998,'FAIL: unexpected SeqNo returned='||v_seq||' expected 2 or 3');
    END IF;
  END LOOP;
  close_cur;

  IF v_rows != 2 OR v_seen2 = 0 OR v_seen3 = 0 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected 2 returned rows (seq2+seq3). got rows='||v_rows);
  END IF;

  -- after insert: expect 5 segments total, max seqno 5
  SELECT COUNT(*), NVL(MAX(SeqNo),0)
    INTO v_after_cnt, v_after_max
    FROM LineSegment
   WHERE LineId = 8;

  IF v_after_cnt != 5 OR v_after_max != 5 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected cnt=5 max=5 after insert got cnt='||
      v_after_cnt||' max='||v_after_max);
  END IF;

  DBMS_OUTPUT.PUT_LINE('  PASS: END siding inserted 2 segments and shifted existing seqnos.');
  ROLLBACK TO sp_test;

EXCEPTION
  WHEN OTHERS THEN
    close_cur;
    ROLLBACK TO sp_test;
    DBMS_OUTPUT.PUT_LINE('  FAIL: '||SQLERRM);
    RAISE;
END;
/

--==========================================================
-- TEST 6: SUCCESS / INSERT AT BEGINNING OF LINE (p_seqno = 1)
-- No siding (1 segment). Should shift ALL existing segments by +1.
-- Precondition: LineId=8 has 3 segments with SeqNo = 1..3.
-- After insert: total 4 segments, max SeqNo = 4.
-- New segment should be SeqNo=1, TrackTypeId=1, LengthM=5.
--==========================================================

DECLARE
  v_cur SYS_REFCURSOR;

  v_id   NUMBER;
  v_line NUMBER;
  v_seq  NUMBER;
  v_track NUMBER;
  v_len  NUMBER;
  v_elec NUMBER;
  v_mw   NUMBER;
  v_spd  NUMBER;
  v_pos  VARCHAR2(10);

  v_rows NUMBER := 0;

  v_before_cnt NUMBER;
  v_before_max NUMBER;
  v_after_cnt  NUMBER;
  v_after_max  NUMBER;

  PROCEDURE close_cur IS
  BEGIN
    IF v_cur%ISOPEN THEN CLOSE v_cur; END IF;
  EXCEPTION WHEN OTHERS THEN NULL;
  END;

BEGIN
  DBMS_OUTPUT.PUT_LINE('TEST 6 - SUCCESS CASE: insert at beginning (p_seqno=1), no siding');
  SAVEPOINT sp_test;

  -- Precondition check
  SELECT COUNT(*), NVL(MAX(SeqNo),0)
    INTO v_before_cnt, v_before_max
    FROM LineSegment
   WHERE LineId = 8;

  IF v_before_cnt != 3 OR v_before_max != 3 THEN
    RAISE_APPLICATION_ERROR(-20998,
      'Precondition failed: expected cnt=3 max=3 for line 8, got cnt='||
      v_before_cnt||' max='||v_before_max);
  END IF;

  -- Call function: no siding => 1 inserted segment (TrackTypeId=1)
  v_cur := add_segment_to_existing_line(
    p_line_id         => 8,
    p_seqno           => 1,
    p_is_electrified  => 1,
    p_length_m        => 5,
    p_max_weight_kgm  => 20000,
    p_speed_limit_kmh => 80,
    p_has_siding      => 0,
    p_siding_start    => NULL,
    p_siding_extent   => NULL
  );

  -- Assert cursor returns exactly 1 row and it’s correct
  LOOP
    FETCH v_cur INTO v_id, v_line, v_seq, v_track, v_len, v_elec, v_mw, v_spd, v_pos;
    EXIT WHEN v_cur%NOTFOUND;
    v_rows := v_rows + 1;

    IF v_line != 8 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: wrong LineId='||v_line);
    END IF;

    IF v_seq != 1 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: expected returned SeqNo=1, got '||v_seq);
    END IF;

    IF v_track != 1 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: expected TrackTypeId=1 (single), got '||v_track);
    END IF;

    IF v_len != 5 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: expected LengthM=5, got '||v_len);
    END IF;

    IF v_elec != 1 OR v_mw != 20000 OR v_spd != 80 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: unexpected attributes elec='||v_elec||' mw='||v_mw||' spd='||v_spd);
    END IF;

    IF v_pos IS NOT NULL THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: expected SidingPosition NULL for no siding, got '||v_pos);
    END IF;
  END LOOP;
  close_cur;

  IF v_rows != 1 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected 1 returned row, got '||v_rows);
  END IF;

  -- After insert: 4 segments, max seqno 4
  SELECT COUNT(*), NVL(MAX(SeqNo),0)
    INTO v_after_cnt, v_after_max
    FROM LineSegment
   WHERE LineId = 8;

  IF v_after_cnt != 4 OR v_after_max != 4 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected cnt=4 max=4 after insert, got cnt='||
      v_after_cnt||' max='||v_after_max);
  END IF;

  -- Assert that old segments are shifted: there must now be segments at SeqNo 2,3,4
  SELECT COUNT(*)
    INTO v_after_cnt
    FROM LineSegment
   WHERE LineId = 8
     AND SeqNo IN (2,3,4);

  IF v_after_cnt != 3 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected old segments shifted to seq 2,3,4 (3 rows), got '||v_after_cnt);
  END IF;

  DBMS_OUTPUT.PUT_LINE('  PASS: inserted at seqno=1 and shifted existing segments by +1.');
  ROLLBACK TO sp_test;

EXCEPTION
  WHEN OTHERS THEN
    close_cur;
    ROLLBACK TO sp_test;
    DBMS_OUTPUT.PUT_LINE('  FAIL: '||SQLERRM);
    RAISE;
END;
/

--==========================================================
-- TEST 7: SUCCESS / INSERT AT END OF LINE (p_seqno = max+1)
-- No siding (1 segment). Should NOT shift anything.
-- Precondition: LineId=8 has 3 segments with SeqNo = 1..3.
-- Insert at SeqNo=4.
-- After insert: total 4 segments, max SeqNo = 4.
--==========================================================

DECLARE
  v_cur SYS_REFCURSOR;

  v_id   NUMBER;
  v_line NUMBER;
  v_seq  NUMBER;
  v_track NUMBER;
  v_len  NUMBER;
  v_elec NUMBER;
  v_mw   NUMBER;
  v_spd  NUMBER;
  v_pos  VARCHAR2(10);

  v_rows NUMBER := 0;

  v_before_cnt NUMBER;
  v_before_max NUMBER;
  v_after_cnt  NUMBER;
  v_after_max  NUMBER;

  PROCEDURE close_cur IS
  BEGIN
    IF v_cur%ISOPEN THEN CLOSE v_cur; END IF;
  EXCEPTION WHEN OTHERS THEN NULL;
  END;

BEGIN
  DBMS_OUTPUT.PUT_LINE('TEST 7 - SUCCESS CASE: insert at end (p_seqno=max+1), no siding');
  SAVEPOINT sp_test;

  -- Precondition check + compute max
  SELECT COUNT(*), NVL(MAX(SeqNo),0)
    INTO v_before_cnt, v_before_max
    FROM LineSegment
   WHERE LineId = 8;

  IF v_before_cnt != 3 OR v_before_max != 3 THEN
    RAISE_APPLICATION_ERROR(-20998,
      'Precondition failed: expected cnt=3 max=3 for line 8, got cnt='||
      v_before_cnt||' max='||v_before_max);
  END IF;

  -- Insert at end => seqno = max + 1 = 4
  v_cur := add_segment_to_existing_line(
    p_line_id         => 8,
    p_seqno           => v_before_max + 1,
    p_is_electrified  => 0,
    p_length_m        => 8,
    p_max_weight_kgm  => 30000,
    p_speed_limit_kmh => 70,
    p_has_siding      => 0,
    p_siding_start    => NULL,
    p_siding_extent   => NULL
  );

  -- Assert cursor returns exactly 1 row and it’s correct
  LOOP
    FETCH v_cur INTO v_id, v_line, v_seq, v_track, v_len, v_elec, v_mw, v_spd, v_pos;
    EXIT WHEN v_cur%NOTFOUND;
    v_rows := v_rows + 1;

    IF v_line != 8 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: wrong LineId='||v_line);
    END IF;

    IF v_seq != 4 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: expected returned SeqNo=4, got '||v_seq);
    END IF;

    IF v_track != 1 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: expected TrackTypeId=1 (single), got '||v_track);
    END IF;

    IF v_len != 8 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: expected LengthM=8, got '||v_len);
    END IF;

    IF v_elec != 0 OR v_mw != 30000 OR v_spd != 70 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: unexpected attributes elec='||v_elec||' mw='||v_mw||' spd='||v_spd);
    END IF;

    IF v_pos IS NOT NULL THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: expected SidingPosition NULL for no siding, got '||v_pos);
    END IF;
  END LOOP;
  close_cur;

  IF v_rows != 1 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected 1 returned row, got '||v_rows);
  END IF;

  -- After insert: 4 segments, max seqno 4
  SELECT COUNT(*), NVL(MAX(SeqNo),0)
    INTO v_after_cnt, v_after_max
    FROM LineSegment
   WHERE LineId = 8;

  IF v_after_cnt != 4 OR v_after_max != 4 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected cnt=4 max=4 after insert, got cnt='||
      v_after_cnt||' max='||v_after_max);
  END IF;

  -- Assert original seqnos still exist unchanged (1,2,3)
  SELECT COUNT(*)
    INTO v_after_cnt
    FROM LineSegment
   WHERE LineId = 8
     AND SeqNo IN (1,2,3);

  IF v_after_cnt != 3 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected original segments still at seq 1,2,3 (3 rows), got '||v_after_cnt);
  END IF;

  DBMS_OUTPUT.PUT_LINE('  PASS: inserted at seqno=max+1 without shifting existing segments.');
  ROLLBACK TO sp_test;

EXCEPTION
  WHEN OTHERS THEN
    close_cur;
    ROLLBACK TO sp_test;
    DBMS_OUTPUT.PUT_LINE('  FAIL: '||SQLERRM);
    RAISE;
END;
/

--==========================================================
-- TEST 8: SUCCESS CASE - decimal values in measurements
-- No siding (1 segment). Validate returned values match inputs.
--==========================================================

DECLARE
  v_cur SYS_REFCURSOR;

  v_id   NUMBER;
  v_line NUMBER;
  v_seq  NUMBER;
  v_track NUMBER;
  v_len  FLOAT;
  v_elec NUMBER;
  v_mw   FLOAT;
  v_spd  NUMBER;
  v_pos  VARCHAR2(10);

  v_rows NUMBER := 0;

  -- expected decimal inputs
  c_len  CONSTANT FLOAT := 12.75;
  c_mw   CONSTANT FLOAT := 50.67;
  c_spd  CONSTANT NUMBER := 99;

  c_eps  CONSTANT FLOAT := 0.0001;

  PROCEDURE close_cur IS
  BEGIN
    IF v_cur%ISOPEN THEN CLOSE v_cur; END IF;
  EXCEPTION WHEN OTHERS THEN NULL;
  END;

BEGIN
  DBMS_OUTPUT.PUT_LINE('TEST 8 - SUCCESS CASE: decimal values for length/weight/speed');
  SAVEPOINT sp_test;

  v_cur := add_segment_to_existing_line(
    p_line_id         => 8,
    p_seqno           => 1,
    p_is_electrified  => 1,
    p_length_m        => c_len,
    p_max_weight_kgm  => c_mw,
    p_speed_limit_kmh => c_spd,
    p_has_siding      => 0,
    p_siding_start    => NULL,
    p_siding_extent   => NULL
  );

  LOOP
    FETCH v_cur INTO v_id, v_line, v_seq, v_track, v_len, v_elec, v_mw, v_spd, v_pos;
    EXIT WHEN v_cur%NOTFOUND;
    v_rows := v_rows + 1;

    IF v_line != 8 OR v_seq != 1 OR v_track != 1 OR v_elec != 1 THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: unexpected returned base fields');
    END IF;

    IF v_len != c_len THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: LengthM mismatch. got='||v_len||' expected='||c_len);
    END IF;

    IF v_mw != c_mw THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: MaxWeightKGM mismatch. got='||v_mw||' expected='||c_mw);
    END IF;

    IF v_spd != c_spd THEN
      RAISE_APPLICATION_ERROR(-20998,'FAIL: SpeedLimitKMH mismatch. got='||v_spd||' expected='||c_spd);
    END IF;
  END LOOP;

  close_cur;

  IF v_rows != 1 THEN
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected 1 returned row, got '||v_rows);
  END IF;

  DBMS_OUTPUT.PUT_LINE('  PASS: decimals persisted and returned correctly.');
  ROLLBACK TO sp_test;

EXCEPTION
  WHEN OTHERS THEN
    close_cur;
    ROLLBACK TO sp_test;
    DBMS_OUTPUT.PUT_LINE('  FAIL: '||SQLERRM);
    RAISE;
END;
/

--==========================================================
-- FAIL TESTS (VALIDATION + EXISTENCE + RANGE)
--==========================================================

--=========================
-- TEST 9: FAIL - LINE NOT FOUND (expect ORA-20019)
--=========================
DECLARE
  v_cur SYS_REFCURSOR;
  PROCEDURE close_cur IS BEGIN IF v_cur%ISOPEN THEN CLOSE v_cur; END IF; EXCEPTION WHEN OTHERS THEN NULL; END;
BEGIN
  DBMS_OUTPUT.PUT_LINE('TEST 9 - FAILCASE: line not found (expect ORA-20019)');
  SAVEPOINT sp_test;

  BEGIN
    v_cur := add_segment_to_existing_line(999999, 1, 1, 10, 1000, 50, 0, NULL, NULL);
    close_cur;
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected -20019 but succeeded');
  EXCEPTION
    WHEN OTHERS THEN
      close_cur;
      IF SQLCODE = -20019 THEN
        DBMS_OUTPUT.PUT_LINE('  PASS: blocked -> '||SQLERRM);
      ELSE
        DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20019 got '||SQLCODE||' '||SQLERRM);
        RAISE;
      END IF;
  END;

  ROLLBACK TO sp_test;
END;
/
--=========================
-- TEST 10: FAIL - SEQNO OUT OF RANGE (expect ORA-20020)
-- line 8 has max seqno 3 normally; seqno 99 should fail
--=========================
DECLARE
  v_cur SYS_REFCURSOR;
  PROCEDURE close_cur IS BEGIN IF v_cur%ISOPEN THEN CLOSE v_cur; END IF; EXCEPTION WHEN OTHERS THEN NULL; END;
BEGIN
  DBMS_OUTPUT.PUT_LINE('TEST 10 - FAILCASE: seqno out of range (expect ORA-20020)');
  SAVEPOINT sp_test;

  BEGIN
    v_cur := add_segment_to_existing_line(8, 99, 1, 10, 1000, 50, 0, NULL, NULL);
    close_cur;
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected -20020 but succeeded');
  EXCEPTION
    WHEN OTHERS THEN
      close_cur;
      IF SQLCODE = -20020 THEN
        DBMS_OUTPUT.PUT_LINE('  PASS: blocked -> '||SQLERRM);
      ELSE
        DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20020 got '||SQLCODE||' '||SQLERRM);
        RAISE;
      END IF;
  END;

  ROLLBACK TO sp_test;
END;
/
--=========================
-- TEST 11: FAIL - INVALID p_has_siding (expect ORA-20011)
--=========================
DECLARE
  v_cur SYS_REFCURSOR;
  PROCEDURE close_cur IS BEGIN IF v_cur%ISOPEN THEN CLOSE v_cur; END IF; EXCEPTION WHEN OTHERS THEN NULL; END;
BEGIN
  DBMS_OUTPUT.PUT_LINE('TEST 11 - FAILCASE: invalid has_siding (expect ORA-20011)');
  SAVEPOINT sp_test;

  BEGIN
    v_cur := add_segment_to_existing_line(8, 1, 1, 10, 1000, 50, 9, NULL, NULL);
    close_cur;
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected -20011 but succeeded');
  EXCEPTION
    WHEN OTHERS THEN
      close_cur;
      IF SQLCODE = -20011 THEN
        DBMS_OUTPUT.PUT_LINE('  PASS: blocked -> '||SQLERRM);
      ELSE
        DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20011 got '||SQLCODE||' '||SQLERRM);
        RAISE;
      END IF;
  END;

  ROLLBACK TO sp_test;
END;
/
--=========================
-- TEST 12: FAIL - has_siding=0 but siding params not null (expect ORA-20013)
--=========================
DECLARE
  v_cur SYS_REFCURSOR;
  PROCEDURE close_cur IS BEGIN IF v_cur%ISOPEN THEN CLOSE v_cur; END IF; EXCEPTION WHEN OTHERS THEN NULL; END;
BEGIN
  DBMS_OUTPUT.PUT_LINE('TEST 12 - FAILCASE: has_siding=0 but siding params provided (expect ORA-20013)');
  SAVEPOINT sp_test;

  BEGIN
    v_cur := add_segment_to_existing_line(8, 1, 1, 10, 1000, 50, 0, 1, 2);
    close_cur;
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected -20013 but succeeded');
  EXCEPTION
    WHEN OTHERS THEN
      close_cur;
      IF SQLCODE = -20013 THEN
        DBMS_OUTPUT.PUT_LINE('  PASS: blocked -> '||SQLERRM);
      ELSE
        DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20013 got '||SQLCODE||' '||SQLERRM);
        RAISE;
      END IF;
  END;

  ROLLBACK TO sp_test;
END;
/
--=========================
-- TEST 13: FAIL - has_siding=1 but extent null (expect ORA-20015)
--=========================
DECLARE
  v_cur SYS_REFCURSOR;
  PROCEDURE close_cur IS BEGIN IF v_cur%ISOPEN THEN CLOSE v_cur; END IF; EXCEPTION WHEN OTHERS THEN NULL; END;
BEGIN
  DBMS_OUTPUT.PUT_LINE('TEST 13 - FAILCASE: has_siding=1 but extent NULL (expect ORA-20015)');
  SAVEPOINT sp_test;

  BEGIN
    v_cur := add_segment_to_existing_line(8, 1, 1, 10, 1000, 50, 1, 2, NULL);
    close_cur;
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected -20015 but succeeded');
  EXCEPTION
    WHEN OTHERS THEN
      close_cur;
      IF SQLCODE = -20015 THEN
        DBMS_OUTPUT.PUT_LINE('  PASS: blocked -> '||SQLERRM);
      ELSE
        DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20015 got '||SQLCODE||' '||SQLERRM);
        RAISE;
      END IF;
  END;

  ROLLBACK TO sp_test;
END;
/
--=========================
-- TEST 14: FAIL - siding_start + extent > length (expect ORA-20018)
--=========================
DECLARE
  v_cur SYS_REFCURSOR;
  PROCEDURE close_cur IS BEGIN IF v_cur%ISOPEN THEN CLOSE v_cur; END IF; EXCEPTION WHEN OTHERS THEN NULL; END;
BEGIN
  DBMS_OUTPUT.PUT_LINE('TEST 14 - FAILCASE: siding_start+extent > length (expect ORA-20018)');
  SAVEPOINT sp_test;

  BEGIN
    v_cur := add_segment_to_existing_line(8, 1, 1, 10, 1000, 50, 1, 8, 5);
    close_cur;
    RAISE_APPLICATION_ERROR(-20998,'FAIL: expected -20018 but succeeded');
  EXCEPTION
    WHEN OTHERS THEN
      close_cur;
      IF SQLCODE = -20018 THEN
        DBMS_OUTPUT.PUT_LINE('  PASS: blocked -> '||SQLERRM);
      ELSE
        DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20018 got '||SQLCODE||' '||SQLERRM);
        RAISE;
      END IF;
  END;

  ROLLBACK TO sp_test;
END;
/

--==========================================================
-- TEST 15: FAIL CASE - p_siding_start >= p_length_m  (expect ORA-20016)
-- Example: length=10, siding_start=12 (invalid)
--==========================================================

DECLARE
  v_cur SYS_REFCURSOR;

  PROCEDURE close_cur IS
  BEGIN
    IF v_cur%ISOPEN THEN CLOSE v_cur; END IF;
  EXCEPTION WHEN OTHERS THEN NULL;
  END;

BEGIN
  DBMS_OUTPUT.PUT_LINE('TEST 15 - FAILCASE: siding_start >= length (expect ORA-20016)');
  SAVEPOINT sp_test;

  BEGIN
    v_cur := add_segment_to_existing_line(
      p_line_id         => 8,
      p_seqno           => 1,
      p_is_electrified  => 1,
      p_length_m        => 10,
      p_max_weight_kgm  => 10000,
      p_speed_limit_kmh => 80,
      p_has_siding      => 1,
      p_siding_start    => 12,   -- invalid (>= length)
      p_siding_extent   => 1
    );

    close_cur;
    RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected -20016 but function succeeded');

  EXCEPTION
    WHEN OTHERS THEN
      close_cur;
      IF SQLCODE = -20016 THEN
        DBMS_OUTPUT.PUT_LINE('  PASS: blocked as expected -> '||SQLERRM);
      ELSE
        DBMS_OUTPUT.PUT_LINE('  FAIL: expected -20016, got '||SQLCODE);
        DBMS_OUTPUT.PUT_LINE('       '||SQLERRM);
        RAISE;
      END IF;
  END;

  ROLLBACK TO sp_test;

EXCEPTION
  WHEN OTHERS THEN
    close_cur;
    ROLLBACK TO sp_test;
    DBMS_OUTPUT.PUT_LINE('  TEST FAILED: '||SQLERRM);
    RAISE;
END;
/

--==========================================================
-- TEST 16: FAIL CASES - negative values for each measurement
--   A) p_length_m < 0         expect ORA-20008
--   B) p_max_weight_kgm < 0   expect ORA-20009
--   C) p_speed_limit_kmh < 0  expect ORA-20010
--==========================================================

DECLARE
  v_cur SYS_REFCURSOR;

  PROCEDURE close_cur IS
  BEGIN
    IF v_cur%ISOPEN THEN CLOSE v_cur; END IF;
  EXCEPTION WHEN OTHERS THEN NULL;
  END;

  PROCEDURE expect_error(
    p_name VARCHAR2,
    p_expected NUMBER,
    p_len FLOAT,
    p_mw  FLOAT,
    p_spd FLOAT
  ) IS
  BEGIN
    DBMS_OUTPUT.PUT_LINE('['||p_name||'] expecting '||p_expected||' ...');
    SAVEPOINT sp_case;

    BEGIN
      v_cur := add_segment_to_existing_line(
        p_line_id         => 8,
        p_seqno           => 1,
        p_is_electrified  => 1,
        p_length_m        => p_len,
        p_max_weight_kgm  => p_mw,
        p_speed_limit_kmh => p_spd,
        p_has_siding      => 0,
        p_siding_start    => NULL,
        p_siding_extent   => NULL
      );

      close_cur;
      RAISE_APPLICATION_ERROR(-20998, 'FAIL: expected error but succeeded');

    EXCEPTION
      WHEN OTHERS THEN
        close_cur;
        IF SQLCODE = p_expected THEN
          DBMS_OUTPUT.PUT_LINE('  PASS -> '||SQLERRM);
        ELSE
          DBMS_OUTPUT.PUT_LINE('  FAIL: expected '||p_expected||' got '||SQLCODE);
          DBMS_OUTPUT.PUT_LINE('       '||SQLERRM);
          RAISE;
        END IF;
    END;

    ROLLBACK TO sp_case;
  END;

BEGIN
  DBMS_OUTPUT.PUT_LINE('TEST 16 - FAIL CASE: negative measurements');
  SAVEPOINT sp_test;

  expect_error('A) negative length',     -20008, -1,    10000, 80);
  expect_error('B) negative max weight', -20009, 10,   -10000, 80);
  expect_error('C) negative speed',      -20010, 10,    10000, -5);

  ROLLBACK TO sp_test;
  DBMS_OUTPUT.PUT_LINE('  DONE');

EXCEPTION
  WHEN OTHERS THEN
    close_cur;
    ROLLBACK TO sp_test;
    DBMS_OUTPUT.PUT_LINE('  TEST FAILED: '||SQLERRM);
    RAISE;
END;
/
--==========================================================
-- END OF TESTS
--==========================================================

SELECT column_name, data_type, data_precision, data_scale
FROM user_tab_columns
WHERE table_name = 'LINESEGMENT'
  AND column_name IN ('LENGTHM','MAXWEIGHTKGM','SPEEDLIMITKMH');

  SELECT *
  FROM LINESEGMENT;