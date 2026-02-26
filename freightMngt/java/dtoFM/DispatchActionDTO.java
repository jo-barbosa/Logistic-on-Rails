package dtoFM;

/**
 * Represents a freight action (Load/Unload) specific to the Dispatch Simulation context (USLP10).
 * <p>
 * </p>
 */
public record DispatchActionDTO(
        String stationName,
        int freightId,
        DispatchActionType action
) {
    /**
     * Enumeration of supported actions within the dispatch simulation.
     */
    public enum DispatchActionType {
        LOAD,
        UNLOAD,
        IGNORE // For PASS_THROUGH or unknown actions
    }
}