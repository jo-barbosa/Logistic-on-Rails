package dtoFM;

import domainFM.FreightWagon;

import java.time.LocalDate;

/**
 * Data Transfer Object (DTO) for exposing {@link FreightWagon} data to UI/API layers.
 *
 * <p>This DTO is a read-only snapshot of a domain {@code FreightWagon} at the time the DTO
 * is created. It is typically used to present wagon allocation/availability information
 * (e.g., for a given freight) without exposing domain behavior.</p>
 *
 * <p>Fields include identity (freightWagonId, freightId, wagonId), optional activity window
 * (startDate/endDate), and technical constraints (length, weight, max speed, wagon type).</p>
 */
public class FreightWagonDTO {
    /** Unique identifier of the freight-wagon association/record. */
    private final int freightWagonId;

    /** Freight identifier this wagon is associated with. */
    private final int freightId;

    /** Wagon identifier (physical wagon entity). */
    private final int wagonId;

    /**
     * Start date of the wagon assignment/validity window.
     * May be {@code null} depending on how the domain model uses dates.
     */
    private final LocalDate startDate;

    /**
     * End date of the wagon assignment/validity window.
     * May be {@code null} when the wagon is currently active/in transit.
     */
    private final LocalDate endDate;

    /** Wagon length in meters. */
    private final double lengthM;

    /** Wagon weight in tons. */
    private final double weightT;

    /** Maximum allowed/technical speed for this wagon (units as defined in domain). */
    private final double maxSpeed;

    /** Wagon type/category label (e.g., "Flat", "Box", "Tanker"). */
    private final String wagonType;

    /**
     * Creates a new DTO from a domain {@link FreightWagon} instance.
     *
     * @param fw the domain freight wagon to map into this DTO
     * @throws NullPointerException if {@code fw} is {@code null}
     */
    public FreightWagonDTO(FreightWagon fw) {
        this.freightWagonId = fw.getFreightWagonId();
        this.freightId = fw.getFreightId();
        this.wagonId = fw.getWagonId();
        this.startDate = fw.getStartDate();
        this.endDate = fw.getEndDate();
        this.lengthM = fw.getLengthM();
        this.weightT = fw.getWeightT();
        this.maxSpeed = fw.getMaxSpeed();
        this.wagonType = fw.getWagonType();
    }

    /** @return the freight-wagon record id */
    public int getFreightWagonId() {
        return freightWagonId;
    }

    /** @return the freight id */
    public int getFreightId() {
        return freightId;
    }

    /** @return the wagon id */
    public int getWagonId() {
        return wagonId;
    }

    /** @return start date of the assignment/validity window (may be {@code null}) */
    public LocalDate getStartDate() {
        return startDate;
    }

    /** @return end date of the assignment/validity window (may be {@code null}) */
    public LocalDate getEndDate() {
        return endDate;
    }

    /** @return wagon length (m) */
    public double getLengthM() {
        return lengthM;
    }

    /** @return wagon weight (tons) */
    public double getWeightT() {
        return weightT;
    }

    /** @return maximum speed */
    public double getMaxSpeed() {
        return maxSpeed;
    }

    /** @return wagon type/category */
    public String getWagonType() {
        return wagonType;
    }

    /**
     * @return a compact string representation for logging/debugging
     */
    @Override
    public String toString() {
        return "FreightWagon [" + freightWagonId + "] - Freight [" + freightId + "]";
    }
}
