package trees;
import java.awt.geom.Point2D;

/**
 * Common contract for any element that can be stored in a {@link KDTree}.
 * <p>
 * Implementations must provide their 2D spatial position via
 * {@link #getPoint()}, typically interpreted as:
 * <ul>
 *   <li>X = longitude</li>
 *   <li>Y = latitude</li>
 * </ul>
 *
 * This allows the {@link KDTree} to remain generic while still being able
 * to build a spatial index over arbitrary domain objects (e.g. stations).
 */
public interface KDTreeNodeInterface {

    /**
     * Returns the 2D coordinates of this element.
     * <p>
     *
     * <ul>
     *   <li>{@code x} = longitude, in degrees, in the range [-180, 180]</li>
     *   <li>{@code y} = latitude, in degrees, in the range [-90, 90]</li>
     * </ul>
     *
     * @return a {@link Point2D.Double} representing (longitude, latitude,)
     */
    Point2D.Double getPoint();
}
