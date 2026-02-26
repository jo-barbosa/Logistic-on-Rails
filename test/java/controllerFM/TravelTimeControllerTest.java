//package controllerFM;
//
//import reposFM.LocomotiveRepository;
//import reposFM.StationRepository;
//import domainFM.Locomotive;
//import domainFM.Station;
//import dtoFM.TripEstimate;
//import dtoFM.SegmentEstimateDTO;
//import serviceFM.TravelTimeService;
//
//import org.junit.Test;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import static org.junit.Assert.*;
//
///**
// * Unit tests for {@link TravelTimeController}.
// *
// * Each test contains a single assertion (or uses the expected-exception style)
// * as requested.
// */
//public class TravelTimeControllerTest {
//
//    @Test(expected = NullPointerException.class)
//    public void constructor_nullStationRepo_throws() {
//        new TravelTimeController(null, new LocomotiveRepository(null), new TravelTimeService(null, null, null, null));
//    }
//
//    @Test(expected = NullPointerException.class)
//    public void constructor_nullLocoRepo_throws() {
//        new TravelTimeController(new StationRepository(null), null, new TravelTimeService(null, null, null, null));
//    }
//
//    @Test(expected = NullPointerException.class)
//    public void constructor_nullService_throws() {
//        new TravelTimeController(new StationRepository(null), new LocomotiveRepository(null), null);
//    }
//
//    @Test
//    public void listStations_delegatesToRepository() {
//        List<Station> stubList = new ArrayList<>();
//        stubList.add(new Station(1, "A"));
//
//        StationRepository stationStub = new StationRepository(null) {
//            @Override
//            public List<Station> listAllStations() {
//                return stubList;
//            }
//        };
//
//        TravelTimeController ctrl = new TravelTimeController(stationStub, new LocomotiveRepository(null), new TravelTimeService(null, null, null, null));
//        List<Station> result = ctrl.listStations();
//        assertSame(stubList, result);
//    }
//
//    @Test
//    public void listLocomotives_delegatesToRepository() {
//        List<Locomotive> stubList = new ArrayList<>();
//        stubList.add(new Locomotive(1, "Loco", 1, false, 1, 50.0, 0.0));
//
//        LocomotiveRepository locoStub = new LocomotiveRepository(null) {
//            @Override
//            public List<Locomotive> listAll() {
//                return stubList;
//            }
//        };
//
//        TravelTimeController ctrl = new TravelTimeController(new StationRepository(null), locoStub, new TravelTimeService(null, null, null, null));
//        List<Locomotive> result = ctrl.listLocomotives();
//        assertSame(stubList, result);
//    }
//
//    @Test(expected = IllegalArgumentException.class)
//    public void estimateTravelTime_nullStationA_throws() {
//        TravelTimeController ctrl = new TravelTimeController(new StationRepository(null), new LocomotiveRepository(null), new TravelTimeService(null, null, null, null));
//        ctrl.estimateTravelTime(null, "B", 1);
//    }
//
//    @Test(expected = IllegalArgumentException.class)
//    public void estimateTravelTime_blankStationA_throws() {
//        TravelTimeController ctrl = new TravelTimeController(new StationRepository(null), new LocomotiveRepository(null), new TravelTimeService(null, null, null, null));
//        ctrl.estimateTravelTime("   ", "B", 1);
//    }
//
//    @Test(expected = IllegalArgumentException.class)
//    public void estimateTravelTime_nullStationB_throws() {
//        TravelTimeController ctrl = new TravelTimeController(new StationRepository(null), new LocomotiveRepository(null), new TravelTimeService(null, null, null, null));
//        ctrl.estimateTravelTime("A", null, 1);
//    }
//
//    @Test(expected = IllegalArgumentException.class)
//    public void estimateTravelTime_blankStationB_throws() {
//        TravelTimeController ctrl = new TravelTimeController(new StationRepository(null), new LocomotiveRepository(null), new TravelTimeService(null, null, null, null));
//        ctrl.estimateTravelTime("A", "  ", 1);
//    }
//
//    @Test(expected = IllegalArgumentException.class)
//    public void estimateTravelTime_sameStations_throws() {
//        TravelTimeController ctrl = new TravelTimeController(new StationRepository(null), new LocomotiveRepository(null), new TravelTimeService(null, null, null, null));
//        ctrl.estimateTravelTime("A", "A", 1);
//    }
//
//    @Test
//    public void estimateTravelTime_delegatesToService_andReturnsValue() {
//        TripEstimate expected = new TripEstimate("LineX", List.of(new SegmentEstimateDTO(1, 1000, 50, 40.0, 40.0, 25.0, true)), 1000.0, 25.0, 40.0);
//
//        class SvcStub extends TravelTimeService {
//            String receivedA;
//            String receivedB;
//            int receivedL;
//
//            public SvcStub() {
//                super(null, null, null, null);
//            }
//
//            @Override
//            public TripEstimate estimate(String stationAName, String stationBName, int locoId) {
//                this.receivedA = stationAName;
//                this.receivedB = stationBName;
//                this.receivedL = locoId;
//                return expected;
//            }
//        }
//
//        SvcStub svc = new SvcStub();
//        TravelTimeController ctrl = new TravelTimeController(new StationRepository(null), new LocomotiveRepository(null), svc);
//        TripEstimate out = ctrl.estimateTravelTime("A", "B", 7);
//        assertSame(expected, out);
//    }
//}
//
