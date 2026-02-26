package serviceFM;

import domainFM.*;
import dtoFM.*;
import reposFM.RailwayRepository;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.*;

public class TrainDispatchService {

    private final RailwayRepository railwayRepo;
    private final PhysicsService physicsService;

    public TrainDispatchService(RailwayRepository railwayRepo) {
        this.railwayRepo = railwayRepo;
        this.physicsService = new PhysicsService();
    }

    public SimulatedTripDTO calculateTravelTimes(int scheduleId) {
        return calculateTravelTimes(scheduleId, null);
    }

    public SimulatedTripDTO calculateTravelTimes(int scheduleId, LocalDateTime customStartTime) {
        // 1. Obter Dados
        Schedule schedule = railwayRepo.getActiveScheduleMap().get(scheduleId);
        if (schedule == null) throw new IllegalArgumentException("Schedule not found: " + scheduleId);

        Route route = schedule.getRoute();
        if (route == null) throw new IllegalStateException("Route not found for Schedule " + scheduleId);

        List<LineSegment> physicalSegments = route.getOrderedLineSegments();
        if (physicalSegments == null || physicalSegments.isEmpty())
            throw new IllegalStateException("Route " + route.getRouteId() + " has no segments.");

        // 2. Física e Pesos
        Map<Integer, Double> weightChangesAtNode = buildWeightChangeMap(schedule);
        double currentWeightT = calculateBaseTrainWeight(schedule);
        double totalPowerKw = calculateTotalPower(schedule.getLocomotives());
        double totalLengthM = calculateTotalLength(schedule);
        Locomotive effectiveLeader = determineEffectiveLeader(schedule.getLocomotives());

        // 3. IDENTIFICAR ONDE É OBRIGATÓRIO PARAR (Lógica de Carga/Descarga)
        Set<Integer> logisticStopNodes = new HashSet<>();
        Map<Integer, Freight> allFreights = railwayRepo.getCompleteFreightMap();

        if (schedule.getFreightWagons() != null) {
            for (FreightWagon fw : schedule.getFreightWagons()) {
                Freight f = allFreights.get(fw.getFreightId());
                if (f != null) {
                    // Só paramos se houver operações de carga (NodeA) ou descarga (NodeB)
                    if (f.getLineNodeA() != null) logisticStopNodes.add(f.getLineNodeA().getNodeId());
                    if (f.getLineNodeB() != null) logisticStopNodes.add(f.getLineNodeB().getNodeId());
                }
            }
        }

        List<SegmentSimulationResultDTO> results = new ArrayList<>();
        List<SimulationTimelineStepDTO> timeline = new ArrayList<>();
        LocalDateTime currTime = (customStartTime != null) ? customStartTime : schedule.getDepartureTime();
        int currentLineId = -1;

        // 4. Simulação
        for (int i = 0; i < physicalSegments.size(); i++) {
            LineSegment seg = physicalSegments.get(i);

            // A. Atualizar Peso (Se passarmos num nó de carga, o peso muda instantaneamente)
            if (seg.getLineId() != currentLineId) {
                currentLineId = seg.getLineId();
                RailLine railLine = getRailLineOrThrow(currentLineId);
                Integer nodeId = detectStartNodeOfLine(railLine, seg);

                if (nodeId != null && weightChangesAtNode.containsKey(nodeId)) {
                    double delta = weightChangesAtNode.get(nodeId);
                    currentWeightT += delta;
                    if (currentWeightT < calculateBaseTrainWeight(schedule))
                        currentWeightT = calculateBaseTrainWeight(schedule);
                }
            }

            // B. Decisão de Paragem
            boolean isStarting = (i == 0);
            boolean isLastSegment = (i == physicalSegments.size() - 1);

            // Qual é o nó no fim deste carril?
            Integer endNodeId = determineEndNodeOfSegment(seg);

            // LÓGICA PURA: Só para se for Destino Final OU Operação Logística
            boolean isLogisticStop = (endNodeId != null && logisticStopNodes.contains(endNodeId));
            boolean isStopping = isLastSegment || isLogisticStop;

            // C. Calcular Física
            PhysicsTravelTimeDTO result = physicsService.calculateTravelTime(
                    seg, effectiveLeader, currentWeightT, totalPowerKw, totalLengthM, isStarting, isStopping
            );

            results.add(new SegmentSimulationResultDTO(
                    seg.getSeqNo(),
                    result.lengthM(),
                    (int) seg.getSpeedLimit(),
                    (int) effectiveLeader.getMaxSpeed(),
                    (int) effectiveLeader.getOperationalSpeedKmH(),
                    result.targetSpeedKmH(),
                    result.travelTimeSeconds(),
                    seg.isElectrified()
            ));

            LocalDateTime arrival = currTime.plusSeconds((long) result.travelTimeSeconds());

            // D. Tempo de Paragem (Dwell)
            // Load/unload instantâneo. O dwell é sempre 0.
            long dwellTime = 0;
            if (isStopping && !isLastSegment) {
                dwellTime = 0; // Tempo para carga/descarga
            }

            timeline.add(new SimulationTimelineStepDTO(
                    seg.getSeqNo(),
                    seg.getLineId(),
                    arrival,
                    currTime,
                    isStopping,
                    dwellTime,
                    Duration.ZERO,
                    Duration.ZERO,
                    null
            ));

            currTime = arrival.plusMinutes(dwellTime);
        }

        return new SimulatedTripDTO(schedule, results, timeline);
    }

    // --- MÉTODOS AUXILIARES ---

    private Integer determineEndNodeOfSegment(LineSegment seg) {
        try {
            RailLine rl = getRailLineOrThrow(seg.getLineId());
            // Direção A->B: O fim da linha é o nó B. Só chegamos lá no último segmento da lista A2B.
            List<LineSegment> a2b = rl.getSegmentsA2B();
            if (a2b != null && !a2b.isEmpty() && a2b.get(a2b.size()-1).getSeqNo() == seg.getSeqNo()) {
                return rl.getVDest().getNodeId();
            }
            // Direção B->A: O fim da linha é o nó A. Só chegamos lá no último segmento da lista B2A.
            List<LineSegment> b2a = rl.getSegmentsB2A();
            if (b2a != null && !b2a.isEmpty() && b2a.get(b2a.size()-1).getSeqNo() == seg.getSeqNo()) {
                return rl.getVOrig().getNodeId();
            }
        } catch (Exception e) { /* ignorar */ }
        return null;
    }

    private Integer detectStartNodeOfLine(RailLine railLine, LineSegment currentSegment) {
        // Se estamos no primeiro segmento da sequência, estamos no nó de origem da linha
        List<LineSegment> segsA2B = railLine.getSegmentsA2B();
        if (segsA2B != null && !segsA2B.isEmpty()) {
            if (segsA2B.get(0).getSeqNo() == currentSegment.getSeqNo()) return railLine.getVOrig().getNodeId();
        }
        List<LineSegment> segsB2A = railLine.getSegmentsB2A();
        if (segsB2A != null && !segsB2A.isEmpty()) {
            if (segsB2A.get(0).getSeqNo() == currentSegment.getSeqNo()) return railLine.getVDest().getNodeId();
        }
        return null;
    }

    private RailLine getRailLineOrThrow(int lineId) {
        graphs.Graph<LineNode, graphs.EdgeWeights> graph = railwayRepo.getMapGraph();
        if (graph == null) throw new IllegalStateException("Graph not initialized.");
        for (graphs.Edge<LineNode, graphs.EdgeWeights> edge : graph.edges()) {
            if (edge instanceof RailLine && ((RailLine) edge).getRailLineId() == lineId) return (RailLine) edge;
        }
        throw new IllegalArgumentException("RailLine " + lineId + " not found.");
    }

    private Map<Integer, Double> buildWeightChangeMap(Schedule schedule) {
        Map<Integer, Double> map = new HashMap<>();
        if (schedule.getFreightWagons() == null) return map;

        Map<Integer, Freight> allFreights = railwayRepo.getCompleteFreightMap();
        for (FreightWagon fw : schedule.getFreightWagons()) {
            Freight f = allFreights.get(fw.getFreightId());
            if (f != null) {
                if (f.getLineNodeA() != null) map.merge(f.getLineNodeA().getNodeId(), f.getWeight(), Double::sum);
                if (f.getLineNodeB() != null) map.merge(f.getLineNodeB().getNodeId(), -f.getWeight(), Double::sum);
            }
        }
        return map;
    }

    private double calculateBaseTrainWeight(Schedule schedule) {
        double weight = 0.0;
        for (Locomotive loco : schedule.getLocomotives()) weight += loco.getTotalWeightT();
        if (schedule.getFreightWagons() != null) {
            for (FreightWagon fw : schedule.getFreightWagons()) weight += fw.getWeightT();
        }
        return weight;
    }

    private double calculateTotalPower(Set<Locomotive> locomotives) {
        return locomotives.stream().mapToDouble(Locomotive::getPowerKw).sum();
    }

    private double calculateTotalLength(Schedule schedule) {
        double locosLen = schedule.getLocomotives().stream().mapToDouble(Locomotive::getLengthM).sum();
        double wagonsLen = (schedule.getFreightWagons() != null) ? schedule.getFreightWagons().size() * 15.0 : 0.0;
        return locosLen + wagonsLen;
    }

    private Locomotive determineEffectiveLeader(Set<Locomotive> locomotives) {
        return locomotives.stream()
                .min(Comparator.comparingDouble(l -> Math.min(l.getMaxSpeed(), l.getOperationalSpeedKmH())))
                .orElseThrow(() -> new IllegalStateException("No locomotives assigned."));
    }
}