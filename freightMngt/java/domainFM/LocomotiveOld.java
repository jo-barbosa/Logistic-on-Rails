package domainFM;

/**
 * Represents a locomotive with its properties.
 *
 * @param id                 Unique identifier for the locomotive
 * @param name               Name of the locomotive
 * @param modelId            Identifier for the model of the locomotive
 * @param electric          Indicates if the locomotive is electric
 * @param gaugeId           Identifier for the track gauge
 * @param operationalSpeedKmH Operational speed in kilometers per hour
 * @param maxSpeedKmH       Maximum speed in kilometers per hour (0 if not specified)
 */
public record LocomotiveOld(
        int id, String name, int modelId, boolean electric,
        int gaugeId, double operationalSpeedKmH, double maxSpeedKmH) {

    /**
     * Calculates the practical capability of the locomotive in km/h.
     * This is the minimum of the operational speed and the maximum speed (if specified).
     *
     * @return Practical capability in km/h
     */
    public double locoCapKmH() {
        // practical capability = min(operational, max)
        return Math.min(operationalSpeedKmH, maxSpeedKmH > 0 ? maxSpeedKmH : operationalSpeedKmH);
    }
}

