package dto;

import java.util.Objects;

/**
 * Key DTO for AVL ordering in USEI10.
 * Sort order:
 * 1. Distance ASC
 * 2. Station Name DESC
 */
public class RadiusSearchResultKeyDTO implements Comparable<RadiusSearchResultKeyDTO> {

    private final double distance;
    private final String stationName;
    private final String country;
    private final boolean isCity;

    public RadiusSearchResultKeyDTO(double distance, String stationName, String country, boolean isCity) {
        this.distance = distance;
        this.stationName = stationName;
        this.country = country;
        this.isCity = isCity;
    }

    public double getDistance() {
        return distance;
    }

    public String getStationName() {
        return stationName;
    }

    public String getCountry() {
        return country;
    }

    public boolean isCity() {
        return isCity;
    }

    @Override
    public int compareTo(RadiusSearchResultKeyDTO other) {
        int distCompare = Double.compare(this.distance, other.distance);
        if (distCompare != 0) return distCompare;
        return other.stationName.compareTo(this.stationName); // DESC by name
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RadiusSearchResultKeyDTO)) return false;
        RadiusSearchResultKeyDTO that = (RadiusSearchResultKeyDTO) o;
        return Double.compare(that.distance, distance) == 0 &&
                Objects.equals(stationName, that.stationName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(distance, stationName);
    }

    @Override
    public String toString() {
        return String.format("%s (Dist: %.2f km | Country: %s | IsCity: %b)",
                stationName, distance, country, isCity);
    }
}