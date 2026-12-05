package co.edu.univalle;

import co.edu.univalle.cincuentazo.controller.SceneNavigator;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX entry point for the Cincuentazo game.
 */
public class Main extends Application {
    /**
     * Initializes and displays the primary JavaFX stage with the main menu view.
     *
     * @param stage the primary stage created by the JavaFX runtime
     * @throws Exception if the initial FXML view cannot be loaded
     */
    @Override
    public void start(Stage stage) throws Exception {
        stage.setMinWidth(820);
        stage.setMinHeight(620);
        SceneNavigator.showMenu(stage);
        stage.centerOnScreen();
        stage.show();
    }

    /**
     * Launches the Cincuentazo JavaFX application.
     *
     * @param args command-line arguments passed to the application
     */
    public static void main(String[] args) {
        launch(args);
    }
}
