package co.edu.univalle;

import co.edu.univalle.cincuentazo.controller.SceneNavigator;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX entry point for the Cincuentazo game.
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        stage.setMinWidth(820);
        stage.setMinHeight(620);
        SceneNavigator.showMenu(stage);
        stage.centerOnScreen();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
