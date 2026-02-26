package dtoFM;


/** View DTO for listing locomotives with gauge details. */
public record LocomotiveWithGauge(
        int id,
        String name,
        boolean electric,
        int gaugeWidthMm,
        String gaugeName,
        double operationalSpeedKmH,
        double maxSpeedKmH
) {
    /** Practical capability used by the UI for display. */
    public double locoCapKmH() {
        return Math.min(operationalSpeedKmH,
                maxSpeedKmH > 0 ? maxSpeedKmH : operationalSpeedKmH);
    }
}

