package co.edu.univalle.cincuentazo.view;

import co.edu.univalle.cincuentazo.controller.GameController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;

/**
 * Loads the game board FXML and exposes its root node and controller.
 */
public final class GameView {

    private static final String FXML = "/fxml/game-view.fxml";

    private final Parent root;
    private final GameController controller;

    public GameView() throws IOException {
        FXMLLoader loader = new FXMLLoader(GameView.class.getResource(FXML));
        this.root = loader.load();
        this.controller = loader.getController();
    }

    public Parent getRoot() {
        return root;
    }

    public GameController getController() {
        return controller;
    }
}
