package co.edu.univalle.cincuentazo.view;

import co.edu.univalle.cincuentazo.controller.MenuController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;

/**
 * View wrapper for the start menu.
 *
 * <p>Loads {@code /fxml/menu-view.fxml} and exposes both the root node, ready to be
 * placed in a {@link javafx.scene.Scene}, and the {@link MenuController} that backs
 * the form.</p>
 */
public final class MenuView {

    /** Classpath location of the menu FXML file. */
    private static final String FXML = "/fxml/menu-view.fxml";

    /** Root node produced by the FXML loader. */
    private final Parent root;

    /** Controller associated with the menu FXML. */
    private final MenuController controller;

    /**
     * Loads the menu FXML.
     *
     * @throws IOException if the FXML file cannot be found or parsed
     */
    public MenuView() throws IOException {
        FXMLLoader loader = new FXMLLoader(MenuView.class.getResource(FXML));
        this.root = loader.load();
        this.controller = loader.getController();
    }

    /**
     * Returns the root node of the menu.
     *
     * @return the loaded menu root
     */
    public Parent getRoot() {
        return root;
    }

    /**
     * Returns the controller associated with the menu.
     *
     * @return the menu controller
     */
    public MenuController getController() {
        return controller;
    }
}
