package uiFM;

import javafx.fxml.FXML;

public class CreditsGUIController {

    // Reference to the Master so we can navigate
    private AppGUI app;

    // Method to receive the AppGUI (Dependency Injection)
    public void setApp(AppGUI app) {
        this.app = app;
    }

    // Binds with onAction="#handleBack"
    @FXML
    public void handleBack() {
        if (app != null) {
            app.showMainMenu();
        }
    }

    // This method runs automatically when the FXML finishes loading
    @FXML
    public void initialize() {
    }
}

