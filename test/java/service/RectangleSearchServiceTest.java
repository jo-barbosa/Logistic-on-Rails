package service;

import adapter.StationAccessImpl;
import domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import trees.KDTree;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link RectangleSearchService} using a small KD-tree of sample stations.
 *
 * Tests cover rectangle normalization, filtering by country/isCity/isMainStation, and
 * deterministic ordering when multiple stations share the same coordinates.
 */
class RectangleSearchServiceTest {

    private Stations stations = new Stations();
    private KDTree<Station> kd;
    private RectangleSearchService<Station> service;

    /**
     * Prepare a small KD-tree with sample Station instances used by the tests.
     */
    @BeforeEach
    void setup() {
        String[][] rows = new String[][]{
        {"PT","Europe/Lisbon","WET/GMT", "Lisboa Oriente", "38.767","-9.099","true","true","false"},
        {"PT","Europe/Lisbon","WET/GMT","Lisboa Santa Apolónia","38.7139","-9.1223","true","true","false"},
        {"PT","Europe/Lisbon","WET/GMT","Porto Campanhã","41.1497","-8.5858","true","true","false"},
        {"ES","Europe/Madrid","CET","Vigo-Guixar","42.2420","-8.7126","true","true","false"},
        {"PT","Europe/Lisbon","WET/GMT","Guimarães","41.4418","-8.2956","false","false","false"},
        {"PT","Europe/Lisbon","WET/GMT","Lisboa Alcântara","38.7139","-9.1223","true","false","false"}};

        for (String[] row : rows) {

            stations.loadStation(row);
        }

        stations.bulkBuildKDTree();
        kd = stations.getKDTStation();
        service = new RectangleSearchService<>(kd, new StationAccessImpl());
    }

    /**
     * When min latitude is greater than max latitude (and longitude min < max),
     * the rectangle should be normalized and the search should run without throwing an exception.
     */
    @Test
    void normalizationSwapsWhenMinGreaterThanMax() {
        // (latMin > latMax) and (lonMin < lonMax) — normalize and execute without throwing
        var rect = new GeoRect(41, 38.5, -9.3, -8.0);
        var results = service.searchByRectangle(rect, new Filters(TriState.ANY, TriState.ANY, "ALL"));
        assertEquals(3, results.size());
    }

    /**
     * Filter results to country code "PT" only.
     * Expected: all Portuguese stations inside the rectangle (5 stations: Lisboa Oriente, Lisboa Santa Apolónia,
     * Porto Campanhã, Guimarães, and Lisboa Alcântara).
     */
    @Test
    void filtersByCountryPTOnly() {
        var rect = new GeoRect(38.0, 43.0, -10.0, -7.0);
        var results = service.searchByRectangle(rect, new Filters(TriState.ANY, TriState.ANY, "PT"));
        // Expected: all PT within the rectangle -> 5 stations
        assertEquals(5, results.size());
    }

    /**
     * Filter results where isCity == true.
     * In our sample list the stations with isCity=true are: Lisboa Oriente, Lisboa Santa Apolónia,
     * Porto Campanhã, Vigo-Guixar, and Lisboa Alcântara.
     */
    @Test
    void filtersByIsCityTrue() {
        var rect = new GeoRect(38.0, 43.0, -10.0, -7.0);
        var results = service.searchByRectangle(rect, new Filters(TriState.TRUE, TriState.ANY, "ALL"));
        // isCity=true in our list: Lisboa Oriente, Lisboa Santa Apolónia, Porto Campanhã, Vigo-Guixar, Lisboa Alcântara
        assertEquals(5, results.size());
    }

    /**
     * Filter results where isMainStation == true.
     * In our sample list the main stations are: Lisboa Oriente, Lisboa Santa Apolónia, Porto Campanhã, Vigo-Guixar.
     */
    @Test
    void filtersByIsMainStationTrue() {
        var rect = new GeoRect(38.0, 43.0, -10.0, -7.0);
        var results = service.searchByRectangle(rect, new Filters(TriState.ANY, TriState.TRUE, "ALL"));
        // main=true: Lisboa Oriente, Lisboa Santa Apolónia, Porto Campanhã, Vigo-Guixar
        assertEquals(4, results.size());
    }

    /**
     * When two stations share the same latitude/longitude, the returned ordering must be deterministic.
     * This test ensures they are ordered by name (latitude, longitude, then name).
     */
    @Test
    void deterministicOrderingLatLonName() {
        var rect = new GeoRect(38.70, 38.72, -9.13, -9.12); // contains the two co-located "Lisboa ..." stations
        var results = service.searchByRectangle(rect, new Filters(TriState.ANY, TriState.ANY, "PT"));
        // Inside the rectangle: Lisboa Alcântara & Lisboa Santa Apolónia in name order (same lat/lon)
        assertIterableEquals(
                List.of("Lisboa Alcântara", "Lisboa Santa Apolónia"),
                results.stream().map(Station::getName).toList()
        );
    }
}
