package domain;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;


public class Quarantine {
    private final Deque<Return> quarantineQueue;

    /**
     * Constructs a new Quarantine instance with an empty list of returns.
     */
    public Quarantine() {
        this.quarantineQueue = new ArrayDeque<>();
    }

    /**
     * Adds all returns to quarantine.
     * @param returns
     */
    public void addAllToQuarantine(List<Return> returns) {
        for (Return r : returns) {
            quarantineQueue.addLast(r);
        }
    }

    /**
     * Returns the next return to be inspected.
     * @return
     */
    public Return getNextForInspection() {
        return quarantineQueue.pollFirst();
    }

    /**
     * Checks if quarantine is empty
     */
    public boolean isEmpty() {
        return quarantineQueue.isEmpty();
    }

    /**
     * Returns the number of items in quarantine
     */
    public int size() {
        return quarantineQueue.size();
    }
}