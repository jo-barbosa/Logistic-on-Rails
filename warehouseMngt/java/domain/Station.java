package domain;

import trees.KDTreeNodeInterface;

import java.awt.geom.Point2D;
import java.util.Objects;

/**
 * Represents a transportation station with geographic and administrative information.
 * <p>
 * This class encapsulates details about a station including its name, location,
 * timezone, and classification (city, main station, airport). It implements
 * Comparable to allow sorting by station name by default.
 */
public class Station implements Comparable<Station>, KDTreeNodeInterface {
    private final String name;
    private final String country;
    private final String timeZone;
    private final String timeZoneGroup;
    private final double latitude;
    private final double longitude;
    private final boolean isCity;
    private final boolean isMainStation;
    private final boolean isAirport;

    /**
     * Constructs a Station with the specified parameters.
     *
     * @param name          the name of the station (cannot be null or empty)
     * @param country       the country where the station is located (cannot be null or empty)
     * @param timeZone      the timezone identifier (cannot be null or empty)
     * @param timeZoneGroup the timezone group classification (cannot be null or empty)
     * @param latitude      the latitude coordinate (-90 to 90 degrees)
     * @param longitude     the longitude coordinate (-180 to 180 degrees)
     * @param isCity        whether this station is in a city
     * @param isMainStation whether this is a main station
     * @param isAirport     whether this station is an airport
     * @throws IllegalArgumentException if name, country, timeZone, or timeZoneGroup are null/empty,
     *                                  or if latitude/longitude are out of valid range
     */
    public Station(String name, String country, String timeZone, String timeZoneGroup,
                   double latitude, double longitude, boolean isCity,
                   boolean isMainStation, boolean isAirport) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Station name cannot be null or empty.");
        }
        if (country == null || country.trim().isEmpty()) {
            throw new IllegalArgumentException("Country cannot be null or empty.");
        }
        if (timeZone == null || timeZone.trim().isEmpty()) {
            throw new IllegalArgumentException("Time zone cannot be null or empty.");
        }
        if (timeZoneGroup == null || timeZoneGroup.trim().isEmpty()) {
            throw new IllegalArgumentException("Time zone group cannot be null or empty.");
        }
        if (latitude < -90.0 || latitude > 90.0) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90 degrees.");
        }
        if (longitude < -180.0 || longitude > 180.0) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180 degrees.");
        }

        this.name = name;
        this.country = country;
        this.timeZone = timeZone;
        this.timeZoneGroup = timeZoneGroup;
        this.latitude = latitude;
        this.longitude = longitude;
        this.isCity = isCity;
        this.isMainStation = isMainStation;
        this.isAirport = isAirport;
    }

    /**
     * Gets the name of the station.
     *
     * @return the station name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the country where the station is located.
     *
     * @return the country name
     */
    public String getCountry() {
        return country;
    }

    /**
     * Gets the timezone identifier of the station.
     *
     * @return the timezone
     */
    public String getTimeZone() {
        return timeZone;
    }

    /**
     * Gets the timezone group classification of the station.
     *
     * @return the timezone group
     */
    public String getTimeZoneGroup() {
        return timeZoneGroup;
    }

    /**
     * Gets the latitude coordinate of the station.
     *
     * @return the latitude (-90 to 90 degrees)
     */
    public double getLatitude() {
        return latitude;
    }

    /**
     * Gets the longitude coordinate of the station.
     *
     * @return the longitude (-180 to 180 degrees)
     */
    public double getLongitude() {
        return longitude;
    }

    /**
     * Checks whether this station is in a city.
     *
     * @return true if the station is in a city, false otherwise
     */
    public boolean isCity() {
        return isCity;
    }

    /**
     * Checks whether this is a main station.
     *
     * @return true if this is a main station, false otherwise
     */
    public boolean isMainStation() {
        return isMainStation;
    }

    /**
     * Checks whether this station is an airport.
     *
     * @return true if this is an airport, false otherwise
     */
    public boolean isAirport() {
        return isAirport;
    }

    /**
     * Compares this station with another by name.
     *
     * @param other the station to compare with
     * @return comparison result based on station name alphabetically; if names are equal,
     *        compares by latitude, then by longitude
     */
    @Override
    public int compareTo(Station other) {
        int nameCompare = this.name.compareTo(other.name);
        if (nameCompare != 0) return nameCompare;

        int latCompare = Double.compare(this.latitude, other.latitude);
        if (latCompare != 0) return latCompare;

        return Double.compare(this.longitude, other.longitude);
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Station station = (Station) o;

        return Double.compare(station.latitude, latitude) == 0 &&
                Double.compare(station.longitude, longitude) == 0 &&
                name.equals(station.name);
    }
    @Override
    public int hashCode() {
        return Objects.hash(name, latitude, longitude);
    }

    /**
     * Returns the coordinates of this station as a {@link Point2D.Double}.
     * <p>
     * By convention:
     * <ul>
     *   <li>X coordinate = longitude</li>
     *   <li>Y coordinate = latitude</li>
     * </ul>
     *
     * @return point representing (latitude, longitude)
     */
    public Point2D.Double getPoint() {
        return new Point2D.Double(longitude, latitude);
    }

    @Override
    public String toString() {
        return name;
    }
}
