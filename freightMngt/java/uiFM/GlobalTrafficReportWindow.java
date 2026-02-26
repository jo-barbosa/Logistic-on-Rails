package uiFM;

import dtoFM.GlobalTrafficReportDTO;
import dtoFM.SimulatedTripDTO;
import dtoFM.SimulationTimelineStepDTO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.Duration;
import java.time.format.DateTimeFormatter;

/**
 * Modal window to display global traffic report with conflict information
 * for multiple dispatched trains.
 */
public class GlobalTrafficReportWindow extends Stage {

    private final GlobalTrafficReportDTO reportData;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    /**
     * Constructor accepting global traffic report DTO
     */
    public GlobalTrafficReportWindow(GlobalTrafficReportDTO report) {
        this.reportData = report;
        initModality(Modality.APPLICATION_MODAL);
        setTitle("Global Traffic Control Report - Multi-Train Dispatch");

        // Build the UI
        VBox root = createContent();

        // Create scene with scroll pane
        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: #f4f4f4;");

        Scene scene = new Scene(scrollPane, 1000, 750);
        setScene(scene);

        // Center on screen
        centerOnScreen();
    }

    /**
     * Create the main content layout
     */
    private VBox createContent() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: #f4f4f4;");

        // Header
        container.getChildren().add(createHeader());

        // Check if there are any trips
        if (reportData.getSimulatedTrips().isEmpty()) {
            Label noData = new Label("No trips were simulated.");
            noData.setStyle("-fx-font-size: 16px; -fx-text-fill: #666;");
            container.getChildren().add(noData);
        } else {
            // Create accordion with one pane per train
            Accordion accordion = createTrainAccordion();
            VBox.setVgrow(accordion, Priority.ALWAYS);
            container.getChildren().add(accordion);
        }

        // Close button
        container.getChildren().add(createButtonBar());

        return container;
    }

    /**
     * Create header section
     */
    private VBox createHeader() {
        VBox header = new VBox(8);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(15));
        header.setStyle("-fx-background-color: white; -fx-border-color: #FF5722; -fx-border-width: 2; -fx-background-radius: 5; -fx-border-radius: 5;");

        Label title = new Label("GLOBAL TRAFFIC CONTROL REPORT");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #FF5722;");

        Label subtitle = new Label("Multi-Train Dispatch Analysis (USLP10)");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #555;");

        Label trainCount = new Label("Total Trains Dispatched: " + reportData.getSimulatedTrips().size());
        trainCount.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #333;");

        header.getChildren().addAll(title, subtitle, trainCount);
        return header;
    }

    /**
     * Create accordion with expandable sections per train
     */
    private Accordion createTrainAccordion() {
        Accordion accordion = new Accordion();

        for (SimulatedTripDTO trip : reportData.getSimulatedTrips()) {
            int trainId = trip.schedule().getTrainId();
            Duration totalDelay = reportData.getDelayForTrain(trainId);

            TitledPane pane = createTrainPane(trip, totalDelay);
            accordion.getPanes().add(pane);
        }

        // Expand first pane by default
        if (!accordion.getPanes().isEmpty()) {
            accordion.setExpandedPane(accordion.getPanes().get(0));
        }

        return accordion;
    }

    /**
     * Create a titled pane for a single train's timeline
     */
    private TitledPane createTrainPane(SimulatedTripDTO trip, Duration totalDelay) {
        int trainId = trip.schedule().getTrainId();
        int routeId = trip.schedule().getRouteId();
        String statusStr = totalDelay.isZero() ? "ON TIME" : "DELAYED +" + totalDelay.toMinutes() + " min";

        // Title with status
        String title = String.format("Train ID: %d  |  Route: %d  |  Status: %s", trainId, routeId, statusStr);

        // Content: table with timeline
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));
        content.setStyle("-fx-background-color: #fafafa;");

        // Summary info
        Label summary = new Label(String.format(
                "Departure: %s  |  Arrival: %s  |  Total Delay: %s minutes",
                trip.timelineSteps().isEmpty() ? "N/A" : trip.timelineSteps().get(0).departureTime().format(formatter),
                trip.timelineSteps().isEmpty() ? "N/A" : trip.timelineSteps().get(trip.timelineSteps().size() - 1).arrivalTime().format(formatter),
                totalDelay.toMinutes()
        ));
        summary.setStyle("-fx-font-size: 12px; -fx-text-fill: #555; -fx-font-style: italic;");

        TableView<SimulationTimelineStepDTO> table = createTrainTimelineTable(trip);
        VBox.setVgrow(table, Priority.ALWAYS);

        content.getChildren().addAll(summary, table);

        TitledPane pane = new TitledPane(title, content);
        pane.setAnimated(true);

        // Style based on delay status
        if (totalDelay.isZero()) {
            pane.setStyle("-fx-background-color: #E8F5E9; -fx-text-fill: #2E7D32;"); // Green
        } else {
            pane.setStyle("-fx-background-color: #FFEBEE; -fx-text-fill: #C62828;"); // Red
        }

        return pane;
    }

    /**
     * Create timeline table for a specific train
     */
    private TableView<SimulationTimelineStepDTO> createTrainTimelineTable(SimulatedTripDTO trip) {
        TableView<SimulationTimelineStepDTO> table = new TableView<>();
        table.setPrefHeight(300);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Seq column
        TableColumn<SimulationTimelineStepDTO, String> colSeq = new TableColumn<>("Seq");
        colSeq.setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(cell.getValue().sequenceId())));
        colSeq.setPrefWidth(50);

        // Line column
        TableColumn<SimulationTimelineStepDTO, String> colLine = new TableColumn<>("Line");
        colLine.setCellValueFactory(cell -> new SimpleStringProperty("Ln " + cell.getValue().lineId()));
        colLine.setPrefWidth(70);

        // Start time column
        TableColumn<SimulationTimelineStepDTO, String> colStart = new TableColumn<>("Start");
        colStart.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().departureTime().format(formatter)));
        colStart.setPrefWidth(110);

        // End time column
        TableColumn<SimulationTimelineStepDTO, String> colEnd = new TableColumn<>("End");
        colEnd.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().arrivalTime().format(formatter)));
        colEnd.setPrefWidth(110);

        // Delay column
        TableColumn<SimulationTimelineStepDTO, String> colDelay = new TableColumn<>("Delay");
        colDelay.setCellValueFactory(cell -> {
            Duration delay = cell.getValue().accumulatedDelay();
            String delayStr = (delay != null && !delay.isZero()) ? "+" + delay.toMinutes() + "m" : "-";
            return new SimpleStringProperty(delayStr);
        });
        colDelay.setPrefWidth(70);

        // Status column
        TableColumn<SimulationTimelineStepDTO, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus()));
        colStatus.setPrefWidth(150);

        // Conflict info column
        TableColumn<SimulationTimelineStepDTO, String> colInfo = new TableColumn<>("Info");
        colInfo.setCellValueFactory(cell -> {
            String info = cell.getValue().conflictInfo();
            return new SimpleStringProperty(info != null ? info : "");
        });
        colInfo.setPrefWidth(200);

        table.getColumns().addAll(colSeq, colLine, colStart, colEnd, colDelay, colStatus, colInfo);

        // Load data
        ObservableList<SimulationTimelineStepDTO> data =
                FXCollections.observableArrayList(trip.timelineSteps());
        table.setItems(data);

        // Apply row styling based on conflicts
        table.setRowFactory(tv -> {
            TableRow<SimulationTimelineStepDTO> row = new TableRow<>() {
                @Override
                protected void updateItem(SimulationTimelineStepDTO item, boolean empty) {
                    super.updateItem(item, empty);

                    if (empty || item == null) {
                        setStyle("");
                    } else {
                        // Highlight rows with conflicts
                        Duration newDelay = item.newDelayHere();
                        if (newDelay != null && !newDelay.isZero()) {
                            setStyle("-fx-background-color: #FFCDD2; -fx-font-weight: bold;"); // Light red
                        } else if (getIndex() % 2 == 1) {
                            setStyle("-fx-background-color: #f9f9f9;");
                        } else {
                            setStyle("-fx-background-color: white;");
                        }
                    }
                }
            };
            return row;
        });

        return table;
    }

    /**
     * Create button bar at bottom
     */
    private HBox createButtonBar() {
        HBox buttonBar = new HBox(10);
        buttonBar.setAlignment(Pos.CENTER);
        buttonBar.setPadding(new Insets(10));

        Button closeBtn = new Button("Close");
        closeBtn.setPrefWidth(150);
        closeBtn.setPrefHeight(35);
        closeBtn.setStyle("-fx-font-size: 14px; -fx-background-color: #FF5722; -fx-text-fill: white; -fx-background-radius: 5; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> close());

        buttonBar.getChildren().add(closeBtn);
        return buttonBar;
    }
}

