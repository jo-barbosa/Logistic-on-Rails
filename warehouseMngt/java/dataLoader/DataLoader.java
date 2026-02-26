package dataLoader;

import domain.*;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class DataLoader {
    private Wagons wagons;
    private Items items;
    private Orders orders;
    private Returns returns;
    private Warehouses warehouses;
    private Stations stations;
    private String itemsFilePath = "input/items.csv";
    private String wagonsFilePath = "input/wagons.csv";
    private String ordersFilePath = "input/orders.csv";
    private String returnsFilePath = "input/returns.csv";
    private String baysFilePath = "input/bays.csv";
    private String orderLinesFilePath = "input/order_lines.csv";
    private String stationsFilePath = "input/train_stations_europe.csv";
    private String stationVertexFilePath = "input/station_vertex.csv";
    private String lineEdgeFilePath = "input/line_edge.csv";

    public DataLoader() {
        this.wagons = new Wagons();
        this.items = new Items();
        this.orders = new Orders();
        this.returns = new Returns();
        this.warehouses = new Warehouses();
        this.stations = new Stations();
    }


    private void loadWagons() {
        try (BufferedReader br = new BufferedReader(new FileReader(wagonsFilePath))) {
            String line;
            // ignore header
            br.readLine();
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] values = line.split(",");
                try {
                    String wagonSKU = values[2];
                    if (!items.containsSKU(wagonSKU)) {
                        throw new IllegalArgumentException("Wagon SKU " + wagonSKU + " not found in items.");
                    }
                    wagons.loadWagon(values);
                } catch (IllegalArgumentException e) {
                    System.err.println("Error loading wagon - " + e.getMessage());
                } catch (Exception e) {
                    System.err.println("Unexpected error loading wagon - " + e.getMessage());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadWarehouses() {
        try (BufferedReader br = new BufferedReader(new FileReader(baysFilePath))) {
            String line;
            // ignore header
            br.readLine();
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] values = line.split(";");
                try {
                    String warehouseId = values[0];
                    Warehouse warehouse = warehouses.getOrCreateWarehouse(warehouseId);

                    warehouse.loadBay(values);
                } catch (IllegalArgumentException e) {
                    System.err.println("Error loading bay - " + e.getMessage());
                } catch (IndexOutOfBoundsException e) {
                    System.err.println("Error loading bay - insufficient data fields.");
                } catch (Exception e) {
                    System.err.println("Unexpected error loading bay - " + e.getMessage());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadItems() {
        try (BufferedReader br = new BufferedReader(new FileReader(itemsFilePath))) {
            String line;
            // ignore header
            br.readLine();
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] values = line.split(",");
                try {
                    items.loadItem(values);
                } catch (IllegalArgumentException e) {
                    System.err.println("Error loading item - " + e.getMessage());
                } catch (Exception e) {
                    System.err.println("Unexpected error loading item - " + e.getMessage());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadOrders() {
        try (BufferedReader reader = new BufferedReader(new FileReader(ordersFilePath))) {
            String line;
            // Skip header
            reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] orderData = line.split("[,;]");
                try {
                    orders.loadOrder(orderData);
                } catch (IllegalArgumentException e) {
                    System.err.println("Error loading order - " + e.getMessage());
                }

            }
        } catch (IOException e) {
            System.err.println("Error reading order CSV: " + e.getMessage());
        }
    }

    private void LoadOrderLines() {
        try (BufferedReader reader = new BufferedReader(new FileReader(orderLinesFilePath))) {
            String line;
            // Skip header
            reader.readLine();

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) continue;

                try {

                    String[] orderLineData = line.split("[,;]");
                    if (orderLineData.length < 3) {
                        throw new IllegalArgumentException("Malformed orderLine info: expected at least 3 fields, got " + orderLineData.length);
                    }

                    String orderId = orderLineData[0];
                    String lineNo = orderLineData[1];
                    String SKU = orderLineData[2];


                    if (!(items.containsSKU(SKU)))
                        throw new IllegalArgumentException(orderId + ": LineNo " + lineNo + " invalid SKU.");

                    orders.loadOrderLine(orderLineData);
                } catch (IllegalArgumentException e) {
                    System.err.println("Error reading orderLine " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.err.println("Error reading orderLine CSV: " + e.getMessage());
        }
    }

    private void loadReturns() {
        try (BufferedReader br = new BufferedReader(new FileReader(returnsFilePath))) {
            String line;
            // ignore header
            br.readLine();
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] values = line.split(",");
                try {
                    String returnSKU = values[1];
                    if (!items.containsSKU(returnSKU)) {
                        throw new IllegalArgumentException("Return SKU " + returnSKU + " not found in items.");
                    }
                    returns.loadReturn(values);
                } catch (IllegalArgumentException e) {
                    System.err.println("Error loading return - " + e.getMessage());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public void loadStations() {
        try (BufferedReader br = new BufferedReader(new FileReader(stationsFilePath))) {
            String line;
            // ignore header
            br.readLine();
            while ((line = br.readLine()) != null) {

                if (line.isBlank()) continue;
                String[] values = line.split("[,;]");
                //-------------------------------------------------------------
                //we need to handle detected error in station data
                String[] correctedValues = new String[9];
                correctedValues[0] = values[0]; //name
                for (var i = 1; i < values.length; i++) {
                    if (i == 1) {
                        //remove extra quotes from time zone field
                        correctedValues[i] = values[i].replace("\"", "").replace("(", "").replace("'", "").trim();
                    } else if (i == 2) {
                        //do nothing, skip faulty field
                        continue;
                    }else{
                        correctedValues[i-1] = values[i];
                    }
                }
                //-------------------------------------------------------------
                try{
                    stations.loadStation(correctedValues);
                } catch (IllegalArgumentException e) {
                    System.err.println("Error loading station - " + e.getMessage());
                }


            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println();

        stations.bulkBuildKDTree();

    }

    private void loadStationVertices() {
        try (BufferedReader reader = new BufferedReader(new FileReader(stationVertexFilePath))) {
            String line;
            reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] stationVertexData = line.split("[,;]");
                try {
                    stations.loadStationVertex(stationVertexData);
                } catch (IllegalArgumentException e) {
                    System.err.println("Error loading station vertex - " + e.getMessage());
                }

            }
        } catch (IOException e) {
            System.err.println("Error reading station vertex CSV: " + e.getMessage());
        }
    }

    private void loadStationEdges() {
        try (BufferedReader reader = new BufferedReader((new FileReader(lineEdgeFilePath)))) {
            String line;
            reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] stationEdgeData = line.split("[,;]");
                try {
                    stations.loadLineEdge(stationEdgeData);
                } catch (IllegalArgumentException e) {
                    System.err.println("Error loading line edge - " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading line edge CSV: " + e.getMessage());
        }
    }

    public void loadDataFromCSV() {
        loadItems();
        loadWagons();
        loadReturns();
        loadWarehouses();
        loadOrders();
        LoadOrderLines();
        loadStations();
        loadStationVertices();
        loadStationEdges();
    }


    public Wagons getWagons() {
        return wagons;
    }

    public Items getItems() {
        return items;
    }

    public Orders getOrders() {
        return orders;
    }

    public Returns getReturns() {
        return returns;
    }

    public Warehouses getWarehouses() {
        return warehouses;
    }

    public Stations getStations() {
        return stations;
    }

//    public static void main(String[] args) {
//        DataLoader loader = new DataLoader();
//        loader.loadStations();
//    }
}
