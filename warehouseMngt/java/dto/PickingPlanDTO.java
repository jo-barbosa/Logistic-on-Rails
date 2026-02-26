package dto;

import domain.PickingPlan;
import java.util.Objects;

/**
 * Data Transfer Object (DTO) that carries the result of a picking plan generation (USEI03)
 * from the controller layer to the presentation layer.
 *
 * <p>This DTO encapsulates the domain {@link PickingPlan} and provides a compact
 * structure suitable for use by the UI or for logging/debugging.</p>
 */
public class PickingPlanDTO {

    /**
     * The underlying domain object containing the detailed picking plan,
     * including trolleys and their contents. This field is non-null after construction.
     */
    private final PickingPlan pickingPlan;

    /**
     * Construct a DTO wrapping the given non-null {@link PickingPlan}.
     *
     * @param pickingPlan non-null picking plan domain object
     * @throws NullPointerException if {@code pickingPlan} is null
     */
    public PickingPlanDTO(PickingPlan pickingPlan) {
        Objects.requireNonNull(pickingPlan, "PickingPlan cannot be null.");
        this.pickingPlan = pickingPlan;
    }

    /**
     * Return the wrapped {@link PickingPlan} instance.
     *
     * @return the picking plan (never null)
     */
    public PickingPlan getPickingPlan() {
        return pickingPlan;
    }

    /**
     * Return a concise string useful for logging and debugging.
     * The representation includes the heuristic used and the number of trolleys in the plan.
     *
     * @return a short summary string for this DTO
     */
    @Override
    public String toString() {
        // Constructor enforces non-null pickingPlan; only guard against a null trolley list.
        if (pickingPlan.getTrolleys() == null) {
            return "PickingPlanDTO{pickingPlan or trolleys=null}";
        }
        return String.format("PickingPlanDTO{heuristic=%s, numberOfTrolleys=%d}",
                pickingPlan.getHeuristic(),
                pickingPlan.getTrolleys().size());
    }
}
