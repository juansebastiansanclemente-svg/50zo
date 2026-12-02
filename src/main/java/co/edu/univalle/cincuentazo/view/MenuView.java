package co.edu.univalle.cincuentazo.view;

import co.edu.univalle.cincuentazo.controller.MenuController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;

/**
 * Loads the menu FXML and exposes its root node and controller.
 */
public final class MenuView {

    private static final String FXML = "/fxml/menu-view.fxml";

    private final Parent root;
    private final MenuController controller;

    public MenuView() throws IOException {
        FXMLLoader loader = new FXMLLoader(MenuView.class.getResource(FXML));
        this.root = loader.load();
        this.controller = loader.getController();
    }

    public Parent getRoot() {
        return root;
    }

    public MenuController getController() {
        return controller;
    }
}
