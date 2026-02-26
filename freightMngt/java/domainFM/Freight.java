package domainFM;

import java.time.LocalDate;

/**
 * Domain entity representing a freight request/assignment between two line nodes.
 *
 * <p>A {@code Freight} defines:</p>
 * <ul>
 *   <li>Its identity via {@link #freightId}</li>
 *   <li>Pickup node ({@link #lineNodeA}) and drop-off node ({@link #lineNodeB})</li>
 *   <li>Validity/availability window ({@link #startDate} to {@link #endDate})</li>
 *   <li>Total freight weight (typically in tons) used for planning constraints</li>
 *   <li>A transient planning flag ({@link #assignedToRoute}) indicating if it was assigned
 *       to a planned route in the current application workflow</li>
 * </ul>
 *
 * <p><b>Note:</b> {@code assignedToRoute} is a runtime/application flag and does not imply that
 * the freight is persisted as scheduled/transported in the database.</p>
 */
public class Freight {
    /** Unique identifier of the freight. */
    private final int freightId;

    /** Pickup node (origin). */
    private LineNode lineNodeA;

    /** Drop-off node (destination). */
    private LineNode lineNodeB;

    /** Earliest date at which the freight can be picked up. */
    private LocalDate startDate;

    /** Latest date by which the freight should be delivered (or end of availability window). */
    private LocalDate endDate;

    /** Total freight weight (commonly in tons). */
    private double weight;

    /**
     * Application-level flag indicating whether this freight has been assigned to a planned route
     * in the current session/workflow.
     */
    private boolean assignedToRoute = false;

    /**
     * Creates a new freight instance.
     *
     * @param freightId unique identifier
     * @param lineNodeA pickup node (origin)
     * @param lineNodeB drop-off node (destination)
     * @param startDate start date of the freight availability window
     * @param endDate end date of the freight availability window
     * @param weight total freight weight (commonly in tons)
     */
    public Freight(int freightId, LineNode lineNodeA, LineNode lineNodeB, LocalDate startDate, LocalDate endDate, double weight) {
        this.freightId = freightId;
        this.lineNodeA = lineNodeA;
        this.lineNodeB = lineNodeB;
        this.startDate = startDate;
        this.endDate = endDate;
        this.weight = weight;
    }

    /** @return the unique freight id */
    public int getFreightId() {
        return freightId;
    }

    /** @return pickup node (origin) */
    public LineNode getLineNodeA() {
        return lineNodeA;
    }

    /** @return drop-off node (destination) */
    public LineNode getLineNodeB() {
        return lineNodeB;
    }

    /** @return freight availability start date */
    public LocalDate getStartDate() {
        return startDate;
    }

    /** @return freight availability end date */
    public LocalDate getEndDate() {
        return endDate;
    }

    /**
     * Marks the freight as assigned to a planned route in the current workflow.
     * This does not persist any association to the database.
     */
    public void assignToRoute() {
        assignedToRoute = true;
    }

    /**
     * @return true if this freight is marked as assigned to a route in the current workflow
     */
    public boolean isAssignedToRoute() {
        return assignedToRoute;
    }

    /** @return total freight weight (commonly in tons) */
    public double getWeight() {
        return weight;
    }

    /**
     * Human-readable representation including id, origin/destination names, and weight.
     *
     * @return formatted string for logging/debugging
     */
    @Override
    public String toString() {
        return "Freight [freightId=" + freightId +
                " Pick up at " + lineNodeA.getName() +
                " Drop at " + lineNodeB.getName() +
                " Weight " + weight + "]";
    }
}
