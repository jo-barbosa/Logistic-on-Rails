-- USBD16 — Minimum length of double track segments on a given line
-- By Id
-- Arguments:
-- LineId -> RailLine.LineId

-- === RailLine Listing ===
--SELECT * FROM RailLine;
--SELECT * FROM LineSegment;

SELECT
    4        AS LineId,
    MIN(ls.LengthM) AS MinDoubleTrackLengthM
FROM LineSegment ls
JOIN TRACKTYPE tt
    on ls.tracktypeid = tt.tracktypeid
WHERE ls.LineId = 4
  AND ls.tracktypeid=2;

-- By name
-- Arguments:
-- LineName -> RailLine.Name
/*
SELECT
  rl.LineId,
  rl.Name         AS LineName,
  MIN(ls.LengthM) AS MinDoubleTrackLengthM
FROM RailLine rl
JOIN LineSegment ls
  ON ls.LineLineId = rl.LineId
WHERE UPPER(rl.Name) = UPPER('Ramal Barcelos - Viana')
  AND MOD(NumberOfTracks, 2) = 0
GROUP BY rl.LineId, rl.Name
ORDER BY rl.LineId;
*/



-- Versions nor for Live SQL, for use in shared instance
/*
SELECT
  :pLineId        AS LineId,
  MIN(ls.LengthM) AS MinDoubleTrackLengthM
FROM LineSegment ls
WHERE ls.LineLineId = :pLineId
  AND MOD(ls.NumberOfTracks, 2) = 0;



SELECT
  rl.LineId,
  rl.Name         AS LineName,
  MIN(ls.LengthM) AS MinDoubleTrackLengthM
FROM RailLine rl
JOIN LineSegment ls
  ON ls.LineLineId = rl.LineId
WHERE UPPER(rl.Name) = UPPER(:pLineName)
  AND MOD(NumberOfTracks, 2) = 0
GROUP BY rl.LineId, rl.Name
ORDER BY rl.LineId;
*/