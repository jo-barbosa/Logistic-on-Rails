package domainFM;


/**
 * Domain entity representing a locomotive and its relevant technical/operational characteristics.
 *
 * <p>This class is used by the planner/scheduler domain to reason about:</p>
 * <ul>
 *   <li>Locomotive identification ({@code locomotiveId}, {@code name})</li>
 *   <li>Physical constraints (dimensions, weight)</li>
 *   <li>Performance constraints (power, max speed, operational speed, traction)</li>
 *   <li>UI/selection state via {@code selected}</li>
 * </ul>
 *
 * <p><b>Identity semantics:</b> A {@code Locomotive} is considered the same as another if they share
 * the same {@code locomotiveId} (see {@link #equals(Object)} and {@link #hashCode()}).</p>
 */
public class Locomotive {

    /** Unique identifier of the locomotive. */
    private final int locomotiveId;

    /** Human-readable locomotive name/label. */
    private final String name;

    /** Total locomotive weight in tons. */
    private final double totalWeightT;

    /** Locomotive power rating in kW. */
    private final double powerKw;

    /** Maximum speed (commonly km/h). */
    private final double maxSpeed;

    /** Locomotive length in meters. */
    private final double lengthM;

    /** Locomotive width in meters. */
    private final double widthM;

    /** Locomotive height in meters. */
    private final double heightM;

    /** Typical operational speed in km/h used by planning/scheduling. */
    private final double operationalSpeedKmH;

    /** Tractive effort / traction in kN. */
    private final double tractionKN;

    /**
     * UI/selection flag (e.g., when a planner selects locomotives for a planned route).
     * Not part of the locomotive's identity.
     */
    private boolean selected = false;

    /**
     * Builds a new locomotive instance.
     *
     * @param locomotiveId unique identifier
     * @param name locomotive name/label
     * @param totalWeightT total weight in tons
     * @param powerKw power in kW
     * @param maxSpeed maximum speed (commonly km/h)
     * @param lengthM length in meters
     * @param widthM width in meters
     * @param heightM height in meters
     * @param operationalSpeedKmH operational speed in km/h
     * @param tractionKN tractive effort in kN
     */
    public Locomotive(int locomotiveId, String name, double totalWeightT, double powerKw,
                      double maxSpeed, double lengthM, double widthM, double heightM, double operationalSpeedKmH,
                      double tractionKN) {
        this.locomotiveId = locomotiveId;
        this.name = name;
        this.totalWeightT = totalWeightT;
        this.powerKw = powerKw;
        this.maxSpeed = maxSpeed;
        this.lengthM = lengthM;
        this.widthM = widthM;
        this.heightM = heightM;
        this.operationalSpeedKmH = operationalSpeedKmH;
        this.tractionKN = tractionKN;
    }

    /** @return the unique locomotive id */
    public int getLocomotiveId() {
        return locomotiveId;
    }

    /** @return locomotive name/label */
    public String getName() {
        return name;
    }

    /** @return total locomotive weight in tons */
    public double getTotalWeightT() {
        return totalWeightT;
    }

    /** @return power in kW */
    public double getPowerKw() {
        return powerKw;
    }

    /** @return maximum speed (commonly km/h) */
    public double getMaxSpeed() {
        return maxSpeed;
    }

    /** @return length in meters */
    public double getLengthM() {
        return lengthM;
    }

    /** @return width in meters */
    public double getWidthM() {
        return widthM;
    }

    /** @return height in meters */
    public double getHeightM() {
        return heightM;
    }

    /** @return operational speed in km/h */
    public double getOperationalSpeedKmH() {
        return operationalSpeedKmH;
    }

    /** @return traction in kN */
    public double getTractionKN() {
        return tractionKN;
    }

    /**
     * Convenience alias for the locomotive's weight.
     *
     * @return total locomotive weight in tons
     */
    public double getWeightT() {
        return totalWeightT;
    }

    /**
     * Human-readable short description.
     *
     * @return a string containing the locomotive id and name
     */
    @Override
    public String toString() {
        return "Locomotive [locomotiveId=" + locomotiveId + ", name=" + name + "]";
    }

    /**
     * Hash code based on the locomotive identity.
     *
     * @return hash code
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + locomotiveId;
        return result;
    }

    /**
     * Equality based on locomotive identity ({@code locomotiveId}).
     *
     * @param obj object to compare
     * @return true if {@code obj} is a {@code Locomotive} with the same {@code locomotiveId}
     */
    @Override
    public boolean equals(Object obj) {
        if (obj != null && obj instanceof Locomotive) {
            Locomotive other = (Locomotive) obj;
            return locomotiveId == other.locomotiveId;
        }
        return false;
    }

    /**
     * Marks the locomotive as selected in the current UI/workflow context.
     * (This does not persist anything to the database.)
     */
    public void selectLocomotive() {
        selected = true;
    }

    /**
     * @return true if this locomotive is currently marked as selected
     */
    public boolean isSelected() {
        return selected;
    }
}
