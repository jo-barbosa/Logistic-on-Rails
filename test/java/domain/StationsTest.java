package domain;

import org.junit.BeforeClass;
import org.junit.Test;
import trees.AVL;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

import java.util.SortedSet;

/**
 * Test class for Stations.
 * This class tests the implementation using an AVL<E> (Set) model,
 * where E is an IndexNode<K, V> wrapping the key and a SortedSet of values.
 */
public class StationsTest {

    private static Stations stations;

    // --- Tree declarations updated to use IndexNode ---

    /**
     * Tree: E = IndexNode<Double, Station>
     * Key (in IndexNode) = Latitude
     * Value (in IndexNode) = SortedSet<Station>
     */
    private static AVL<IndexNode<Double, Station>> avlByLatitude;

    /**
     * Tree: E = IndexNode<Double, Station>
     * Key (in IndexNode) = Longitude
     * Value (in IndexNode) = SortedSet<Station>
     */
    private static AVL<IndexNode<Double, Station>> avlByLongitude;

    /**
     * Tree: E = IndexNode<TimezoneCountryKey, Station>
     * Key (in IndexNode) = TimezoneCountryKey
     * Value (in IndexNode) = SortedSet<Station>
     */
    private static AVL<IndexNode<TimezoneCountryKey, Station>> avlByTimezoneGroupCountry;

    @BeforeClass
    public static void setUp() {
        stations = new Stations();
        List<String[]> stationsList = loadStationsList();
        int errorCount = 0;
        for (var data : stationsList) {
            try {
                stations.loadStation(data);
            } catch (Exception e) {
                errorCount++;
            }
        }
        if (errorCount > 0) {
            System.err.println("Completed loading stations with " + errorCount + " errors.");
        } else {
            System.out.println("All stations loaded successfully without errors.");
        }
        System.out.println();
        avlByLatitude = stations.getAvlByLatitude();
        avlByLongitude = stations.getAvlByLongitude();
        avlByTimezoneGroupCountry = stations.getAvlByTimezoneGroupCountry();
    }

    /**
     * Test to verify that stations are loaded correctly into the Stations container.
     */
    @Test
    public void testLoadSetup() {
        List<Station> loadedStations = stations.getStationList();
        assertEquals(186, loadedStations.size());
        System.out.println("Test load setup passed. Total valid stations loaded: " + loadedStations.size());
    }

    /**
     * Test to verify that the master list does not contain invalid stations.
     */
    @Test
    public void testStationsListDoesNotContainInvalidStations() {
        List<Station> loadedStations = stations.getStationList();
        for (var station : loadedStations) {
            double latitude = station.getLatitude();
            assertTrue("Station list contains station with invalid latitude: " + station.getName(),
                    latitude >= -90.0 && latitude <= 90.0);
            double longitude = station.getLongitude();
            assertTrue("Station list contains station with invalid longitude: " + station.getName(),
                    longitude >= -180.0 && longitude <= 180.0);
            String name = station.getName();
            assertNotNull("Station list contains station with null name", name);
            assertFalse("Station list contains station with empty name", name.trim().isEmpty());
            String country = station.getCountry();
            assertNotNull("Station list contains station with null country: " + name, country);
            assertFalse("Station list contains station with empty country: " + name, country.trim().isEmpty());
            String timeZone = station.getTimeZone();
            assertNotNull("Station list contains station with null timezone: " + name, timeZone);
            assertFalse("Station list contains station with empty timezone: " + name, timeZone.trim().isEmpty());
            String timeZoneGroup = station.getTimeZoneGroup();
            assertNotNull("Station list contains station with null timezone group: " + name, timeZoneGroup);
            assertFalse("Station list contains station with empty timezone group: " + name, timeZoneGroup.trim().isEmpty());
        }
    }


    // --------------------------------- Tests for AVL by Latitude  ----------------------------------

    @Test
    public void testAvlByLatitudeIsNotNullOrEmpty() {
        assertNotNull("AVL by Latitude should not be null", avlByLatitude);
        assertFalse("AVL by Latitude should not be empty", avlByLatitude.isEmpty());
        System.out.println("AVL by Latitude is not null or empty.");
    }

    /**
     * Tests searching by a "dummy" IndexNode key.
     */
    @Test
    public void testAvlByLatitudeContainsKnownStation() {
        double latitudeKey = 39.298988;

        // Create a "dummy" IndexNode with only the key
        IndexNode<Double, Station> dummyKey = new IndexNode<>(latitudeKey);

        // Use .find() (from BST) which uses .equals() (which we overrode to check key only)
        IndexNode<Double, Station> foundNode = avlByLatitude.find(dummyKey);

        assertNotNull("Search for latitude 39.298988 should return a node, not null", foundNode);

        // Get the internal set of values
        SortedSet<Station> foundSet = foundNode.getValues();
        assertNotNull("The node's value set should not be null", foundSet);
        assertFalse("The set for latitude 39.298988 should not be empty", foundSet.isEmpty());

        // Check if "Santarem" is in the resulting set
        assertTrue("Set should contain 'Santarem'",
                foundSet.stream().anyMatch(s -> s.getName().equals("Santarem")));
    }

    /**
     * Tests searching for a non-existent KEY
     */
    @Test
    public void testAvlByLatitudeDoesNotContainNonExistentStation() {
        double latitudeKey = 0.0;
        IndexNode<Double, Station> dummyKey = new IndexNode<>(latitudeKey);

        IndexNode<Double, Station> foundNode = avlByLatitude.find(dummyKey);

        assertNull("Search for non-existent latitude 0.0 should return null", foundNode);
    }

    /**
     * Test logic for non-duplicates (thanks to internal TreeSet)
     */
    @Test
    public void testAvlByLatitudeDoesNotAddDuplicates() {
        double vianaLatitude = 41.695268;
        IndexNode<Double, Station> dummyKey = new IndexNode<>(vianaLatitude);

        IndexNode<Double, Station> foundNode = avlByLatitude.find(dummyKey);
        SortedSet<Station> vianaSet = foundNode.getValues();

        assertNotNull("Set for Viana do Castelo should not be null", vianaSet);
        assertEquals("Set for latitude 41.695268 should contain ONLY 1 station", 1, vianaSet.size());
    }

    /**
     * Test logic for inOrder traversal (iterates Iterable<IndexNode<...>>)
     */
    @Test
    public void testAvlByLatitudeIsInCorrectOrder() {
        // inOrder() now returns an iterable of the IndexNodes
        Iterable<IndexNode<Double, Station>> inOrderNodes = avlByLatitude.inOrder();

        double previousLatitude = -90.1; // Start below minimum

        for (IndexNode<Double, Station> node : inOrderNodes) {

            // Get the latitude key directly from the node
            double currentLatitude = node.getKey();

            assertTrue("AVL by Latitude is not in correct key order. " + currentLatitude + " came after " + previousLatitude,
                    currentLatitude >= previousLatitude);

            // Get the internal set to validate it
            SortedSet<Station> stationSet = node.getValues();
            assertNotNull("Node's internal set should not be null", stationSet);
            assertFalse("Node's internal set should not be empty", stationSet.isEmpty());

            // Check that all stations in this set share the same latitude
            assertTrue("All stations in the set must have the same latitude",
                    stationSet.stream().allMatch(s -> s.getLatitude() == currentLatitude));

            previousLatitude = currentLatitude;
        }
    }

    /**
     * Logic adapted for inOrder traversal of IndexNodes
     */
    @Test
    public void testAvlByLatitudeOrderOfLisboaStations() {
        // inOrder() returns nodes sorted by latitude key
        Iterable<IndexNode<Double, Station>> inOrderNodes = avlByLatitude.inOrder();
        List<String> lisboaStations = new ArrayList<>();

        for (IndexNode<Double, Station> node : inOrderNodes) {
            // Get the internal set, which is sorted by name (due to TreeSet)
            for (var station : node.getValues()) {
                if (station.getName().contains("Lisboa")) {
                    lisboaStations.add(station.getName());
                }
            }
        }

        // The AVL sorts by key (lat 38.713... then 38.769...)
        // The TreeSet in the node sorts by name
        // Result: ("Lisboa", "Lisboa Oriente", "Lisboa Santa Apolonia") then ("Aeroporto...")
        List<String> expectedOrder = List.of("Lisboa", "Lisboa Oriente", "Lisboa Santa Apolonia", "Aeroporto de Lisboa Humberto Delgado");

        assertEquals("Lisboa stations are in correct order by latitude, then name", expectedOrder, lisboaStations);
    }

    // --------------------------------- Tests for AVL by Longitude ---------------------------------

    @Test
    public void testAvlByLongitudeIsNotNullOrEmpty() {
        assertNotNull("AVL by Longitude should not be null", avlByLongitude);
        assertFalse("AVL by Longitude should not be empty", avlByLongitude.isEmpty());
    }

    @Test
    public void testAvlByLongitudeContainsKnownStation() {
        double longitudeKey = -8.650815; // Santarem's longitude

        IndexNode<Double, Station> foundNode = avlByLongitude.find(new IndexNode<>(longitudeKey));

        assertNotNull("Search for longitude -8.650815 should return a node", foundNode);

        SortedSet<Station> foundSet = foundNode.getValues();
        assertNotNull("Node's value set should not be null", foundSet);
        assertFalse("The set for longitude -8.650815 should not be empty", foundSet.isEmpty());
        assertTrue("Set should contain 'Santarem'",
                foundSet.stream().anyMatch(s -> s.getName().equals("Santarem")));
    }

    @Test
    public void testAvlByLongitudeIsInCorrectOrder() {
        Iterable<IndexNode<Double, Station>> inOrderNodes = avlByLongitude.inOrder();
        double previousLongitude = -180.1; // Start below minimum

        for (IndexNode<Double, Station> node : inOrderNodes) {
            double currentLongitude = node.getKey();
            assertTrue("AVL by Longitude is not in correct key order. " + currentLongitude + " came after " + previousLongitude,
                    currentLongitude >= previousLongitude);
            previousLongitude = currentLongitude;
        }
    }

    @Test
    public void testAvlByLongitudeDoesNotContainNonExistentStation() {
        double longitudeKey = 0.0;
        IndexNode<Double, Station> foundNode = avlByLongitude.find(new IndexNode<>(longitudeKey));
        assertNull("Search for non-existent longitude 0.0 should return null", foundNode);
    }

    @Test
    public void testAvlByLongitudeDoesNotAddDuplicates() {
        double vianaLongitude = -8.831371;
        IndexNode<Double, Station> foundNode = avlByLongitude.find(new IndexNode<>(vianaLongitude));

        assertNotNull("Node for Viana do Castelo should not be null", foundNode);
        SortedSet<Station> vianaSet = foundNode.getValues();
        assertEquals("Set for longitude -8.831371 should contain ONLY 1 station", 1, vianaSet.size());
    }

    @Test
    public void testAvlByLongitudeOrderOfLisboaStations() {
        Iterable<IndexNode<Double, Station>> inOrderNodes = avlByLongitude.inOrder();
        List<String> lisboaStations = new ArrayList<>();

        for (IndexNode<Double, Station> node : inOrderNodes) {
            for (Station station : node.getValues()) {
                if (station.getName().contains("Lisboa")) {
                    lisboaStations.add(station.getName());
                }
            }
        }

        // AVL sorts by longitude key. All 4 stations have different longitudes.
        // -9.13... (Aeroporto)
        // -9.12... (Lisboa, Lisboa Oriente, Lisboa Santa Apolonia) - These 3 are grouped
        // The node for -9.122271 contains a TreeSet sorted by name.
        List<String> expectedOrder = List.of("Aeroporto de Lisboa Humberto Delgado", "Lisboa", "Lisboa Oriente", "Lisboa Santa Apolonia");

        assertEquals("Lisboa stations are in correct order by longitude, then name", expectedOrder, lisboaStations);
    }


    // --------------------------------- Tests for AVL by Timezone Group and Country -----------------

    @Test
    public void testAvlByTimezoneGroupCountryIsNotNullOrEmpty() {
        assertNotNull("AVL by Timezone Group and Country should not be null", avlByTimezoneGroupCountry);
        assertFalse("AVL by Timezone Group and Country should not be empty", avlByTimezoneGroupCountry.isEmpty());
    }

    @Test
    public void testAvlByTimezoneGroupCountryContainsKnownStation() {
        TimezoneCountryKey searchKey = new TimezoneCountryKey("WET/GMT", "PT");
        IndexNode<TimezoneCountryKey, Station> foundNode = avlByTimezoneGroupCountry.find(new IndexNode<>(searchKey));

        assertNotNull("Search for key 'WET/GMT', 'PT' should return a node", foundNode);
        SortedSet<Station> foundSet = foundNode.getValues();
        assertNotNull("Node's value set should not be null", foundSet);
        assertFalse("The set for 'WET/GMT', 'PT' should not be empty", foundSet.isEmpty());

        boolean santaremFound = foundSet.stream()
                .anyMatch(s -> s.getName().equals("Santarem"));
        assertTrue("The set for 'WET/GMT', 'PT' should contain 'Santarem'", santaremFound);
    }

    @Test
    public void testAvlByTimezoneGroupCountryDoesNotContainNonExistentStation() {
        TimezoneCountryKey searchKey = new TimezoneCountryKey("N/A", "XX");
        IndexNode<TimezoneCountryKey, Station> foundNode = avlByTimezoneGroupCountry.find(new IndexNode<>(searchKey));
        assertNull("Search for non-existent key 'N/A', 'XX' should return null", foundNode);
    }

    @Test
    public void testAvlByTimezoneGroupCountryGroupsMultipleStations() {
        TimezoneCountryKey frKey = new TimezoneCountryKey("CET", "FR");
        IndexNode<TimezoneCountryKey, Station> foundNode = avlByTimezoneGroupCountry.find(new IndexNode<>(frKey));

        assertNotNull("Node for 'CET', 'FR' should not be null", foundNode);
        SortedSet<Station> frSet = foundNode.getValues();
        assertEquals("Set for 'CET', 'FR' should contain 5 stations", 5, frSet.size());
    }

    @Test
    public void testAvlByTimezoneGroupCountryDoesNotAddDuplicates() {
        TimezoneCountryKey ptKey = new TimezoneCountryKey("WET/GMT", "PT");
        IndexNode<TimezoneCountryKey, Station> foundNode = avlByTimezoneGroupCountry.find(new IndexNode<>(ptKey));

        assertNotNull("Node for 'WET/GMT', 'PT' should not be null", foundNode);
        SortedSet<Station> ptSet = foundNode.getValues();
        assertNotNull("Set for 'WET/GMT', 'PT' should not be null", ptSet);

        // data set is presented with duplicate "Viana do Castelo" entries
        int itemCount = 0;
        for (Station s : ptSet) {
            if (s.getName().equalsIgnoreCase("Viana do Castelo")) {
                itemCount++;
            }
        }
        assertEquals("Set for 'WET/GMT', 'PT' should contain 'Viana do Castelo' only once", 1, itemCount);
    }

    @Test
    public void testAvlByTimezoneGroupCountryIsInCorrectOrder() {
        Iterable<IndexNode<TimezoneCountryKey, Station>> inOrderNodes = avlByTimezoneGroupCountry.inOrder();

        TimezoneCountryKey previousKey = new TimezoneCountryKey("", ""); // Smallest possible key

        for (IndexNode<TimezoneCountryKey, Station> node : inOrderNodes) {
            TimezoneCountryKey currentKey = node.getKey();

            assertTrue("AVL by Timezone/Country is not in correct key order. " + currentKey + " came after " + previousKey,
                    currentKey.compareTo(previousKey) >= 0);

            SortedSet<Station> stationSet = node.getValues();
            assertTrue("All stations in the set must have the same key",
                    stationSet.stream().allMatch(st -> st.getTimeZoneGroup().equals(currentKey.getTimeZoneGroup()) &&
                            st.getCountry().equals(currentKey.getCountry())));

            previousKey = currentKey;
        }
    }

    @Test
    public void testAvlByTimezoneGroupCountryOrderOfLisboaStations() {
        TimezoneCountryKey ptKey = new TimezoneCountryKey("WET/GMT", "PT");
        IndexNode<TimezoneCountryKey, Station> foundNode = avlByTimezoneGroupCountry.find(new IndexNode<>(ptKey));

        assertNotNull("Node for 'WET/GMT', 'PT' should not be null", foundNode);
        SortedSet<Station> ptSet = foundNode.getValues();

        //filter for Lisboa stations and collect names
        List<String> lisboaStations = ptSet.stream()
                .filter(s -> s.getName().contains("Lisboa"))
                .map(Station::getName)
                .collect(Collectors.toList());

        // The order is guaranteed alphabetical due to the TreeSet
        List<String> expectedOrder = List.of(
                "Aeroporto de Lisboa Humberto Delgado",
                "Lisboa",
                "Lisboa Oriente",
                "Lisboa Santa Apolonia"
        );

        assertEquals("Lisboa stations are in correct alphabetical order within their key's set",
                expectedOrder, lisboaStations);
    }

    @Test
    public void testAvlByTimezoneGroupCountryOrderOfCountries() {
        Iterable<IndexNode<TimezoneCountryKey, Station>> inOrderNodes = avlByTimezoneGroupCountry.inOrder();

        List<String> keyOrder = new ArrayList<>();

        for (IndexNode<TimezoneCountryKey, Station> node : inOrderNodes) {
            // Get key from the node itself
            TimezoneCountryKey key = node.getKey();
            String keyString = key.getTimeZoneGroup() + "|" + key.getCountry();
            keyOrder.add(keyString);
        }

        List<String> expectedKeyOrder = List.of(
                "CET|FR",
                "EET|BG",
                "FET|BY",
                "FET|RU",
                "WET/GMT|PT"
        );

        assertEquals("The keys (Group|Country) are sorted correctly", expectedKeyOrder, keyOrder);
    }

    //----------------------------------- Helper Methods ------------------------------------------------------------



    /**

     * Loads and returns a list of all station data.

     * <p>

     * Each station is represented by a String array.

     *

     * @return a List<String[]> containing the data of all stations.

     */



    public static List<String[]> loadStationsList() {



        List<String[]> stations = new ArrayList<>();





//Station with invalid latitude



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Latitude", "90.001", "0", "false", "false", "true"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Latitude2", "-90.001", "0", "false", "false", "true"});





//Station with invalid longitude



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Longitude", "0", "-180.0001", "false", "false", "true"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Longitude2", "0", "180.0001", "false", "false", "true"});





//Station with missing name



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "", "38.774167", "-9.139999", "false", "false", "true"});





//Station with missing country



        stations.add(new String[]{"", "Europe/Lisbon", "WET/GMT", "NoCountry", "38.774167", "-9.139999", "false", "false", "true"});





//Station with missing timezone



        stations.add(new String[]{"PT", "", "WET/GMT", "NoTimezone", "38.774167", "-9.139999", "false", "false", "true"});





//Station with missing timezone group



        stations.add(new String[]{"PT", "Europe/Lisbon", "", "NoTimezoneGroup", "38.774167", "-9.139999", "false", "false", "true"});





//Station with missing boolean fields





        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "NoBooleans", "38.774167", "-9.139999", "", "", ""});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "NoBooleans2", "38.774167", "-9.139999", "true", "", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "NoBooleans3", "38.774167", "-9.139999", "false", "true", ""});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "NoBooleans4", "38.774167", "-9.139999", "", "false", "true"});





// Valid stations



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Pinhel", "", "", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Vila Franca das Naves", "40.724541", "-7.258357", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Mangualde", "40.58662", "-7.760225", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Santa Comba Dao", "40.3974501", "-8.1297273", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Luso Bucaco", "40.390196", "-8.385011", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Pombal", "39.91642", "-8.630174", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Santarem", "39.298988", "-8.650815", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Pampilhosa", "40.338302", "-8.431162", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Nelas", "40.53023", "-7.849785", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Ovar", "", "", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Cerdeira", "", "", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Viana do Castelo", "41.695268", "-8.831371", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Abrantes", "39.440351", "-8.194683", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Torre", "", "", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Marvao Beira", "39.449421", "-7.368359", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Figueira da Foz", "40.14834", "-8.848336", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Caldas da Rainha", "39.4048977", "-9.135404", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Gaia", "", "", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Gouveia", "", "", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Fatima", "39.653566", "-8.493556", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Marvao Beira", "", "", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Vila Nova de Gaia", "41.129667", "-8.620188", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Lisboa Santa Apolonia", "38.71387", "-9.122271", "false", "true", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Porto Campanha", "41.148823", "-8.584932", "false", "true", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Barcelos", "41.537085", "-8.609229", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Fundao", "40.137963", "-7.5010773", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Lagos", "37.108265", "-8.671143", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Lisboa Terreiro do Paco", "", "", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Portimao", "37.13856", "-8.53775", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Vila Real de San Antonio Guad", "37.19979", "-7.421566", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Beja", "38.009623", "-7.858997", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Valenca", "42.024705", "-8.63928", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Valenca", "", "", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Celorico da Beira", "40.6335005", "-7.3927217", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Leiria", "39.756582", "-8.827845", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Aveiro", "40.643468", "-8.640507", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Braga", "41.548155", "-8.434446", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Coimbra", "40.210556", "-8.434075", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Castelo Branco", "39.817868", "-7.491744", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Cacem", "", "", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Covilha", "40.27708", "-7.49605", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Espinho", "41.006171", "-8.644496", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Entroncamento", "39.461665", "-8.473888", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Estarreja", "", "", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Faro", "37.019187", "-7.940261", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Fatima", "", "", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Guarda", "40.552407", "-7.239831", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Lisboa", "38.71387", "-9.122271", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Lisboa Oriente", "38.71387", "-9.122271", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Nine", "41.454897", "-8.544525", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Pocinho", "", "", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Regua", "41.158528", "-7.783845", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Tua", "", "", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Tunes", "", "", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Torres Vedras", "39.092739", "-9.265706", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Vilar Formoso", "40.606144", "-6.82915", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Coimbra-B", "40.224733", "-8.440337", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Albufeira", "37.128685", "-8.232824", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Alfarelos", "40.164918", "-8.634678", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Cascais", "38.700889", "-9.417746", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Elvas", "38.895453", "-7.1421", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Estoril", "38.703245", "-9.398428", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Setubal", "38.530553", "-8.885063", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Silves", "37.1756", "-8.440466", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Sintra", "38.799168", "-9.385367", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Tomar", "39.598723", "-8.412977", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Viana do Castelo", "41.695268", "-8.831371", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Porto", "41.1494", "-8.6108", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Albergaria-a-Velha", "40.6894236", "-8.4796655", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Amarante", "41.2696357", "-8.0826488", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Braganca", "41.8061131", "-6.756738", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Chaves", "41.740292", "-7.465813", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Esposende", "41.5309169", "-8.7805652", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Fafe", "41.4512581", "-8.1708837", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Felgueiras", "41.3664104", "-8.1971968", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Fornos de Algodres", "40.6201957", "-7.5395507", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Grandola", "38.1762557", "-8.5662971", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Guimaraes", "41.44253", "-8.2917857", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Lixa", "41.3210679", "-8.14167", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Lourosa", "40.9881883", "-8.5450532", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Macedo de Cavaleiros", "41.5153524", "-6.8779926", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Mirandela", "41.4853528", "-7.1809111", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Moita da Serra", "40.2789756", "-8.0916055", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Mortagua", "40.3968539", "-8.2325058", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Murca", "41.410051", "-7.4489531", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Oliveira de Azemeis", "40.8383176", "-8.4781393", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Oliveira do Hospital", "40.3608614", "-7.8622032", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Pedras Salgadas", "41.5417264", "-7.5908143", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Penafiel Estacao", "41.20291", "-8.287636", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Ribeira de Pena", "41.5199011", "-7.793851", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Seia", "40.4148619", "-7.707845", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Sao Joao da Madeira", "40.9005238", "-8.4906716", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Taipas", "41.4867092", "-8.3423937", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Tavira", "37.1335906", "-7.6430019", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Tondela", "40.5168388", "-8.0800471", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Vagos", "40.5550403", "-8.684011", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Vila Pouca de Aguiar", "41.5002387", "-7.6432318", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Vila Real", "41.3010351", "-7.7422354", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Viseu", "40.6565861", "-7.9124712", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Ginjal (Belmonte)", "40.36623", "-7.35269", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Ourem", "39.6564974", "-8.5773408", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Ilhavo", "40.602309", "-8.672371", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Agueda", "40.5772", "-8.44442", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Alcobaca", "39.55223", "-8.9775", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Aldeia da Ponte", "40.4136059", "-6.86954100000003", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Alfaiates", "40.3912278", "-6.9134957", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Arco de Baulhe", "41.48527", "-7.96082", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Arcos de Valdevez", "41.84668", "-8.41905", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Bombarral", "39.26723", "-9.15795", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Boticas", "41.68987", "-7.66594", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Cacarelhos", "41.55827", "-6.43337", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Caminha", "41.87704", "-8.83876", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Carcao", "41.5919226", "-6.58799150000004", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Carrazeda de Ansiaes", "41.2424538", "-7.3078154", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Castro Verde", "37.69828", "-8.08581", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Cerdeirinhas", "41.3422691", "-8.02831760000004", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Coelhoso", "41.65351", "-6.66657", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Estremoz", "38.84432", "-7.58585", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Evora", "38.56667", "-7.9", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Freixo", "41.16705", "-8.14467", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Freixo de Espada A Cinta", "41.0929184", "-6.8097992", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Izeda", "41.5683", "-6.72017", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Loule", "37.13772", "-8.01968", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Miranda do Douro", "41.4995412", "-6.27123110000002", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Mogadouro", "41.34034", "-6.71187", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Moimenta da Beira", "40.98383", "-7.61765", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Monsanto", "40.0388745", "-7.115065", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Montalegre", "41.82357", "-7.78971", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Montemor-o-Novo", "38.6472831", "-8.2122888", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Moura", "38.1401", "-7.44856", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Nisa", "39.51667", "-7.65", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Olhao", "37.0286", "-7.8411", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Paradinha", "41.00772", "-7.60602", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Paredes de Coura", "41.91012", "-8.56094", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Ponte da Barca", "41.80451", "-8.41554", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Ponte do Lima", "41.76719", "-8.58393", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Portalegre", "39.29379", "-7.43122", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Povoa de Varzim", "41.3803685", "-8.7609294", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Povoa do Lanhoso", "41.5763783", "-8.27029360000006", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Quintanilha", "41.75006", "-6.57069", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Sabugal", "40.35127", "-7.09104", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Santulhao", "41.5639726", "-6.62296919999994", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Sao Bartolomeu de Messines", "37.2568841", "-8.2862187", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Serpa", "37.94581", "-7.59754", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Torre de Moncorvo", "41.1742164", "-7.0534405", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Trancoso", "40.78329", "-7.35016", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Valpacos", "41.608716", "-7.3109056", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Venda Nova", "38.7553352", "-9.22026", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Vidago", "41.64013", "-7.57175", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Vidigueira", "38.20995", "-7.8005", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Vieira do Minho", "41.63292", "-8.14252", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Vila da Ponte", "40.91868", "-7.50999", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Vila Flor", "41.3082814", "-7.1534675", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Vila Nova da Cerveira", "41.94118", "-8.7423", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Vila Pouca", "41.6544516", "-8.37846200000001", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Vila Praia de Ancora", "41.81098", "-8.85255", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Vimioso", "41.58473", "-6.52767", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Anadia", "40.43841", "-8.43352", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Duas Igrejas (Miranda do Douro)", "41.4735252", "-6.3562701", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Ferreiras", "37.1270988", "-8.2439177", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Lagoa", "37.1356631", "-8.4517228", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Lamego", "41.09741", "-7.80991", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Mealhada", "40.37806", "-8.44991", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Melgaco", "42.11337", "-8.26016", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Moncao", "42.0771855", "-8.4819441", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Nave", "40.3964708", "-6.9760193", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Rio Tinto", "41.1811059", "-8.565452", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Santana (Serpa)", "37.965507", "-7.628828", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Sendim", "41.38567", "-8.18401", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Torres Novas", "39.48114", "-8.53949", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Vila Cova de Lixa", "41.3238028", "-8.14665930000001", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Funchal", "32.6474357", "-16.92000440000004", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Aeroporto de Lisboa Humberto Delgado", "38.7693277", "-9.128510400000035", "false", "false", "true"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Porto Airport", "41.23390910000001", "-8.67021590000002", "false", "false", "true"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Funchal Madeira Airport", "32.693171", "-16.775314", "false", "false", "true"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Santa Maria da Feira", "40.925623", "-8.560714", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Faro Airport", "37.0175956", "-7.96972", "false", "false", "true"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Arcozelo", "41.535139089997", "-8.60669789264739", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Malhadas", "41.54473", "-6.328016", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Santana (Figueira da Foz)", "40.1992155", "-8.7205877", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Belmonte", "40.3598503", "-7.3481786", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Duas Igrejas (Paredes)", "41.2404041", "-8.37602140000001", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Almada", "38.6765238", "-9.1651047", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Porto Sao Bento", "41.145564", "-8.610321", "false", "true", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Vinhais", "41.830313", "-7.011163", "true", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Rossas", "41.664816", "-6.829615", "false", "false", "false"});



        stations.add(new String[]{"PT", "Europe/Lisbon", "WET/GMT", "Luzern Bahnhofquai", "47.051329", "8.310221", "false", "false", "false"});



        stations.add(new String[]{"RU", "Europe/Moscow", "FET", "Smolensk", "54.777369", "32.027504", "false", "false", "false"});



        stations.add(new String[]{"BY", "Europe/Minsk", "FET", "Minsk", "53.868712", "27.651025", "true", "false", "false"});



        stations.add(new String[]{"BY", "Europe/Minsk", "FET", "Brest-Centralnyi", "52.100529", "23.680661", "false", "false", "false"});



        stations.add(new String[]{"RU", "Europe/Moscow", "FET", "Moskva Belorusskaya", "55.777223", "37.581826", "false", "false", "false"});



        stations.add(new String[]{"RU", "Europe/Moscow", "FET", "Moskva Kievskaia", "55.742963", "37.566774", "false", "true", "false"});



        stations.add(new String[]{"FR", "Europe/Paris", "CET", "Chateau-Arnoux-St-Auban", "44.08179", "6.001625", "true", "false", "false"});



        stations.add(new String[]{"FR", "Europe/Paris", "CET", "Chateau-Arnoux-St-Auban", "44.0615651", "5.9973734", "false", "true", "false"});



        stations.add(new String[]{"FR", "Europe/Paris", "CET", "Chateau-Arnoux Mairie", "44.063863", "6.011248", "false", "false", "false"});



        stations.add(new String[]{"FR", "Europe/Paris", "CET", "Digne-les-Bains", "44.35", "6.35", "true", "false", "false"});



        stations.add(new String[]{"FR", "Europe/Paris", "CET", "Digne-les-Bains", "44.088710133980605", "6.222982406616211", "false", "true", "false"});



        stations.add(new String[]{"BG", "Europe/Sofia", "EET", "Pazardzhik", "42.169953", "24.320879", "false", "false", "false"});



        stations.add(new String[]{"BG", "Europe/Sofia", "EET", "Plovdiv", "42.134464", "24.741522", "false", "false", "false"});



        stations.add(new String[]{"BG", "Europe/Sofia", "EET", "Svilengrad", "41.774192", "26.144242", "false", "false", "false"});



        stations.add(new String[]{"BG", "Europe/Sofia", "EET", "Burgas", "42.491019", "27.472722", "false", "false", "false"});



        stations.add(new String[]{"BG", "Europe/Sofia", "EET", "Gorna Orjahovica", "43.139511", "25.68183", "false", "false", "false"});





        return stations;



    }
}