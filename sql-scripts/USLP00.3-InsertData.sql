ALTER SESSION SET current_schema = G313LAPR;

-- Function for table count tests
CREATE OR REPLACE PROCEDURE assert_table_count(
    p_table_name      IN VARCHAR2,
    p_expected_count  IN NUMBER,
    p_error_code      IN NUMBER DEFAULT -20001
) AS
    v_actual_count NUMBER;
BEGIN
    EXECUTE IMMEDIATE 'SELECT COUNT(*) FROM ' || p_table_name INTO v_actual_count;
    IF v_actual_count != p_expected_count THEN
        RAISE_APPLICATION_ERROR(
                p_error_code,
                p_table_name || ' count is not ' || p_expected_count || '! Actual count: ' || v_actual_count
        );
    ELSE
        DBMS_OUTPUT.PUT_LINE(p_table_name || ' count is OK (' || v_actual_count || ')');
    END IF;
END;
/

-- =============================================
-- NodeType
-- =============================================
INSERT INTO NodeType (NodeTypeId, Type) VALUES (1, 'Station');

-- =============================================
-- FacilityType
-- =============================================
INSERT INTO FacilityType (FacilityTypeId, Type) VALUES (1, 'Warehouse');
INSERT INTO FacilityType (FacilityTypeId, Type) VALUES (2, 'Refrigerated Area');
INSERT INTO FacilityType (FacilityTypeId, Type) VALUES (3, 'Grain Silo');

-- =============================================
-- TrackType
-- =============================================
INSERT INTO TrackType (TrackTypeId, TypeName) VALUES (1, 'Single');
INSERT INTO TrackType (TrackTypeId, TypeName) VALUES (2, 'Double');

-- =============================================
-- CorporationRole
-- =============================================
INSERT INTO CorporationRole (RoleId, RoleName) VALUES (1, 'Owner');
INSERT INTO CorporationRole (RoleId, RoleName) VALUES (2, 'Operator');

-- =============================================
-- Gauge
-- =============================================
INSERT INTO Gauge (GaugeId, WidthMm, Name) VALUES (1, 1668, 'Iberian gauge');
INSERT INTO Gauge (GaugeId, WidthMm, Name) VALUES (2, 1000, 'Metre');
INSERT INTO Gauge (GaugeId, WidthMm, Name) VALUES (3, 1435, 'Standard');
INSERT INTO Gauge (GaugeId, WidthMm, Name) VALUES (4, 1445, 'Italian broad gauge');

-- =============================================
-- Make
-- =============================================
INSERT INTO Make (MakeId, MakeName) VALUES (1, 'Siemens');
INSERT INTO Make (MakeId, MakeName) VALUES (2, 'Sorefame - Alsthom');
INSERT INTO Make (MakeId, MakeName) VALUES (3, 'Metalsines');
INSERT INTO Make (MakeId, MakeName) VALUES (4, 'Equimetal');
INSERT INTO Make (MakeId, MakeName) VALUES (5, 'Sepsa Cometna');
INSERT INTO Make (MakeId, MakeName) VALUES (6, 'Emef');
INSERT INTO Make (MakeId, MakeName) VALUES (7, 'Stadler');
INSERT INTO Make (MakeId, MakeName) VALUES (8, 'Simmering');


-- =============================================
-- BogieType
-- =============================================
INSERT INTO BogieType (BogieTypeId, BogieTypeName) VALUES (1, 'Bo-Bo');
INSERT INTO BogieType (BogieTypeId, BogieTypeName) VALUES (2, 'Co-Co');
INSERT INTO BogieType (BogieTypeId, BogieTypeName) VALUES (3, 'Simples');
INSERT INTO BogieType (BogieTypeId, BogieTypeName) VALUES (4, 'Duplo');


-- =============================================
-- MovingStatus
-- =============================================
INSERT INTO MovingStatus (MovingStatusId, Status) VALUES (1, 'Planned');
INSERT INTO MovingStatus (MovingStatusId, Status) VALUES (2, 'Canceled');
INSERT INTO MovingStatus (MovingStatusId, Status) VALUES (3, 'Delayed');
INSERT INTO MovingStatus (MovingStatusId, Status) VALUES (4, 'At Departure Station');
INSERT INTO MovingStatus (MovingStatusId, Status) VALUES (5, 'At Arrival Station');
INSERT INTO MovingStatus (MovingStatusId, Status) VALUES (6, 'In Transit');


-- =============================================
-- LineNode
-- =============================================
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (1, 1, 'São Romão');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (2, 1, 'Tamel');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (3, 1, 'Senhora das Dores');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (4, 1, 'Lousado');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (5, 1, 'Porto Campanhã');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (6, 1, 'Leandro');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (7, 1, 'Porto São Bento');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (8, 1, 'Barcelos');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (9, 1, 'Vila Nova da Cerveira');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (10, 1, 'Midões');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (11, 1, 'Valença');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (12, 1, 'Darque');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (13, 1, 'Contumil');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (14, 1, 'Ermesinde');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (15, 1, 'São Frutuoso');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (16, 1, 'São Pedro da Torre');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (17, 1, 'Viana do Castelo');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (18, 1, 'Famalicão');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (19, 1, 'Barroselas');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (20, 1, 'Nine');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (21, 1, 'Caminha');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (22, 1, 'Carvalha');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (23, 1, 'Carreço');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (30, 1, 'Braga');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (31, 1, 'Manzagão');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (32, 1, 'Cerqueiral');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (33, 1, 'Gemieira');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (35, 1, 'Paredes de Coura');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (43, 1, 'São Gemil');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (45, 1, 'São Mamede de Infesta');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (48, 1, 'Leça do Balio');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (50, 1, 'Leixões');
-- Fabricated
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (100, 1, 'Alpha');
INSERT INTO LineNode (NodeId, NodeTypeId, Name) VALUES (200, 1, 'Beta');


-- =============================================
-- Corporation
-- =============================================
INSERT INTO Corporation (CorporationId, RoleId, Name, VATNumber) VALUES (1, 1, 'Infraestruturas de Portugal, SA', 'PT503933813');
INSERT INTO Corporation (CorporationId, RoleId, Name, VATNumber) VALUES (2, 2, 'Medway - Operador Ferroviário de Mercadorias, S.A', 'PT509017800');
INSERT INTO Corporation (CorporationId, RoleId, Name, VATNumber) VALUES (3, 2, 'Captrain Portugal S.A.', 'PT507832388');

-- =============================================
-- RailLine
-- =============================================
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (1, 7, 5, 1, 'Ramal São Bento - Campanhã', 1);
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (2, 5, 13, 1, 'Ramal Camapanhã - Contumil', 1);
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (3, 13, 20, 1, 'Ramal Contumil - Nine', 1);
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (4, 20, 8, 1, 'Ramal Nine - Barcelos', 1);
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (5, 8, 12, 1, 'Ramal Barcelos - Darque', 1);
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (6, 12, 17, 1, 'Ramal Darque - Viana', 1);
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (7, 17, 21, 1, 'Ramal Viana - Caminha', 1);
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (8, 21, 16, 1, 'Ramal Caminha - Torre', 1);
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (9, 16, 11, 1, 'Ramal Torre - Valença', 1);
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (21, 13, 43, 1, 'Ramal Contumil - São Gemil', 1);
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (22, 43, 45, 1, 'Ramal São Gemil - São Mamede de Infesta', 1);
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (23, 45, 48, 1, 'Ramal São Mamede de Infesta - Leça do Balio', 1);
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (24, 48, 50, 1, 'Ramal Leça do Balio - Leixões', 1);
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (30, 31, 30, 1, 'Ramal Braga', 1);
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (31, 20, 31, 1, 'Ramal Nine - Manzagão', 1);
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (32, 31, 32, 1, 'Ramal Manzagão - Cerqueiral', 1);
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (35, 32, 33, 1, 'Ramal Cerqueiral - Gemieira', 1);
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (36, 33, 35, 1, 'Ramal Gemieira - Paredes de Coura', 1);
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (37, 35, 11, 1, 'Ramal Paredes de Coura - Valença', 1);
-- Fabricated
INSERT INTO RailLine (LineId, NodeIdA, NodeIdB, CorporationId, Name, GaugeId) VALUES (10, 100, 200, 1, 'Alpha-Beta Single Track', 1);


-- =============================================
-- LineSegment
-- =============================================
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (1, 2, 1, 1, 2618, 8000, 1);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (3, 2, 2, 1, 2443, 8000, 1);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (10, 2, 3, 1, 26560, 8000, 1);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (11, 2, 3, 1, 10000, 8000, 2);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (15, 2, 4, 1, 5286, 8000, 1);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (16, 2, 4, 1, 6000, 8000, 2);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (14, 2, 5, 1, 10387, 8000, 1);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (12, 2, 5, 1, 12000, 8000, 2);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (13, 2, 5, 1, 3100, 8000, 3);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (20, 2, 6, 1, 4890, 6400, 1);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (18, 1, 7, 1, 6000, 8000, 1);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (21, 1, 7, 1, 2000, 8000, 2);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (37, 2, 7, 1, 864, 8000, 3);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (38, 1, 7, 1, 2136, 8000, 4);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (22, 1, 7, 1, 12000, 8000, 5);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (25, 1, 8, 1, 11000, 8000, 1);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (39, 2, 8, 1, 266, 8000, 2);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (40, 1, 8, 1, 9563, 8000, 3);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (26, 1, 9, 1, 4264, 8000, 1);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (30, 2, 21, 1, 3883, 8000, 1);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (31, 2, 22, 1, 1174, 8400, 1);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (32, 2, 22, 1, 2534, 8000, 2);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (33, 2, 23, 1, 1566, 8000, 1);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (34, 2, 23, 1, 1453, 8000, 2);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (35, 2, 24, 1, 3597, 8100, 1);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (36, 2, 24, 1, 4334, 8000, 2);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (50, 2, 30, 1, 3555, 8000, 1);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (55, 2, 31, 1, 3470, 8000, 1);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (54, 2, 31, 1, 3350, 8000, 2);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (53, 2, 31, 1, 1720, 8000, 3);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (52, 2, 31, 1, 1760, 8000, 4);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (51, 2, 31, 1, 1222, 8000, 5);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (58, 2, 32, 1, 8050, 8000, 1);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (59, 2, 35, 1, 22320, 8000, 1);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (60, 2, 36, 1, 16310, 8000, 1);
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SeqNo)
    VALUES (61, 2, 37, 1, 15200, 8000, 1);
-- Fabricated
INSERT INTO LineSegment (LineSegmentId, TrackTypeId, LineId, IsElectrified, LengthM, MaxWeightKgM, SpeedLimitKmH, SeqNo)
    VALUES (100, 1, 10, 1, 10000, 8000, 100, 1);


-- =============================================
-- WagonType
-- =============================================
INSERT INTO WagonType (WagonTypeId, TypeName) VALUES (1, 'Biodiesel wagon');
INSERT INTO WagonType (WagonTypeId, TypeName) VALUES (2, 'Cereal wagon');
INSERT INTO WagonType (WagonTypeId, TypeName) VALUES (3, 'Container wagon (max 40'''' HC)');
INSERT INTO WagonType (WagonTypeId, TypeName) VALUES (4, 'Covered wagon with sliding door');
INSERT INTO WagonType (WagonTypeId, TypeName) VALUES (5, 'Wood wagon');

-- =============================================
-- WagonModel
-- =============================================
INSERT INTO WagonModel (WagonModelId, BogieTypeId, MakeId, WagonModelName, NumberOfBogies, LengthMM, WidthMM, HeightMM, WeightT, MaxSpeed, PayloadCapacityT, VolumeCapacityM3, WagonTypeId)
    VALUES (1245, 4, 3, 'Tadgs 32 94 082 3', 2, 17240, 3072, 4270, 24, 120, 56, 75, 2);
INSERT INTO WagonModel (WagonModelId, BogieTypeId, MakeId, WagonModelName, NumberOfBogies, LengthMM, WidthMM, HeightMM, WeightT, MaxSpeed, PayloadCapacityT, VolumeCapacityM3, WagonTypeId)
    VALUES (1278, 4, 4, 'Tdgs 41 94 074 1', 2, 9640, 3120, 4165.5, 13.8, 100, 26.2, 38, 2);
INSERT INTO WagonModel (WagonModelId, BogieTypeId, MakeId, WagonModelName, NumberOfBogies, LengthMM, WidthMM, HeightMM, WeightT, MaxSpeed, PayloadCapacityT, VolumeCapacityM3, WagonTypeId)
    VALUES (1325, 4, 5, 'Gabs 81 94 181 1', 2, 21700, 3180, 4170, 29.8, 100, 50.2, 110, 4);
INSERT INTO WagonModel (WagonModelId, BogieTypeId, MakeId, WagonModelName, NumberOfBogies, LengthMM, WidthMM, HeightMM, WeightT, MaxSpeed, PayloadCapacityT, VolumeCapacityM3, WagonTypeId)
    VALUES (1104, 4, 3, 'Regmms 32 94 356 3', 2, 14040, 3104, 2535, 21.2, 120, 60.6, 76.3, 3);
INSERT INTO WagonModel (WagonModelId, BogieTypeId, MakeId, WagonModelName, NumberOfBogies, LengthMM, WidthMM, HeightMM, WeightT, MaxSpeed, PayloadCapacityT, VolumeCapacityM3, WagonTypeId)
    VALUES (985, 3, 3, 'Lgs 22 94 441 6', 2, 13860, 2850, 1060, 11.9, 120, 28.1, 76.3, 3);
INSERT INTO WagonModel (WagonModelId, BogieTypeId, MakeId, WagonModelName, NumberOfBogies, LengthMM, WidthMM, HeightMM, WeightT, MaxSpeed, PayloadCapacityT, VolumeCapacityM3, WagonTypeId)
    VALUES (987, 4, 6, 'Sgnss 12 94 455 2', 2, 18116, 2950, 1030, 21.6, 120, 68.4, 76.3, 3);
INSERT INTO WagonModel (WagonModelId, BogieTypeId, MakeId, WagonModelName, NumberOfBogies, LengthMM, WidthMM, HeightMM, WeightT, MaxSpeed, PayloadCapacityT, VolumeCapacityM3, WagonTypeId)
    VALUES (1525, 4, 4, 'Zaes 81 94 788', 2, 13800, 2950, 4226, 22.9, 120, 57.1, 64.6, 1);
INSERT INTO WagonModel (WagonModelId, BogieTypeId, MakeId, WagonModelName, NumberOfBogies, LengthMM, WidthMM, HeightMM, WeightT, MaxSpeed, PayloadCapacityT, VolumeCapacityM3, WagonTypeId)
    VALUES (1212, 3, 8, 'Kbs 41 94 333', 2, 14020, 2842, 3300, 14.2, 100, 25.8, 62.7, 5);

-- =============================================
-- WagonGauge
-- =============================================
INSERT INTO WagonGauge (WagonModelId, GaugeId) VALUES (1245, 1);
INSERT INTO WagonGauge (WagonModelId, GaugeId) VALUES (1278, 1);
INSERT INTO WagonGauge (WagonModelId, GaugeId) VALUES (1325, 1);
INSERT INTO WagonGauge (WagonModelId, GaugeId) VALUES (1104, 1);
INSERT INTO WagonGauge (WagonModelId, GaugeId) VALUES (985, 1);
INSERT INTO WagonGauge (WagonModelId, GaugeId) VALUES (987, 1);
INSERT INTO WagonGauge (WagonModelId, GaugeId) VALUES (987, 3);
INSERT INTO WagonGauge (WagonModelId, GaugeId) VALUES (1525, 1);
INSERT INTO WagonGauge (WagonModelId, GaugeId) VALUES (1525, 3);
INSERT INTO WagonGauge (WagonModelId, GaugeId) VALUES (1212, 1);

-- =============================================
-- Wagon
-- =============================================
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (1, 1104, 2, 3, '356 3 077', 1987);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (2, 1104, 2, 3, '356 3 078', 1987);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (3, 1104, 2, 3, '356 3 079', 1987);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (4, 1104, 2, 3, '356 3 080', 1987);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (5, 1104, 2, 3, '356 3 081', 1987);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (6, 1104, 2, 3, '356 3 082', 1987);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (7, 1104, 2, 3, '356 3 083', 1987);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (8, 1104, 2, 3, '356 3 084', 1987);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (9, 1104, 2, 3, '356 3 085', 1987);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (10, 1104, 2, 3, '356 3 086', 1987);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (11, 1104, 2, 3, '356 3 087', 1987);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (12, 1104, 2, 3, '356 3 088', 1987);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (13, 1104, 2, 3, '356 3 089', 1987);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (14, 1104, 2, 3, '356 3 090', 1987);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (15, 1104, 2, 3, '356 3 091', 1987);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (16, 1104, 2, 3, '356 3 092', 1987);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (17, 1245, 2, 2, '082 3 045', 1990);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (18, 1245, 2, 2, '082 3 046', 1990);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (19, 1245, 2, 2, '082 3 047', 1990);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (20, 1245, 2, 2, '082 3 048', 1990);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (21, 1278, 2, 2, '074 1 001', 1977);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (22, 1278, 2, 2, '074 1 002', 1977);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (23, 1278, 2, 2, '074 1 003', 1977);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (24, 1278, 2, 2, '074 1 004', 1977);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (25, 1278, 2, 2, '074 1 005', 1977);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (26, 1278, 2, 2, '074 1 006', 1977);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (27, 1325, 2, 4, '181 1 010', 1977);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (28, 1325, 2, 4, '181 1 011', 1977);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (29, 1325, 2, 4, '181 1 012', 1977);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (30, 1325, 2, 4, '181 1 013', 1977);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (31, 1325, 2, 4, '181 1 014', 1977);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (32, 1212, 2, 5, '333 0 001', 2005);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (33, 1212, 2, 5, '333 0 002', 2005);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (34, 1212, 2, 5, '333 0 003', 2005);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (35, 1212, 2, 5, '333 0 004', 2005);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (36, 1212, 2, 5, '333 0 005', 2005);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (37, 1212, 2, 5, '333 0 006', 2005);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (38, 1212, 2, 5, '333 0 007', 2005);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (39, 1212, 2, 5, '333 0 008', 2005);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (40, 1212, 2, 5, '333 0 009', 2005);
INSERT INTO Wagon (WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService)
    VALUES (41, 1212, 2, 5, '333 0 010', 2005);

-- =============================================
-- LocomotiveModel
-- =============================================
INSERT INTO LocomotiveModel (ModelId, MakeId, BogieTypeId, ModelName, PowerKw, MaxSpeed, LengthM, WidthM, HeightM, WeightT, NumberOfBogies, OperationalSpeedKmH, TractionKN)
    VALUES (1, 1, 1, 'Eurosprinter', 5600, 220, 19.2, 3, 4.375, 87, 2, 70, 300);
INSERT INTO LocomotiveModel (ModelId, MakeId, BogieTypeId, ModelName, PowerKw, MaxSpeed, LengthM, WidthM, HeightM, WeightT, NumberOfBogies, OperationalSpeedKmH, TractionKN)
    VALUES (2, 2, 2, 'CP 1900', 1623, 100, 19.084, 3.062, 4.31, 117, 2, 42.5, 396);
INSERT INTO LocomotiveModel (ModelId, MakeId, BogieTypeId, ModelName, PowerKw, MaxSpeed, LengthM, WidthM, HeightM, WeightT, NumberOfBogies, OperationalSpeedKmH, TractionKN)
    VALUES (3, 7, 2, 'E4000', 3178, 120, 23.02, 3000, 4.264, 124, 3, 100, 400);

-- =============================================
-- Locomotive
-- =============================================
INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Nmber, Name) VALUES (1, 2, 1, 1995, 87, '5621', 'Inês');
INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Nmber, Name) VALUES (2, 2, 1, 1995, 87, '5623', 'Paz');
INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Nmber, Name) VALUES (3, 2, 1, 1996, 87, '5630', 'Helena');
INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Nmber, Name) VALUES (4, 2, 2, 1981, 117, '1903', 'Eva');
INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Nmber, Name) VALUES (5, 2, 3, 2017, 124, '5034', 'Adriana');
INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Nmber, Name) VALUES (6, 2, 3, 2017, 124, '5036', 'Marina');
INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Nmber, Name) VALUES (7, 2, 3, 2017, 124, '50361', 'Marina');
INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Nmber, Name) VALUES (8, 3, 3, 2019, 124, '335001', ' ');
INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Nmber, Name) VALUES (9, 3, 3, 2019, 124, '335003', ' ');

-- Fabricated
INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Nmber, Name) VALUES (101, 2, 1, 1997, 80, 56301, 'Helena Micro');
INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Nmber, Name) VALUES (102, 2, 2, 1982, 110, 19031, 'Eva Pequena');
INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Nmber, Name) VALUES (103, 3, 1, 1995, 87, 56212, 'Inêzinha');
INSERT INTO Locomotive (LocoId, CorporationId, ModelId, YearInService, TotalWeightT, Nmber, Name) VALUES (104, 3, 1, 1995, 87, 56232, 'Pazinha');

-- =============================================
-- LocomotiveElectric
-- =============================================
INSERT INTO LocomotiveElectric (LocoEletricId, LocoId, VoltageKv, FrequencyHz) VALUES (1, 1, 25, 50);
INSERT INTO LocomotiveElectric (LocoEletricId, LocoId, VoltageKv, FrequencyHz) VALUES (2, 2, 25, 50);
INSERT INTO LocomotiveElectric (LocoEletricId, LocoId, VoltageKv, FrequencyHz) VALUES (3, 3, 25, 50);
-- Fabricated
INSERT INTO LocomotiveElectric (LocoEletricId, LocoId, VoltageKv, FrequencyHz) VALUES (4, 4, 25, 50);
INSERT INTO LocomotiveElectric (LocoEletricId, LocoId, VoltageKv, FrequencyHz) VALUES (5, 5, 25, 50);
INSERT INTO LocomotiveElectric (LocoEletricId, LocoId, VoltageKv, FrequencyHz) VALUES (6, 6, 25, 50);

-- =============================================
-- LocomotiveDiesel
-- =============================================
INSERT INTO LocomotiveDiesel (LocoDieselId, LocoId, FuelCapacityL) VALUES (1, 4, 4882);
INSERT INTO LocomotiveDiesel (LocoDieselId, LocoId, FuelCapacityL) VALUES (2, 5, 6700);
INSERT INTO LocomotiveDiesel (LocoDieselId, LocoId, FuelCapacityL) VALUES (3, 6, 6700);
INSERT INTO LocomotiveDiesel (LocoDieselId, LocoId, FuelCapacityL) VALUES (4, 7, 6700);
INSERT INTO LocomotiveDiesel (LocoDieselId, LocoId, FuelCapacityL) VALUES (5, 8, 6700);
INSERT INTO LocomotiveDiesel (LocoDieselId, LocoId, FuelCapacityL) VALUES (6, 9, 6700);

-- =============================================
-- LocomotiveGauge
-- =============================================
INSERT INTO LOCOGAUGE (LocomotiveModelId, GaugeId) VALUES (1, 1);
INSERT INTO LOCOGAUGE (LocomotiveModelId, GaugeId) VALUES (2, 1);
INSERT INTO LOCOGAUGE (LocomotiveModelId, GaugeId) VALUES (3, 1);
-- Fabricated
INSERT INTO LOCOGAUGE (LocomotiveModelId, GaugeId) VALUES (1, 2);
INSERT INTO LOCOGAUGE (LocomotiveModelId, GaugeId) VALUES (2, 3);


-- =============================================
-- Freight
-- =============================================
INSERT INTO Freight (FreightId, NodeA, NodeB, StartDate, EndDate)
    VALUES (2001, 50, 12, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL);
INSERT INTO Freight (FreightId, NodeA, NodeB, StartDate, EndDate)
    VALUES (2002, 13, 11, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL);
INSERT INTO Freight (FreightId, NodeA, NodeB, StartDate, EndDate)
    VALUES (2003, 50, 11, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL);
INSERT INTO Freight (FreightId, NodeA, NodeB, StartDate, EndDate)
    VALUES (2004, 50, 21, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL);
INSERT INTO Freight (FreightId, NodeA, NodeB, StartDate, EndDate)
    VALUES (2005, 20, 11, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL);
INSERT INTO Freight (FreightId, NodeA, NodeB, StartDate, EndDate)
    VALUES (2006, 12, 50, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL);
INSERT INTO Freight (FreightId, NodeA, NodeB, StartDate, EndDate)
    VALUES (2007, 50, 5, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL);
INSERT INTO Freight (FreightId, NodeA, NodeB, StartDate, EndDate)
    VALUES (2050, 12, 50, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL);
INSERT INTO Freight (FreightId, NodeA, NodeB, StartDate, EndDate)
    VALUES (2051, 11, 50, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL);
-- Fabricated
INSERT INTO Freight (FreightId, NodeA, NodeB, StartDate, EndDate)
    VALUES (2150, 12, 50, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-10-07 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO Freight (FreightId, NodeA, NodeB, StartDate, EndDate)
    VALUES (2151, 11, 50, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-10-07 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));


-- =============================================
-- FreightWagon
-- =============================================
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (1, 2001, 32, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (2, 2001, 33, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (3, 2001, 35, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (4, 2001, 36, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (5, 2001, 37, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (6, 2002, 13, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (7, 2003, 28, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (8, 2003, 29, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (9, 2004, 30, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (10, 2005, 1, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (11, 2005, 2, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (12, 2005, 3, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (13, 2005, 4, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (14, 2006, 34, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (15, 2006, 38, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (16, 2007, 14, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (17, 2007, 15, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (18, 2007, 16, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (19, 2050, 32, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (20, 2050, 33, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (21, 2050, 35, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (22, 2050, 36, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (23, 2050, 37, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (24, 2051, 28, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (25, 2051, 29, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (26, 2051, 1, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (27, 2051, 2, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (28, 2051, 3, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (29, 2051, 4, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
-- Fabricated
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (122, 2150, 36, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (123, 2150, 37, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (124, 2151, 28, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (125, 2151, 29, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (126, 2151, 1, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (127, 2151, 2, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (128, 2151, 3, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO FreightWagon (FreightWagonId, FreightId, WagonId, StartDate)
    VALUES (129, 2151, 4, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));

-- =============================================
-- Train
-- =============================================
INSERT INTO Train (TrainId, CorporationId, Code, MaxLength) VALUES (5421, 2, 'TR_5421', 750);
INSERT INTO Train (TrainId, CorporationId, Code, MaxLength) VALUES (5435, 2, 'TR_5435', 750);
INSERT INTO Train (TrainId, CorporationId, Code, MaxLength) VALUES (5437, 2, 'TR_5437', 750);
-- Fabricated
INSERT INTO Train (TrainId, CorporationId, Code, MaxLength) VALUES (1001, 1, 'T1', 175);
INSERT INTO Train (TrainId, CorporationId, Code, MaxLength) VALUES (1002, 1, 'T2', 100);
INSERT INTO Train (TrainId, CorporationId, Code, MaxLength) VALUES (1003, 2, 'T3', 200);
INSERT INTO Train (TrainId, CorporationId, Code, MaxLength) VALUES (1004, 3, 'T4', 150);
INSERT INTO Train (TrainId, CorporationId, Code, MaxLength) VALUES (1005, 2, 'T5', 250);
INSERT INTO Train (TrainId, CorporationId, Code, MaxLength) VALUES (1006, 1, 'T6', 180);
INSERT INTO Train (TrainId, CorporationId, Code, MaxLength) VALUES (1007, 3, 'T7', 220);



-- =============================================
-- TrainFreight
-- =============================================
INSERT INTO TrainFreight (TrainFreightId, StartDate, FreightId, TrainId, EndDate)
    VALUES (1, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), 2001, 5421, NULL);
INSERT INTO TrainFreight (TrainFreightId, StartDate, FreightId, TrainId, EndDate)
    VALUES (2, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), 2002, 5421, NULL);
INSERT INTO TrainFreight (TrainFreightId, StartDate, FreightId, TrainId, EndDate)
    VALUES (3, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), 2003, 5421, NULL);
INSERT INTO TrainFreight (TrainFreightId, StartDate, FreightId, TrainId, EndDate)
    VALUES (4, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), 2004, 5421, NULL);
INSERT INTO TrainFreight (TrainFreightId, StartDate, FreightId, TrainId, EndDate)
    VALUES (5, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), 2005, 5421, NULL);
INSERT INTO TrainFreight (TrainFreightId, StartDate, FreightId, TrainId, EndDate)
    VALUES (6, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), 2006, 5435, NULL);
INSERT INTO TrainFreight (TrainFreightId, StartDate, FreightId, TrainId, EndDate)
    VALUES (7, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), 2050, 5437, NULL);
INSERT INTO TrainFreight (TrainFreightId, StartDate, FreightId, TrainId, EndDate)
    VALUES (8, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), 2051, 5437, NULL);
-- Fabricated
INSERT INTO TrainFreight (TrainFreightId, StartDate, FreightId, TrainId, EndDate)
    VALUES (17, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), 2150, 5437, TO_DATE('2025-10-07 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TrainFreight (TrainFreightId, StartDate, FreightId, TrainId, EndDate)
    VALUES (18, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), 2151, 5437, TO_DATE('2025-10-07 00:00:00', 'YYYY-MM-DD HH24:MI:SS'));

-- =============================================
-- TrainLocomotive
-- =============================================
INSERT INTO TrainLocomotive (TrainLocomotiveID, StartDate, EndDate, LocoId, TrainId)
    VALUES (1, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL, 1, 5421);
INSERT INTO TrainLocomotive (TrainLocomotiveID, StartDate, EndDate, LocoId, TrainId)
    VALUES (2, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL, 2, 5421);
INSERT INTO TrainLocomotive (TrainLocomotiveID, StartDate, EndDate, LocoId, TrainId)
    VALUES (3, TO_DATE('2025-10-03 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL, 2, 5435);
INSERT INTO TrainLocomotive (TrainLocomotiveID, StartDate, EndDate, LocoId, TrainId)
    VALUES (4, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL, 1, 5437);
-- Fabricated
INSERT INTO TrainLocomotive (TrainLocomotiveID, StartDate, EndDate, LocoId, TrainId)
    VALUES (1001, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL, 1, 1001);
INSERT INTO TrainLocomotive (TrainLocomotiveID, StartDate, EndDate, LocoId, TrainId)
    VALUES (1002, TO_DATE('2025-10-06 00:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL, 1, 1002);

-- =============================================
-- Route
-- =============================================
INSERT INTO PlannedRoute (RouteId, Name) VALUES (1, 'Route_1');
INSERT INTO PlannedRoute (RouteId, Name) VALUES (2, 'Route_2');
INSERT INTO PlannedRoute (RouteId, Name) VALUES (3, 'Route_3');
-- Fabricated
INSERT INTO PlannedRoute (RouteId, Name) VALUES (101, 'AlphaToBeta');
INSERT INTO PlannedRoute (RouteId, Name) VALUES (102, 'BetaToAlpha');


-- =============================================
-- RouteSegment
-- =============================================
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (1, 24, 1, 1, 0, 'B2A');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (2, 23, 1, 2, 0, 'B2A');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (3, 22, 1, 3, 0, 'B2A');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (4, 21, 1, 4, 0, 'B2A');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (5, 3, 1, 5, 0, 'A2B');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (6, 4, 1, 6, 0, 'A2B');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (7, 5, 1, 7, 0, 'A2B');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (8, 6, 1, 8, 0, 'A2B');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (9, 7, 1, 9, 0, 'A2B');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (10, 8, 1, 10, 0, 'A2B');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (11, 9, 1, 11, 1, 'A2B');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (12, 9, 2, 1, 0, 'B2A');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (13, 8, 2, 2, 0, 'B2A');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (14, 7, 2, 3, 0, 'B2A');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (15, 6, 2, 4, 0, 'B2A');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (16, 5, 2, 5, 0, 'B2A');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (17, 4, 2, 6, 0, 'B2A');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (18, 3, 2, 7, 0, 'B2A');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (19, 21, 2, 8, 0, 'A2B');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (20, 22, 2, 9, 0, 'A2B');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (21, 23, 2, 10, 0, 'A2B');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (22, 24, 2, 11, 1, 'A2B');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (23, 9, 3, 1, 0, 'B2A');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (24, 8, 3, 2, 0, 'B2A');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (25, 7, 3, 3, 0, 'B2A');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (26, 6, 3, 4, 0, 'B2A');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (27, 5, 3, 5, 0, 'B2A');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (28, 4, 3, 6, 0, 'B2A');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (29, 3, 3, 7, 0, 'B2A');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (30, 21, 3, 8, 0, 'A2B');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (31, 22, 3, 9, 0, 'A2B');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (32, 23, 3, 10, 0, 'A2B');
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (33, 24, 3, 11, 1, 'A2B');
-- Fabricated
-- Route 1: Alpha -> Beta (direction A2B)
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (101, 10, 101, 1, 0, 'A2B');
-- Route 2: Beta -> Alpha (direction B2A)
INSERT INTO RouteSegment (RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction)
    VALUES (102, 10, 102, 2, 0, 'B2A');

-- =============================================
-- Schedule
-- =============================================
INSERT INTO Schedule (ScheduleId, MovingStatusId, TrainId, RouteId, DepartureTime)
    VALUES (1, 1,5421, 1, TO_DATE('2025-10-03 09:45:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO Schedule (ScheduleId, MovingStatusId, TrainId, RouteId, DepartureTime)
    VALUES (2, 1,5435, 2, TO_DATE('2025-10-03 18:00:00', 'YYYY-MM-DD HH24:MI:SS'));
INSERT INTO Schedule (ScheduleId, MovingStatusId, TrainId, RouteId, DepartureTime)
    VALUES (3, 1,5437, 3, TO_DATE('2025-10-06 10:00:00', 'YYYY-MM-DD HH24:MI:SS'));
-- Fabricated
-- Train 1 departs Alpha at 09:00
INSERT INTO Schedule (ScheduleId, MovingStatusId, TrainId, RouteId, DepartureTime)
    VALUES (101, 1, 1001, 101, TO_DATE('2025-11-22 09:00:00', 'YYYY-MM-DD HH24:MI:SS'));
-- Train 2 departs Beta at 09:05 (opposite direction, close in time)
INSERT INTO Schedule (ScheduleId, MovingStatusId, TrainId, RouteId, DepartureTime)
    VALUES (102, 1, 1002, 102, TO_DATE('2025-11-22 09:05:00', 'YYYY-MM-DD HH24:MI:SS'));


-- =============================================
-- NodeWagon
-- =============================================
-- Fabricated
-- Wagon at a node with only a start (still present at the node)
INSERT INTO NodeWagon (NodeWagonId, StartDate, NodeId, WagonId, EndDate)
    VALUES (1, TO_DATE('2025-11-21 10:00:00', 'YYYY-MM-DD HH24:MI:SS'), 5, 12, NULL);
-- Wagon at a node with both start and end (already departed)
INSERT INTO NodeWagon (NodeWagonId, StartDate, NodeId, WagonId, EndDate)
    VALUES (2, TO_DATE('2025-11-20 08:00:00', 'YYYY-MM-DD HH24:MI:SS'), 8, 15, TO_DATE('2025-11-21 09:00:00', 'YYYY-MM-DD HH24:MI:SS'));
-- Multiple wagons at the same node
INSERT INTO NodeWagon (NodeWagonId, StartDate, NodeId, WagonId, EndDate)
    VALUES (3, TO_DATE('2025-11-21 11:00:00', 'YYYY-MM-DD HH24:MI:SS'), 5, 13, NULL);
-- Multiple nodes for the same wagon
INSERT INTO NodeWagon (NodeWagonId, StartDate, NodeId, WagonId, EndDate)
    VALUES (4, TO_DATE('2025-11-19 07:00:00', 'YYYY-MM-DD HH24:MI:SS'), 3, 12, TO_DATE('2025-11-21 10:00:00', 'YYYY-MM-DD HH24:MI:SS'));

-- =============================================
-- Facility
-- =============================================
-- Fabricated
-- Warehouse at a station
INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (1, 5, 'Warehouse A', 1);
-- Grain Silo at a station
INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (2, 5, 'Grain Silo 1', 3);
-- Both warehouse and grain silo at the same station
INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (3, 8, 'Warehouse B', 1);
INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (4, 8, 'Grain Silo 2', 3);
-- Only warehouse at a station
INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (5, 12, 'Warehouse C', 1);
-- Only grain silo at a station
INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (6, 17, 'Grain Silo 3', 3);
-- Warehouses and Grain Silos at Multiple Stations
-- Porto Campanhã (NodeId 5): Warehouse and Grain Silo
INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (10, 5, 'Warehouse Porto', 1);
INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (11, 5, 'Grain Silo Porto', 3);
-- Barcelos (NodeId 8): Warehouse, Grain Silo, and Refrigerated Area
INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (12, 8, 'Warehouse Barcelos', 1);
INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (13, 8, 'Grain Silo Barcelos', 3);
INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (14, 8, 'Refrigerated Area Barcelos', 2);
-- Darque (NodeId 12): Only Warehouse
INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (15, 12, 'Warehouse Darque', 1);
-- Viana do Castelo (NodeId 17): Only Grain Silo
INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (16, 17, 'Grain Silo Viana', 3);
-- São Romão (NodeId 1): Warehouse and Refrigerated Area
INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (17, 1, 'Warehouse São Romão', 1);
INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (18, 1, 'Refrigerated Area São Romão', 2);
-- Leixões (NodeId 50): Grain Silo and Warehouse
INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (19, 50, 'Grain Silo Leixões', 3);
INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (20, 50, 'Warehouse Leixões', 1);
-- São Mamede de Infesta (NodeId 45): Only Refrigerated Area
INSERT INTO Facility (FacilityId, NodeId, Name, FacilityTypeId)
    VALUES (21, 45, 'Refrigerated Area SMI', 2);

-- Verify Data Integrity
BEGIN
    assert_table_count('NodeType', 1);
    assert_table_count('FacilityType', 3);
    assert_table_count('TrackType', 2);
    assert_table_count('LineNode', 34);
    assert_table_count('CorporationRole', 2);
    assert_table_count('Corporation', 3);
    assert_table_count('Gauge', 4);
    assert_table_count('RailLine', 20);
    assert_table_count('LineSegment', 37);
    assert_table_count('Make', 8);
    assert_table_count('BogieType', 4);
    assert_table_count('MovingStatus', 6);
    assert_table_count('LocomotiveModel', 3);
    assert_table_count('WagonType', 5);
    assert_table_count('WagonModel', 8);
    assert_table_count('Wagon', 41);
    assert_table_count('Locomotive', 13);
    assert_table_count('LocomotiveElectric', 6);
    assert_table_count('LocomotiveDiesel', 6);
    assert_table_count('Freight', 11);
    assert_table_count('FreightWagon', 37);
    assert_table_count('Train', 10);
    assert_table_count('TrainFreight', 10);
    assert_table_count('TrainLocomotive', 6);
    assert_table_count('PlannedRoute', 5);
    assert_table_count('RouteSegment', 35);
    assert_table_count('Schedule', 5);
    assert_table_count('NodeWagon', 4);
    assert_table_count('Facility', 18);
    assert_table_count('WagonGauge', 10);
    assert_table_count('LocoGauge', 5);
END;
/
