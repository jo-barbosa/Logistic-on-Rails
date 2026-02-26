package dtoFM;

import domainFM.Freight;

/**
 * Data Transfer Object (DTO) that represents a {@link Freight} in a UI/service-friendly form.
 *
 * <p>This DTO is a simplified projection of the domain freight entity, exposing:
 * <ul>
 *   <li>{@code freightId}: unique identifier of the freight</li>
 *   <li>{@code originStation}: pickup station</li>
 *   <li>{@code destinationStation}: delivery station</li>
 *   <li>{@code weight}: total freight weight (typically in tons, depending on your domain convention)</li>
 * </ul>
 * It is useful for screens and API boundaries where you want to avoid passing full domain objects.</p>
 */
public class FreightDTO {
    /** Unique identifier of the freight. */
    private int freightId;

    /** Station where the freight should be picked up. */
    private StationDTO originStation;

    /** Station where the freight should be delivered. */
    private StationDTO destinationStation;

    /** Total freight weight (unit depends on your domain convention, e.g., tons). */
    private double weight;

    /**
     * Creates a DTO from explicit values.
     *
     * <p><b>Note:</b> the {@code description} parameter is currently unused in this implementation.
     * If you don't need it, you should remove it from the constructor signature to avoid confusion.</p>
     *
     * @param freightId unique identifier of the freight
     * @param originStation pickup station
     * @param destinationStation delivery station
     * @param weight total freight weight
     * @param description optional textual description (currently unused)
     */
    public FreightDTO(int freightId, StationDTO originStation, StationDTO destinationStation, double weight, String description) {
        this.freightId = freightId;
        this.originStation = originStation;
        this.destinationStation = destinationStation;
        this.weight = weight;
    }

    /**
     * Creates a DTO from a domain {@link Freight}.
     *
     * @param freight the domain freight to convert
     * @throws NullPointerException if {@code freight} is {@code null}
     */
    public FreightDTO(Freight freight) {
        this.freightId = freight.getFreightId();
        this.originStation = new StationDTO(freight.getLineNodeA());
        this.destinationStation = new StationDTO(freight.getLineNodeB());
        this.weight = freight.getWeight();
    }

    /**
     * @return the freight id
     */
    public int getFreightId() {
        return freightId;
    }

    /**
     * Sets the freight id.
     *
     * @param freightId the new freight id
     */
    public void setFreightId(int freightId) {
        this.freightId = freightId;
    }

    /**
     * @return the origin (pickup) station
     */
    public StationDTO getOriginStation() {
        return originStation;
    }

    /**
     * Sets the origin (pickup) station.
     *
     * @param originStation the origin station DTO
     */
    public void setOriginStation(StationDTO originStation) {
        this.originStation = originStation;
    }

    /**
     * @return the destination (delivery) station
     */
    public StationDTO getDestinationStation() {
        return destinationStation;
    }

    /**
     * Sets the destination (delivery) station.
     *
     * @param destinationStation the destination station DTO
     */
    public void setDestinationStation(StationDTO destinationStation) {
        this.destinationStation = destinationStation;
    }

    /**
     * @return the freight weight
     */
    public double getWeight() {
        return weight;
    }

    /**
     * Sets the freight weight.
     *
     * @param weight the new weight value
     */
    public void setWeight(double weight) {
        this.weight = weight;
    }
}
