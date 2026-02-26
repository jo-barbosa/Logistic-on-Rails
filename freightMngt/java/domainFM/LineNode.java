package domainFM;

/**
 * Domain entity representing a railway line node (station/terminal/point) in the network.
 *
 * <p>A {@code LineNode} is identified by:</p>
 * <ul>
 *   <li>{@link #nodeId}: the unique database identifier</li>
 *   <li>{@link #name}: a human-readable name for display/debugging</li>
 * </ul>
 *
 * <p>This class is immutable (all fields are {@code final}).</p>
 */
public class LineNode {
    /** Unique identifier of the node. */
    private final int nodeId;

    /** Human-readable name of the node. */
    private final String name;

    /**
     * Creates a new {@code LineNode}.
     *
     * @param nodeId unique identifier of the node
     * @param name human-readable name of the node
     */
    public LineNode(int nodeId, String name) {
        this.nodeId = nodeId;
        this.name = name;
    }

    /** @return the unique node identifier */
    public int getNodeId() {
        return nodeId;
    }

    /** @return the human-readable node name */
    public String getName() {
        return name;
    }

    /**
     * Returns a human-readable representation of the node.
     *
     * @return formatted string for logging/debugging
     */
    @Override
    public String toString() {
        return "[nodeId=" + nodeId + ", name=" + name + "]";
    }

    /**
     * Equality is based on both {@code nodeId} and {@code name}.
     *
     * <p><b>Note:</b> If {@code nodeId} is globally unique in your domain,
     * you could simplify equality to only compare {@code nodeId}. Keeping
     * {@code name} in the comparison is stricter and will treat two objects
     * with the same id but different names as different.</p>
     *
     * @param obj object to compare with
     * @return true if both objects represent the same node id and name
     */
    @Override
    public boolean equals(Object obj) {
        if (obj != null && obj instanceof LineNode) {
            LineNode other = (LineNode) obj;
            return nodeId == other.nodeId && name.equals(other.name);
        }
        return false;
    }
}
