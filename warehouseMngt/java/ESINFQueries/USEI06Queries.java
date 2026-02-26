package ESINFQueries;

import domain.Station;
import domain.Stations;

import java.util.ArrayList;
import java.util.List;
import java.util.SortedSet;

public class USEI06Queries {
    static Stations stations;

    public static void main(String[] args) {
        setUp();

        //create a 1 sec delay to separate setup output from query outputs
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("\n".repeat(20));

        // --- Query 1: Exact search (Latitude) ---
        // DataSet has 3 stations with Latitude 38.71387: Lisboa, Lisboa Oriente, Lisboa Santa Apolónia
        // This query validates if all 3 are returned, and ordered by name (by the TreeSet)
        System.out.printf("Query 1 - Get stations by Latitude 38.71387:\n");
        System.out.printf("-------------------------------------------\n");
        System.out.printf("Expected Result: Lisboa, Lisboa Oriente, Lisboa Santa Apolónia\n");
        System.out.printf("-------------------------------------------\n");
        // This method works, as it returns the SortedSet from the found IndexNode
        SortedSet<Station> stationsByLat = stations.findStationsByLatitude(38.71387);
        if (stationsByLat != null) {
            for (Station s : stationsByLat) {
                System.out.printf("Station: %s (Lat: %f)\n", s.getName(), s.getLatitude());
            }
        } else {
            System.out.println("No stations found for this latitude.");
        }
        System.out.printf("\n".repeat(3));

        // --- Query 2: Exact search (Longitude) ---
        // DataSet has 2 identical "Viana do Castelo" entries.
        // This query validates if only 1 is returned (duplicate handling by TreeSet)
        System.out.printf("Query 2 - Get stations by Longitude -8.831371:\n");
        System.out.printf("-------------------------------------------\n");
        System.out.printf("Expected Result: Viana do Castelo\n");
        System.out.printf("-------------------------------------------\n");
        SortedSet<Station> stationsByLong = stations.findStationsByLongitude(-8.831371);
        if (stationsByLong != null) {
            for (Station s : stationsByLong) {
                System.out.printf("Station: %s (Long: %f)\n", s.getName(), s.getLongitude());
            }
        } else {
            System.out.println("No stations found for this longitude.");
        }
        System.out.printf("\n".repeat(3));

        // --- Query 3: Exact search (Composite Key) ---
        // DataSet has 5 stations in TimezoneGroup CET and Country FR
        System.out.printf("Query 3 - Get stations by TimezoneGroup 'CET' and Country 'FR':\n");
        System.out.printf("-------------------------------------------\n");
        System.out.printf("Expected Result: Chateau-Arnoux Mairie, Chateau-Arnoux-St-Auban, Chateau-Arnoux-St-Auban, Digne-les-Bains, Digne-les-Bains\n");
        System.out.printf("-------------------------------------------\n");
        SortedSet<Station> stationsByTZCtry = stations.findStationsByTimezoneGroupandCountry("CET", "FR");
        if (stationsByTZCtry != null) {
            for (Station s : stationsByTZCtry) {
                System.out.printf("Station: %s (TZG: %s, Country: %s)\n", s.getName(), s.getTimeZoneGroup(), s.getCountry());
            }
        } else {
            System.out.println("No stations found for this key.");
        }
        System.out.printf("\n".repeat(3));

        // --- Query 4: Range search (Latitude) ---
        // DataSet has 8 stations with latitude between 40.1 and 40.3 (inclusive)
        System.out.printf("Query 4 - Get stations by Latitude Range (40.1 to 40.3):\n");
        System.out.printf("----------------------------------------------------------\n");
        System.out.printf("Expected Result: 8 stations (Fundao, Figueira da Foz, Alfarelos, Santana, Coimbra, Coimbra-B, Covilhã, Moita da Serra.)\n");
        System.out.printf("----------------------------------------------------------\n");

        // MODIFIED: The ...Range() methods now return a simple List<Station>
        List<Station> stationsInRange = stations.findStationsByLatitudeRange(40.1, 40.3);

        // MODIFIED: We only need one loop now, over the flattened list.
        for (Station s : stationsInRange) {
            System.out.printf("Station: %s (Lat: %f)\n", s.getName(), s.getLatitude());
        }
        System.out.println();
        System.out.printf("Total stations found: %d\n", stationsInRange.size());
        System.out.printf("\n".repeat(3));

        // --- Query 5: Range search (Longitude) ---
        // DataSet has 11 stations with Longitude between -8.45 and -8.41 (inclusive)
        System.out.printf("Query 5 - Get stations by Longitude Range (-8.45 to -8.41):\n");
        System.out.printf("-------------------------------------------------------------\n");
        System.out.printf("Expected Result: 11 stations (Mealhada, Agueda, Silves, Coimbra-B, Braga, Coimbra, Anadia, Pampilhosa, Arcos de Valdevez, Ponte da Barca, Tomar)\n");
        System.out.printf("-------------------------------------------------------------\n");

        // MODIFIED: The ...Range() methods now return a simple List<Station>
        List<Station> stationsInRange2 = stations.findStationsByLongitudeRange(-8.45, -8.41);

        // MODIFIED: We only need one loop now.
        for (Station s : stationsInRange2) {
            System.out.printf("Station: %-25s (Lon: %f)\n", s.getName(), s.getLongitude());
        }
        System.out.println();
        System.out.printf("Total stations found: %d\n", stationsInRange2.size());
        System.out.printf("\n".repeat(3));
    }

    /**
     * Helper method to load data into the static 'stations' variable.
     */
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
            System.err.println("Completed loading stations with " + errorCount + " invalid records.");
        } else {
            System.out.println("All stations loaded successfully without errors.");
        }
        System.out.println();
    }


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
