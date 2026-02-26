package dto;

import domain.Station;
import java.util.HashMap;
import java.util.Map;

/**
 * DTO to build and hold the density summary.
 *
 * The RadiusSearchService uses this class to count stations
 * by Country and by Type (isCity).
 */
public class DensitySummaryDTO {

    private final Map<String, Integer> countryCounts;
    private final Map<String, Integer> typeCounts;

    /**
     * Creates a new, empty summary.
     */
    public DensitySummaryDTO() {
        this.countryCounts = new HashMap<>();
        this.typeCounts = new HashMap<>();
    }

    /**
     * Updates the counts based on a single station.
     * This method is called by the Service for each station found.
     *
     * @param station The station to add to the summary.
     */
    public void addStation(Station station) {
        if (station == null) {
            return;
        }

        // Update country count
        String country = station.getCountry() != null ? station.getCountry() : "Unknown";
        countryCounts.merge(country, 1, Integer::sum);

        // Update type count
        String type = station.isCity() ? "City" : "Other";
        typeCounts.merge(type, 1, Integer::sum);
    }

    /**
     * Gets the map of counts per country.
     *
     * @return A map (e.g., "PT" -> 10, "ES" -> 5).
     */
    public Map<String, Integer> getCountryCounts() {
        return countryCounts;
    }

    /**
     * Gets the map of counts per type.
     *
     * @return A map (e.g., "City" -> 8, "Other" -> 7).
     */
    public Map<String, Integer> getTypeCounts() {
        return typeCounts;
    }

    @Override
    public String toString() {
        return "Countries: " + countryCounts + ", Types: " + typeCounts;
    }

}