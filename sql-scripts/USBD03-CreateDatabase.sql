-- Create tables
CREATE TABLE BogieType (
  BogieTypeId   number(10) NOT NULL, 
  BogieTypeName varchar2(255) NOT NULL UNIQUE, 
  PRIMARY KEY (BogieTypeId));

CREATE TABLE Corporation (
  CorporationId number(10) NOT NULL, 
  RoleRoleId    number(10) NOT NULL, 
  Name          varchar2(255) NOT NULL, 
  VATNumber     varchar2(255) NOT NULL UNIQUE, 
  PRIMARY KEY (CorporationId), 
  CONSTRAINT CK_VATNumber 
    CHECK (LENGTH(VATNumber) >= 9));

CREATE TABLE CorporationRole (
  RoleId   number(10) NOT NULL, 
  RoleName varchar2(255) NOT NULL UNIQUE, 
  PRIMARY KEY (RoleId));

CREATE TABLE Gauge (
  GaugeId number(10) NOT NULL, 
  WidthMm number(10) NOT NULL UNIQUE, 
  Name    varchar2(255) NOT NULL, 
  PRIMARY KEY (GaugeId), 
  CONSTRAINT Ck_Gauge_WidthMm 
    CHECK (WidthMm > 0));

CREATE TABLE LineNode (
  NodeId             number(10) NOT NULL, 
  NodeTypeNodeTypeId number(10) NOT NULL, 
  Name               varchar2(255) NOT NULL UNIQUE, 
  PRIMARY KEY (NodeId));

CREATE TABLE LineSegment (
  LineSegmentId  number(10) NOT NULL, 
  LineLineId     number(10) NOT NULL, 
  IsElectrified  number(1) NOT NULL, 
  LengthM        float(10) NOT NULL, 
  MaxWeightKgM   float(10) NOT NULL, 
  SpeedLimitKmH  number(10) DEFAULT 180 NOT NULL, 
  SeqNo          number(10) NOT NULL, 
  NumberOfTracks number(10) NOT NULL, 
  PRIMARY KEY (LineSegmentId), 
  CONSTRAINT UK_LineLineId_SeqNo 
    UNIQUE (SeqNo, LineLineId), 
  CONSTRAINT CK_SeqNo 
    CHECK (SeqNo > 0), 
  CONSTRAINT CK_LengthM 
    CHECK (LengthM > 0), 
  CONSTRAINT CK_SpeedLimitKmh 
    CHECK (SpeedLimitKmh > 0), 
  CONSTRAINT CK_MaxWeightKgM 
    CHECK (MaxWeightKgM > 0));

CREATE TABLE Locomotive (
  LocoId                   number(10) NOT NULL, 
  CorporationCorporationId number(10) NOT NULL, 
  LocomotiveModelModelId   number(10) NOT NULL, 
  YearInService            number(10) NOT NULL, 
  TotalWeightT             float(10) NOT NULL, 
  Name                     varchar2(255) NOT NULL, 
  PRIMARY KEY (LocoId), 
  CONSTRAINT CK_TotalWeightT 
    CHECK (TotalWeightT > 0), 
  CONSTRAINT CK_Loco_YearInService 
    CHECK (YearInService  > 0));

CREATE TABLE LocomotiveDiesel (
  LocoDieselId     number(10) NOT NULL, 
  LocomotiveLocoId number(10) NOT NULL UNIQUE, 
  FuelCapacityL    float(10) NOT NULL, 
  PRIMARY KEY (LocoDieselId), 
  CONSTRAINT CK_FuelCapacityL 
    CHECK (FuelCapacityL > 0));

CREATE TABLE LocomotiveEletric (
  LocoEletricId    number(10) NOT NULL, 
  LocomotiveLocoId number(10) NOT NULL UNIQUE, 
  VoltageKv        number(10) NOT NULL, 
  FrequencyHz      number(10) NOT NULL, 
  PRIMARY KEY (LocoEletricId), 
  CONSTRAINT CK_LocoE_FrequencyHz 
    CHECK (FrequencyHz > 0), 
  CONSTRAINT CK_LocoE_VoltageKv 
    CHECK (VoltageKv > 0));

CREATE TABLE LocomotiveModel (
  ModelId              number(10) NOT NULL, 
  GaugeGaugeId         number(10) NOT NULL, 
  BogieTypeBogieTypeId number(10) NOT NULL, 
  LocomotiveMakeMakeId number(10) NOT NULL, 
  ModelName            varchar2(255) NOT NULL, 
  PowerKw              float(10) NOT NULL, 
  MaxSpeed             float(10) NOT NULL, 
  LengthM              float(10) NOT NULL, 
  WidthM               float(10) NOT NULL, 
  HeightM              float(10) NOT NULL, 
  WeightT              float(10) NOT NULL, 
  NumberOfBogies       number(10) NOT NULL, 
  OperationalSpeedKmH  float(10) NOT NULL, 
  TractionKN           float(10) NOT NULL, 
  PRIMARY KEY (ModelId), 
  CONSTRAINT CK_UNIQUE_LOCOMOTIVEMODEL 
    UNIQUE (GaugeGaugeId, BogieTypeBogieTypeId, LocomotiveMakeMakeId, ModelName, PowerKw, MaxSpeed, LengthM, WidthM, HeightM, WeightT, NumberOfBogies, OperationalSpeedKmH, TractionKN), 
  CONSTRAINT CK_Loco_MaxSpeed 
    CHECK (MaxSpeed > 0), 
  CONSTRAINT CK_Loco_PowerKw 
    CHECK (PowerKw > 0), 
  CONSTRAINT CK_Loco_TractionKN 
    CHECK (TractionKN > 0), 
  CONSTRAINT CK_Loco_LengthM 
    CHECK (LengthM > 0), 
  CONSTRAINT CK_Loco_OperationalSpeedKmH 
    CHECK (OperationalSpeedKmH > 0), 
  CONSTRAINT CK_Loco_HeightM 
    CHECK (HeightM > 0), 
  CONSTRAINT CK_Loco_WeightT 
    CHECK (WeightT > 0), 
  CONSTRAINT CK_Loco_NumberOfBogies 
    CHECK (NumberOfBogies > 0), 
  CONSTRAINT CK_Loco_WidthM 
    CHECK (WidthM > 0));

CREATE TABLE Make (
  MakeId   number(10) NOT NULL, 
  MakeName varchar2(255) NOT NULL UNIQUE, 
  PRIMARY KEY (MakeId));

CREATE TABLE NodeType (
  NodeTypeId number(10) NOT NULL, 
  Type       varchar2(255) NOT NULL UNIQUE, 
  PRIMARY KEY (NodeTypeId));

CREATE TABLE RailLine (
  LineId                   number(10) NOT NULL, 
  NodeNodeIdB              number(10) NOT NULL, 
  NodeNodeIdA              number(10) NOT NULL, 
  CorporationCorporationId number(10) NOT NULL, 
  Name                     varchar2(255) NOT NULL UNIQUE, 
  GaugeGaugeId             number(10) NOT NULL, 
  PRIMARY KEY (LineId), 
  CONSTRAINT CK_Node 
    CHECK (NodeNodeIdA <> NodeNodeIdB));

CREATE TABLE Wagon (
  WagonId                  number(10) NOT NULL, 
  WagonModelWagonModelId   number(10) NOT NULL, 
  CorporationCorporationId number(10) NOT NULL, 
  WagonTypeWagonTypeId     number(10) NOT NULL, 
  Nmber                    varchar2(255) NOT NULL UNIQUE, 
  YearInService            number(10) NOT NULL, 
  PRIMARY KEY (WagonId), 
  CONSTRAINT CK_Wagon_YearInService 
    CHECK (YearInService > 0), 
  CONSTRAINT CK_Wagon_Number 
    CHECK ((LENGTH(Nmber) >= 9)));

CREATE TABLE WagonModel (
  WagonModelId         number(10) NOT NULL, 
  GaugeGaugeId         number(10) NOT NULL, 
  BogieTypeBogieTypeId number(10) NOT NULL, 
  MakeMakeId           number(10) NOT NULL, 
  WagonModelName       varchar2(255) NOT NULL, 
  NumberOfBogies       number(10) NOT NULL, 
  LengthMM              float(10) NOT NULL,
  WidthMM               float(10) NOT NULL,
  HeightMM              float(10) NOT NULL,
  WeightT              float(10) NOT NULL, 
  MaxSpeed             float(10) NOT NULL, 
  PayloadCapacityT    float(10) NOT NULL,
  VolumeCapacityM3     float(10) NOT NULL, 
  WagonTypeWagonTypeId number(10) NOT NULL, 
  PRIMARY KEY (WagonModelId), 
  CONSTRAINT CK_UNIQUE_WagonModel 
    UNIQUE (GaugeGaugeId, BogieTypeBogieTypeId, MakeMakeId, WagonModelName, NumberOfBogies, LengthMM, WidthMM, HeightMM, WeightT, MaxSpeed, PayloadCapacityT, VolumeCapacityM3, WagonTypeWagonTypeId),
  CONSTRAINT CK_Wagon_PayloadCapacityT
    CHECK (PayloadCapacityT > 0),
  CONSTRAINT CK_Wagon_MaxSpeed 
    CHECK (MaxSpeed > 0), 
  CONSTRAINT CK_Wagon_HeightM 
    CHECK (HeightMM > 0),
  CONSTRAINT CK_Wagon_WidthM 
    CHECK (WidthMM > 0),
  CONSTRAINT CK_Wagon_WeightT 
    CHECK (WeightT > 0), 
  CONSTRAINT CK_Wagon_LengthM 
    CHECK (LengthMM > 0),
  CONSTRAINT CK_Wagon_VolumeCapacityM3 
    CHECK (VolumeCapacityM3 > 0), 
  CONSTRAINT CK_Wagon_NumberOfBogies 
    CHECK (NumberOfBogies > 0));

CREATE TABLE WagonType (
  WagonTypeId number(10) NOT NULL, 
  TypeName    varchar2(255) NOT NULL UNIQUE, 
  PRIMARY KEY (WagonTypeId));

ALTER TABLE LocomotiveEletric ADD CONSTRAINT FKLocomotive634158 FOREIGN KEY (LocomotiveLocoId) REFERENCES Locomotive (LocoId);
ALTER TABLE LocomotiveDiesel ADD CONSTRAINT FKLocomotive933418 FOREIGN KEY (LocomotiveLocoId) REFERENCES Locomotive (LocoId);
ALTER TABLE Wagon ADD CONSTRAINT FKWagon649905 FOREIGN KEY (CorporationCorporationId) REFERENCES Corporation (CorporationId);
ALTER TABLE Locomotive ADD CONSTRAINT FKLocomotive223442 FOREIGN KEY (CorporationCorporationId) REFERENCES Corporation (CorporationId);
ALTER TABLE Locomotive ADD CONSTRAINT FKLocomotive82184 FOREIGN KEY (LocomotiveModelModelId) REFERENCES LocomotiveModel (ModelId);
ALTER TABLE LocomotiveModel ADD CONSTRAINT FKLocomotive539155 FOREIGN KEY (LocomotiveMakeMakeId) REFERENCES Make (MakeId);
ALTER TABLE LineNode ADD CONSTRAINT FKLineNode489702 FOREIGN KEY (NodeTypeNodeTypeId) REFERENCES NodeType (NodeTypeId);
ALTER TABLE WagonModel ADD CONSTRAINT FKWagonModel816205 FOREIGN KEY (WagonTypeWagonTypeId) REFERENCES WagonType (WagonTypeId);
ALTER TABLE LineSegment ADD CONSTRAINT FKLineSegmen885127 FOREIGN KEY (LineLineId) REFERENCES RailLine (LineId);
ALTER TABLE WagonModel ADD CONSTRAINT FKWagonModel256290 FOREIGN KEY (BogieTypeBogieTypeId) REFERENCES BogieType (BogieTypeId);
ALTER TABLE LocomotiveModel ADD CONSTRAINT FKLocomotive381629 FOREIGN KEY (BogieTypeBogieTypeId) REFERENCES BogieType (BogieTypeId);
ALTER TABLE WagonModel ADD CONSTRAINT FKWagonModel316794 FOREIGN KEY (MakeMakeId) REFERENCES Make (MakeId);
ALTER TABLE Corporation ADD CONSTRAINT FKCorporatio850019 FOREIGN KEY (RoleRoleId) REFERENCES CorporationRole (RoleId);
ALTER TABLE Wagon ADD CONSTRAINT FKWagon358345 FOREIGN KEY (WagonModelWagonModelId) REFERENCES WagonModel (WagonModelId);
ALTER TABLE LocomotiveModel ADD CONSTRAINT FKLocomotive691647 FOREIGN KEY (GaugeGaugeId) REFERENCES Gauge (GaugeId);
ALTER TABLE WagonModel ADD CONSTRAINT FKWagonModel642023 FOREIGN KEY (GaugeGaugeId) REFERENCES Gauge (GaugeId);
ALTER TABLE RailLine ADD CONSTRAINT connects FOREIGN KEY (NodeNodeIdB) REFERENCES LineNode (NodeId);
ALTER TABLE RailLine ADD CONSTRAINT connects2 FOREIGN KEY (NodeNodeIdA) REFERENCES LineNode (NodeId);
ALTER TABLE RailLine ADD CONSTRAINT owns FOREIGN KEY (CorporationCorporationId) REFERENCES Corporation (CorporationId);
ALTER TABLE RailLine ADD CONSTRAINT uses FOREIGN KEY (GaugeGaugeId) REFERENCES Gauge (GaugeId);

-- Create synonyms - not for LiveSQL, only for shared instance

/*
CREATE PUBLIC SYNONYM BogieType FOR U1232120.BogieType;
CREATE PUBLIC SYNONYM Corporation FOR U1232120.Corporation;
CREATE PUBLIC SYNONYM CorporationRole FOR U1232120.CorporationRole;
CREATE PUBLIC SYNONYM Gauge FOR U1232120.Gauge;
CREATE PUBLIC SYNONYM LineNode FOR U1232120.LineNode;
CREATE PUBLIC SYNONYM LineSegment FOR U1232120.LineSegment;
CREATE PUBLIC SYNONYM Locomotive FOR U1232120.Locomotive;
CREATE PUBLIC SYNONYM LocomotiveDiesel FOR U1232120.LocomotiveDiesel;
CREATE PUBLIC SYNONYM LocomotiveEletric FOR U1232120.LocomotiveEletric;
CREATE PUBLIC SYNONYM LocomotiveModel FOR U1232120.LocomotiveModel;
CREATE PUBLIC SYNONYM Make FOR U1232120.Make;
CREATE PUBLIC SYNONYM NodeType FOR U1232120.NodeType;
CREATE PUBLIC SYNONYM RailLine FOR U1232120.RailLine;
CREATE PUBLIC SYNONYM Wagon FOR U1232120.Wagon;
CREATE PUBLIC SYNONYM WagonModel FOR U1232120.WagonModel;
CREATE PUBLIC SYNONYM WagonType FOR U1232120.WagonType;
*/