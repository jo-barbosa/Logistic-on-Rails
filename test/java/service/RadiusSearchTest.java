package service;

import controller.RadiusSearchController;
import domain.Stations;
import dto.DensitySummaryDTO;
import dto.RadiusSearchResultDTO;
import dto.RadiusSearchResultKeyDTO;
import dto.StationDistDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import repos.WMSRepository;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Radius Search functionality using real Portuguese stations.
 * <p>
 * This test validates:
 * - Radius-based search using KDTree
 * - Correct ordering (Distance ASC, Name DESC)
 * - Summary counts by country and type
 */
class RadiusSearchTest {

    private RadiusSearchController controller;
    private RadiusSearchService service;

    // Test coordinates (Lisbon)
    private static final double LISBON_LAT = 38.7223;
    private static final double LISBON_LON = -9.1393;

    @BeforeEach
    void setUp() {
        // 1. Activate test mode and clean the singleton
        WMSRepository.enableTestMode();
        WMSRepository repo = WMSRepository.getInstance();
        WMSRepository.disableTestMode();

        // 2. Prepare Station Data (using the valid order for StationFactory)
        Stations stations = new Stations();
        stations.loadStation(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Lisbon", "38.7223", "-9.1393", "1", "1", "0"});
        stations.loadStation(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Porto", "41.1579", "-8.6291", "1", "1", "0"});
        stations.loadStation(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Faro", "37.0194", "-7.9304", "1", "1", "0"});
        stations.loadStation(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Coimbra", "40.2111", "-8.4291", "1", "1", "0"});
        stations.loadStation(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Braga", "41.5503", "-8.4201", "1", "1", "0"});

        // 3. Build the KDTree structure
        stations.bulkBuildKDTree();

        // 4. Inject data into Repository
        repo.setStations(stations);

        // 5. Initialize Service and Controller (they will fetch data from the Repo)
        service = new RadiusSearchService();
        controller = new RadiusSearchController(); // Or you can test service directly if you prefer
    }

    @AfterEach
    void tearDown() {
        WMSRepository.resetInstance();
    }

    @Test
    @DisplayName("Search within 50 km radius from Lisbon should find Lisbon and nearby stations")
    void testRadiusSearch_FindsMultiple() {
        RadiusSearchResultDTO result = service.radiusSearch(LISBON_LAT, LISBON_LON, 50.0);
        List<StationDistDTO> displayList = service.getDisplayableStations(result);

        assertNotNull(displayList);
        assertFalse(displayList.isEmpty(), "Should find at least Lisbon");
        assertEquals("Lisbon", displayList.get(0).getName(), "First station should be Lisbon");
        assertTrue(displayList.get(0).getDistanceKm() <= 1.0, "Distance for Lisbon should be near zero");

        DensitySummaryDTO summary = result.getSummary();
        assertTrue(summary.getCountryCounts().containsKey("PT"), "Country should be PT");
    }

    @Test
    @DisplayName("Search with small radius should return only Lisbon")
    void testRadiusSearch_FindsOnlySelf() {
        RadiusSearchResultDTO result = service.radiusSearch(LISBON_LAT, LISBON_LON, 5.0);
        List<StationDistDTO> displayList = service.getDisplayableStations(result);

        assertEquals(1, displayList.size(), "Only Lisbon should be found");
        assertEquals("Lisbon", displayList.get(0).getName());
        assertEquals(0.0, displayList.get(0).getDistanceKm(), 0.01);
    }

    @Test
    @DisplayName("Search with large radius should return all stations")
    void testRadiusSearch_FindsAll() {
        RadiusSearchResultDTO result = service.radiusSearch(LISBON_LAT, LISBON_LON, 500.0);
        List<StationDistDTO> displayList = service.getDisplayableStations(result);

        assertEquals(5, displayList.size(), "All 5 stations should be found");
        DensitySummaryDTO summary = result.getSummary();
        assertEquals(5, summary.getCountryCounts().get("PT"), "Summary should count all stations in PT");
    }

    @Test
    @DisplayName("Search in ocean should return no stations")
    void testRadiusSearch_FindsNothing() {
        RadiusSearchResultDTO result = service.radiusSearch(0.0, 0.0, 100.0);
        List<StationDistDTO> displayList = service.getDisplayableStations(result);

        assertTrue(displayList.isEmpty(), "No stations should be found");
        assertTrue(result.getSummary().getCountryCounts().isEmpty(), "Country summary should be empty");
    }

    @Test
    @DisplayName("Sorting order should be Distance ASC, Name DESC for ties")
    void testSortingOrder_NameDesc() {
        // Clean existing instance
        WMSRepository.resetInstance();
        WMSRepository.enableTestMode();
        WMSRepository repo = WMSRepository.getInstance();
        WMSRepository.disableTestMode();

        Stations tieStations = new Stations();
        String lat = "38.8000";
        String lon = "-9.0000";

        // {Country, TimeZone, TZGroup, Name, Lat, Lon, isCity, isMain, isAirport}
        tieStations.loadStation(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Lisbon", "38.7223", "-9.1393", "1", "1", "0"});
        tieStations.loadStation(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Station A", lat, lon, "1", "0", "0"});
        tieStations.loadStation(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Station Z", lat, lon, "1", "0", "0"});

        tieStations.bulkBuildKDTree();
        repo.setStations(tieStations);

        // Re-initialize service to pick up new data
        RadiusSearchService localService = new RadiusSearchService();

        RadiusSearchResultDTO result = localService.radiusSearch(38.7223, -9.1393, 20.0);
        List<StationDistDTO> displayList = localService.getDisplayableStations(result);

        assertEquals(3, displayList.size());
        assertEquals("Lisbon", displayList.get(0).getName());
        // Z comes before A due to DESC name sorting on distance ties
        assertEquals("Station Z", displayList.get(1).getName());
        assertEquals("Station A", displayList.get(2).getName());
    }
    @Test
    @DisplayName("Stations sharing identical coordinates (bucket test)")
    void testRadiusSearch_BucketStations() {
        WMSRepository.resetInstance();
        WMSRepository.enableTestMode();
        WMSRepository repo = WMSRepository.getInstance();
        WMSRepository.disableTestMode();

        Stations st = new Stations();
        // Same coordinates for all
        String[] base = {"PT", "Europe/Lisbon", "WET/GMT", "", "38.7000", "-9.2000", "1", "0", "0"};
        String[][] names = {
                {"Lisbon A"}, {"Lisbon B"}, {"Lisbon C"}
        };

        for (String[] n : names) {
            base[3] = n[0];
            st.loadStation(base.clone());
        }

        st.bulkBuildKDTree();
        repo.setStations(st);

        RadiusSearchService srv = new RadiusSearchService();
        RadiusSearchResultDTO result = srv.radiusSearch(38.7000, -9.2000, 1.0);

        List<StationDistDTO> list = srv.getDisplayableStations(result);

        assertEquals(3, list.size(), "All stations in the same coordinate bucket must be returned");
        assertNotNull(result.getSummary(), "Summary must not be null");
        assertEquals(3, result.getSummary().getCountryCounts().get("PT"));
    }

    @Test
    @DisplayName("Summary should correctly count countries and station types")
    void testRadiusSearch_SummaryMultiCountry() {
        WMSRepository.resetInstance();
        WMSRepository.enableTestMode();
        WMSRepository repo = WMSRepository.getInstance();
        WMSRepository.disableTestMode();

        Stations st = new Stations();
        st.loadStation(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Lisbon", "38.7223", "-9.1393", "1", "1", "0"});
        st.loadStation(new String[]{"ES", "Europe/Madrid", "CET", "Madrid", "40.4168", "-3.7038", "1", "1", "0"});
        st.loadStation(new String[]{"FR", "Europe/Paris", "CET", "Paris", "48.8566", "2.3522", "0", "0", "1"});

        st.bulkBuildKDTree();
        repo.setStations(st);

        RadiusSearchService srv = new RadiusSearchService();

        RadiusSearchResultDTO result = srv.radiusSearch(40.0, -5.0, 1500.0);
        DensitySummaryDTO sum = result.getSummary();

        assertEquals(3, sum.getCountryCounts().size());
        assertTrue(sum.getCountryCounts().containsKey("PT"));
        assertTrue(sum.getCountryCounts().containsKey("ES"));
        assertTrue(sum.getCountryCounts().containsKey("FR"));

        assertFalse(sum.getTypeCounts().isEmpty());
        assertTrue(sum.getTypeCounts().values().stream().mapToInt(Integer::intValue).sum() >= 3);
    }

    @Test
    @DisplayName("Empty KDTree returns empty results and summary")
    void testEmptyKDTree() {
        WMSRepository.resetInstance();
        WMSRepository.enableTestMode();
        WMSRepository repo = WMSRepository.getInstance();
        WMSRepository.disableTestMode();

        Stations empty = new Stations();
        empty.bulkBuildKDTree();
        repo.setStations(empty);

        RadiusSearchService srv = new RadiusSearchService();
        RadiusSearchResultDTO result = srv.radiusSearch(38.0, -9.0, 100.0);
        List<StationDistDTO> list = srv.getDisplayableStations(result);

        assertTrue(list.isEmpty());
        assertTrue(result.getSummary().getCountryCounts().isEmpty());
        assertTrue(result.getSummary().getTypeCounts().isEmpty());
    }

    @Test
    @DisplayName("AVL inside RadiusSearchResultDTO should respect compareTo ordering")
    void testAVLOrderingInsideResult() {
        RadiusSearchResultDTO result = service.radiusSearch(LISBON_LAT, LISBON_LON, 100.0);
        assertNotNull(result.getStationsByDistance());

        List<RadiusSearchResultKeyDTO> keys = new ArrayList<>();
        result.getStationsByDistance().inOrder().forEach(keys::add);

        for (int i = 1; i < keys.size(); i++) {
            RadiusSearchResultKeyDTO prev = keys.get(i - 1);
            RadiusSearchResultKeyDTO curr = keys.get(i);
            assertTrue(prev.getDistance() <= curr.getDistance(), "Distances should be ascending");
            if (prev.getDistance() == curr.getDistance()) {
                assertTrue(prev.getStationName().compareTo(curr.getStationName()) >= 0,
                        "Names should be descending when distances tie");
            }
        }
    }

}