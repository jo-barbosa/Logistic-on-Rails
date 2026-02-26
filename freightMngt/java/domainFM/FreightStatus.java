package domainFM;

/**
 * Represents the lifecycle status of a {@code Freight} during route planning.
 * <p>
 * A freight progresses through the following states:
 * <ul>
 *   <li>{@link #TOPICKUP}: Freight must be collected at its origin node.</li>
 *   <li>{@link #TODELIEVER}: Freight has been picked up and must be delivered at its destination node.</li>
 *   <li>{@link #NOTAVAILABLE}: Freight is completed/unavailable for further selection (final state).</li>
 * </ul>
 * </p>
 */
public enum FreightStatus {
    /** Freight is waiting to be picked up at its origin node. */
    TOPICKUP,

    /** Freight has been picked up and is waiting to be delivered to its destination node. */
    TODELIEVER,

    /** Freight is no longer available for selection (already delivered or otherwise completed). */
    NOTAVAILABLE;

    /**
     * Advances this status to the next stage of the freight lifecycle.
     * <p>
     * Transition rules:
     * <ul>
     *   <li>{@code TOPICKUP} → {@code TODELIEVER}</li>
     *   <li>{@code TODELIEVER} → {@code NOTAVAILABLE}</li>
     *   <li>{@code NOTAVAILABLE} → {@code NOTAVAILABLE} (final; no further transitions)</li>
     * </ul>
     * </p>
     *
     * @return the next {@link FreightStatus} in the lifecycle
     */
    public FreightStatus next() {
        return switch (this) {
            case TOPICKUP   -> TODELIEVER;
            case TODELIEVER -> NOTAVAILABLE;
            case NOTAVAILABLE -> NOTAVAILABLE; // final
        };
    }

    /**
     * Indicates whether this status is final (no further transitions are possible).
     *
     * @return {@code true} if this status is {@link #NOTAVAILABLE}, otherwise {@code false}
     */
    public boolean isFinal() {
        return this == NOTAVAILABLE;
    }
}
