package uiFM;

import controllerFM.ScheduleAndDispatchController;
import dtoFM.PlannedTrainRouteDTO;
import dtoFM.ScheduleDTO;
import dtoFM.StationDTO;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Map;

/**
 * GUI Controller for Schedule use case.
 * Allows viewing planned train routes, scheduling them automatically or manually,
 * and displaying active schedules.
 */
public class ScheduleGUIController {

    private AppGUI app;
    private ScheduleAndDispatchController controller;

    // FXML Components
    @FXML private Label lblStatus;

    // Planned Routes Table
    @FXML private TableView<PlannedRouteEntry> tablePlannedRoutes;
    @FXML private TableColumn<PlannedRouteEntry, Number> colRouteId;
    @FXML private TableColumn<PlannedRouteEntry, String> colRouteInfo;
    @FXML private TableColumn<PlannedRouteEntry, String> colTrainInfo;

    // Schedules Table
    @FXML private TableView<ScheduleEntry> tableSchedules;
    @FXML private TableColumn<ScheduleEntry, Number> colScheduleId;
    @FXML private TableColumn<ScheduleEntry, String> colScheduleInfo;

    // --- Inner classes for table entries ---

    public static class PlannedRouteEntry {
        private final PlannedTrainRouteDTO route;

        public PlannedRouteEntry(PlannedTrainRouteDTO route) {
            this.route = route;
        }

        public PlannedTrainRouteDTO getRoute() { return route; }
    }

    public static class ScheduleEntry {
        private final ScheduleDTO schedule;

        public ScheduleEntry(ScheduleDTO schedule) {
            this.schedule = schedule;
        }

        public ScheduleDTO getSchedule() { return schedule; }
    }

    // --- Initialization ---

    public void setApp(AppGUI app) {
        this.app = app;
    }

    @FXML
    public void initialize() {
        try {
            // Initialize controller
            this.controller = new ScheduleAndDispatchController();

            // Configure table columns
            setupTableColumns();

            // Load initial data
            refreshTables();

            lblStatus.setText("Ready. Select a planned train route to schedule.");

        } catch (Exception e) {
            lblStatus.setText("Error initializing: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setupTableColumns() {
        // Planned routes table
        colRouteId.setCellValueFactory(cell ->
            new SimpleIntegerProperty(cell.getValue().getRoute().getPlannedTrainRouteId()));
        colRouteInfo.setCellValueFactory(cell ->
            new SimpleStringProperty(safeToString(cell.getValue().getRoute().getPlannedRouteDTO())));
        colTrainInfo.setCellValueFactory(cell ->
            new SimpleStringProperty(safeToString(cell.getValue().getRoute().getTrainDTO())));

        // Schedules table
        colScheduleId.setCellValueFactory(cell ->
            new SimpleIntegerProperty(cell.getValue().getSchedule().getScheduleId()));
        colScheduleInfo.setCellValueFactory(cell ->
            new SimpleStringProperty(cell.getValue().getSchedule().getScheduleInfo()));
    }

    // --- Button Actions ---

    @FXML
    public void handleScheduleAutomatic() {
        PlannedRouteEntry selected = tablePlannedRoutes.getSelectionModel().getSelectedItem();

        if (selected == null) {
            lblStatus.setText("Please select a planned train route from the table first.");
            return;
        }

        try {
            int routeId = selected.getRoute().getPlannedTrainRouteId();
            controller.automaticScheduleTrainRoute(routeId);

            showAlert(Alert.AlertType.INFORMATION, "Success",
                "Planned train route " + routeId + " scheduled successfully!");

            // Auto-refresh tables
            refreshTables();
            lblStatus.setText("Route " + routeId + " scheduled automatically.");

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error",
                "Failed to schedule route: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void handleScheduleManual() {
        PlannedRouteEntry selected = tablePlannedRoutes.getSelectionModel().getSelectedItem();

        if (selected == null) {
            lblStatus.setText("Please select a planned train route from the table first.");
            return;
        }

        try {
            int routeId = selected.getRoute().getPlannedTrainRouteId();
            controller.manualScheduleTrainRoute(routeId);

            // Open manual path building dialog
            openManualPathDialog(routeId);

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error",
                "Failed to start manual scheduling: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void handleVoltar() {
        if (app != null) {
            app.showFreightApp();
        }
    }

    // --- Helper Methods ---

    private void refreshTables() {
        // Refresh planned routes
        tablePlannedRoutes.getItems().clear();
        Map<Integer, PlannedTrainRouteDTO> routes = controller.getPlannedTrainRoutesForDisplay();
        if (routes != null) {
            for (PlannedTrainRouteDTO dto : routes.values()) {
                tablePlannedRoutes.getItems().add(new PlannedRouteEntry(dto));
            }
        }

        // Refresh schedules
        tableSchedules.getItems().clear();
        Map<Integer, ScheduleDTO> schedules = controller.getSchedulesForDisplay();
        if (schedules != null) {
            for (ScheduleDTO dto : schedules.values()) {
                tableSchedules.getItems().add(new ScheduleEntry(dto));
            }
        }
    }

    private void openManualPathDialog(int routeId) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Manual Path Building");
        dialog.setHeaderText("Build path for Route #" + routeId + " - Select adjacent stations step by step");

        // Create content
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));

        Label lblCurrentPath = new Label("Current path: [Building...]");
        lblCurrentPath.setStyle("-fx-font-weight: bold;");

        Label lblInstructions = new Label("Select the next adjacent station to add to the path:");

        ListView<String> listStations = new ListView<>();
        listStations.setPrefHeight(200);

        content.getChildren().addAll(lblCurrentPath, lblInstructions, listStations);

        dialog.getDialogPane().setContent(content);

        // Add buttons
        ButtonType btnAdd = new ButtonType("Add Station", ButtonBar.ButtonData.OTHER);
        ButtonType btnFinish = new ButtonType("Finish & Save", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancel = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().addAll(btnAdd, btnFinish, btnCancel);

        // Function to refresh station list
        Runnable refreshStations = () -> {
            try {
                listStations.getItems().clear();
                Map<Integer, StationDTO> stations = controller.getStationsForManualPath();

                if (stations == null || stations.isEmpty()) {
                    listStations.getItems().add("[No adjacent stations available]");
                } else {
                    for (Map.Entry<Integer, StationDTO> entry : stations.entrySet()) {
                        listStations.getItems().add(entry.getKey() + " - " + entry.getValue().toString());
                    }
                }
            } catch (Exception e) {
                listStations.getItems().clear();
                listStations.getItems().add("[Error: " + e.getMessage() + "]");
            }
        };

        // Initial load
        refreshStations.run();

        // Handle Add Station button
        Button addButton = (Button) dialog.getDialogPane().lookupButton(btnAdd);
        addButton.setOnAction(e -> {
            String selected = listStations.getSelectionModel().getSelectedItem();
            if (selected == null || selected.startsWith("[")) {
                showAlert(Alert.AlertType.WARNING, "Selection Required",
                    "Please select a valid station from the list.");
                return;
            }

            try {
                // Extract station ID from selection (format: "ID - Name")
                int stationId = Integer.parseInt(selected.split(" - ")[0].trim());
                controller.selectStationForManualPath(stationId);

                lblStatus.setText("Added station " + stationId + " to path.");

                // Refresh the list
                refreshStations.run();

            } catch (Exception ex) {
                showAlert(Alert.AlertType.ERROR, "Error",
                    "Failed to add station: " + ex.getMessage());
            }
        });

        // Show dialog and handle result
        dialog.showAndWait().ifPresent(result -> {
            if (result == btnFinish) {
                try {
                    controller.saveManualPathInDB();
                    showAlert(Alert.AlertType.INFORMATION, "Success",
                        "Manual route saved and schedule created successfully!");

                    // Auto-refresh tables
                    refreshTables();
                    lblStatus.setText("Route " + routeId + " scheduled manually.");

                } catch (Exception ex) {
                    showAlert(Alert.AlertType.ERROR, "Error",
                        "Failed to save manual path: " + ex.getMessage());
                }
            } else if (result == btnCancel) {
                lblStatus.setText("Manual scheduling cancelled.");
            }
        });
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String safeToString(Object obj) {
        return obj == null ? "N/A" : obj.toString();
    }
}

