package dtoFM;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Immutable Data Transfer Object used in USLP10 to represent the aggregated results
 * of multi-train dispatch and traffic conflict resolution.
 * <p>
 * This DTO provides a read-only snapshot of simulated trips and their associated delays,
 * intended for consumption by UI and reporting components.
 */
public class GlobalTrafficReportDTO {

    /** Immutable list of simulated trips, one per train */
    private final List<SimulatedTripDTO> simulatedTrips;

    /** Map of train IDs to their accumulated delays */
    private final Map<Integer, Duration> delayPerTrain;

    /**
     * Constructs an immutable GlobalTrafficReportDTO aggregating simulation results
     * after scheduling and conflict resolution.
     *
     * @param simulatedTrips list of simulated trips per train
     * @param delayPerTrain map of train IDs to their accumulated delays
     */
    public GlobalTrafficReportDTO(
            List<SimulatedTripDTO> simulatedTrips,
            Map<Integer, Duration> delayPerTrain
    ) {
        this.simulatedTrips = simulatedTrips;
        this.delayPerTrain = delayPerTrain;
    }

    /**
     * Provides an unmodifiable view of the simulated trips.
     *
     * @return immutable list of simulated trips
     */
    public List<SimulatedTripDTO> getSimulatedTrips() {
        return Collections.unmodifiableList(simulatedTrips);
    }

    /**
     * Provides an unmodifiable view of the accumulated delays per train.
     *
     * @return immutable map of train IDs to delays
     */
    public Map<Integer, Duration> getDelayPerTrain() {
        return Collections.unmodifiableMap(delayPerTrain);
    }

    /**
     * Retrieves the total accumulated delay for a given train.
     *
     * @param trainId identifier of the train
     * @return accumulated delay duration; zero if no delay recorded for the train
     */
    public Duration getDelayForTrain(int trainId) {
        return delayPerTrain.getOrDefault(trainId, Duration.ZERO);
    }
}
