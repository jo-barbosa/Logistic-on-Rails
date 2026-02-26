package uiFM;

import controllerFM.MultiTrainDispatchController;
import controllerFM.SimulateTripController;
import dtoFM.GlobalTrafficReportDTO;
import dtoFM.ScheduleDTO;
import dtoFM.SimulatedTripDTO;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * GUI Controller for Dispatch & Simulate Trains feature.
 * Combines USLP10 SimulateTrip (double-click to simulate individual schedule)
 * and MultiTrainDispatch (select schedules to check conflicts).
 */
public class DispatchGUIController {

    private AppGUI app;
    private SimulateTripController simulateTripController;
    private MultiTrainDispatchController multiTrainDispatchController;

    // FXML Components
    @FXML private Label lblStatus;
    @FXML private TableView<ScheduleEntry> tableSchedules;
    @FXML private TableColumn<ScheduleEntry, Number> colScheduleId;
    @FXML private TableColumn<ScheduleEntry, Number> colTrainId;
    @FXML private TableColumn<ScheduleEntry, Number> colRouteId;
    @FXML private TableColumn<ScheduleEntry, String> colDeparture;
    @FXML private TableColumn<ScheduleEntry, String> colRouteInfo;

    private ObservableList<ScheduleEntry> scheduleList = FXCollections.observableArrayList();
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * Inner class to wrap ScheduleDTO for table display
     */
    public static class ScheduleEntry {
        private final ScheduleDTO schedule;
        private final int trainId;
        private final int routeId;

        public ScheduleEntry(ScheduleDTO schedule, int trainId, int routeId) {
            this.schedule = schedule;
            this.trainId = trainId;
            this.routeId = routeId;
        }

        public ScheduleDTO getSchedule() { return schedule; }
        public int getTrainId() { return trainId; }
        public int getRouteId() { return routeId; }
    }

    /**
     * Set the main app reference for navigation
     */
    public void setApp(AppGUI app) {
        this.app = app;
    }

    /**
     * Initialize the controller - automatically called after FXML loading
     */
    @FXML
    public void initialize() {
        try {
            // Initialize controllers
            this.simulateTripController = new SimulateTripController();
            this.multiTrainDispatchController = new MultiTrainDispatchController();

            // Configure table columns
            setupTableColumns();

            // Enable multi-selection
            tableSchedules.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

            // Setup double-click handler for simulation
            setupDoubleClickHandler();

            // Load schedules
            loadSchedules();

            lblStatus.setText("Ready. Double-click a schedule to simulate, or select schedules to dispatch.");

        } catch (Exception e) {
            lblStatus.setText("Error initializing: " + e.getMessage());
            showError("Initialization Error", "Failed to initialize controllers: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Configure table column bindings
     */
    private void setupTableColumns() {
        colScheduleId.setCellValueFactory(cell ->
                new SimpleIntegerProperty(cell.getValue().getSchedule().getScheduleId()));

        colTrainId.setCellValueFactory(cell ->
                new SimpleIntegerProperty(cell.getValue().getTrainId()));

        colRouteId.setCellValueFactory(cell ->
                new SimpleIntegerProperty(cell.getValue().getRouteId()));

        colDeparture.setCellValueFactory(cell -> {
            // Extract departure time from schedule info
            String info = cell.getValue().getSchedule().getScheduleInfo();
            // Schedule format: "Schedule for route [X] with train [Y] at [DATETIME]"
            int atIndex = info.lastIndexOf(" at [");
            if (atIndex > 0) {
                String dateTime = info.substring(atIndex + 5, info.length() - 1);
                return new SimpleStringProperty(dateTime);
            }
            return new SimpleStringProperty("N/A");
        });

        colRouteInfo.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getSchedule().getScheduleInfo()));
    }

    /**
     * Setup double-click handler to open simulation window
     */
    private void setupDoubleClickHandler() {
        tableSchedules.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                ScheduleEntry selected = tableSchedules.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    openSimulationWindow(selected.getSchedule().getScheduleId());
                }
            }
        });
    }

    /**
     * Load schedules from controller into table
     */
    private void loadSchedules() {
        try {
            scheduleList.clear();
            List<ScheduleDTO> schedules = simulateTripController.getAvailableSchedules();

            if (schedules.isEmpty()) {
                lblStatus.setText("No active schedules found in the system.");
                return;
            }

            for (ScheduleDTO dto : schedules) {
                // Parse train ID and route ID from schedule info
                // Format: "Schedule for route [X] with train [Y] at [DATETIME]"
                String info = dto.getScheduleInfo();
                int trainId = extractTrainId(info);
                int routeId = extractRouteId(info);

                scheduleList.add(new ScheduleEntry(dto, trainId, routeId));
            }

            tableSchedules.setItems(scheduleList);
            lblStatus.setText("Loaded " + schedules.size() + " schedule(s). Ready to dispatch or simulate.");

        } catch (Exception e) {
            lblStatus.setText("Error loading schedules: " + e.getMessage());
            showError("Loading Error", "Failed to load schedules: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Extract train ID from schedule info string
     */
    private int extractTrainId(String info) {
        try {
            int trainIndex = info.indexOf("with train [");
            if (trainIndex > 0) {
                int start = trainIndex + 12;
                int end = info.indexOf("]", start);
                return Integer.parseInt(info.substring(start, end));
            }
        } catch (Exception e) {
            // Ignore parsing errors
        }
        return 0;
    }

    /**
     * Extract route ID from schedule info string
     */
    private int extractRouteId(String info) {
        try {
            int routeIndex = info.indexOf("for route [");
            if (routeIndex > 0) {
                int start = routeIndex + 11;
                int end = info.indexOf("]", start);
                return Integer.parseInt(info.substring(start, end));
            }
        } catch (Exception e) {
            // Ignore parsing errors
        }
        return 0;
    }

    /**
     * Handle Dispatch button click
     */
    @FXML
    public void handleDispatch() {
        ObservableList<ScheduleEntry> selected = tableSchedules.getSelectionModel().getSelectedItems();

        try {
            GlobalTrafficReportDTO report;

            if (selected.isEmpty()) {
                // Confirm dispatching all trains
                Optional<ButtonType> result = showConfirmation(
                        "Dispatch All Trains",
                        "No schedules selected",
                        "Do you want to dispatch ALL trains?\n\nThis will check for conflicts across all active schedules."
                );

                if (result.isPresent() && result.get() == ButtonType.OK) {
                    lblStatus.setText("Dispatching ALL trains... Please wait...");
                    report = multiTrainDispatchController.dispatchAll();
                    openTrafficReportWindow(report);
                } else {
                    lblStatus.setText("Dispatch cancelled.");
                }

            } else {
                // Dispatch selected schedules
                List<Integer> scheduleIds = new ArrayList<>();
                for (ScheduleEntry entry : selected) {
                    scheduleIds.add(entry.getSchedule().getScheduleId());
                }

                lblStatus.setText("Dispatching " + scheduleIds.size() + " schedule(s)... Please wait...");
                report = multiTrainDispatchController.dispatchSelected(scheduleIds);
                openTrafficReportWindow(report);
            }

        } catch (Exception e) {
            lblStatus.setText("Error during dispatch: " + e.getMessage());
            showError("Dispatch Error", "Failed to dispatch trains:\n\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Open simulation window for a specific schedule
     */
    private void openSimulationWindow(int scheduleId) {
        try {
            lblStatus.setText("Simulating schedule " + scheduleId + "... Please wait...");

            SimulatedTripDTO result = simulateTripController.simulateTrip(scheduleId);

            // Open modal window with results
            SimulationResultWindow window = new SimulationResultWindow(result);
            window.show();

            lblStatus.setText("Simulation completed for schedule " + scheduleId + ".");

        } catch (IllegalArgumentException e) {
            showError("Simulation Error", "Invalid schedule ID: " + e.getMessage());
            lblStatus.setText("Simulation failed: Invalid schedule ID.");
        } catch (Exception e) {
            showError("Simulation Error", "Failed to simulate trip:\n\n" + e.getMessage());
            lblStatus.setText("Simulation failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Open traffic report window with dispatch results
     */
    private void openTrafficReportWindow(GlobalTrafficReportDTO report) {
        try {
            GlobalTrafficReportWindow window = new GlobalTrafficReportWindow(report);
            window.show();

            lblStatus.setText("Dispatch completed. Review conflicts in the report window.");

        } catch (Exception e) {
            showError("Report Error", "Failed to display traffic report:\n\n" + e.getMessage());
            lblStatus.setText("Error displaying report: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Handle Back button click
     */
    @FXML
    public void handleBack() {
        if (app != null) {
            app.showFreightApp();
        }
    }

    // --- Utility Methods ---

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private Optional<ButtonType> showConfirmation(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        return alert.showAndWait();
    }
}

