package uiFM;

import controllerFM.AssembleAndAssignTrainToRouteController;
import domain.Pair;
import dtoFM.*;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * GUI Controller for the "Assemble and Assign Train to Route" use case.
 * This follows the same pattern as PlanARouteGUIController.
 */
public class AssembleAndAssignTrainToRouteGUIController {

    private AppGUI app;
    private AssembleAndAssignTrainToRouteController controller;

    // --- FXML Components ---
    @FXML private Label lblStatus;
    @FXML private Label lblRouteInfo;
    @FXML private Label lblTrainInfo;

    // Route selection
    @FXML private TableView<PlannedRouteEntry> tableRoutes;
    @FXML private TableColumn<PlannedRouteEntry, Number> colRouteId;
    @FXML private TableColumn<PlannedRouteEntry, String> colRouteDescription;

    // Train selection
    @FXML private TableView<TrainEntry> tableTrains;
    @FXML private TableColumn<TrainEntry, Number> colTrainId;
    @FXML private TableColumn<TrainEntry, String> colTrainCode;
    @FXML private TableColumn<TrainEntry, Number> colTrainMaxLength;

    // Free Locomotives
    @FXML private TableView<LocomotiveEntry> tableFreeLocos;
    @FXML private TableColumn<LocomotiveEntry, Number> colFreeLocoId;
    @FXML private TableColumn<LocomotiveEntry, String> colFreeLocoName;
    @FXML private TableColumn<LocomotiveEntry, Number> colFreeLocoPower;
    @FXML private TableColumn<LocomotiveEntry, Number> colFreeLocoLength;
    @FXML private TableColumn<LocomotiveEntry, Number> colFreeLocoWeight;
    @FXML private TableColumn<LocomotiveEntry, Number> colFreeLocoTraction;

    // In-Transit Locomotives
    @FXML private ListView<String> listInTransitLocos;

    // Required Wagons
    @FXML private TableView<WagonEntry> tableRequiredWagons;
    @FXML private TableColumn<WagonEntry, Number> colWagonId;
    @FXML private TableColumn<WagonEntry, String> colWagonStation;
    @FXML private TableColumn<WagonEntry, Number> colWagonDistance;
    @FXML private TableColumn<WagonEntry, String> colWagonDescription;

    // In-Transit Freight Wagons
    @FXML private ListView<String> listInTransitWagons;

    // Selected Locomotives Display
    @FXML private ListView<String> listSelectedLocos;

    // --- Inner classes for table entries ---

    public static class PlannedRouteEntry {
        private final PlannedRouteDTO route;

        public PlannedRouteEntry(PlannedRouteDTO route) {
            this.route = route;
        }

        public PlannedRouteDTO getRoute() { return route; }
    }

    public static class TrainEntry {
        private final TrainDTO train;

        public TrainEntry(TrainDTO train) {
            this.train = train;
        }

        public TrainDTO getTrain() { return train; }
    }

    public static class LocomotiveEntry {
        private final LocomotiveDTO locomotive;

        public LocomotiveEntry(LocomotiveDTO locomotive) {
            this.locomotive = locomotive;
        }

        public LocomotiveDTO getLocomotive() { return locomotive; }
    }

    public static class WagonEntry {
        private final FreightWagonDTO wagon;
        private final StationDTO station;
        private final double distance;

        public WagonEntry(FreightWagonDTO wagon, StationDTO station, double distance) {
            this.wagon = wagon;
            this.station = station;
            this.distance = distance;
        }

        public FreightWagonDTO getWagon() { return wagon; }
        public StationDTO getStation() { return station; }
        public double getDistance() { return distance; }
    }

    // --- Initialization ---

    public void setApp(AppGUI app) {
        this.app = app;
    }

    @FXML
    public void initialize() {
        try {
            // Initialize controller
            this.controller = new AssembleAndAssignTrainToRouteController();

            // Configure table columns
            setupTableColumns();

            // Load initial data
            refreshAllData();

            lblStatus.setText("Ready. Step 1: Select route → Step 2: Select train → Step 3: Add locomotives → Step 4: Save.");

        } catch (Exception e) {
            lblStatus.setText("Error initializing: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setupTableColumns() {
        // Route table
        colRouteId.setCellValueFactory(cell ->
            new SimpleIntegerProperty(cell.getValue().getRoute().getPlannedRouteId()));
        colRouteDescription.setCellValueFactory(cell ->
            new SimpleStringProperty(safeToString(cell.getValue().getRoute())));

        // Train table
        colTrainId.setCellValueFactory(cell ->
            new SimpleIntegerProperty(cell.getValue().getTrain().getTrainId()));
        colTrainCode.setCellValueFactory(cell ->
            new SimpleStringProperty(cell.getValue().getTrain().getCode()));
        colTrainMaxLength.setCellValueFactory(cell ->
            new SimpleDoubleProperty(cell.getValue().getTrain().getMaxLength()));

        // Free locomotives table
        colFreeLocoId.setCellValueFactory(cell ->
            new SimpleIntegerProperty(cell.getValue().getLocomotive().getLocomotiveId()));
        colFreeLocoName.setCellValueFactory(cell -> {
            String name = cell.getValue().getLocomotive().getName();
            return new SimpleStringProperty(name != null && !name.isBlank() ? name : "N/A");
        });
        colFreeLocoPower.setCellValueFactory(cell ->
            new SimpleDoubleProperty(cell.getValue().getLocomotive().getPowerKw()));
        colFreeLocoLength.setCellValueFactory(cell ->
            new SimpleDoubleProperty(cell.getValue().getLocomotive().getLengthM()));
        colFreeLocoWeight.setCellValueFactory(cell ->
            new SimpleDoubleProperty(cell.getValue().getLocomotive().getTotalWeightT()));
        colFreeLocoTraction.setCellValueFactory(cell ->
            new SimpleDoubleProperty(cell.getValue().getLocomotive().getTractionKN()));

        // Required wagons table
        colWagonId.setCellValueFactory(cell ->
            new SimpleIntegerProperty(cell.getValue().getWagon().getFreightWagonId()));
        colWagonStation.setCellValueFactory(cell ->
            new SimpleStringProperty(safeToString(cell.getValue().getStation())));
        colWagonDistance.setCellValueFactory(cell ->
            new SimpleDoubleProperty(cell.getValue().getDistance()));
        colWagonDescription.setCellValueFactory(cell ->
            new SimpleStringProperty(safeToString(cell.getValue().getWagon())));
    }

    // --- Button Actions ---

    @FXML
    public void handleSelectRoute() {
        PlannedRouteEntry selected = tableRoutes.getSelectionModel().getSelectedItem();

        if (selected == null) {
            lblStatus.setText("Please select a route from the table first.");
            return;
        }

        try {
            controller.selectPlannedRoute(selected.getRoute());
            lblStatus.setText("✓ Route selected! Now select a train.");

            // Update route info label
            if (lblRouteInfo != null) {
                lblRouteInfo.setText("Selected Route: #" + selected.getRoute().getPlannedRouteId());
            }

            refreshRequiredWagons(); // Update wagons based on selected route
            refreshSelectedLocomotives();
        } catch (Exception e) {
            showError("Error selecting route", e.getMessage());
        }
    }

    @FXML
    public void handleSelectTrain() {
        TrainEntry selected = tableTrains.getSelectionModel().getSelectedItem();

        if (selected == null) {
            lblStatus.setText("Please select a train from the table first.");
            return;
        }

        try {
            controller.selectTrain(selected.getTrain());
            lblStatus.setText("✓ Train selected! Now add locomotives.");

            // Update train info label
            if (lblTrainInfo != null) {
                lblTrainInfo.setText("Selected Train: #" + selected.getTrain().getTrainId() +
                                   " (Max Length: " + selected.getTrain().getMaxLength() + "m)");
            }

            refreshSelectedLocomotives();
        } catch (Exception e) {
            showError("Error selecting train", e.getMessage());
        }
    }

    @FXML
    public void handleSelectLocomotive() {
        LocomotiveEntry selected = tableFreeLocos.getSelectionModel().getSelectedItem();

        if (selected == null) {
            lblStatus.setText("Please select a locomotive from the table first.");
            return;
        }

        try {
            controller.selectLocomotive(selected.getLocomotive());
            lblStatus.setText("Locomotive " + selected.getLocomotive().getLocomotiveId() + " added!");
            refreshFreeLocomotives();
            refreshSelectedLocomotives();
        } catch (Exception e) {
            showError("Error selecting locomotive", e.getMessage());
        }
    }

    @FXML
    public void handleSave() {
        try {
            controller.savePlannedTrainRoute();
            showSuccess("Success", "Planned train route saved successfully!");
            handleVoltar();
        } catch (Exception e) {
            showError("Error saving", e.getMessage());
        }
    }

    @FXML
    public void handleVoltar() {
        if (app != null) {
            app.showFreightApp();
        }
    }

    // --- Data Refresh Methods ---

    private void refreshAllData() {
        refreshRoutes();
        refreshTrains();
        refreshFreeLocomotives();
        refreshInTransitLocomotives();
        refreshRequiredWagons();
        refreshInTransitWagons();
        refreshSelectedLocomotives();
    }

    private void refreshRoutes() {
        try {
            tableRoutes.getItems().clear();
            Map<Integer, PlannedRouteDTO> routes = controller.getAvailablePlannedRoutes();
            if (routes != null) {
                routes.values().stream()
                    .sorted(Comparator.comparingInt(PlannedRouteDTO::getPlannedRouteId))
                    .forEach(r -> tableRoutes.getItems().add(new PlannedRouteEntry(r)));
            }
        } catch (Exception e) {
            lblStatus.setText("Error loading routes: " + e.getMessage());
        }
    }

    private void refreshTrains() {
        try {
            tableTrains.getItems().clear();
            Map<Integer, TrainDTO> trains = controller.getAvailableTrains();
            if (trains != null) {
                trains.values().stream()
                    .sorted(Comparator.comparingInt(TrainDTO::getTrainId))
                    .forEach(t -> tableTrains.getItems().add(new TrainEntry(t)));
            }
        } catch (Exception e) {
            lblStatus.setText("Error loading trains: " + e.getMessage());
        }
    }


    private void refreshFreeLocomotives() {
        tableFreeLocos.getItems().clear();
        Map<Integer, LocomotiveDTO> locos = controller.getFreeLocomotives();
        if (locos != null) {
            locos.values().stream()
                .sorted(Comparator.comparingInt(LocomotiveDTO::getLocomotiveId))
                .forEach(l -> tableFreeLocos.getItems().add(new LocomotiveEntry(l)));
        }
    }

    private void refreshInTransitLocomotives() {
        listInTransitLocos.getItems().clear();
        Map<LocomotiveDTO, StationDTO> map = controller.getInTransitLocomotives();
        if (map != null) {
            map.entrySet().stream()
                .sorted(Comparator.comparingInt(e -> e.getKey().getLocomotiveId()))
                .forEach(e -> {
                    String text = String.format("Loco %d → Station: %s",
                        e.getKey().getLocomotiveId(),
                        safeToString(e.getValue()));
                    listInTransitLocos.getItems().add(text);
                });
        }
    }

    private void refreshRequiredWagons() {
        try {
            tableRequiredWagons.getItems().clear();
            List<Map.Entry<FreightWagonDTO, Pair<StationDTO, Double>>> wagons =
                controller.getRequiredFreightWagons();
            if (wagons != null) {
                for (var entry : wagons) {
                    FreightWagonDTO wagon = entry.getKey();
                    StationDTO station = entry.getValue().getKey();
                    double distance = entry.getValue().getValue();
                    tableRequiredWagons.getItems().add(new WagonEntry(wagon, station, distance));
                }
            }
        } catch (Exception e) {
            // Expected if no route selected yet
            lblStatus.setText("Select a route to view required wagons.");
        }
    }

    private void refreshInTransitWagons() {
        try {
            listInTransitWagons.getItems().clear();
            Map<FreightWagonDTO, StationDTO> map = controller.getInTransitFreightWagons();
            if (map != null) {
                map.entrySet().stream()
                    .sorted(Comparator.comparingInt(e -> e.getKey().getFreightWagonId()))
                    .forEach(e -> {
                        String text = String.format("🚃 Wagon %d → In Transit to: %s (Final Destination)",
                            e.getKey().getFreightWagonId(),
                            safeToString(e.getValue()));
                        listInTransitWagons.getItems().add(text);
                    });
            }
        } catch (Exception e) {
            lblStatus.setText("Error loading in-transit wagons: " + e.getMessage());
        }
    }

    private void refreshSelectedLocomotives() {
        listSelectedLocos.getItems().clear();
        var selected = controller.getSelectedLocomotives();
        if (selected != null && !selected.isEmpty()) {
            selected.stream()
                .sorted(Comparator.comparingInt(LocomotiveDTO::getLocomotiveId))
                .forEach(l -> {
                    String text = String.format("✓ Loco %d (%s) | Power: %.0f kW | Length: %.1f m | Weight: %.1f t | Traction: %.0f kN",
                        l.getLocomotiveId(),
                        l.getName() != null ? l.getName() : "N/A",
                        l.getPowerKw(),
                        l.getLengthM(),
                        l.getTotalWeightT(),
                        l.getTractionKN());
                    listSelectedLocos.getItems().add(text);
                });
        }
    }

    // --- Helper Methods ---

    private String safeToString(Object o) {
        if (o == null) return "null";
        String s = o.toString();
        return (s == null || s.isBlank()) ? o.getClass().getSimpleName() : s;
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        lblStatus.setText(title + ": " + message);
    }

    private void showSuccess(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

