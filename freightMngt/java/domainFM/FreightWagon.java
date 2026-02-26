package domainFM;

import java.time.LocalDate;

/**
 * Domain entity representing the association of a {@code Wagon} to a {@code Freight}.
 *
 * <p>Key concepts:</p>
 * <ul>
 *   <li>{@code freightWagonId} uniquely identifies the FreightWagon association row.</li>
 *   <li>{@code freightId} identifies the freight to which the wagon belongs.</li>
 *   <li>{@code wagonId} identifies the physical wagon.</li>
 *   <li>{@code startDate}/{@code endDate} describe the validity interval of this association.</li>
 * </ul>
 *
 * <p>Equality/Hashing:</p>
 * <ul>
 *   <li>{@link #equals(Object)} considers two objects equal if they share the same {@code freightWagonId}.</li>
 *   <li>{@link #hashCode()} currently uses a simple additive formula. For best practice and consistency
 *       with {@code equals}, you may prefer hashing only {@code freightWagonId}.</li>
 * </ul>
 */
public class FreightWagon {

    /** Unique identifier of the FreightWagon association row. */
    private final int freightWagonId;

    /** Identifier of the freight owning this wagon association. */
    private final int freightId;

    /** Identifier of the wagon (physical wagon). */
    private final int wagonId;

    /** Start date of the wagon's association with the freight. */
    private final LocalDate startDate;

    /** End date of the wagon's association with the freight (null if still active). */
    private final LocalDate endDate;

    /** Wagon length in meters. */
    private final double lengthM;

    /** Wagon weight in tons. */
    private final double weightT;

    /** Wagon maximum speed (unit depends on DB model; commonly km/h). */
    private final double maxSpeed;

    /** Wagon type/category description. */
    private final String wagonType;

    /**
     * Constructs a FreightWagon association record.
     *
     * @param freightWagonId unique identifier of the FreightWagon association
     * @param freightId identifier of the freight
     * @param wagonId identifier of the wagon
     * @param startDate start date of association (may be null if not provided by source)
     * @param endDate end date of association (null if active/open-ended)
     * @param lengthM wagon length in meters
     * @param weightT wagon weight in tons
     * @param maxSpeed wagon maximum speed (commonly km/h)
     * @param wagonType wagon type/category
     */
    public FreightWagon(int freightWagonId, int freightId, int wagonId,
                        LocalDate startDate, LocalDate endDate,
                        double lengthM, double weightT, double maxSpeed, String wagonType) {
        this.freightWagonId = freightWagonId;
        this.freightId = freightId;
        this.wagonId = wagonId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.lengthM = lengthM;
        this.weightT = weightT;
        this.maxSpeed = maxSpeed;
        this.wagonType = wagonType;
    }

    /** @return the unique FreightWagon association id */
    public int getFreightWagonId() {
        return freightWagonId;
    }

    /** @return the owning freight id */
    public int getFreightId() {
        return freightId;
    }

    /** @return the physical wagon id */
    public int getWagonId() {
        return wagonId;
    }

    /** @return association start date */
    public LocalDate getStartDate() {
        return startDate;
    }

    /** @return association end date (null if still active) */
    public LocalDate getEndDate() {
        return endDate;
    }

    /** @return wagon length in meters */
    public double getLengthM() {
        return lengthM;
    }

    /** @return wagon weight in tons */
    public double getWeightT() {
        return weightT;
    }

    /** @return wagon maximum speed (commonly km/h) */
    public double getMaxSpeed() {
        return maxSpeed;
    }

    /** @return wagon type/category */
    public String getWagonType() {
        return wagonType;
    }

    /**
     * Hash code for use in hash-based collections.
     *
     * <p><b>Note:</b> This implementation sums multiple ids, which can increase collisions.
     * Since {@link #equals(Object)} uses only {@code freightWagonId}, a more consistent approach is:</p>
     * <pre>{@code return Integer.hashCode(freightWagonId);}</pre>
     *
     * @return hash code for this instance
     */
    @Override
    public int hashCode() {
        return freightWagonId + freightId + wagonId;
    }

    /**
     * Two FreightWagon objects are considered equal if they have the same {@code freightWagonId}.
     *
     * @param obj object to compare
     * @return true if both represent the same FreightWagon association id; false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (obj != null && obj instanceof FreightWagon) {
            FreightWagon other = (FreightWagon) obj;
            return this.freightWagonId == other.freightWagonId;
        }
        return false;
    }

    /**
     * @return a readable representation useful for debugging/logging
     */
    @Override
    public String toString() {
        return "FreightWagon: " + freightWagonId + ", FreightID: " + freightId + ", WagonID: " + wagonId
                + " WagonType: " + wagonType;
    }
}
