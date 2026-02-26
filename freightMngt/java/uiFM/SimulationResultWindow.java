package uiFM;

import dtoFM.SegmentSimulationResultDTO;
import dtoFM.SimulatedTripDTO;
import dtoFM.SimulationTimelineStepDTO;
import javafx.beans.property.SimpleIntegerProperty;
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

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Modal window to display detailed simulation results for a single train schedule.
 * Shows timeline steps and physics calculations in two separate tables.
 */
public class SimulationResultWindow extends Stage {

    private final SimulatedTripDTO simulationResult;
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * Constructor accepting simulation result DTO
     */
    public SimulationResultWindow(SimulatedTripDTO result) {
        this.simulationResult = result;
        initModality(Modality.APPLICATION_MODAL);
        setTitle("Train Simulation Results - USLP10");

        // Build the UI
        VBox root = createContent();

        // Create scene with scroll pane
        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: #f4f4f4;");

        Scene scene = new Scene(scrollPane, 900, 700);
        setScene(scene);

        // Center on screen
        centerOnScreen();
    }

    /**
     * Create the main content layout
     */
    private VBox createContent() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: #f4f4f4;");

        // Header section
        container.getChildren().add(createHeader());

        // Timeline table
        container.getChildren().add(createTimelineSection());

        // Physics table
        container.getChildren().add(createPhysicsSection());

        // Close button
        container.getChildren().add(createButtonBar());

        return container;
    }

    /**
     * Create header with summary information
     */
    private VBox createHeader() {
        VBox header = new VBox(8);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(10));
        header.setStyle("-fx-background-color: white; -fx-border-color: #00695c; -fx-border-width: 2; -fx-background-radius: 5; -fx-border-radius: 5;");

        Label title = new Label("SIMULATION REPORT (USLP10)");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #00695c;");

        List<SimulationTimelineStepDTO> timeline = simulationResult.timelineSteps();

        Label trainInfo = new Label(String.format("Train ID: %d  |  Route ID: %d",
                simulationResult.schedule().getTrainId(),
                simulationResult.schedule().getRouteId()));
        trainInfo.setStyle("-fx-font-size: 14px; -fx-text-fill: #333;");

        Label departureInfo = new Label("Departure: " +
                (timeline.isEmpty() ? "N/A" : timeline.get(0).departureTime().toString()));
        departureInfo.setStyle("-fx-font-size: 13px; -fx-text-fill: #555;");

        Label arrivalInfo = new Label("Arrival: " +
                (timeline.isEmpty() ? "N/A" : timeline.get(timeline.size() - 1).arrivalTime().toString()));
        arrivalInfo.setStyle("-fx-font-size: 13px; -fx-text-fill: #555;");

        header.getChildren().addAll(title, trainInfo, departureInfo, arrivalInfo);
        return header;
    }

    /**
     * Create timeline section with table
     */
    private VBox createTimelineSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(10));
        section.setStyle("-fx-background-color: white; -fx-background-radius: 5;");

        Label sectionTitle = new Label(">>> TIMELINE");
        sectionTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #00695c;");

        TableView<SimulationTimelineStepDTO> table = createTimelineTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        section.getChildren().addAll(sectionTitle, table);
        return section;
    }

    /**
     * Create timeline table with columns
     */
    private TableView<SimulationTimelineStepDTO> createTimelineTable() {
        TableView<SimulationTimelineStepDTO> table = new TableView<>();
        table.setPrefHeight(300);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Sequence column
        TableColumn<SimulationTimelineStepDTO, Number> colSeq = new TableColumn<>("Seq");
        colSeq.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().sequenceId()));
        colSeq.setPrefWidth(60);

        // Line ID column
        TableColumn<SimulationTimelineStepDTO, String> colLine = new TableColumn<>("Line");
        colLine.setCellValueFactory(cell -> new SimpleStringProperty("Ln " + cell.getValue().lineId()));
        colLine.setPrefWidth(80);

        // Start time column
        TableColumn<SimulationTimelineStepDTO, String> colStart = new TableColumn<>("Start");
        colStart.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().departureTime().toLocalTime().format(timeFormatter)));
        colStart.setPrefWidth(100);

        // End time column
        TableColumn<SimulationTimelineStepDTO, String> colEnd = new TableColumn<>("End");
        colEnd.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().arrivalTime().toLocalTime().format(timeFormatter)));
        colEnd.setPrefWidth(100);

        // Status column
        TableColumn<SimulationTimelineStepDTO, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus()));
        colStatus.setPrefWidth(150);

        table.getColumns().addAll(colSeq, colLine, colStart, colEnd, colStatus);

        // Load data
        ObservableList<SimulationTimelineStepDTO> data =
                FXCollections.observableArrayList(simulationResult.timelineSteps());
        table.setItems(data);

        // Apply row striping
        table.setRowFactory(tv -> {
            TableRow<SimulationTimelineStepDTO> row = new TableRow<>();
            row.setStyle("-fx-background-color: white;");
            row.indexProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal.intValue() % 2 == 1) {
                    row.setStyle("-fx-background-color: #f9f9f9;");
                } else {
                    row.setStyle("-fx-background-color: white;");
                }
            });
            return row;
        });

        return table;
    }

    /**
     * Create physics section with table
     */
    private VBox createPhysicsSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(10));
        section.setStyle("-fx-background-color: white; -fx-background-radius: 5;");

        Label sectionTitle = new Label(">>> PHYSICS");
        sectionTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #00695c;");

        TableView<SegmentSimulationResultDTO> table = createPhysicsTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        section.getChildren().addAll(sectionTitle, table);
        return section;
    }

    /**
     * Create physics table with columns
     */
    private TableView<SegmentSimulationResultDTO> createPhysicsTable() {
        TableView<SegmentSimulationResultDTO> table = new TableView<>();
        table.setPrefHeight(300);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Sequence column
        TableColumn<SegmentSimulationResultDTO, Number> colSeq = new TableColumn<>("Seq");
        colSeq.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().sequenceId()));
        colSeq.setPrefWidth(50);

        // Length column
        TableColumn<SegmentSimulationResultDTO, String> colLength = new TableColumn<>("Length");
        colLength.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("%.0f m", cell.getValue().lengthMeters())));
        colLength.setPrefWidth(90);

        // Infrastructure speed column
        TableColumn<SegmentSimulationResultDTO, String> colInfra = new TableColumn<>("Infra");
        colInfra.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("%.0f km/h", cell.getValue().infraSpeedLimitKmH())));
        colInfra.setPrefWidth(90);

        // Train max speed column
        TableColumn<SegmentSimulationResultDTO, String> colTrMax = new TableColumn<>("Tr.Max");
        colTrMax.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("%.0f km/h", cell.getValue().trainMaxSpeedKmH())));
        colTrMax.setPrefWidth(90);

        // Train operational speed column
        TableColumn<SegmentSimulationResultDTO, String> colTrOps = new TableColumn<>("Tr.Ops");
        colTrOps.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("%.0f km/h", cell.getValue().trainOperationalSpeedKmH())));
        colTrOps.setPrefWidth(90);

        // Achieved speed column
        TableColumn<SegmentSimulationResultDTO, String> colAchieved = new TableColumn<>("Achieved");
        colAchieved.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("%.1f km/h", cell.getValue().achievedSpeedKmH())));
        colAchieved.setPrefWidth(100);

        // Time column
        TableColumn<SegmentSimulationResultDTO, String> colTime = new TableColumn<>("Time");
        colTime.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("%.1f s", cell.getValue().travelTimeSeconds())));
        colTime.setPrefWidth(80);

        table.getColumns().addAll(colSeq, colLength, colInfra, colTrMax, colTrOps, colAchieved, colTime);

        // Load data
        ObservableList<SegmentSimulationResultDTO> data =
                FXCollections.observableArrayList(simulationResult.simulationResults());
        table.setItems(data);

        // Apply row striping
        table.setRowFactory(tv -> {
            TableRow<SegmentSimulationResultDTO> row = new TableRow<>();
            row.setStyle("-fx-background-color: white;");
            row.indexProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal.intValue() % 2 == 1) {
                    row.setStyle("-fx-background-color: #f9f9f9;");
                } else {
                    row.setStyle("-fx-background-color: white;");
                }
            });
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
        closeBtn.setStyle("-fx-font-size: 14px; -fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 5; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> close());

        buttonBar.getChildren().add(closeBtn);
        return buttonBar;
    }
}

