package controllerFM;

import dtoFM.ScheduledTripDTO;
import serviceFM.SchedulerServiceOld;

import java.util.List;

/**
 * Controller for handling user interactions and orchestrating scheduling logic for USLP07.
 */
public class SchedulerController {
    private final SchedulerServiceOld schedulerServiceOld;
    private List<ScheduledTripDTO> scheduledTrips;

    public SchedulerController(SchedulerServiceOld schedulerServiceOld) {
        this.schedulerServiceOld = schedulerServiceOld;
    }

    /**
     * Loads all scheduled trips from the service.
     */
    public void loadScheduledTrips() {
        this.scheduledTrips = schedulerServiceOld.scheduleAll();
    }

    /**
     * Returns a list of summary strings for all scheduled trips.
     */
    public List<String> getTripSummaries() {
        return scheduledTrips.stream()
                .map(trip -> String.format("Train %s | Departure: %s | Route: %d",
                        trip.scheduleOld().trainId(),
                        trip.scheduleOld().departureTime(),
                        trip.scheduleOld().routeId()))
                .toList();
    }

    /**
     * Returns the ScheduledTrip for the given index.
     */
    public ScheduledTripDTO getTripByIndex(int idx) {
        if (idx < 0 || idx >= scheduledTrips.size()) throw new IndexOutOfBoundsException();
        return scheduledTrips.get(idx);
    }
}
