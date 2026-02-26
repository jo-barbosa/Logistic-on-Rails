package domain;

import java.util.List;

/**
 * Encapsulates USEI04 geometry and distance calculations.
 *
 * <p>Geometry rules:
 * - Aisle spacing is expressed in integer units (default 3).
 * - Entrance / origin is at coordinate {@code (0,0)}.
 *
 * <p>Distance D from {@code (a1,b1)} to {@code (a2,b2)}:
 * <ul>
 *   <li>If {@code a1 == a2}: {@code |b1 - b2|}</li>
 *   <li>Otherwise: {@code b1 + |a1 - a2| * aisleSpacing + b2}</li>
 * </ul>
 *
 * <p>No return leg is added by this calculator.
 */
public class DistanceCalculator {

    private final int aisleSpacing;

    /**
     * Creates a {@code DistanceCalculator} with the default aisle spacing of 3 units.
     */
    public DistanceCalculator() {
        this(3);
    }

    /**
     * Creates a {@code DistanceCalculator} with a custom aisle spacing.
     *
     * @param aisleSpacing the distance between adjacent aisles in integer units
     */
    public DistanceCalculator(int aisleSpacing) {
        if (aisleSpacing <= 0) {
            throw new IllegalArgumentException("aisleSpacing must be positive");
        }
        this.aisleSpacing = aisleSpacing;
    }

    /**
     * Returns the origin coordinate used by this calculator.
     *
     * @return a new {@code Coordinate} representing {@code (0,0)}
     */
    public Coordinate origin() {
        return new Coordinate(0, 0);
    }

    /**
     * Computes the distance between two points given by aisle/index pairs.
     *
     * <p>The calculation follows the USEI04 rules described by the class-level documentation.
     *
     * @param a1 aisle index of the first point
     * @param b1 depth/index along the aisle for the first point
     * @param a2 aisle index of the second point
     * @param b2 depth/index along the aisle for the second point
     * @return the integer distance from {@code (a1,b1)} to {@code (a2,b2)}
     */
    public int distance(int a1, int b1, int a2, int b2) {
        if (a1 == a2) return Math.abs(b1 - b2);
        return b1 + Math.abs(a1 - a2) * aisleSpacing + b2;
    }

    /**
     * Computes the distance between two {@link Coordinate} instances.
     *
     * @param p first coordinate
     * @param q second coordinate
     * @return the integer distance between {@code p} and {@code q}
     * @throws NullPointerException if {@code p} or {@code q} is {@code null}
     */
    public int distance(Coordinate p, Coordinate q) {
        return distance(p.a(), p.b(), q.a(), q.b());
    }

    /**
     * Computes the total distance to traverse a path of pick stops starting from a given origin.
     *
     * <p>The distance is accumulated sequentially from the {@code origin} to the first stop,
     * then from each stop to the next. No distance is added to return to the origin.
     *
     * @param origin the starting coordinate
     * @param path ordered list of {@link PickStop} objects representing the path
     * @return the total integer distance to traverse the path; zero if {@code path} is empty
     * @throws NullPointerException if {@code origin} or {@code path} or any element in {@code path} is {@code null}
     */
    public int totalDistance(Coordinate origin, List<PickStop> path) {
        int total = 0;
        Coordinate cur = origin;
        for (PickStop s : path) {
            var next = s.coord();
            total += distance(cur, next);
            cur = next;
        }
        return total;
    }
}