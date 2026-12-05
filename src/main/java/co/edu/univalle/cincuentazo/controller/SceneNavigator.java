package co.edu.univalle.cincuentazo.controller;

import co.edu.univalle.cincuentazo.model.Game;
import co.edu.univalle.cincuentazo.view.GameView;
import co.edu.univalle.cincuentazo.view.MenuView;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Centralizes loading the views and switching between them, so the menu and
 * the game board do not duplicate navigation code.
 */
public final class SceneNavigator {
    public static final double WIDTH = 900;
    public static final double HEIGHT = 650;

    private static final String APP_TITLE = "Cincuentazo · 50ZO";

    private SceneNavigator() {
    }

    /**
     * Switches the active scene on the primary stage to the main menu view.
     *
     * @param stage the primary JavaFX stage
     * @throws IOException if the menu FXML resource cannot be loaded
     */
    public static void showMenu(Stage stage) throws IOException {
        MenuView view = new MenuView();
        stage.setScene(new Scene(view.getRoot(), WIDTH, HEIGHT));
        stage.setTitle(APP_TITLE + " · Menú");
    }

    /**
     * Switches the active scene on the primary stage to the game board view and initializes the match.
     *
     * @param stage the primary JavaFX stage
     * @param game  the configured game instance to bind to the game controller
     * @throws IOException if the game FXML resource cannot be loaded
     */
    public static void showGame(Stage stage, Game game) throws IOException {
        GameView view = new GameView();
        stage.setScene(new Scene(view.getRoot(), WIDTH, HEIGHT));
        stage.setTitle(APP_TITLE + " · Partida");
        view.getController().initGame(game);
    }
}
