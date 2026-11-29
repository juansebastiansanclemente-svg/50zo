package co.edu.univalle.cincuentazo.controller;

import co.edu.univalle.cincuentazo.model.Game;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Centralizes loading the FXML views and switching between them, so the menu and
 * the game board do not duplicate navigation code.
 */
public final class SceneNavigator {
    public static final double WIDTH = 900;
    public static final double HEIGHT = 650;

    private static final String APP_TITLE = "Cincuentazo · 50ZO";
    private static final String MENU_VIEW = "/fxml/menu-view.fxml";
    private static final String GAME_VIEW = "/fxml/game-view.fxml";

    private SceneNavigator() {
    }

    public static void showMenu(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(SceneNavigator.class.getResource(MENU_VIEW));
        Parent root = loader.load();
        stage.setScene(new Scene(root, WIDTH, HEIGHT));
        stage.setTitle(APP_TITLE + " · Menú");
    }

    public static void showGame(Stage stage, Game game) throws IOException {
        FXMLLoader loader = new FXMLLoader(SceneNavigator.class.getResource(GAME_VIEW));
        Parent root = loader.load();
        GameController controller = loader.getController();
        stage.setScene(new Scene(root, WIDTH, HEIGHT));
        stage.setTitle(APP_TITLE + " · Partida");
        controller.initGame(game);
    }
}
