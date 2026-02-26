package domain;


import adapter.StationAccessImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.RectangleSearchService;
import trees.KDTree;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for geographical rectangle validation and filtering.
 *
 * <p>Verifies that invalid latitude/longitude values and invalid country filters
 * cause the expected exceptions when performing rectangle searches.</p>
 */
class GeoRectTest {

    private RectangleSearchService<Station> service;

    /**
     * Prepare a KD-tree and the rectangle search service with a station access
     * implementation before each test.
     */
    @BeforeEach
    void setup() {
        KDTree<Station> kd = new KDTree<>();
        service = new RectangleSearchService<>(kd, new StationAccessImpl());
    }

    /**
     * A latitude below -90 or above 90 must be rejected as invalid bounds.
     */
    @Test
    void invalidLatitudeThrows() {
        GeoRect rect = new GeoRect(-100, 10, -10, 10);
        assertThrows(InvalidBoundsException.class, () ->
                service.searchByRectangle(rect, new Filters(TriState.ANY, TriState.ANY, "ALL")));
    }

    /**
     * A longitude below -180 or above 180 must be rejected as invalid bounds.
     */
    @Test
    void invalidLongitudeThrows() {
        GeoRect rect = new GeoRect(-10, 10, -200, 10);
        assertThrows(InvalidBoundsException.class, () ->
                service.searchByRectangle(rect, new Filters(TriState.ANY, TriState.ANY, "ALL")));
    }

    /**
     * An unsupported country code should trigger an InvalidFilterException.
     */
    @Test
    void invalidCountryThrows() {
        GeoRect rect = new GeoRect(-10, 10, -10, 10);
        Filters bad = new Filters(TriState.ANY, TriState.ANY, "FR");
        assertThrows(InvalidFilterException.class, () ->
                service.searchByRectangle(rect, bad));
    }
}
