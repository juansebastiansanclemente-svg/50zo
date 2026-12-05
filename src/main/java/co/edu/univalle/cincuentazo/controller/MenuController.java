package co.edu.univalle.cincuentazo.controller;

import co.edu.univalle.cincuentazo.model.Game;
import co.edu.univalle.cincuentazo.model.exception.InvalidMachineCountException;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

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

    @FXML
    private Label formErrorLabel;

    @FXML
    private Button startButton;

    @FXML
    private ScrollPane menuScroll;

    @FXML
    private VBox menuContent;

    /**
     * Initializes the menu controls with valid machine opponent options (1 to 3),
     * human-friendly labels and keyboard support.
     */
    @FXML
    public void initialize() {
        if (menuScroll != null && menuContent != null) {
            menuContent.minHeightProperty().bind(Bindings.createDoubleBinding(
                    () -> menuScroll.getViewportBounds().getHeight(),
                    menuScroll.viewportBoundsProperty()));
        }
        if (machineCountCombo != null) {
            machineCountCombo.getItems().setAll(1, 2, 3);
            machineCountCombo.getSelectionModel().selectFirst();
            machineCountCombo.setConverter(new StringConverter<>() {
                /**
                 * Converts the selected machine count into a readable label for the combo box.
                 *
                 * @param value number of AI opponents selected
                 * @return formatted label describing the opponent count, or an empty string if null
                 */
                @Override
                public String toString(Integer value) {
                    if (value == null) {
                        return "";
                    }
                    return value == 1 ? "1 máquina" : value + " máquinas";
                }
                /**
                 * Parses a combo box label into an opponent count (unused since the combo box is non-editable).
                 *
                 * @param text displayed label text
                 * @return always {@code null} because direct text entry is disabled
                 */
                @Override
                public Integer fromString(String text) {
                    return null;
                }
            });
        }
        if (playerNameField != null) {
            playerNameField.setOnAction(event -> onStartGame());
        }
        if (startButton != null) {
            startButton.setDefaultButton(true);
        }
        Platform.runLater(() -> {
            if (playerNameField != null) {
                playerNameField.requestFocus();
            }
        });
    }

    /**
     * Handles the start game button click (or Enter in the name field), creates the
     * Game model instance and transitions to the main game board view.
     */
    @FXML
    public void onStartGame() {
        clearError();

        int machineCount = (machineCountCombo != null && machineCountCombo.getValue() != null)
                ? machineCountCombo.getValue()
                : 1;
        String humanName = (playerNameField != null && playerNameField.getText() != null)
                ? playerNameField.getText().trim()
                : "";
        if (humanName.isEmpty()) {
            humanName = "Jugador";
        }

        try {
            Game game = new Game(humanName, machineCount);
            Stage stage = (Stage) playerNameField.getScene().getWindow();
            SceneNavigator.showGame(stage, game);
        } catch (InvalidMachineCountException e) {
            showError(e.getMessage());
        } catch (IOException e) {
            showError("No se pudo cargar la vista del juego. Inténtalo de nuevo.");
        }
    }

    private void showError(String message) {
        if (formErrorLabel == null) {
            return;
        }
        formErrorLabel.setText(message);
        formErrorLabel.setVisible(true);
        formErrorLabel.setManaged(true);
    }

    private void clearError() {
        if (formErrorLabel == null) {
            return;
        }
        formErrorLabel.setText("");
        formErrorLabel.setVisible(false);
        formErrorLabel.setManaged(false);
    }
}
