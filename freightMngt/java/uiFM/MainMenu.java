package uiFM;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import ui.TUIMain;

import java.io.IOException;

public class MainMenu {
    private AppGUI app; // Reference to the main controller

    public MainMenu(AppGUI app) {
        this.app = app;
    }

    public BorderPane getView() {
        // Create main content
        VBox mainContent = new VBox(20);
        mainContent.setAlignment(Pos.TOP_CENTER);
        mainContent.setPadding(new Insets(20));
        mainContent.setStyle("-fx-background-color: #f4f4f4;");

        mainContent.getChildren().addAll(
            createTopSection(),
            createCenterSection(),
            createBottomSection()
        );

        // Wrap in ScrollPane for responsiveness
        ScrollPane scrollPane = new ScrollPane(mainContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: #f4f4f4; -fx-background: #f4f4f4;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        // Wrap ScrollPane in BorderPane for consistent return type
        BorderPane root = new BorderPane();
        root.setCenter(scrollPane);
        root.setStyle("-fx-background-color: #f4f4f4;");

        return root;
    }

private VBox createTopSection() {
    VBox topSection = new VBox(10);
    topSection.setAlignment(Pos.CENTER);
    topSection.setPadding(new Insets(20, 0, 30, 0));

    // Load logo image
    try {
        Image logoImage = new Image(getClass().getResourceAsStream("/images/logo_FundoTransparente.png"));
        ImageView logoView = new ImageView(logoImage);
        logoView.setFitWidth(450);  // Increased from 300 to 450 (+50%)
        logoView.setFitHeight(300); // Increased from 200 to 300 (+50%)
        logoView.setPreserveRatio(true);

        topSection.getChildren().add(logoView);
    } catch (Exception e) {
        // If image doesn't exist, show placeholder
        Label logoPlaceholder = new Label("[ PROJECT LOGO ]");
        logoPlaceholder.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #555; " +
                "-fx-border-color: #ccc; -fx-border-width: 2px; -fx-padding: 20px 40px; -fx-background-color: white;");
        topSection.getChildren().add(logoPlaceholder);
        e.printStackTrace(); // For debug if something goes wrong
    }

    Label titleLabel = new Label("Integrated Management System");
    titleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #333;");

    topSection.getChildren().add(titleLabel);
    return topSection;
}
    private VBox createCenterSection() {
        VBox centerSection = new VBox(30);
        centerSection.setAlignment(Pos.CENTER);
        centerSection.setPadding(new Insets(10, 30, 80, 30)); // Less padding on top, more on bottom

        // Create buttons with images
        Button warehouseBtn = createImageButton("/images/icon_WM.png", "Warehouse Management");
        warehouseBtn.setOnAction(e -> {
            // Instead of a print, we call the terminal
            app.runLegacyApp(() -> {
                try {
                    System.out.println(">> Starting Warehouse Management...");

                    // 1. Create empty arguments (or add arguments if needed)
                    String[] args = new String[]{};

                    // 2. Call the main of your old class
                    // Replace 'WarehouseUI' with the name of your class that has the main
                    TUIMain.main(args);

                    System.out.println(">> Application terminated successfully.");

                } catch (IOException ex) {
                    // Since your main throws IOException, you need to catch it here
                    System.err.println(">> Fatal error in CLI application:");
                    ex.printStackTrace();
                } catch (Exception ex) {
                    // Catch other generic errors to not block the thread silently
                    ex.printStackTrace();
                }
            });
        });

        Button stationBtn = createImageButton("/images/icon_SM.png", "Station Management");
        stationBtn.setOnAction(e -> {
            TerminalWrapper terminal = new TerminalWrapper(app);
            app.mainLayout.setCenter(terminal.getView());

            // Detect OS and use appropriate path
            String os = System.getProperty("os.name").toLowerCase();
            String workingDir;

            if (os.contains("win")) {
                // Windows path - will be converted to WSL format (/mnt/c/...) automatically
                workingDir = "C:\\GitRepository\\sem3-pi-25-26-g313-repo\\stationMngt\\Sprint3";
            } else {
                // Linux path
                workingDir = "/home/jorge/Desktop/sem3-pi-25-26-g313-repo/stationMngt/Sprint3";
            }

            // Opens native terminal and executes "make run"
            terminal.runInNativeTerminal(workingDir, "make", "run");
        });

        Button freightBtn = createImageButton("/images/icon_FM.png", "Freight Management");
        freightBtn.setOnAction(e -> {
            // Calls the native interface
            app.showFreightApp();
        });

        // Horizontal layout for the 3 buttons
        HBox buttonsRow = new HBox(40);
        buttonsRow.setAlignment(Pos.CENTER);
        buttonsRow.getChildren().addAll(warehouseBtn, stationBtn, freightBtn);

        centerSection.getChildren().add(buttonsRow);
        return centerSection;
    }

    private HBox createBottomSection() {
        HBox bottomSection = new HBox(20);
        bottomSection.setAlignment(Pos.CENTER);
        bottomSection.setPadding(new Insets(30, 0, 10, 0));

        Button creditsBtn = createSecondaryButton("Credits");
        creditsBtn.setOnAction(e -> showCredits());

        Button exitBtn = createSecondaryButton("Exit");
        exitBtn.setOnAction(e -> {
            Platform.exit();
            System.exit(0);
        });

        bottomSection.getChildren().addAll(creditsBtn, exitBtn);
        return bottomSection;
    }

    // --- Helper Methods for Styling ---

    private Button createImageButton(String imagePath, String labelText) {
        Button button = new Button();

        try {
            // Load the image
            Image icon = new Image(getClass().getResourceAsStream(imagePath));
            ImageView iconView = new ImageView(icon);
            iconView.setFitWidth(240);  // Increased from 180 to 240
            iconView.setFitHeight(240); // Increased from 180 to 240
            iconView.setPreserveRatio(true);

            // Only image, no text (text is already in the image)
            button.setGraphic(iconView);

        } catch (Exception e) {
            // If image doesn't load, use text
            button.setText(labelText);
            System.err.println("Error loading image: " + imagePath);
            e.printStackTrace();
        }

        // Button style (adjusted for new size)
        button.setPrefWidth(260);  // Reduced to better fit the image
        button.setPrefHeight(260); // Reduced for square format
        button.setStyle("-fx-background-color: white; " +
                "-fx-border-color: #ddd; " +
                "-fx-border-width: 2px; " +
                "-fx-border-radius: 10px; " +
                "-fx-background-radius: 10px; " +
                "-fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");

        // Hover effect
        button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: #f0f0f0; " +
                "-fx-border-color: #4CAF50; " +
                "-fx-border-width: 3px; " +
                "-fx-border-radius: 10px; " +
                "-fx-background-radius: 10px; " +
                "-fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 15, 0, 0, 4);"));

        button.setOnMouseExited(e -> button.setStyle("-fx-background-color: white; " +
                "-fx-border-color: #ddd; " +
                "-fx-border-width: 2px; " +
                "-fx-border-radius: 10px; " +
                "-fx-background-radius: 10px; " +
                "-fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);"));

        return button;
    }

    private Button createMenuButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(350);
        button.setPrefHeight(60);
        button.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-background-color: #4CAF50; " +
                "-fx-text-fill: white; -fx-background-radius: 8px; -fx-cursor: hand;");

        button.setOnMouseEntered(e -> button.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-background-color: #45a049; " +
                "-fx-text-fill: white; -fx-background-radius: 8px; -fx-cursor: hand;"));

        button.setOnMouseExited(e -> button.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-background-color: #4CAF50; " +
                "-fx-text-fill: white; -fx-background-radius: 8px; -fx-cursor: hand;"));
        return button;
    }

    private Button createSecondaryButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(150);
        button.setPrefHeight(40);
        button.setStyle("-fx-font-size: 14px; -fx-background-color: #777; -fx-text-fill: white; -fx-background-radius: 5px; -fx-cursor: hand;");

        button.setOnMouseEntered(e -> button.setStyle("-fx-font-size: 14px; -fx-background-color: #555; -fx-text-fill: white; -fx-background-radius: 5px; -fx-cursor: hand;"));
        button.setOnMouseExited(e -> button.setStyle("-fx-font-size: 14px; -fx-background-color: #777; -fx-text-fill: white; -fx-background-radius: 5px; -fx-cursor: hand;"));
        return button;
    }

    private void showCredits() {
        if (app != null) {
            app.showCreditsPage();
        }
    }

    // Only for testing, delete when you connect to your real UIs
    private void simularTrabalho() {
        try { Thread.sleep(2000); System.out.println(">> Done."); } catch (InterruptedException e) {}
    }
}