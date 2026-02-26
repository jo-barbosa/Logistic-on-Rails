package serviceFM;

import domainFM.*;
import dtoFM.CrossingOperationDTO;
import dtoFM.ScheduledTripDTO;
import dtoFM.SegmentEstimateDTO;
import dtoFM.SegmentPassageDTO;
import reposFM.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Service for scheduling train trips, estimating travel times, and detecting required crossings.
 */
public class SchedulerServiceOld {
    private final ScheduleRepository schedules;
    private final RouteRepository routes;
    private final RouteSegmentRepository routeSegmentsRepo;
    private final TrainRepository trains;
    private final TrainLocomotiveRepository trainLocos;
    private final TrainFreightRepository trainFreights;
    private final FreightWagonRepository freightWagons;
    private final WagonRepository wagons;
    private final WagonModelRepository wagonModels;
    private final TravelTimeService travelTimeService;

    public SchedulerServiceOld(
            ScheduleRepository schedules,
            RouteRepository routes,
            RouteSegmentRepository routeSegmentsRepo,
            TrainRepository trains,
            TrainLocomotiveRepository trainLocos,
            TrainFreightRepository trainFreights,
            FreightWagonRepository freightWagons,
            WagonRepository wagons,
            WagonModelRepository wagonModels,
            TravelTimeService travelTimeService
    ) {
        this.schedules = schedules;
        this.routes = routes;
        this.routeSegmentsRepo = routeSegmentsRepo;
        this.trains = trains;
        this.trainLocos = trainLocos;
        this.trainFreights = trainFreights;
        this.freightWagons = freightWagons;
        this.wagons = wagons;
        this.wagonModels = wagonModels;
        this.travelTimeService = travelTimeService;
    }

    /**
     * Schedules all planned trips and returns their estimates and required crossings.
     *
     * @return List of scheduled trips with estimates and crossings.
     */
    public List<ScheduledTripDTO> scheduleAll() {
        List<ScheduleOld> allScheduleOlds = schedules.findAllPlanned();
        List<ScheduledTripDTO> result = new ArrayList<>();
        for (ScheduleOld sched : allScheduleOlds) {
            ScheduledTripDTO trip = scheduleTrip(sched, allScheduleOlds);
            result.add(trip);
        }

        // Resolve crossings across all trips (detection + delay resolution)
        List<ScheduledTripDTO> resolved = resolveCrossingsAcrossTrips(result);
        return resolved;
    }

    /**
     * Schedules a single trip, estimating segment times and detecting crossings.
     *
     * @param sched        The schedule to process.
     * @param allScheduleOlds All schedules (for conflict detection).
     * @return The scheduled trip with estimates and crossings.
     */
    public ScheduledTripDTO scheduleTrip(ScheduleOld sched, List<ScheduleOld> allScheduleOlds) {
        // 1. Fetch train, route, composition
        TrainOld trainOld = trains.findById(sched.trainId());
        RouteOld routeOld = routes.findById(sched.routeId());
        List<RouteSegment> routeSegments = routeSegmentsRepo.findSegmentsByRouteId(routeOld.id());

        // 2. Calculate total train weight and power
        List<TrainLocomotive> locos = trainLocos.findByTrainId(trainOld.id());
        List<TrainFreight> freights = trainFreights.findByTrainId(trainOld.id());

        // If there are no locomotives assigned to this train, skip detailed scheduling and return an empty estimate
        if (locos == null || locos.isEmpty()) {
            System.err.println("Warning: Train id=" + trainOld.id() + " has no locomotives assigned. Skipping scheduling for this train.");
            return new ScheduledTripDTO(sched, Collections.emptyList(), Collections.emptyList(), Collections.emptyList());
        }

        // totalPower is the sum of locomotive capability (km/h) for assigned locos
        double totalPower = locos.stream()
                .mapToDouble(l -> {
                    LocomotiveOld loco = travelTimeService.findLocomotive(l.locoId());
                    return loco != null ? loco.locoCapKmH() : 0d;
                }).sum();
        double totalWeight = calculateTotalTrainWeight(freights);

        // 3. For each segment, estimate time using TravelTimeService
         List<SegmentEstimateDTO> segmentEstimates = new ArrayList<>();
         List<SegmentPassageDTO> passageTimes = new ArrayList<>();
         LocalDateTime currentTime = sched.departureTime();
         for (RouteSegment seg : routeSegments) {
             // Updated: use seg.lineId(), seg.seqNo(), seg.direction()


             List<LineSegmentOld> lineSegmentOlds = travelTimeService.findLineSegmentsByLineId(seg.lineId());

             for (LineSegmentOld lineSegmentOld : lineSegmentOlds) {
                 SegmentEstimateDTO est = travelTimeService.estimateSegmentWithLineSegment(
                         lineSegmentOld, locos, totalWeight, totalPower, currentTime, seg.direction()
                 );
                 segmentEstimates.add(est);

                 LocalDateTime start = currentTime;
                 LocalDateTime arrival = start.plusSeconds((long)Math.ceil(est.timeSec()));
                 // Determine preferred wait node id: use the RailLine node that corresponds to the end of this segment
                 int preferredWaitNodeId = -1;
                 int startNodeId = -1, endNodeId = -1;
                 try {
                     RailLineOld rl = travelTimeService.findRailLineById(lineSegmentOld.lineId());
                     if (rl != null) {
                         // direction indicates which node is the end of the segment for this route segment
                         String dir = seg.direction() == null ? "A2B" : seg.direction();
                         int nodeA = rl.nodeAId();
                         int nodeB = rl.nodeBId();
                         startNodeId = nodeA;
                         endNodeId = nodeB;
                         int startNode = dir.equalsIgnoreCase("A2B") ? nodeA : nodeB;
                         int endNode = dir.equalsIgnoreCase("A2B") ? nodeB : nodeA;
                         // if route segment indicates stop at node B (end), prefer end node; otherwise prefer start node
                         preferredWaitNodeId = seg.stopAtNodeB() ? endNode : startNode;
                     }
                 } catch (Exception ex) {
                     // leave preferredWaitNodeId as -1 on any failure
                 }
                 passageTimes.add(new SegmentPassageDTO(
                         lineSegmentOld.id(),
                         est.seqNo(),
                         lineSegmentOld.lineId(),
                         startNodeId,
                         endNodeId,
                         start,
                         arrival,
                         seg.stopAtNodeB(),
                         lineSegmentOld.numberOfTracks(),
                         seg.direction(),
                         preferredWaitNodeId
                 ));

                 currentTime = arrival;
             }

         }

        // 4. For each single-track segment, check for conflicts (initially empty list)
        List<CrossingOperationDTO> crossings = new ArrayList<>();

        // 5. Return ScheduledTrip (crossings will be computed later in resolveCrossingsAcrossTrips)
        return new ScheduledTripDTO(sched, segmentEstimates, crossings, passageTimes);
    }

    /**
     * Calculates the total weight of the train (locomotives + wagons).
     */
    private double calculateTotalTrainWeight(List<TrainFreight> freights) {
         double total = 0.0;
         for (TrainFreight tf : freights) {
             List<FreightWagonOld> fw = freightWagons.findByFreightId(tf.freightId());
             for (FreightWagonOld w : fw) {
                WagonModel model = wagonModels.findById(w.modelId());
                if (model != null) {
                    total += model.weightT() + model.payloadCapacityT();
                }
             }
         }
         return total;
     }

    // --- New: resolve crossings across trips with iterative delay resolution ---
    private List<ScheduledTripDTO> resolveCrossingsAcrossTrips(List<ScheduledTripDTO> trips) {
        // Build occupancy entries per lineSegmentId
        class Occupancy { int tripIdx; int trainId; int passageIdx; int lineSegmentId; LocalDateTime start; LocalDateTime end; int numberOfTracks; }

        // Convert trips to mutable copies for time shifting
        List<ScheduledTripDTO> mutableTrips = new ArrayList<>(trips);

        // Collect crossings per trip
        List<List<CrossingOperationDTO>> tripCrossings = new ArrayList<>();
        for (int i = 0; i < trips.size(); i++) tripCrossings.add(new ArrayList<>());

        boolean changed = true;
        int iter = 0;
        final int MAX_ITERS = 20;

        while (changed && iter < MAX_ITERS) {
            changed = false;
            iter++;

            // Build occupancy map for current passageTimes
            Map<Integer, List<Occupancy>> occBySegment = new HashMap<>();
            for (int t = 0; t < mutableTrips.size(); t++) {
                ScheduledTripDTO trip = mutableTrips.get(t);
                int trainId = trip.scheduleOld().trainId();
                List<SegmentPassageDTO> p = trip.passageTimes();
                for (int i = 0; i < p.size(); i++) {
                    SegmentPassageDTO sp = p.get(i);
                    Occupancy o = new Occupancy();
                    o.tripIdx = t; o.trainId = trainId; o.passageIdx = i; o.lineSegmentId = sp.lineSegmentId(); o.start = sp.startTime(); o.end = sp.arrivalTime(); o.numberOfTracks = sp.numberOfTracks();
                    occBySegment.computeIfAbsent(sp.lineSegmentId(), k -> new ArrayList<>()).add(o);
                }
            }

            // For each segment, detect overlaps and delay the later train
            for (Map.Entry<Integer, List<Occupancy>> e : occBySegment.entrySet()) {
                List<Occupancy> occs = e.getValue();
                // skip multi-track segments
                if (occs.isEmpty()) continue;
                occs.sort(Comparator.comparing(o -> o.start));

                // if segment has more than 1 track, skip conflict detection
                int tracks = occs.get(0).numberOfTracks;
                if (tracks > 1) continue;

                LocalDateTime currentEnd = null;
                Occupancy last = null;
                for (Occupancy o : occs) {
                    if (currentEnd == null) { currentEnd = o.end; last = o; continue; }
                    if (o.start.isBefore(currentEnd)) {
                        // Conflict: delay this occupancy to currentEnd
                        Duration delay = Duration.between(o.start, currentEnd);
                        // Shift the trip times for tripIdx from passageIdx onward
                        ScheduledTripDTO tripToShift = mutableTrips.get(o.tripIdx);
                        List<SegmentPassageDTO> oldPassages = tripToShift.passageTimes();

                        // capture preferred wait node id from the passage we are delaying (before shifting)
                        int preferredWaitNode = -1;
                        if (o.passageIdx >= 0 && o.passageIdx < oldPassages.size()) {
                            preferredWaitNode = oldPassages.get(o.passageIdx).preferredWaitNodeId();
                        }

                        List<SegmentPassageDTO> newPassages = new ArrayList<>(oldPassages.size());
                        for (int i = 0; i < oldPassages.size(); i++) {
                            SegmentPassageDTO sp = oldPassages.get(i);
                            if (i < o.passageIdx) { newPassages.add(sp); }
                            else {
                                newPassages.add(new SegmentPassageDTO(
                                        sp.lineSegmentId(), sp.seqNo(), sp.lineId(), sp.startNodeId(), sp.endNodeId(),
                                        sp.startTime().plus(delay), sp.arrivalTime().plus(delay), sp.stopAtNode(), sp.numberOfTracks(), sp.direction(), sp.preferredWaitNodeId()
                                ));
                            }
                        }
                        // Replace trip with shifted passages (note: ScheduledTripDTO is a record, create new record)
                        ScheduledTripDTO shifted = new ScheduledTripDTO(tripToShift.scheduleOld(), tripToShift.segmentEstimates(), tripToShift.crossings(), newPassages);
                        mutableTrips.set(o.tripIdx, shifted);

                        // Create crossing record (delay of later train waiting for earlier train)
                        CrossingOperationDTO cross = new CrossingOperationDTO(
                                0,
                                o.trainId,
                                last.trainId,
                                o.lineSegmentId,
                                preferredWaitNode,
                                currentEnd,
                                "Single track conflict; delayed to clear segment"
                        );
                        tripCrossings.get(o.tripIdx).add(cross);

                        // Update o's times to new shifted times for further detection in this iteration
                        o.start = o.start.plus(delay);
                        o.end = o.end.plus(delay);
                        currentEnd = o.end;
                        last = o;
                        changed = true;
                    } else {
                        currentEnd = o.end;
                        last = o;
                    }
                }
            }
        }

        // Attach collected crossings to trips and return final list
        List<ScheduledTripDTO> result = new ArrayList<>();
        for (int i = 0; i < mutableTrips.size(); i++) {
            ScheduledTripDTO t = mutableTrips.get(i);
            List<CrossingOperationDTO> cr = tripCrossings.get(i);
            ScheduledTripDTO withCrossings = new ScheduledTripDTO(t.scheduleOld(), t.segmentEstimates(), cr, t.passageTimes());
            result.add(withCrossings);
        }
        return result;
    }
 }
