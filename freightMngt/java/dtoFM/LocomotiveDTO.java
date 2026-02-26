package dtoFM;

import domainFM.Locomotive;

/**
 * Data Transfer Object (DTO) for exposing {@link Locomotive} data to UI/API layers.
 *
 * <p>This DTO is a read-only snapshot of a domain {@code Locomotive} at the time the DTO
 * is created. It contains the main technical/operational characteristics typically needed
 * for presentation and selection logic (id, name, dimensions, speed, power, traction, etc.).</p>
 *
 * <p>Note: this DTO intentionally does not carry domain behavior (e.g., selection state),
 * only data.</p>
 */
public class LocomotiveDTO {
    /** Unique identifier of the locomotive. */
    private final int locomotiveId;

    /** Human-readable locomotive name/designation. */
    private final String name;

    /** Total weight of the locomotive in tons. */
    private final double totalWeightT;

    /** Power output in kilowatts. */
    private final double powerKw;

    /** Maximum speed capability (units as stored in the domain model). */
    private final double maxSpeed;

    /** Locomotive length in meters. */
    private final double lengthM;

    /** Locomotive width in meters. */
    private final double widthM;

    /** Locomotive height in meters. */
    private final double heightM;

    /** Operational speed in km/h (e.g., recommended/nominal operating speed). */
    private final double operationalSpeedKmH;

    /** Traction force in kiloNewtons. */
    private final double tractionKN;

    /**
     * Creates a new DTO from a domain {@link Locomotive} instance.
     *
     * @param loco the domain locomotive to map into this DTO
     * @throws NullPointerException if {@code loco} is {@code null}
     */
    public LocomotiveDTO(Locomotive loco) {
        this.locomotiveId = loco.getLocomotiveId();
        this.name = loco.getName();
        this.totalWeightT = loco.getTotalWeightT();
        this.powerKw = loco.getPowerKw();
        this.maxSpeed = loco.getMaxSpeed();
        this.lengthM = loco.getLengthM();
        this.widthM = loco.getWidthM();
        this.heightM = loco.getHeightM();
        this.operationalSpeedKmH = loco.getOperationalSpeedKmH();
        this.tractionKN = loco.getTractionKN();
    }

    /** @return the locomotive id */
    public int getLocomotiveId() {
        return locomotiveId;
    }

    /** @return the locomotive name/designation */
    public String getName() {
        return name;
    }

    /** @return total weight (tons) */
    public double getTotalWeightT() {
        return totalWeightT;
    }

    /** @return power output (kW) */
    public double getPowerKw() {
        return powerKw;
    }

    /** @return maximum speed */
    public double getMaxSpeed() {
        return maxSpeed;
    }

    /** @return length (m) */
    public double getLengthM() {
        return lengthM;
    }

    /** @return width (m) */
    public double getWidthM() {
        return widthM;
    }

    /** @return height (m) */
    public double getHeightM() {
        return heightM;
    }

    /** @return operational speed (km/h) */
    public double getOperationalSpeedKmH() {
        return operationalSpeedKmH;
    }

    /** @return traction force (kN) */
    public double getTractionKN() {
        return tractionKN;
    }

    /**
     * @return a compact string representation for logging/debugging
     */
    @Override
    public String toString() {
        return "Locomotive: [" + locomotiveId + "]";
    }
}
