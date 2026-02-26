
package controllerFM;

import dtoFM.LocomotiveWithGauge;
import serviceFM.TravelTimeService;
import domainFM.RouteSegment;
import domainFM.TrainLocomotive;
import domainFM.Station;
import dtoFM.TripEstimate;
import reposFM.RouteSegmentRepository;
import reposFM.TrainLocomotiveRepository;
import reposFM.LocomotiveRepository;
import reposFM.StationRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Controller supporting both direct and route-based travel time estimation.
 */
public class TravelTimeController {
    // For USLP03
    private final StationRepository stationRepo;
    private final LocomotiveRepository locoRepo;

    // For USLP07
    private final RouteSegmentRepository routeSegmentRepo;
    private final TrainLocomotiveRepository trainLocoRepo;

    private final TravelTimeService svc;

    // USLP03 constructor
    public TravelTimeController(
            StationRepository stationRepo,
            LocomotiveRepository locoRepo,
            TravelTimeService svc
    ) {
        this.stationRepo = Objects.requireNonNull(stationRepo);
        this.locoRepo = Objects.requireNonNull(locoRepo);
        this.routeSegmentRepo = null;
        this.trainLocoRepo = null;
        this.svc = Objects.requireNonNull(svc);
    }

    // USLP07 constructor
    public TravelTimeController(
            RouteSegmentRepository routeSegmentRepo,
            TrainLocomotiveRepository trainLocoRepo,
            TravelTimeService svc
    ) {
        this.stationRepo = null;
        this.locoRepo = null;
        this.routeSegmentRepo = Objects.requireNonNull(routeSegmentRepo);
        this.trainLocoRepo = Objects.requireNonNull(trainLocoRepo);
        this.svc = Objects.requireNonNull(svc);
    }

    // USLP03: direct station-to-station
    public TripEstimate estimateTravelTime(String stationAName, String stationBName, int locoId) {
        if (stationAName == null || stationAName.isBlank())
            throw new IllegalArgumentException("Station A name is required.");
        if (stationBName == null || stationBName.isBlank())
            throw new IllegalArgumentException("Station B name is required.");
        if (stationAName.equals(stationBName))
            throw new IllegalArgumentException("Station A and Station B must be different.");
        return svc.estimate(stationAName, stationBName, locoId);
    }

    // USLP07: route-based
    public TripEstimate estimateTravelTime(
            int routeId,
            int trainId,
            double totalWeightT,
            double totalPowerKw,
            LocalDateTime departureTime
    ) {
        List<RouteSegment> routeSegments = routeSegmentRepo.findSegmentsByRouteId(routeId);
        List<TrainLocomotive> locos = trainLocoRepo.findByTrainId(trainId);
        return svc.estimate(routeSegments, locos, totalWeightT, totalPowerKw, departureTime);
    }

    // USLP03: List all stations
    public List<Station> listStations() {
        if (stationRepo == null) throw new IllegalStateException("StationRepository not available in this controller instance.");
        return stationRepo.listAllStations();
    }


    // USLP03: List all locomotives with gauge info
    public List<LocomotiveWithGauge> listLocomotivesWithGauge() {
        if (locoRepo == null) throw new IllegalStateException("LocomotiveRepository not available in this controller instance.");
        return locoRepo.listAllWithGauge();
    }

}
