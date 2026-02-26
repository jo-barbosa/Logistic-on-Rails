package trees;


import domain.Station;
import domain.Stations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for KDTree range search functionality using Station objects.
 *
 * Tests verify that the range search returns only stations inside a given
 * latitude/longitude rectangle and that the supplied predicate is applied
 * to filter results.
 */
class KDTreeRangeTest {

    private Stations stations = new Stations();
    private KDTree<Station> kd;

    /**
     * Build a small KD-tree of stations used by the tests.
     * The tree contains a few Portuguese and Spanish stations with their
     * lat/lon coordinates.
     */
    @BeforeEach
    void buildTree() {
        String[][] rows = {
                {"PT","Europe/Lisbon","WET/GMT", "Lisboa Oriente", "38.767","-9.099","true","true","false"},
                {"PT","Europe/Lisbon","WET/GMT","Lisboa Santa Apolónia","38.7139","-9.1223","true","true","false"},
                {"PT","Europe/Lisbon","WET/GMT","Porto Campanhã","41.1497","-8.5858","true","true","false"},
                {"ES","Europe/Madrid","CET","Vigo-Guixar","42.2420","-8.7126","true","true","false"},
                {"PT","Europe/Lisbon","WET/GMT","Guimarães","41.4418","-8.2956","false","false","false"}
        };

        for (String[] row : rows) {
            stations.loadStation(row);
        }

        stations.bulkBuildKDTree();
        kd = stations.getKDTStation();
    }

    /**
     * Verify that range search returns only stations inside the rectangle (inclusive).
     *
     * Rectangle covers northern Portugal and Galicia (edges included).
     */
    @Test
    void returnsOnlyStationsInsideRectangleInclusive() {
        double latMin=38.5, latMax=42, lonMin=-9.3, lonMax=-8.0;

        var results = KDTreeRange.rangeSearch(
                kd, latMin, latMax, lonMin, lonMax, v -> true);

        assertEquals(4, results.size());
    }


    /**
     * Verify that the provided predicate is applied to the results of the range search.
     *
     * The predicate filters stations by country code (only Spanish stations should match).
     */
    @Test
    void predicateIsApplied() {
        double latMin=38.5, latMax=42.5, lonMin=-9.3, lonMax=-8.0;

        var results = KDTreeRange.rangeSearch(
                kd, latMin, latMax, lonMin, lonMax,
                v -> {
                    if (v instanceof domain.Station) {
                        domain.Station s = (domain.Station) v;
                        return "ES".equalsIgnoreCase(s.getCountry());
                    }
                    return false;
                }
        );

        // Only Vigo-Guixar (ES) is inside the rectangle and matches the predicate
        assertEquals(1, results.size());
    }


}
