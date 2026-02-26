--USBD10 — List all wagons of a given type
-- By TypeId
-- Arguments:
-- WagonTypeId -> WagonType.WagonTypeId

-- === Wagon Listing ===
--SELECT * FROM WagonType;
--SELECT * FROM WagonModel;
--SELECT * FROM Wagon;


SELECT
    w.WagonId,
    w.Nmber             AS WagonNumber,
    w.YearInService,
    wt.TypeName,
    wm.WagonModelName   AS ModelName
FROM Wagon w
         JOIN WagonType wt
              ON wt.WagonTypeId = w.WagonTypeId
         LEFT JOIN WagonModel wm
                   ON wm.WagonModelId = w.WagonModelId
WHERE wt.WagonTypeId = 3
ORDER BY w.Nmber;

-- By TypeName
-- Arguments:
-- :pTypeName -> WagonType.TypeName (ex.: 'Cereal wagon')
/*
SELECT
  w.WagonId,
  w.Nmber             AS WagonNumber,
  w.YearInService,
  wt.TypeName,
  wm.WagonModelName   AS ModelName
FROM Wagon w
JOIN WagonType wt
  ON wt.WagonTypeId = w.WagonTypeWagonTypeId
LEFT JOIN WagonModel wm
  ON wm.WagonModelId = w.WagonModelWagonModelId
WHERE UPPER(wt.TypeName) = UPPER('Cereal wagon')
ORDER BY w.Nmber;
*/


-- Versions nor for Live SQL, for use in shared instance
/*
SELECT
  w.WagonId,
  w.Nmber             AS WagonNumber,
  w.YearInService,
  wt.TypeName,
  wm.WagonModelName   AS ModelName
FROM Wagon w
JOIN WagonType wt
  ON wt.WagonTypeId = w.WagonTypeWagonTypeId
LEFT JOIN WagonModel wm
  ON wm.WagonModelId = w.WagonModelWagonModelId
WHERE wt.WagonTypeId = :pWagonTypeId
ORDER BY w.Nmber;


SELECT
  w.WagonId,
  w.Nmber             AS WagonNumber,
  w.YearInService,
  wt.TypeName,
  wm.WagonModelName   AS ModelName
FROM Wagon w
JOIN WagonType wt
  ON wt.WagonTypeId = w.WagonTypeWagonTypeId
LEFT JOIN WagonModel wm
  ON wm.WagonModelId = w.WagonModelWagonModelId
WHERE UPPER(wt.TypeName) = UPPER(:pTypeName)
ORDER BY w.Nmber;
*/