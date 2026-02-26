package uiFM;

import controllerFM.PlanARouteController;
import dtoFM.FreightDTO;
import dtoFM.RouteStepDTO;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.Map;

public class PlanARouteGUIController {

    private AppGUI app;
    private PlanARouteController controller; // O teu controller de lógica antigo

    // Componentes visuais do FXML
    @FXML private Label lblStatus;
    @FXML private TableView<FreightEntry> tableFreights;
    @FXML private TableColumn<FreightEntry, Number> colId;
    @FXML private TableColumn<FreightEntry, String> colAction;

    @FXML private ListView<String> listSteps;
    @FXML private ListView<String> listTimeline;

    // Classe interna para ajudar a mostrar dados na tabela
    public static class FreightEntry {
        private final FreightDTO freight;
        private final String action;

        public FreightEntry(FreightDTO freight, String action) {
            this.freight = freight;
            this.action = action;
        }
        public FreightDTO getFreight() { return freight; }
        public String getAction() { return action; }
    }

    public void setApp(AppGUI app) {
        this.app = app;
    }

    @FXML
    public void initialize() {
        try {
            // Inicializa a lógica de negócio
            this.controller = new PlanARouteController();

            // Configura as colunas da tabela
            colId.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getFreight().getFreightId()));
            colAction.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getAction()));

            // Carrega os dados
            refreshAllData();

        } catch (Exception e) {
            lblStatus.setText("Error initializing controller: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // --- BUTTON ACTIONS (Linked to FXML) ---

    @FXML
    public void handleAddToRoute() {
        FreightEntry selected = tableFreights.getSelectionModel().getSelectedItem();

        if (selected == null) {
            lblStatus.setText("Please select a freight from the table first.");
            return;
        }

        try {
            controller.selectFreight(selected.getFreight());
            lblStatus.setText("Freight " + selected.getFreight().getFreightId() + " added!");
            refreshAllData(); // Atualiza as listas
        } catch (Exception e) {
            lblStatus.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void handleFinish() {
        try {
            controller.planRoute();
            mostrarAlerta("Success", "Route planned and saved!");
            handleVoltar();
        } catch (Exception e) {
            mostrarAlerta("Error", e.getMessage());
        }
    }

    @FXML
    public void handleVoltar() {
        if (app != null) {
            app.showFreightApp(); // Volta ao menu de Fretes
        }
    }

    // --- HELPER METHODS ---

    private void refreshAllData() {
        // 1. Update Available Freights Table
        tableFreights.getItems().clear();
        Map<FreightDTO, String> actions = controller.getAvailableFreightActions();
        if (actions != null) {
            for (Map.Entry<FreightDTO, String> entry : actions.entrySet()) {
                tableFreights.getItems().add(new FreightEntry(entry.getKey(), entry.getValue()));
            }
        }

        // 2. Update Steps List
        listSteps.getItems().clear();
        var steps = controller.getRouteSteps();
        if (steps != null) {
            for (RouteStepDTO step : steps) {
                listSteps.getItems().add(step.toString());
            }
        }

        // 3. Update Timeline
        listTimeline.getItems().clear();
        var timeline = controller.getActionTimeLine();
        if (timeline != null) {
            listTimeline.getItems().addAll(timeline);
        }
    }

    private void mostrarAlerta(String titulo, String mensagem) {
        Alert alert = new Alert(titulo.equals("Error") ? Alert.AlertType.ERROR : Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}