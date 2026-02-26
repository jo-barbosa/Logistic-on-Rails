package serviceFM;

import domainFM.LineSegment;
import domainFM.Locomotive;
import dtoFM.PhysicsTravelTimeDTO;

/**
 * Service responsible for calculating physics-based travel calculations.
 *
 * <p>This service applies the logic defined in 'TravelTimePhysicsModel.md' to determine
 * the effective speed and travel time of a vehicle traversing a line segment.</p>
 *
 * <p>Key features:</p>
 * <ul>
 * <li><b>Infrastructure Check:</b> Validates linear density (kg/m) against segment limits.</li>
 * <li><b>Physics Dynamics:</b> Applies penalty factors based on Power-to-Weight ratio.</li>
 * <li><b>Kinematics:</b> Uses geometric integration (Velocity-Time Graph) for acceleration/braking phases.</li>
 * </ul>
 */
public class PhysicsService {

    /**
     * Standard base acceleration rate in m/s^2.
     * Represents a conservative average for freight operations.
     */
    private static final double BASE_ACCELERATION = 0.5;

    /**
     * Calculates the estimated time to traverse a specific line segment.
     *
     * @param segment      The physical track segment (contains length, limits, max weight).
     * @param leaderLoco   The leading locomotive (determines max design speed).
     * @param totalWeightT Total weight of the consist in tons (Locos + Wagons + Payload).
     * @param totalPowerKw Total power output of the consist in kW.
     * @param totalLengthM Total length of the consist in meters.
     * @param isStarting   True if the movement starts from velocity 0 at the beginning of this segment.
     * @param isStopping   True if the movement must come to a stop (velocity 0) at the end of this segment.
     * @return A DTO containing the applied speed, total time, and physical details.
     * @throws IllegalStateException if the consist exceeds the segment's structural weight limit.
     */
    public PhysicsTravelTimeDTO calculateTravelTime(
            LineSegment segment,
            Locomotive leaderLoco,
            double totalWeightT,
            double totalPowerKw,
            double totalLengthM,
            boolean isStarting,
            boolean isStopping
    ) {
        // --- STEP 0: INFRASTRUCTURE SAFETY CHECK ---

        // Calculate Linear Density (kg/m). Formula: (Weight_Tons * 1000) / Length_Meters
        double linearDensityKgM = (totalLengthM > 0) ? (totalWeightT * 1000.0) / totalLengthM : 0.0;

        // Check against segment structural limit (if limit is defined > 0)
        if (segment.getMaxWeight() > 0 && linearDensityKgM > segment.getMaxWeight()) {
            throw new IllegalStateException(String.format(
                    "Infrastructure Overload on Segment %d (Line %d): Limit %.2f kg/m, Train %.2f kg/m.",
                    segment.getSeqNo(), segment.getLineId(), segment.getMaxWeight(), linearDensityKgM
            ));
        }

        // --- STEP 1: PHYSICS DYNAMICS (Power-to-Weight) ---

        // Calculate Power-to-Weight Ratio (kW/ton)
        double powerWeightRatio = (totalWeightT > 0) ? (totalPowerKw / totalWeightT) : 100.0;

        // Determine Physics Penalty Factor (alpha)
        // < 1.5 kW/t: Critical (30%) | 1.5 - 5.0 kW/t: Interpolated | > 5.0 kW/t: Agile (100%)
        double physicsFactor = 1.0;
        if (powerWeightRatio < 1.5) {
            physicsFactor = 0.3;
        } else if (powerWeightRatio < 5.0) {
            physicsFactor = 0.6 + ((powerWeightRatio - 1.5) * 0.12);
        }

        // --- STEP 2: TARGET VELOCITY DETERMINATION ---

        double segLimitKmH = segment.getSpeedLimit();

        // Capacity is the lower value between MaxSpeed and OperationalSpeed
        double locoMaxKmH = Math.min(leaderLoco.getMaxSpeed(), leaderLoco.getOperationalSpeedKmH());

        // Physical max speed limited by power/weight
        double physicalMaxKmH = segLimitKmH * physicsFactor;

        // Effective target speed is the minimum of constraints
        double targetKmH = Math.min(locoMaxKmH, Math.min(segLimitKmH, physicalMaxKmH));

        // Safety clamp: Ensure minimum convergence speed (5 km/h)
        if (targetKmH < 5.0) targetKmH = 5.0;

        // Convert to m/s
        double targetMS = targetKmH / 3.6;

        // --- STEP 3: KINEMATICS (Acceleration Profile) ---

        // Effective acceleration scaled by physics factor
        double effectiveAccel = BASE_ACCELERATION * physicsFactor;

        double distTotal = segment.getLength();

        // Distance required to ramp (0 -> V or V -> 0). Formula: d = v^2 / 2a
        double distForRamp = (targetMS * targetMS) / (2 * effectiveAccel);

        double distAccel = isStarting ? distForRamp : 0.0;
        double distBrake = isStopping ? distForRamp : 0.0;
        double distRequired = distAccel + distBrake;

        double finalTimeSec;

        // --- STEP 4: GEOMETRIC TIME CALCULATION ---

        if (distTotal >= distRequired) {
            // SCENARIO A: TRAPEZOIDAL PROFILE (Long Segment)
            double timeAccel = isStarting ? (targetMS / effectiveAccel) : 0.0;
            double timeBrake = isStopping ? (targetMS / effectiveAccel) : 0.0;

            double distCruise = distTotal - distRequired;
            double timeCruise = distCruise / targetMS;

            finalTimeSec = timeAccel + timeCruise + timeBrake;

        } else {
            // SCENARIO B: TRIANGULAR PROFILE (Short Segment)
            // Peak velocity achieved: V_peak = sqrt(a * d)
            double peakVelocityMS = Math.sqrt(effectiveAccel * distTotal);

            // Total time = 2 * (V_peak / a)
            finalTimeSec = 2 * (peakVelocityMS / effectiveAccel);

            // Update reported speed to real peak reached
            targetKmH = peakVelocityMS * 3.6;
        }

        return new PhysicsTravelTimeDTO(
                segment.getLineId(),
                segment.getSeqNo(),
                segment.getLength(),
                totalWeightT,
                powerWeightRatio,
                linearDensityKgM,
                physicsFactor,
                targetKmH,
                finalTimeSec,
                isStarting,
                isStopping
        );
    }
}