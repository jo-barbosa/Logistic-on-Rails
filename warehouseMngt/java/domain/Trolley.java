package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a single trolley used for a picking run within a {@link PickingPlan}.
 *
 * <p>A trolley has a defined weight capacity and holds a list of {@link PickFragment} items
 * that have been assigned to it by the {@code PackingService}. It is responsible for
 * tracking its current weight and calculating its own utilization.</p>
 */
public class Trolley {

    /**
     * A static counter to ensure each trolley instance gets a unique ID for identification purposes.
     */
    private static final AtomicInteger idCounter = new AtomicInteger(0);

    private final int id;
    private final double capacity;
    private double currentWeight;
    private final List<PickFragment> fragments;

    /**
     * Constructs a new Trolley with a specified maximum weight capacity.
     * Each trolley is assigned a unique, sequential ID upon creation.
     *
     * @param capacity The maximum weight (in Kg) that this trolley can carry. Must be a positive value.
     * @throws IllegalArgumentException if the capacity is not positive.
     */
    public Trolley(double capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Trolley capacity must be a positive value.");
        }
        this.id = idCounter.incrementAndGet();
        this.capacity = capacity;
        this.currentWeight = 0.0;
        this.fragments = new ArrayList<>();
    }

    /**
     * Adds a pick fragment to this trolley and updates the current weight.
     *
     * @param fragment The {@link PickFragment} to add. Must not be null.
     * @throws NullPointerException if the fragment is null.
     * @throws IllegalStateException if adding the fragment would exceed the trolley's capacity.
     */
    public void addFragment(PickFragment fragment) {
        Objects.requireNonNull(fragment, "PickFragment cannot be null.");
        if (!canFit(fragment)) {
            throw new IllegalStateException(String.format(
                    "Cannot add fragment with weight %.2f to Trolley #%d. It would exceed capacity.",
                    fragment.getCalculatedWeight(), this.id));
        }
        this.fragments.add(fragment);
        this.currentWeight += fragment.getCalculatedWeight();
    }

    public boolean canFitAtLeastOne(PickFragment fragment) {
        if (fragment.getQty() <= 0) {
            return false;
        }
        double unitWeight = fragment.getCalculatedWeight() / fragment.getQty();
        return (getCapacity() - getCurrentWeight()) >= unitWeight;
    }

    /**
     * Checks if a given fragment can be added to this trolley without exceeding its capacity.
     *
     * @param fragment The {@link PickFragment} to check.
     * @return {@code true} if the fragment's weight can be accommodated, {@code false} otherwise.
     */
    public boolean canFit(PickFragment fragment) {
        if (fragment == null) {
            return false;
        }
        return (this.currentWeight + fragment.getCalculatedWeight()) <= this.capacity;
    }

    /**
     * Calculates the utilization of the trolley as a ratio of current weight to total capacity.
     * (As required by AC5).
     *
     * @return The utilization ratio (e.g., 0.85 for 85% full). Returns 0 if capacity is zero.
     */
    public double getUtilization() {
        if (this.capacity == 0) {
            return 0.0;
        }
        return this.currentWeight / this.capacity;
    }

    /**
     * Returns the unique identifier of this trolley.
     *
     * @return The trolley's ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the maximum weight capacity of this trolley.
     *
     * @return The capacity in Kg.
     */
    public double getCapacity() {
        return capacity;
    }

    /**
     * Returns the current total weight of all fragments in the trolley.
     *
     * @return The current weight in kg.
     */
    public double getCurrentWeight() {
        return currentWeight;
    }

    /**
     * Returns an unmodifiable view of the list of pick fragments in this trolley.
     * This protects the internal state of the trolley from external modifications.
     *
     * @return An unmodifiable {@code List<PickFragment>}.
     */
    public List<PickFragment> getFragments() {
        return Collections.unmodifiableList(fragments);
    }

    /**
     * Provides a simple string representation of the Trolley, useful for debugging.
     *
     * @return A string summarizing the trolley's state.
     */
    @Override
    public String toString() {
        return String.format("Trolley #%d [Weight: %.2f/%.2f kg, Fragments: %d]",
                id,
                currentWeight,
                capacity,
                fragments.size());
    }
}
