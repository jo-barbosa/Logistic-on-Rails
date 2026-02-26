package uiFM;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

public class AppGUI extends Application {

    private Stage primaryStage;
    BorderPane mainLayout; // O contentor principal (package-private para acesso do MainMenu)

    public Stage getStage() {
        return primaryStage;
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // Layout base da janela
        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #f4f4f4;");

        // Configuração da Cena
        Scene scene = new Scene(mainLayout, 1200, 800);
        primaryStage.setTitle("Projeto Integrador - G313");
        primaryStage.setScene(scene);

        // Set minimum window size to prevent UI from being too cramped
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);

        // Iniciar em full screen
        primaryStage.setMaximized(true);

        primaryStage.show();

        // Arranca com o Menu Principal
        showMainMenu();
    }

    // --- MÉTODOS DE NAVEGAÇÃO ---

    /**
     * Mostra o Menu Principal (o design que tu criaste)
     */
    public void showMainMenu() {
        // Cria a instância do menu e passa "this" (AppGUI) para que o menu possa chamar métodos daqui
        MainMenu menu = new MainMenu(this);
        mainLayout.setCenter(menu.getView());
    }

    /**
     * Troca o ecrã para o Terminal e executa a lógica da CLI
     * @param legacyAppCode O código da tua TUI antiga
     */
    public void runLegacyApp(Runnable legacyAppCode) {
        TerminalWrapper terminal = new TerminalWrapper(this);
        mainLayout.setCenter(terminal.getView());

        // Inicia a aplicação antiga numa thread separada
        terminal.startJavaLegacyApp(legacyAppCode);
    }

    public void runCApplication(String path) {
        TerminalWrapper terminal = new TerminalWrapper(this);
        mainLayout.setCenter(terminal.getView());

        // Chama o novo método do wrapper
        terminal.runExternalCApp(path);
    }

    public void showFreightApp() {
        try {
            // 1. Criar o carregador
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/uiFM/Freight.fxml"));

            // 2. Carregar o XML (isto cria os objetos visuais)
            Parent freightView = loader.load();

            // 3. Obter o Controller para lhe passar a referência da App
            FreightGUIController controller = loader.getController();
            controller.setApp(this); // CRÍTICO: Sem isto o botão "Voltar" não funciona

            // 4. Mostrar no centro da janela
            mainLayout.setCenter(freightView);

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Erro ao carregar o FXML do Freight Management.");
        }
    }
    public void showPlanRouteApp() {
        try {
            // 1. Criar o carregador com o caminho correto
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/uiFM/PlanARoute.fxml"));

            // 2. Carregar o FXML da nova funcionalidade
            Parent view = loader.load();

            // 3. Configurar o Controller da nova funcionalidade
            PlanARouteGUIController ctrl = loader.getController();

            // Passar "this" para o controller saber voltar para TRÁS (para o showFreightApp)
            ctrl.setApp(this);

            // 4. Mostrar no ecrã
            mainLayout.setCenter(view);

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Erro ao carregar PlanARoute.fxml");
        }
    }

    public void showAssembleTrainApp() {
        try {
            // 1. Create the loader with the correct path
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/uiFM/AssembleAndAssignTrainToRoute.fxml"));

            // 2. Load the FXML for the new feature
            Parent view = loader.load();

            // 3. Configure the controller
            AssembleAndAssignTrainToRouteGUIController ctrl = loader.getController();

            // Pass "this" so the controller can navigate back
            ctrl.setApp(this);

            // 4. Show on screen
            mainLayout.setCenter(view);

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading AssembleAndAssignTrainToRoute.fxml");
        }
    }

    public void showScheduleApp() {
        try {
            // 1. Create the loader with the correct path
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/uiFM/Schedule.fxml"));

            // 2. Load the FXML for the Schedule feature
            Parent view = loader.load();

            // 3. Configure the controller
            ScheduleGUIController ctrl = loader.getController();

            // Pass "this" so the controller can navigate back
            ctrl.setApp(this);

            // 4. Show on screen
            mainLayout.setCenter(view);

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading Schedule.fxml");
        }
    }

    public void showDispatchApp() {
        try {
            // 1. Create the loader with the correct path
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/uiFM/Dispatch.fxml"));

            // 2. Load the FXML for the Dispatch feature
            Parent view = loader.load();

            // 3. Configure the controller
            DispatchGUIController ctrl = loader.getController();

            // Pass "this" so the controller can navigate back
            ctrl.setApp(this);

            // 4. Show on screen
            mainLayout.setCenter(view);

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading Dispatch.fxml");
        }
    }


    public void showCreditsPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/uiFM/Credits.fxml"));
            Parent view = loader.load();

            CreditsGUIController controller = loader.getController();
            controller.setApp(this);

            mainLayout.setCenter(view);

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading Credits.fxml");
        }
    }

    public static void main(String[] args) {
        launch();
    }
}