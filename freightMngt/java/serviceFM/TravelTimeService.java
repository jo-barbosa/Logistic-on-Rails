package serviceFM;

import domainFM.*;
import domainFM.LineSegmentOld;
import dtoFM.SegmentEstimateDTO;
import dtoFM.TripEstimate;
import reposFM.LineSegmentRepository;
import reposFM.LocomotiveRepository;
import reposFM.RailLineRepository;
import reposFM.StationRepository;

import java.time.LocalDateTime;
import java.util.*;

import static java.util.stream.Collectors.toList;

public class TravelTimeService {
    // --- USLP03 dependencies ---
    private final StationRepository stations;
    private final RailLineRepository lines;

    // --- Shared dependencies ---
    private final LineSegmentRepository segments;
    private final LocomotiveRepository locos;

    // --- USLP03 constructor ---
    public TravelTimeService(StationRepository stations, RailLineRepository lines,
                             LineSegmentRepository segments, LocomotiveRepository locos) {
        this.stations = stations;
        this.lines = lines;
        this.segments = segments;
        this.locos = locos;
    }

    // --- USLP07 constructor (minimal) ---
    public TravelTimeService(LineSegmentRepository segments, LocomotiveRepository locos) {
        this.stations = null;
        this.lines = null;
        this.segments = segments;
        this.locos = locos;
    }

    // --- USLP03: direct station-to-station estimation ---
    public TripEstimate estimate(String stationAName, String stationBName, int locoId) {
        Station a = requireStation(stationAName);
        Station b = requireStation(stationBName);
        LocomotiveOld loco = requireLocomotive(locoId);
        RailLineOld line = lines.findDirectLineBetween(a.id(), b.id());
        if (line == null) throw new IllegalArgumentException("Stations are not directly connected by a single RailLine.");
        if (loco.gaugeId() != line.gaugeId()) throw new IllegalStateException("Locomotive gauge incompatible with line gauge.");
        List<LineSegmentOld> parts = segments.findByLineIdOrdered(line.id());
        if (parts.isEmpty()) throw new IllegalStateException("No line segments found for selected line.");
        if (loco.electric() && parts.stream().anyMatch(s -> !s.electrified()))
            throw new IllegalStateException("Selected electric locomotive cannot run on non-electrified segments.");

        double locoCapKmH = loco.locoCapKmH();
        List<SegmentEstimateDTO> segEst = new ArrayList<>();
        double totalM = 0d, totalSec = 0d;
        for (LineSegmentOld s : parts) {
            int segLimit = s.speedLimitKmH();
            double appliedKmH = Math.min(locoCapKmH, segLimit);
            double appliedMS = appliedKmH * 1000d / 3600d;
            double timeSec = s.lengthM() / appliedMS;
            segEst.add(new SegmentEstimateDTO(
                    s.seqNo(), s.lengthM(), segLimit, locoCapKmH, appliedKmH, timeSec, s.electrified()
            ));
            totalM += s.lengthM();
            totalSec += timeSec;
        }
        double avgSpeedKmH = (totalM / 1000d) / (totalSec / 3600d);
        segEst = segEst.stream().sorted(Comparator.comparingInt(SegmentEstimateDTO::seqNo)).collect(toList());
        return new TripEstimate(line.name(), segEst, totalM, totalSec, avgSpeedKmH);
    }

    // --- USLP07: route-based estimation ---
    public TripEstimate estimate(
            List<RouteSegment> routeSegments,
            List<TrainLocomotive> locos,
            double totalWeightT,
            double totalPowerKw,
            LocalDateTime departureTime
    ) {
        List<SegmentEstimateDTO> segEstimates = new ArrayList<>();
        double totalM = 0d, totalSec = 0d;
        LocalDateTime currentTime = departureTime;
        for (RouteSegment seg : routeSegments) {
            List<LineSegmentOld> lineSegmentOlds = segments.findByLineIdOrdered(seg.lineId());
            for (LineSegmentOld lineSegmentOld : lineSegmentOlds) {
                SegmentEstimateDTO est = estimateSegmentWithLineSegment(
                        lineSegmentOld, locos, totalWeightT, totalPowerKw, currentTime, seg.direction()
                );
                segEstimates.add(est);
                totalM += est.lengthM();
                totalSec += est.timeSec();
                currentTime = currentTime.plusSeconds((long) est.timeSec());
            }
        }
        double avgSpeedKmH = (totalM / 1000d) / (totalSec / 3600d);
        return new TripEstimate("Route", segEstimates, totalM, totalSec, avgSpeedKmH);
    }


    public SegmentEstimateDTO estimateSegmentWithLineSegment(
            LineSegmentOld lineSegmentOld,
            List<TrainLocomotive> locos,
            double totalWeightT,
            double totalPowerKw,
            LocalDateTime startTime,
            String direction
    ) {
        // Defensive checks: ensure we have at least one locomotive assigned to the train
        if (locos == null || locos.isEmpty()) {
            throw new IllegalArgumentException("No locomotives provided for train when estimating segment; cannot proceed.");
        }

        TrainLocomotive firstTrainLoco = locos.get(0);
        if (firstTrainLoco == null) {
            throw new IllegalArgumentException("First TrainLocomotive is null when estimating segment.");
        }

        LocomotiveOld loco = this.locos.findById(firstTrainLoco.locoId());
        if (loco == null) {
            throw new IllegalArgumentException("Referenced locomotive (id=" + firstTrainLoco.locoId() + ") not found in repository.");
        }

        if (loco.electric() && !lineSegmentOld.electrified())
            throw new IllegalStateException("Electric locomotive cannot run on non-electrified segment.");
        double locoCapKmH = loco.locoCapKmH();
        int segLimit = lineSegmentOld.speedLimitKmH();
        double appliedKmH = Math.min(locoCapKmH, segLimit);
        double appliedMS = appliedKmH * 1000d / 3600d;
        double timeSec = lineSegmentOld.lengthM() / appliedMS;
        return new SegmentEstimateDTO(
                lineSegmentOld.seqNo(),
                lineSegmentOld.lengthM(),
                segLimit,
                locoCapKmH,
                appliedKmH,
                timeSec,
                lineSegmentOld.electrified()
        );
    }


    private Station requireStation(String name) {
        if (stations == null) throw new IllegalStateException("StationRepository not available in this service instance.");
        Station s = stations.findByName(name);
        if (s == null) throw new IllegalArgumentException("Unknown station: " + name);
        return s;
    }

    private LocomotiveOld requireLocomotive(int id) {
        LocomotiveOld l = locos.findById(id);
        if (l == null) throw new IllegalArgumentException("Unknown locomotive: " + id);
        return l;
    }

    public double getLocomotivePower(int locoId) {
        LocomotiveOld loco = locos.findById(locoId);
        return loco.operationalSpeedKmH(); // Replace with actual power field if available
    }

    public LineSegmentRepository getLineSegmentRepository() {
        return segments;
    }


    // Helper: find a locomotive by id
    public LocomotiveOld findLocomotive(int locoId) {
        return locos.findById(locoId);
    }



    public List<LineSegmentOld> findLineSegmentsByLineId(int lineId) {
        return segments.findByLineIdOrdered(lineId);
    }


    /**
     * Estimates a single LineSegment traversal using a provided locomotive capability (km/h).
     * This mirrors the per-segment computation used in direct station-to-station estimation.
     *
     * @param s           The line segment to estimate.
     * @param locoCapKmH  The locomotive's capability in km/h.
     * @return SegmentEstimate with all relevant details.
     */
    public SegmentEstimateDTO estimateSegmentWithCapability(LineSegmentOld s, double locoCapKmH) {
        int segLimit = s.speedLimitKmH();
        double appliedKmH = Math.min(locoCapKmH, segLimit);
        double appliedMS = appliedKmH * 1000d / 3600d; // m/s
        double timeSec = s.lengthM() / appliedMS;

        return new SegmentEstimateDTO(
                s.seqNo(), s.lengthM(), segLimit, locoCapKmH, appliedKmH, timeSec, s.electrified()
        );
    }

    public RailLineOld findRailLineById(int id) {
        if (this.lines == null) throw new IllegalStateException("RailLineRepository not available in this service instance.");
        return this.lines.findById(id);
    }

}
