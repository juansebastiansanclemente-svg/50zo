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

    public static void showMenu(Stage stage) throws IOException {
        MenuView view = new MenuView();
        stage.setScene(new Scene(view.getRoot(), WIDTH, HEIGHT));
        stage.setTitle(APP_TITLE + " · Menú");
    }

    public static void showGame(Stage stage, Game game) throws IOException {
        GameView view = new GameView();
        stage.setScene(new Scene(view.getRoot(), WIDTH, HEIGHT));
        stage.setTitle(APP_TITLE + " · Partida");
        view.getController().initGame(game);
    }
}
