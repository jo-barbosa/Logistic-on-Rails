package dtoFM;

/**
 * Data Transfer Object representing the physics calculation results for a specific track segment.
 * Used to display detailed simulation breakdown in the UI.
 */
public record SegmentSimulationResultDTO(
        int sequenceId,              // Segment order in the route
        double lengthMeters,         // Segment length
        double infraSpeedLimitKmH,   // Infrastructure speed limit
        double trainMaxSpeedKmH,     // Locomotive maximum speed
        double trainOperationalSpeedKmH, // Locomotive operational speed
        double achievedSpeedKmH,     // Actual speed achieved by physics
        double travelTimeSeconds,    // Time taken to travel this segment
        boolean isElectrified//,        // Whether the segment is electrified
        //double powerWeightRatio,     // kW/ton (Rácio Potência/Peso)
        //double physicsFactor         // 0.3 a 1.0 (Fator de penalização da física)
) {}