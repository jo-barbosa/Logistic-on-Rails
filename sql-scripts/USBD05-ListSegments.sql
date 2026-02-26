-- USBD05 — Line segments that connect 2 endpoints
-- Arguments:
-- NodeA  -> NodeId endpoint A
-- NodeB  -> NodeId endpoint B

-- === LineNode and NodeType Listing ===
--SELECT NodeId, Type, Name FROM LineNode ln JOIN NodeType nt ON ln.NodeTypeId = nt.NodeTypeId;

-- === RailLine Listing ===
--SELECT * FROM RailLine;


SELECT
    rl.LineId,
    rl.Name              AS LineName,
    cp.Name              AS LineOwner,
    ls.LineSegmentId,
    ls.SeqNo,
    ls.LengthM,
    ls.TrackTypeId,
    ls.IsElectrified,
    ls.SpeedLimitKmH,
    ls.MaxWeightKgM
FROM RailLine rl
JOIN LineSegment ls ON ls.LineId = rl.LineId
JOIN Corporation cp ON rl.CorporationId = cp.CorporationId
WHERE (rl.NodeIdA = 5 AND rl.NodeIdB = 7)
   OR (rl.NodeIdA = 7 AND rl.NodeIdB = 5)
ORDER BY rl.LineId, ls.SeqNo;



-- By nodename
-- Arguments:
-- NodeNameA, NodeNameB are names in LineNode.Name

-- === LineNode Listing ===
/*
SELECT * FROM LineNode;

SELECT
    rl.LineId,
    rl.Name AS LineName,
    ls.LineSegmentId,
    ls.SeqNo,
    ls.LengthM,
    ls.TrackTypeId,
    ls.IsElectrified,
    ls.SpeedLimitKmH,
    ls.MaxWeightKgM
FROM RailLine rl
JOIN LineSegment ls ON ls.LineId = rl.LineId
JOIN LineNode a ON a.NodeId = rl.NodeIdA
JOIN LineNode b ON b.NodeId = rl.NodeIdB
WHERE (UPPER(a.Name) = UPPER('Porto Campanhã') AND UPPER(b.Name) = UPPER('Porto São Bento'))
   OR (UPPER(a.Name) = UPPER('Porto São Bento') AND UPPER(b.Name) = UPPER('Porto Campanhã'))
ORDER BY rl.LineId, ls.SeqNo;
*/


-- Versions nor for Live SQL, for use in shared instance
/*
SELECT
    rl.LineId,
    rl.Name              AS LineName,
    cp.Name              AS LineOwner,
    ls.LineSegmentId,
    ls.SeqNo,
    ls.LengthM,
    ls.TrackTypeId,
    ls.IsElectrified,
    ls.SpeedLimitKmH,
    ls.MaxWeightKgM
FROM RailLine rl
JOIN LineSegment ls ON ls.LineId = rl.LineId
JOIN Corporation cp ON rl.CorporationId = cp.CorporationId
WHERE (rl.NodeNodeIdA = :pNodeA AND rl.NodeIdB = :pNodeB)
   OR (rl.NodeNodeIdA = :pNodeB AND rl.NodeIdB = :pNodeA)
ORDER BY rl.LineId, ls.SeqNo;




SELECT
    rl.LineId,
    rl.Name AS LineName,
    ls.LineSegmentId,
    ls.SeqNo,
    ls.LengthM,
    ls.TrackTypeId,
    ls.IsElectrified,
    ls.SpeedLimitKmH,
    ls.MaxWeightKgM
FROM RailLine rl
JOIN LineSegment ls ON ls.LineId = rl.LineId
JOIN LineNode a ON a.NodeId = rl.NodeIdA
JOIN LineNode b ON b.NodeId = rl.NodeIdB
WHERE (UPPER(a.Name) = UPPER(:pNodeNameA) AND UPPER(b.Name) = UPPER(:pNodeNameB))
   OR (UPPER(a.Name) = UPPER(:pNodeNameB) AND UPPER(b.Name) = UPPER(:pNodeNameA))
ORDER BY rl.LineId, ls.SeqNo;
*/