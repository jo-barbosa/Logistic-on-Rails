package service;

import java.awt.geom.Point2D;

/**
 * Utility class for calculating the great-circle distance between two geographic points
 * (latitude and longitude) using the Haversine formula.
 * <p>
 * For a detailed explanation of the formula and derivation steps, see
 * the documentation in <code>doc.USEI10.HaversineDist.md</code>.
 */
public final class HaversineDist {

    /**
     * The mean radius of the Earth in kilometers.
     */
    public static final double EARTH_RADIUS_KM = 6371.0;

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private HaversineDist() {
    }

    /**
     * Calculates the great-circle distance in kilometers between two points on Earth.
     *
     * @param lat1 latitude of the first point, in decimal degrees
     * @param lon1 longitude of the first point, in decimal degrees
     * @param lat2 latitude of the second point, in decimal degrees
     * @param lon2 longitude of the second point, in decimal degrees
     * @return distance between the two points in kilometers
     */
    public static double distance(double lat1, double lon1, double lat2, double lon2) {

        // 1. Convert to Radians and find deltas
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);

        // 2. Apply Haversine Formula (Part 'a')
        double a = Math.pow(Math.sin(dLat / 2), 2) +
                Math.pow(Math.sin(dLon / 2), 2) *
                        Math.cos(lat1Rad) *
                        Math.cos(lat2Rad);

        // 3. Calculate Angular Distance (Part 'c')
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        // 4. Final Distance
        return EARTH_RADIUS_KM * c;
    }

    /**
     * Convenience overload to calculate distance using Point2D.Double objects.
     * Assumes {@code point.y = latitude} and {@code point.x = longitude}.
     *
     * @param p1 The first point (x=lon, y=lat).
     * @param p2 The second point (x=lon, y=lat).
     * @return The distance between the two points in kilometers.
     */
    public static double distance(Point2D.Double p1, Point2D.Double p2) {
        return distance(p1.getY(), p1.getX(), p2.getY(), p2.getX());
    }
}