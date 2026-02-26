package dto;

import java.util.List;

public class RiskAwarePathDTO {
    private final List<String> pathStationNames;
    private final double totalCost;
    private final boolean negativeCycleDetected;
    private final String sourceId;
    private final String destId;

    public RiskAwarePathDTO(String sourceId, String destId, List<String> pathStationNames, double totalCost, boolean negativeCycleDetected) {
        this.sourceId = sourceId;
        this.destId = destId;
        this.pathStationNames = pathStationNames;
        this.totalCost = totalCost;
        this.negativeCycleDetected = negativeCycleDetected;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Risk-Aware Path Calculation ===\n");
        sb.append("Source: ").append(sourceId).append(" | Target: ").append(destId).append("\n");

        if (negativeCycleDetected) {
            sb.append("[WARNING] A Negative Cycle was detected!\n");
            sb.append("Configuration Error: The following path allows infinite cost reduction:\n");
            sb.append(String.join(" -> ", pathStationNames));
        } else if (pathStationNames.isEmpty() || totalCost == Double.MAX_VALUE) {
            sb.append("No path found (Unreachable).");
        } else {
            sb.append("Total Cost (Distance + Penalty): ").append(String.format("%.2f", totalCost)).append("\n");
            sb.append("Path: ").append(String.join(" -> ", pathStationNames));
        }
        return sb.toString();
    }
}