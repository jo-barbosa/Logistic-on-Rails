package domain;

/**
 * Represents a railway station with identification, geolocation, and drawing coordinates.
 * <p>
 * A {@code StationVertex} acts as a domain object used both for:
 * </p>
 * <ul>
 *     <li>Storing station metadata (ID, name)</li>
 *     <li>Geographical information (latitude, longitude)</li>
 *     <li>Map-rendering support (x and y coordinates)</li>
 * </ul>
 *
 * <p>
 * Station objects are immutable and can be compared alphabetically by station name,
 * with geographic fields used as tie-breakers. They also provide proper equality and
 * hashing semantics so they may be safely used as keys in collections or graph vertices.
 * </p>
 */
public class StationVertex implements  Comparable<StationVertex> {
    private final int stationId;
    private final String stationName;
    private final double latitude;
    private final double longitude;
    private final double coordX;
    private final double coordY;


    /**
     * Constructs a station record with full metadata.
     *
     * @param stationId   the station's unique identifier (must be non-negative)
     * @param stationName the station's name (must not be {@code null} or empty)
     * @param latitude    the geographic latitude
     * @param longitude   the geographic longitude
     * @param coordX      horizontal display coordinate
     * @param coordY      vertical display coordinate
     *
     * @throws IllegalArgumentException if:
     *         <ul>
     *             <li>{@code stationId} is negative</li>
     *             <li>{@code stationName} is {@code null} or blank</li>
     *         </ul>
     */
    public StationVertex(int stationId, String stationName, double latitude, double longitude, double coordX, double coordY) {
        if (stationId < 0) {
            throw new IllegalArgumentException("Station id cannot be negative.");
        }

        if (stationName == null || stationName.trim().isEmpty()) {
            throw new IllegalArgumentException("Station name cannot be null or empty.");
        }

        this.stationId = stationId;
        this.stationName = stationName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.coordX = coordX;
        this.coordY = coordY;
    }

    /**
     * Returns the station ID.
     *
     * @return the station identifier
     */
    public int getStationId() {
        return stationId;
    }

    /**
     * Returns the station name.
     *
     * @return the name of the station
     */
    public String getStationName() {

        return stationName;
    }

    /**
     * Returns the latitude of the station.
     *
     * @return the latitude value
     */
    public double getLatitude() {

        return latitude;
    }

    /**
     * Returns the longitude of the station.
     *
     * @return the longitude value
     */
    public double getLongitude() {

        return longitude;
    }

    /**
     * Returns the horizontal display coordinate.
     *
     * @return the X coordinate
     */
    public double getCoordX() {

        return coordX;
    }

    /**
     * Returns the vertical display coordinate.
     *
     * @return the Y coordinate
     */
    public double getCoordY() {

        return coordY;
    }

    /**
     * Compares this station with another station to establish a total ordering.
     * <p>
     * The comparison is performed in the following order:
     * </p>
     * <ol>
     *     <li><b>Station ID</b> – primary unique identifier</li>
     *     <li><b>Station name</b> – alphabetical order</li>
     *     <li><b>Latitude</b> – geographic tie-breaker</li>
     *     <li><b>Longitude</b> – final tie-breaker</li>
     * </ol>
     * @param other the station to compare with
     * @return a negative integer, zero, or a positive integer as this station is
     *         less than, equal to, or greater than the specified station
     */
    @Override
    public int compareTo(StationVertex other) {
        int idCompare = Integer.compare(this.stationId, other.stationId);
        if (idCompare != 0) return idCompare;

        int nameCompare = this.stationName.compareTo(other.stationName);
        if (nameCompare != 0) return nameCompare;

        int latCompare = Double.compare(this.latitude, other.latitude);
        if (latCompare != 0) return latCompare;

        return Double.compare(this.longitude, other.longitude);
    }


    /**
     * Checks structural equality between two station objects.
     * <p>
     * Two stations are equal if all of their fields are equal:
     * ID, name, latitude, longitude, X coordinate, and Y coordinate.
     * </p>
     *
     * @param obj the object to compare with
     * @return {@code true} if both station objects contain identical data,
     *         {@code false} otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        } else if (!(obj instanceof StationVertex)){
            return false;
        } else {
            StationVertex other = (StationVertex) obj;
            if (this.stationId != other.stationId) {
                return false;
            } else if (!(this.stationName.equals(other.stationName))){
                return false;
            } else if (!(this.latitude == other.latitude)){
                return false;
            } else if (!(this.longitude == other.longitude)){
                return false;
            } else if (!(this.coordX == other.coordX)){
                return false;
            } else if (!(this.coordY == other.coordY)){
                return false;
            }
        }
        return true;
    }

    /**
     * Computes a hash code using the station ID and station name.
     *
     * @return a consistent hash code for this station object
     */
    @Override
    public int hashCode() {
        return this.stationId * 31 + this.stationName.hashCode();
    }

    /**
     * Returns a string representation of the station.
     * <p>
     * For readability and UI purposes, only the station name is returned.
     * </p>
     *
     * @return the station name
     */
    @Override
    public String toString() {
        return stationName;
    }
}
