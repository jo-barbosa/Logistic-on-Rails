package uiFM;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class FreightGUIController {

    // Reference to the Master so we can navigate
    private AppGUI app;

    // Binds with fx:id="lblStatus" from FXML
    @FXML
    private Label lblStatus;

    // Method to receive the AppGUI (Dependency Injection)
    public void setApp(AppGUI app) {
        this.app = app;
    }

    // Binds with onAction="#handleVoltar"
    @FXML
    public void handleVoltar() {
        if (app != null) {
            app.showMainMenu();
        }
    }

    // Binds with onAction="#handleCarregarDados"
    @FXML
    public void handleCarregarDados() {
        lblStatus.setText("Connecting to Oracle Database...");
        System.out.println("Business logic executed!");
    }
    @FXML
    public void handlePlanRoute() {
        if (app != null) {
            // Calls the method we will create in AppGUI
            app.showPlanRouteApp();
        }
    }

    @FXML
    public void handleAssembleTrain() {
        if (app != null) {
            app.showAssembleTrainApp();
        }
    }

    @FXML
    public void handleSchedule() {
        if (app != null) {
            app.showScheduleApp();
        }
    }

    @FXML
    public void handleDispatch() {
        if (app != null) {
            app.showDispatchApp();
        }
    }


    // This method runs automatically when the FXML finishes loading
    @FXML
    public void initialize() {
    }
}