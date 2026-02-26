ALTER SESSION SET current_schema = G313LAPR;

CREATE TABLE BogieType (
                           BogieTypeId   number(10) NOT NULL,
                           BogieTypeName varchar2(255) NOT NULL UNIQUE,
                           PRIMARY KEY (BogieTypeId));

CREATE TABLE Corporation (
                             CorporationId number(10) NOT NULL,
                             RoleId        number(10) NOT NULL,
                             Name          varchar2(255) NOT NULL,
                             VATNumber     varchar2(255) NOT NULL UNIQUE,
                             PRIMARY KEY (CorporationId),
                             CONSTRAINT CK_VATNumber
                                 CHECK (LENGTH(VATNumber) >= 9));

CREATE TABLE CorporationRole (
                                 RoleId   number(10) NOT NULL,
                                 RoleName varchar2(255) NOT NULL UNIQUE,
                                 PRIMARY KEY (RoleId));

CREATE TABLE Facility (
                          FacilityId     number(10) NOT NULL,
                          NodeId         number(10) NOT NULL,
                          Name           varchar2(255) NOT NULL,
                          FacilityTypeId number(10) NOT NULL,
                          PRIMARY KEY (FacilityId),
                          CONSTRAINT CK_Facility_NameForNode
                              UNIQUE (NodeId, Name));

CREATE TABLE FacilityType (
                              FacilityTypeId number(10) NOT NULL,
                              Type           varchar2(255) NOT NULL UNIQUE,
                              PRIMARY KEY (FacilityTypeId));

CREATE TABLE Freight (
                         FreightId number(10) NOT NULL,
                         NodeA     number(10) NOT NULL,
                         NodeB     number(10) NOT NULL,
                         StartDate date NOT NULL,
                         EndDate   date,
                         PRIMARY KEY (FreightId),
                         CONSTRAINT CK_F_Nodes
                             CHECK (NodeA <> NodeB),
                         CONSTRAINT CK_F_DateOrder
                             CHECK (EndDate IS NULL OR EndDate > StartDate));

CREATE TABLE FreightWagon (
                              FreightWagonId number(10) NOT NULL,
                              FreightId      number(10) NOT NULL,
                              WagonId        number(10) NOT NULL,
                              StartDate      date NOT NULL,
                              EndDate        date,
                              PRIMARY KEY (FreightWagonId),
                              CONSTRAINT CK_FreightWagon_Unique
                                  UNIQUE (FreightId, WagonId, StartDate),
                              CONSTRAINT CK_FW_DateOrder
                                  CHECK (EndDate IS NULL OR EndDate > StartDate));

CREATE TABLE Gauge (
                       GaugeId number(10) NOT NULL,
                       WidthMm number(10) NOT NULL UNIQUE,
                       Name    varchar2(255) NOT NULL,
                       PRIMARY KEY (GaugeId),
                       CONSTRAINT Ck_Gauge_WidthMm
                           CHECK (WidthMm > 0));

CREATE TABLE LineNode (
                          NodeId     number(10) NOT NULL,
                          NodeTypeId number(10) NOT NULL,
                          Name       varchar2(255) NOT NULL UNIQUE,
                          PRIMARY KEY (NodeId));

CREATE TABLE LineSegment (
                             LineSegmentId number(10) NOT NULL,
                             TrackTypeId   number(10) NOT NULL,
                             LineId        number(10) NOT NULL,
                             IsElectrified number(1) NOT NULL,
                             LengthM       float(10) NOT NULL,
                             MaxWeightKgM  float(10) NOT NULL,
                             SpeedLimitKmH number(10) DEFAULT 180 NOT NULL,
                             SeqNo         number(10) NOT NULL,
                             PRIMARY KEY (LineSegmentId),
                             CONSTRAINT UK_LineLineId_SeqNo
                                 UNIQUE (SeqNo, LineId),
                             CONSTRAINT CK_SeqNo
                                 CHECK (SeqNo > 0),
                             CONSTRAINT CK_LengthM
                                 CHECK (LengthM > 0),
                             CONSTRAINT CK_SpeedLimitKmh
                                 CHECK (SpeedLimitKmh > 0),
                             CONSTRAINT CK_MaxWeightKgM
                                 CHECK (MaxWeightKgM > 0));

CREATE TABLE LocoGauge (
                           LocomotiveModelId number(10) NOT NULL,
                           GaugeId           number(10) NOT NULL,
                           PRIMARY KEY (LocomotiveModelId,
                                        GaugeId));

CREATE TABLE Locomotive (
                            LocoId        number(10) NOT NULL,
                            CorporationId number(10) NOT NULL,
                            ModelId       number(10) NOT NULL,
                            YearInService number(10) NOT NULL,
                            TotalWeightT  float(10) NOT NULL,
                            Name          varchar2(255) NOT NULL,
                            Nmber         nvarchar2(255) NOT NULL UNIQUE,
                            PRIMARY KEY (LocoId),
                            CONSTRAINT CK_TotalWeightT
                                CHECK (TotalWeightT > 0),
                            CONSTRAINT CK_Loco_YearInService
                                CHECK (YearInService  > 0));

CREATE TABLE LocomotiveDiesel (
                                  LocoDieselId  number(10) NOT NULL,
                                  LocoId        number(10) NOT NULL UNIQUE,
                                  FuelCapacityL float(10) NOT NULL,
                                  PRIMARY KEY (LocoDieselId),
                                  CONSTRAINT CK_FuelCapacityL
                                      CHECK (FuelCapacityL > 0));

CREATE TABLE LocomotiveElectric (
                                    LocoEletricId number(10) NOT NULL,
                                    LocoId        number(10) NOT NULL UNIQUE,
                                    VoltageKv     number(10) NOT NULL,
                                    FrequencyHz   number(10) NOT NULL,
                                    PRIMARY KEY (LocoEletricId),
                                    CONSTRAINT CK_LocoE_FrequencyHz
                                        CHECK (FrequencyHz > 0),
                                    CONSTRAINT CK_LocoE_VoltageKv
                                        CHECK (VoltageKv > 0));

CREATE TABLE LocomotiveModel (
                                 ModelId             number(10) NOT NULL,
                                 BogieTypeId         number(10) NOT NULL,
                                 MakeId              number(10) NOT NULL,
                                 ModelName           varchar2(255) NOT NULL,
                                 PowerKw             float(10) NOT NULL,
                                 MaxSpeed            float(10) NOT NULL,
                                 LengthM             float(10) NOT NULL,
                                 WidthM              float(10) NOT NULL,
                                 HeightM             float(10) NOT NULL,
                                 WeightT             float(10) NOT NULL,
                                 NumberOfBogies      number(10) NOT NULL,
                                 OperationalSpeedKmH float(10) NOT NULL,
                                 TractionKN          float(10) NOT NULL,
                                 PRIMARY KEY (ModelId),
                                 CONSTRAINT CK_UNIQUE_LOCOMOTIVEMODEL
                                     UNIQUE (BogieTypeId, MakeId, ModelName, PowerKw, MaxSpeed, LengthM, WidthM, HeightM, WeightT, NumberOfBogies, OperationalSpeedKmH, TractionKN),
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

CREATE TABLE MovingStatus (
                              MovingStatusId number(10) NOT NULL,
                              Status         varchar2(255) NOT NULL UNIQUE,
                              PRIMARY KEY (MovingStatusId));

CREATE TABLE NodeType (
                          NodeTypeId number(10) NOT NULL,
                          Type       varchar2(255) NOT NULL UNIQUE,
                          PRIMARY KEY (NodeTypeId));

CREATE TABLE NodeWagon (
                           NodeWagonId number(10) NOT NULL,
                           StartDate   date NOT NULL,
                           NodeId      number(10) NOT NULL,
                           WagonId     number(10) NOT NULL,
                           EndDate     date,
                           PRIMARY KEY (NodeWagonId),
                           CONSTRAINT CK_Unique_NodeWagon
                               UNIQUE (StartDate, NodeId, WagonId),
                           CONSTRAINT CK_NW_DateOrder
                               CHECK (EndDate IS NULL OR EndDate > StartDate));

CREATE TABLE PlannedRoute (
                              RouteId number(10) NOT NULL,
                              Name    varchar2(255) NOT NULL UNIQUE,
                              PRIMARY KEY (RouteId));

CREATE TABLE RailLine (
                          LineId        number(10) NOT NULL,
                          NodeIdB       number(10) NOT NULL,
                          NodeIdA       number(10) NOT NULL,
                          CorporationId number(10) NOT NULL,
                          Name          varchar2(255) NOT NULL UNIQUE,
                          GaugeId       number(10) NOT NULL,
                          PRIMARY KEY (LineId),
                          CONSTRAINT CK_Node
                              CHECK (NodeIdA <> NodeIdB));

CREATE TABLE RealRoute (
                           RealRouteId number(10) NOT NULL,
                           ScheduleId  number(10) NOT NULL UNIQUE,
                           PRIMARY KEY (RealRouteId));

CREATE TABLE RealRouteSegment (
                                  RealRouteSegmentId number(10) NOT NULL,
                                  LineId             number(10) NOT NULL,
                                  RealRouteId        number(10) NOT NULL,
                                  SeqNo              number(10) NOT NULL,
                                  StopAtNodB         number(1) NOT NULL,
                                  Direction          varchar2(255) NOT NULL,
                                  TimeStampNodeA     date NOT NULL,
                                  TimeStampNodeB     date,
                                  PRIMARY KEY (RealRouteSegmentId),
                                  CONSTRAINT CK_UNIQUE_RealRoute
                                      UNIQUE (LineId, RealRouteId, TimeStampNodeA));

CREATE TABLE RouteSegment (
                              RouteSegmentId number(10) NOT NULL,
                              LineId         number(10) NOT NULL,
                              RouteId        number(10) NOT NULL,
                              SeqNo          number(10) NOT NULL,
                              StopAtNodB     number(1) NOT NULL,
                              Direction      varchar2(255) NOT NULL,
                              PRIMARY KEY (RouteSegmentId),
                              CONSTRAINT CK_LineSegment_Route_Unique
                                  UNIQUE (LineId, RouteId));

CREATE TABLE Schedule (
                          ScheduleId     number(10) NOT NULL,
                          MovingStatusId number(10) NOT NULL,
                          TrainId        number(10) NOT NULL,
                          RouteId        number(10) NOT NULL,
                          DepartureTime  date NOT NULL,
                          ArrivalTime    date,
                          PRIMARY KEY (ScheduleId),
                          CONSTRAINT CK_Train_Schedule_Unique
                              UNIQUE (TrainId, RouteId, DepartureTime),
                          CONSTRAINT CK_TS_ArrivalTime
                              CHECK (ArrivalTime IS NULL OR ArrivalTime > DepartureTime));

CREATE TABLE TrackType (
                           TrackTypeId number(10) NOT NULL,
                           TypeName    varchar2(255) NOT NULL UNIQUE,
                           PRIMARY KEY (TrackTypeId));

CREATE TABLE Train (
                       TrainId       number(10) NOT NULL,
                       CorporationId number(10) NOT NULL,
                       Code          varchar2(255) NOT NULL UNIQUE,
                       MaxLength     number(10) NOT NULL,
                       PRIMARY KEY (TrainId),
                       CONSTRAINT CK_Train_MaxLength
                           CHECK (MaxLength > 0));

CREATE TABLE TrainFreight (
                              TrainFreightId number(10) NOT NULL,
                              StartDate      date NOT NULL,
                              FreightId      number(10) NOT NULL,
                              TrainId        number(10) NOT NULL,
                              EndDate        date,
                              PRIMARY KEY (TrainFreightId),
                              CONSTRAINT CK_Unique_TrainFreight
                                  UNIQUE (StartDate, TrainId, FreightId),
                              CONSTRAINT CK_TF_DateOrder
                                  CHECK (EndDate IS NULL OR EndDate > StartDate));

CREATE TABLE TrainLocomotive (
                                 TrainLocomotiveID number(10) NOT NULL,
                                 StartDate         date NOT NULL,
                                 EndDate           date,
                                 LocoId            number(10) NOT NULL,
                                 TrainId           number(10) NOT NULL,
                                 PRIMARY KEY (TrainLocomotiveID),
                                 CONSTRAINT CK_Train_Loco_Unoque
                                     UNIQUE (LocoId, TrainId, StartDate),
                                 CONSTRAINT CK_TL_DateOrder
                                     CHECK (EndDate IS NULL OR EndDate > StartDate));

CREATE TABLE Wagon (
                       WagonId       number(10) NOT NULL,
                       WagonModelId  number(10) NOT NULL,
                       CorporationId number(10) NOT NULL,
                       WagonTypeId   number(10) NOT NULL,
                       Nmber         varchar2(255) NOT NULL UNIQUE,
                       YearInService number(10) NOT NULL,
                       PRIMARY KEY (WagonId),
                       CONSTRAINT CK_Wagon_YearInService
                           CHECK (YearInService > 0),
                       CONSTRAINT CK_Wagon_Number
                           CHECK ((LENGTH(Nmber) >= 9)));

CREATE TABLE WagonGauge (
                            WagonModelId number(10) NOT NULL,
                            GaugeId      number(10) NOT NULL,
                            PRIMARY KEY (WagonModelId,
                                         GaugeId));

CREATE TABLE WagonModel (
                            WagonModelId     number(10) NOT NULL,
                            BogieTypeId      number(10) NOT NULL,
                            MakeId           number(10) NOT NULL,
                            WagonModelName   varchar2(255) NOT NULL,
                            NumberOfBogies   number(10) NOT NULL,
                            LengthMM         float(10) NOT NULL,
                            WidthMM          float(10) NOT NULL,
                            HeightMM         float(10) NOT NULL,
                            WeightT          float(10) NOT NULL,
                            MaxSpeed         float(10) NOT NULL,
                            PayloadCapacityT float(10) NOT NULL,
                            VolumeCapacityM3 float(10) NOT NULL,
                            WagonTypeId      number(10) NOT NULL,
                            PRIMARY KEY (WagonModelId),
                            CONSTRAINT CK_UNIQUE_WagonModel
                                UNIQUE (BogieTypeId, MakeId, WagonModelName, NumberOfBogies, LengthMM, WidthMM, HeightMM, WeightT, MaxSpeed, PayloadCapacityT, VolumeCapacityM3, WagonTypeId),
                            CONSTRAINT CK_Wagon_MaxSpeed
                                CHECK (MaxSpeed > 0),
                            CONSTRAINT CK_Wagon_HeightMM
                                CHECK (HeightMM > 0),
                            CONSTRAINT CK_Wagon_WidthMM
                                CHECK (WidthMM > 0),
                            CONSTRAINT CK_Wagon_WeightT
                                CHECK (WeightT > 0),
                            CONSTRAINT CK_Wagon_LengthMM
                                CHECK (LengthMM > 0),
                            CONSTRAINT CK_Wagon_VolumeCapacityM3
                                CHECK (VolumeCapacityM3 > 0),
                            CONSTRAINT CK_Wagon_NumberOfBogies
                                CHECK (NumberOfBogies > 0),
                            CONSTRAINT CK_Wagon_PayloadCapacityT
                                CHECK (PayloadCapacityT > 0));

CREATE TABLE WagonType (
                           WagonTypeId number(10) NOT NULL,
                           TypeName    varchar2(255) NOT NULL UNIQUE,
                           PRIMARY KEY (WagonTypeId));

ALTER TABLE LocomotiveDiesel ADD CONSTRAINT FKLocomotive744673 FOREIGN KEY (LocoId) REFERENCES Locomotive (LocoId);
ALTER TABLE Wagon ADD CONSTRAINT FKWagon526305 FOREIGN KEY (CorporationId) REFERENCES Corporation (CorporationId);
ALTER TABLE Locomotive ADD CONSTRAINT FKLocomotive871748 FOREIGN KEY (CorporationId) REFERENCES Corporation (CorporationId);
ALTER TABLE Locomotive ADD CONSTRAINT FKLocomotive680987 FOREIGN KEY (ModelId) REFERENCES LocomotiveModel (ModelId);
ALTER TABLE LocomotiveModel ADD CONSTRAINT FKLocomotive712450 FOREIGN KEY (MakeId) REFERENCES Make (MakeId);
ALTER TABLE LineNode ADD CONSTRAINT FKLineNode507240 FOREIGN KEY (NodeTypeId) REFERENCES NodeType (NodeTypeId);
ALTER TABLE WagonModel ADD CONSTRAINT FKWagonModel225181 FOREIGN KEY (WagonTypeId) REFERENCES WagonType (WagonTypeId);
ALTER TABLE LineSegment ADD CONSTRAINT FKLineSegmen263244 FOREIGN KEY (LineId) REFERENCES RailLine (LineId);
ALTER TABLE WagonModel ADD CONSTRAINT FKWagonModel85552 FOREIGN KEY (BogieTypeId) REFERENCES BogieType (BogieTypeId);
ALTER TABLE LocomotiveModel ADD CONSTRAINT FKLocomotive248119 FOREIGN KEY (BogieTypeId) REFERENCES BogieType (BogieTypeId);
ALTER TABLE WagonModel ADD CONSTRAINT FKWagonModel925468 FOREIGN KEY (MakeId) REFERENCES Make (MakeId);
ALTER TABLE Corporation ADD CONSTRAINT FKCorporatio827566 FOREIGN KEY (RoleId) REFERENCES CorporationRole (RoleId);
ALTER TABLE Wagon ADD CONSTRAINT FKWagon865921 FOREIGN KEY (WagonModelId) REFERENCES WagonModel (WagonModelId);
ALTER TABLE Schedule ADD CONSTRAINT FKSchedule89207 FOREIGN KEY (MovingStatusId) REFERENCES MovingStatus (MovingStatusId);
ALTER TABLE Facility ADD CONSTRAINT FKFacility728634 FOREIGN KEY (NodeId) REFERENCES LineNode (NodeId);
ALTER TABLE Facility ADD CONSTRAINT FKFacility517273 FOREIGN KEY (FacilityTypeId) REFERENCES FacilityType (FacilityTypeId);
ALTER TABLE Schedule ADD CONSTRAINT FKSchedule669927 FOREIGN KEY (TrainId) REFERENCES Train (TrainId);
ALTER TABLE Schedule ADD CONSTRAINT FKSchedule380612 FOREIGN KEY (RouteId) REFERENCES PlannedRoute (RouteId);
ALTER TABLE RouteSegment ADD CONSTRAINT FKRouteSegme631847 FOREIGN KEY (LineId) REFERENCES RailLine (LineId);
ALTER TABLE RouteSegment ADD CONSTRAINT FKRouteSegme331649 FOREIGN KEY (RouteId) REFERENCES PlannedRoute (RouteId);
ALTER TABLE LineSegment ADD CONSTRAINT FKLineSegmen489166 FOREIGN KEY (TrackTypeId) REFERENCES TrackType (TrackTypeId);
ALTER TABLE Freight ADD CONSTRAINT FKFreight235526 FOREIGN KEY (NodeA) REFERENCES LineNode (NodeId);
ALTER TABLE TrainFreight ADD CONSTRAINT FKTrainFreig639201 FOREIGN KEY (FreightId) REFERENCES Freight (FreightId);
ALTER TABLE TrainFreight ADD CONSTRAINT FKTrainFreig424342 FOREIGN KEY (TrainId) REFERENCES Train (TrainId);
ALTER TABLE NodeWagon ADD CONSTRAINT FKNodeWagon658203 FOREIGN KEY (NodeId) REFERENCES LineNode (NodeId);
ALTER TABLE NodeWagon ADD CONSTRAINT FKNodeWagon819042 FOREIGN KEY (WagonId) REFERENCES Wagon (WagonId);
ALTER TABLE Freight ADD CONSTRAINT FKFreight235527 FOREIGN KEY (NodeB) REFERENCES LineNode (NodeId);
ALTER TABLE Train ADD CONSTRAINT FKTrain796375 FOREIGN KEY (CorporationId) REFERENCES Corporation (CorporationId);
ALTER TABLE RealRoute ADD CONSTRAINT FKRealRoute14450 FOREIGN KEY (ScheduleId) REFERENCES Schedule (ScheduleId);
ALTER TABLE RealRouteSegment ADD CONSTRAINT FKRealRouteS35473 FOREIGN KEY (RealRouteId) REFERENCES RealRoute (RealRouteId);
ALTER TABLE RealRouteSegment ADD CONSTRAINT FKRealRouteS184498 FOREIGN KEY (LineId) REFERENCES RailLine (LineId);
ALTER TABLE RailLine ADD CONSTRAINT connectsA FOREIGN KEY (NodeIdA) REFERENCES LineNode (NodeId);
ALTER TABLE RailLine ADD CONSTRAINT connectsB FOREIGN KEY (NodeIdB) REFERENCES LineNode (NodeId);
ALTER TABLE FreightWagon ADD CONSTRAINT FreightWagon FOREIGN KEY (WagonId) REFERENCES Wagon (WagonId);
ALTER TABLE FreightWagon ADD CONSTRAINT FreightWagon2 FOREIGN KEY (FreightId) REFERENCES Freight (FreightId);
ALTER TABLE LocoGauge ADD CONSTRAINT LocoGauge FOREIGN KEY (LocomotiveModelId) REFERENCES LocomotiveModel (ModelId);
ALTER TABLE LocoGauge ADD CONSTRAINT LocoGauge2 FOREIGN KEY (GaugeId) REFERENCES Gauge (GaugeId);
ALTER TABLE RailLine ADD CONSTRAINT owns FOREIGN KEY (CorporationId) REFERENCES Corporation (CorporationId);
ALTER TABLE LocomotiveElectric ADD CONSTRAINT "specialization of3" FOREIGN KEY (LocoId) REFERENCES Locomotive (LocoId);
ALTER TABLE TrainLocomotive ADD CONSTRAINT TrainLocomotive FOREIGN KEY (LocoId) REFERENCES Locomotive (LocoId);
ALTER TABLE TrainLocomotive ADD CONSTRAINT TrainLocomotive2 FOREIGN KEY (TrainId) REFERENCES Train (TrainId);
ALTER TABLE RailLine ADD CONSTRAINT uses FOREIGN KEY (GaugeId) REFERENCES Gauge (GaugeId);
ALTER TABLE WagonGauge ADD CONSTRAINT WagonGauge FOREIGN KEY (WagonModelId) REFERENCES WagonModel (WagonModelId);
ALTER TABLE WagonGauge ADD CONSTRAINT WagonGauge2 FOREIGN KEY (GaugeId) REFERENCES Gauge (GaugeId);

