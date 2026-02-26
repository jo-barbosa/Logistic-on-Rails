package dtoFM;

/**
 * Result of a physics-based travel time calculation for USLP10.
 * <p>
 * This DTO is specific to the Dispatching logic and contains detailed physical
 * parameters used during the simulation (e.g., dynamic weight, power ratio),
 * distinct from the generic SegmentEstimateDTO.
 * </p>
 */
public record PhysicsTravelTimeDTO(
        // Segment Identity
        int lineId,
        int seqNo,
        double lengthM,

        // Physical Inputs used
        double totalWeightT,
        double powerWeightRatio, // kW/ton
        double linearDensityKgM, // kg/m

        // Calculation Results
        double physicsPenaltyFactor, // 0.3 to 1.0
        double targetSpeedKmH,       // The effective max speed achieved
        double travelTimeSeconds,    // Total time including accel/brake

        // Kinematic Flags
        boolean isStarting,
        boolean isStopping
) {}