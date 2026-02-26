package serviceFM;

import domainFM.Schedule;
import domainFM.TrafficSegment;
import dtoFM.GlobalTrafficReportDTO;
import dtoFM.SimulatedTripDTO;
import dtoFM.SimulationTimelineStepDTO;
import reposFM.RailwayRepository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

/**
 * MultiTrainDispatchService is responsible for orchestrating the simulation and conflict resolution of multiple train schedules
 * in the USLP10 railway simulation system. It leverages the TrainDispatchService to simulate individual train physics,
 * then builds traffic segments, resolves conflicts (using a single-pass, greedy approach), and compiles a global report.
 * <p>
 * This service acts as a higher-level coordinator compared to TrainDispatchService, focusing on multi-train interactions.
 * Limitations: Conflict resolution is single-pass and does not perform iterative or global optimization. Only simple delay propagation is handled.
 * <p>
 * Usage: Used to simulate and analyze the impact of multiple simultaneous train schedules and their interactions on shared infrastructure.
 */
public class MultiTrainDispatchService {

    private final TrainDispatchService trainDispatchService;
    private final RailwayRepository railwayRepo;
    private static final Duration SAFETY_MARGIN = Duration.ofSeconds(60);

    /**
     * Constructs a MultiTrainDispatchService with the provided TrainDispatchService and RailwayRepository dependencies.
     * @param trainDispatchService the service for simulating individual train schedules
     * @param railwayRepo the repository containing railway and schedule data
     */
    public MultiTrainDispatchService(TrainDispatchService trainDispatchService, RailwayRepository railwayRepo) {
        this.trainDispatchService = trainDispatchService;
        this.railwayRepo = railwayRepo;
    }

    /**
     * Dispatches and simulates all active train schedules, resolving conflicts and compiling a global traffic report.
     * @return a GlobalTrafficReportDTO containing simulation results and delay information for all trains
     */
    public GlobalTrafficReportDTO dispatchAll() {
        Map<Integer, Schedule> scheduleMap = railwayRepo.getActiveScheduleMap();
        List<Schedule> allSchedules = new ArrayList<>(scheduleMap.values());
        return internalDispatch(allSchedules);
    }

    /**
     * Dispatches and simulates only the specified train schedules, resolving conflicts and compiling a global traffic report.
     * @param scheduleIds list of schedule IDs to simulate
     * @return a GlobalTrafficReportDTO containing simulation results and delay information for the selected trains
     * @throws IllegalArgumentException if none of the provided IDs correspond to active schedules
     */
    public GlobalTrafficReportDTO dispatchSpecific(List<Integer> scheduleIds) {
        Map<Integer, Schedule> scheduleMap = railwayRepo.getActiveScheduleMap();
        List<Schedule> selectedSchedules = new ArrayList<>();

        for (Integer id : scheduleIds) {
            Schedule s = scheduleMap.get(id);
            if (s != null) {
                selectedSchedules.add(s);
            } else {
                System.out.println("[WARNING] Schedule ID " + id + " not found. Skipping.");
            }
        }

        if (selectedSchedules.isEmpty()) {
            throw new IllegalArgumentException("No valid schedules found for the provided IDs.");
        }

        return internalDispatch(selectedSchedules);
    }

    /**
     * Returns a list of all currently active schedules, for use in UI or selection.
     * @return list of active Schedule objects
     */
    public List<Schedule> getActiveSchedules() {
        return new ArrayList<>(railwayRepo.getActiveScheduleMap().values());
    }

    /**
     * Internal method to simulate physics, build traffic segments, resolve conflicts, and generate a global report for a set of schedules.
     * @param schedulesToSimulate list of schedules to dispatch and simulate
     * @return a GlobalTrafficReportDTO with the results for the given schedules
     */
    private GlobalTrafficReportDTO internalDispatch(List<Schedule> schedulesToSimulate) {
        List<SimulatedTripDTO> physicsTrips = new ArrayList<>();
        for (Schedule schedule : schedulesToSimulate) {
            physicsTrips.add(trainDispatchService.calculateTravelTimes(schedule.getScheduleId()));
        }

        List<TrafficSegment> trafficSegments = buildTrafficSegments(physicsTrips);

        resolveConflicts(trafficSegments);

        return buildGlobalReport(physicsTrips, trafficSegments);
    }

    /**
     * Builds a list of traffic segments from the simulated trips, mapping each timeline step to a segment.
     * @param trips list of SimulatedTripDTO objects representing simulated train runs
     * @return list of TrafficSegment objects for all trains
     */
    private List<TrafficSegment> buildTrafficSegments(List<SimulatedTripDTO> trips) {
        List<TrafficSegment> segments = new ArrayList<>();

        for (SimulatedTripDTO trip : trips) {
            int trainId = trip.schedule().getTrainId();
            List<SimulationTimelineStepDTO> timeline = trip.timelineSteps();

            for (int i = 0; i < timeline.size(); i++) {
                SimulationTimelineStepDTO step = timeline.get(i);
                TrafficSegment ts = new TrafficSegment(
                        trainId,
                        step.lineId(),
                        step.departureTime(),
                        step.arrivalTime()
                );
                ts.setRouteIndex(i);
                segments.add(ts);
            }
        }
        return segments;
    }

    /**
     * Resolves conflicts between traffic segments by checking for overlapping segments on the same line and applying delays as needed.
     * Uses a greedy, single-pass approach: if two trains overlap on a segment, the later train is delayed to ensure a safety margin.
     * @param segments list of all TrafficSegment objects to process and update
     */
    private void resolveConflicts(List<TrafficSegment> segments) {
        segments.sort(Comparator.comparing(TrafficSegment::getSegmentId)
                .thenComparing(TrafficSegment::getStartTime));

        for (int i = 0; i < segments.size(); i++) {
            TrafficSegment current = segments.get(i);
            for (int j = i + 1; j < segments.size(); j++) {
                TrafficSegment next = segments.get(j);

                if (current.getSegmentId() != next.getSegmentId()) break;
                if (current.getTrainId() == next.getTrainId()) continue;

                if (current.overlaps(next)) {
                    Duration waitTime = Duration.between(
                            next.getStartTime(),
                            current.getEndTime().plus(SAFETY_MARGIN)
                    );
                    if (!waitTime.isNegative() && !waitTime.isZero()) {
                        String reason = "Wait Train " + current.getTrainId();
                        applyDelayToTrain(next.getTrainId(), next, waitTime, segments, reason);
                    }
                }
            }
        }
    }

    /**
     * Applies a delay to the specified train starting at the conflicted segment, propagating it through all subsequent segments.
     * @param trainId the ID of the train to delay
     * @param conflictedSegment the segment where the conflict was detected
     * @param delay the duration of the delay to apply
     * @param allSegments list of all traffic segments (will be updated)
     * @param reason a string explaining the cause of the delay
     */
    private void applyDelayToTrain(int trainId, TrafficSegment conflictedSegment, Duration delay, List<TrafficSegment> allSegments, String reason) {
        List<TrafficSegment> trainSegments = allSegments.stream()
                .filter(ts -> ts.getTrainId() == trainId)
                .sorted(Comparator.comparingInt(TrafficSegment::getRouteIndex))
                .toList();

        boolean apply = false;
        for (TrafficSegment ts : trainSegments) {
            if (ts == conflictedSegment) {
                apply = true;
                ts.setConflictInfo(reason);
                ts.setDelayHere(ts.getDelayHere().plus(delay));
            }
            if (apply) {
                ts.applyDelay(delay);
            }
        }
    }

    /**
     * Compiles the final simulation results and delays for all trains into a global traffic report.
     * This method reconstructs each train's timeline with updated times and delay information after conflict resolution.
     * @param physicsTrips the original simulated trips before conflict resolution
     * @param segments the updated traffic segments after delay propagation
     * @return a GlobalTrafficReportDTO with final simulation timelines and delays per train
     */
    private GlobalTrafficReportDTO buildGlobalReport(List<SimulatedTripDTO> physicsTrips, List<TrafficSegment> segments) {
        List<SimulatedTripDTO> finalTrips = new ArrayList<>();
        Map<Integer, Duration> delayPerTrain = new HashMap<>();

        Map<Integer, List<TrafficSegment>> segmentsByTrain = new HashMap<>();
        for (TrafficSegment ts : segments) {
            segmentsByTrain.computeIfAbsent(ts.getTrainId(), k -> new ArrayList<>()).add(ts);
        }

        for (SimulatedTripDTO physicsTrip : physicsTrips) {
            int trainId = physicsTrip.schedule().getTrainId();
            List<TrafficSegment> mySegments = segmentsByTrain.getOrDefault(trainId, Collections.emptyList());

            List<SimulationTimelineStepDTO> originalSteps = physicsTrip.timelineSteps();
            List<SimulationTimelineStepDTO> newTimeline = new ArrayList<>();
            Duration maxDelay = Duration.ZERO;

            for (int i = 0; i < originalSteps.size(); i++) {
                SimulationTimelineStepDTO origStep = originalSteps.get(i);
                int targetIndex = i;
                TrafficSegment correspondingSeg = mySegments.stream()
                        .filter(s -> s.getRouteIndex() == targetIndex)
                        .findFirst().orElse(null);

                LocalDateTime finalArr = origStep.arrivalTime();
                LocalDateTime finalDep = origStep.departureTime();
                Duration accumulated = Duration.ZERO;
                Duration newDelay = Duration.ZERO;
                String info = "";

                if (correspondingSeg != null) {
                    finalDep = correspondingSeg.getStartTime();
                    finalArr = correspondingSeg.getEndTime();
                    accumulated = correspondingSeg.getAccumulatedDelay();
                    newDelay = correspondingSeg.getDelayHere();
                    info = correspondingSeg.getConflictInfo();
                }

                if (accumulated.compareTo(maxDelay) > 0) maxDelay = accumulated;

                newTimeline.add(new SimulationTimelineStepDTO(
                        origStep.sequenceId(),
                        origStep.lineId(),
                        finalArr,
                        finalDep,
                        origStep.isStop(),
                        origStep.scheduledDwellTime(),
                        accumulated,
                        newDelay,
                        info
                ));
            }
            finalTrips.add(new SimulatedTripDTO(physicsTrip.schedule(), physicsTrip.simulationResults(), newTimeline));
            delayPerTrain.put(trainId, maxDelay);
        }
        return new GlobalTrafficReportDTO(finalTrips, delayPerTrain);
    }
}