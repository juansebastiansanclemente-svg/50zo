package co.edu.univalle.cincuentazo.controller;

import co.edu.univalle.cincuentazo.model.Game;
import co.edu.univalle.cincuentazo.model.exception.InvalidMachineCountException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * Controller for the initial menu screen when the player selects
 * the number of machine opponents and starts a new Cincuentazo match.
 */
public class MenuController {

    @FXML
    private TextField playerNameField;

    @FXML
    private ComboBox<Integer> machineCountCombo;

    /**
     * Initializes the menu controls with valid machine opponent options (1 to 3).
     */
    @FXML
    public void initialize() {
        if (machineCountCombo != null) {
            machineCountCombo.getItems().addAll(1, 2, 3);
            machineCountCombo.getSelectionModel().selectFirst();
        }
    }
    /**
     * Handles the start game button click, creates the Game model instance,
     * and transitions to the main game board view.
     *
     * @param event the action event triggered by the start button.
     */
    @FXML
    public void onStartGame(ActionEvent event) {
        try {
            int machineCount = (machineCountCombo != null && machineCountCombo.getValue() != null)
                    ? machineCountCombo.getValue()
                    : 1;
            String humanName = (playerNameField != null && !playerNameField.getText().isBlank())
                    ? playerNameField.getText().trim()
                    : "Jugador";

            Game game = new Game(humanName, machineCount);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/game-view.fxml"));
            Scene scene = new Scene(loader.load());

            GameController gameController = loader.getController();
            gameController.initGame(game);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.show();

        } catch (InvalidMachineCountException e) {
            showAlert("Configuración Inválida", e.getMessage());
        } catch (IOException e) {
            showAlert("Error de carga", "No se pudo cargar la vista del juego: " + e.getMessage());
        }
    }

    /**
     * Displays an error event alert dialog in Spanish to the user.
     *
     * @param title the alert window title
     * @param message the descriptive error message
     */
    private  void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}