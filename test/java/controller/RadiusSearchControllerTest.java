package controller;

import domain.Stations;
import dto.RadiusSearchResultDTO;
import dto.StationDistDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import repos.WMSRepository;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the RadiusSearchController.
 * * Note: Input data now follows the order defined in StationFactory:
 * {Country, TimeZone, TimeZoneGroup, Name, Lat, Lon, isCity, isMain, isAirport}
 */
class RadiusSearchControllerTest {

    private RadiusSearchController controller;

    private static final double LISBON_LAT = 38.7223;
    private static final double LISBON_LON = -9.1393;

    @BeforeEach
    void setUp() {
        // 1. Enable test mode and reset instance
        WMSRepository.enableTestMode();
        WMSRepository repo = WMSRepository.getInstance();
        WMSRepository.disableTestMode();

        // 2. Prepare test data (Stations and KDTree)
        Stations stations = new Stations();

        // Correct order: {Country, TimeZone, TZGroup, NAME, Lat, Lon, isCity, isMain, isAirport}
        stations.loadStation(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Lisbon", "38.7223", "-9.1393", "1", "1", "0"});
        stations.loadStation(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Porto", "41.1579", "-8.6291", "1", "1", "0"});
        stations.loadStation(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Faro", "37.0194", "-7.9304", "1", "1", "0"});
        stations.loadStation(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "CoimbraR", "40.2111", "-8.4291", "1", "1", "0"});
        stations.loadStation(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Braga", "41.5503", "-8.4201", "1", "1", "0"});
        stations.loadStation(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Cascais", "38.6979", "-9.4223", "1", "1", "0"});

        // Build KD-tree using the sorted AVL lists
        stations.bulkBuildKDTree();

        // 3. Inject data into the repository
        repo.setStations(stations);

        // 4. Initialize the Controller
        controller = new RadiusSearchController();
    }

    @Test
    @DisplayName("radiusSearch: deve retornar estações dentro do raio (Lisbon e Cascais)")
    void testRadiusSearch_Success() {
        // Act
        RadiusSearchResultDTO result = controller.radiusSearch(LISBON_LAT, LISBON_LON, 50.0);
        List<StationDistDTO> list = controller.getDisplayableStations(result);

        // Assert
        assertNotNull(result);
        assertEquals(2, list.size());

        // Validate contents
        List<String> names = list.stream().map(StationDistDTO::getName).toList();
        assertTrue(names.contains("Lisbon"));
        assertTrue(names.contains("Cascais"));
    }

    @Test
    @DisplayName("radiusSearch: deve retornar lista vazia se nada estiver no raio")
    void testRadiusSearch_Empty() {
        // Act (Search in the middle of the ocean)
        RadiusSearchResultDTO result = controller.radiusSearch(0.0, 0.0, 100.0);
        List<StationDistDTO> list = controller.getDisplayableStations(result);

        // Assert
        assertTrue(list.isEmpty());
    }

    @Test
    @DisplayName("radiusSearch: deve retornar apenas a própria estação (raio muito pequeno)")
    void testRadiusSearch_OnlySelf() {
        // Act
        RadiusSearchResultDTO result = controller.radiusSearch(LISBON_LAT, LISBON_LON, 5.0);
        List<StationDistDTO> list = controller.getDisplayableStations(result);

        // Assert
        assertEquals(1, list.size());
        assertEquals("Lisbon", list.get(0).getName());
    }

    @Test
    @DisplayName("getDisplayableStations: deve ordenar por Distância ASC e Nome DESC")
    void testSorting() {
        // Specific setup for this test (tie-breaking)
        WMSRepository.enableTestMode();
        WMSRepository repo = WMSRepository.getInstance();
        WMSRepository.disableTestMode();

        Stations tieStations = new Stations();
        String latStr = "38.8000";
        String lonStr = "-9.0000";

        // 'Station Z' and 'Station A' at the same coordinates
        // Order: {Country, TZ, TZGroup, Name, Lat, Lon, ...}
        tieStations.loadStation(new String[]{"PT", "TZ", "G", "Station A", latStr, lonStr, "1", "0", "0"});
        tieStations.loadStation(new String[]{"PT", "TZ", "G", "Station Z", latStr, lonStr, "1", "0", "0"});

        tieStations.bulkBuildKDTree();

        repo.setStations(tieStations);

        // Reinstantiate controller to load the updated repository
        RadiusSearchController localController = new RadiusSearchController();

        // Act
        RadiusSearchResultDTO result = localController.radiusSearch(38.8000, -9.0000, 10.0);
        List<StationDistDTO> list = localController.getDisplayableStations(result);

        // Assert
        assertEquals(2, list.size());
        // Equal distance -> Name DESC -> Z first
        assertEquals("Station Z", list.get(0).getName());
        assertEquals("Station A", list.get(1).getName());
    }
}