package domain;

/**
 * Represents a geographical rectangle defined by minimum and maximum latitude and longitude.
 *
 * <p>Coordinates are expressed in decimal degrees. This value object is immutable.</p>
 */
public final class GeoRect {
    /** Minimum latitude in degrees (south boundary). */
    public final double latMin;
    /** Maximum latitude in degrees (north boundary). */
    public final double latMax;
    /** Minimum longitude in degrees (west boundary). */
    public final double lonMin;
    /** Maximum longitude in degrees (east boundary). */
    public final double lonMax;

    /**
     * Constructs a GeoRect with specified latitude and longitude boundaries.
     *
     * @param latMin Minimum latitude (south edge)
     * @param latMax Maximum latitude (north edge)
     * @param lonMin Minimum longitude (west edge)
     * @param lonMax Maximum longitude (east edge)
     */
    public GeoRect(double latMin, double latMax, double lonMin, double lonMax) {
        this.latMin = latMin;
        this.latMax = latMax;
        this.lonMin = lonMin;
        this.lonMax = lonMax;
    }

    /**
     * Checks whether the specified point (latitude, longitude) is inside this GeoRect,
     * including the rectangle boundary.
     *
     * @param lat latitude of the point in decimal degrees
     * @param lon longitude of the point in decimal degrees
     * @return {@code true} if the point lies within the rectangle (inclusive), {@code false} otherwise
     */
    public boolean contains(double lat, double lon) {
        return lat >= latMin && lat <= latMax && lon >= lonMin && lon <= lonMax;
    }

    /**
     * Returns a compact string representation of this GeoRect.
     *
     * @return textual representation of the rectangle boundaries
     */
    @Override
    public String toString() {
        return "GeoRect{latMin=" + latMin + ", latMax=" + latMax +
                ", lonMin=" + lonMin + ", lonMax=" + lonMax + "}";
    }

}
