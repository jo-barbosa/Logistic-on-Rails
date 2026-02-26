package dto;

/**
 * A simple DTO (Data Transfer Object) for the UI to display.
 *
 * This object holds the "flat" data for a single row in the
 * UI's result list. It is created by the RadiusSearchService.
 */
public class StationDistDTO {

    private final String name;
    private final double distanceKm;
    private final String country;
    private final boolean isCity;

    /**
     * Creates a new DTO for UI display.
     *
     * @param name       The station's name.
     * @param distanceKm The calculated distance (ready to print).
     * @param country    The station's country.
     * @param isCity     The station's type flag.
     */
    public StationDistDTO(String name, double distanceKm, String country, boolean isCity) {
        this.name = name;
        this.distanceKm = distanceKm;
        this.country = country;
        this.isCity = isCity;
    }

    // --- Getters for the UI to use ---

    public String getName() {
        return name;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public String getCountry() {
        return country;
    }

    public boolean isCity() {
        return isCity;
    }

    @Override
    public String toString() {
        return String.format("%s (%.2f km, %s, isCity=%b)", name, distanceKm, country, isCity);
    }

}