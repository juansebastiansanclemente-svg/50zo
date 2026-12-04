package co.edu.univalle.cincuentazo.view;

import co.edu.univalle.cincuentazo.controller.GameController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;

/**
 * View wrapper for the game board.
 *
 * <p>Loads {@code /fxml/game-view.fxml} and exposes both the root node, ready to be
 * placed in a {@link javafx.scene.Scene}, and the {@link GameController} that drives
 * the match.</p>
 */
public final class GameView {

    /** Classpath location of the game board FXML file. */
    private static final String FXML = "/fxml/game-view.fxml";

    /** Root node produced by the FXML loader. */
    private final Parent root;

    /** Controller associated with the game board FXML. */
    private final GameController controller;

    /**
     * Loads the game board FXML.
     *
     * @throws IOException if the FXML file cannot be found or parsed
     */
    public GameView() throws IOException {
        FXMLLoader loader = new FXMLLoader(GameView.class.getResource(FXML));
        this.root = loader.load();
        this.controller = loader.getController();
    }

    /**
     * Returns the root node of the game board.
     *
     * @return the loaded game board root
     */
    public Parent getRoot() {
        return root;
    }

    /**
     * Returns the controller associated with the game board.
     *
     * @return the game controller
     */
    public GameController getController() {
        return controller;
    }
}
