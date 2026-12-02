package co.edu.univalle.cincuentazo.controller;

import co.edu.univalle.cincuentazo.model.Card;
import co.edu.univalle.cincuentazo.model.Game;
import co.edu.univalle.cincuentazo.model.HumanPlayer;
import co.edu.univalle.cincuentazo.model.MachinePlayer;
import co.edu.univalle.cincuentazo.model.Move;
import co.edu.univalle.cincuentazo.model.Player;
import co.edu.univalle.cincuentazo.model.exception.InvalidMoveException;
import co.edu.univalle.cincuentazo.view.CardView;
import co.edu.univalle.cincuentazo.view.HandView;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;

/**
 * Controller for the main Cincuentazo game board.
 * Coordinates user mouse and keyboard events, machine AI background thread execution,
 * card rendering, and game state transitions.
 */
public class GameController {
    private static final int MAX_SUM = 50;
    private static final long FX_TIMEOUT_SECONDS = 10;

    @FXML
    private Label tableSumLabel;
    @FXML
    private ProgressBar sumProgress;
    @FXML
    private Label turnDotLabel;
    @FXML
    private Label turnStatusLabel;
    @FXML
    private ProgressIndicator thinkingIndicator;
    @FXML
    private Label deckCountLabel;
    @FXML
    private Button menuButton;

    @FXML
    private ScrollPane boardScroll;
    @FXML
    private VBox boardContent;

    @FXML
    private StackPane topTableCardBox;
    @FXML
    private Button deckButton;
    @FXML
    private Label deckHintLabel;

    @FXML
    private VBox machine1Panel;
    @FXML
    private VBox machine2Panel;
    @FXML
    private VBox machine3Panel;
    @FXML
    private Label machine1NameLabel;
    @FXML
    private Label machine2NameLabel;
    @FXML
    private Label machine3NameLabel;
    @FXML
    private Label machine1CountLabel;
    @FXML
    private Label machine2CountLabel;
    @FXML
    private Label machine3CountLabel;
    @FXML
    private HBox machine1HandBox;
    @FXML
    private HBox machine2HandBox;
    @FXML
    private HBox machine3HandBox;

    @FXML
    private HBox humanHandBox;
    @FXML
    private Label handCountLabel;
    @FXML
    private Label handHintLabel;

    @FXML
    private StackPane gameOverOverlay;
    @FXML
    private Label gameOverTitle;
    @FXML
    private Label gameOverMessage;

    private Game game;
    private boolean waitingForDraw;
    private volatile boolean running;

    /**
     * Keeps the board content vertically centered when there is spare room, while
     * still allowing it to scroll when the window is too small.
     */
    @FXML
    public void initialize() {
        if (boardScroll != null && boardContent != null) {
            boardContent.minHeightProperty().bind(Bindings.createDoubleBinding(
                    () -> boardScroll.getViewportBounds().getHeight(),
                    boardScroll.viewportBoundsProperty()));
        }
    }

    /**
     * Injects the initialized Game model and starts the match flow.
     *
     * @param game the active Game instance
     */
    public void initGame(Game game) {
        this.game = game;
        this.waitingForDraw = false;
        this.running = true;
        hideGameOver();
        showThinking(false);
        refreshUI();
        evaluateCurrentTurn();
    }

    /**
     * Evaluates whose turn it is, checks for automatic elimination if no valid moves exist,
     * and launches the background thread if a machine player is active.
     */
    private void evaluateCurrentTurn() {
        evaluateCurrentTurn(new ArrayList<>());
    }

    /**
     * @param events messages produced during this evaluation (for example, eliminations)
     *               that must stay visible together with the final turn message
     */
    private void evaluateCurrentTurn(List<String> events) {
        if (game.isGameOver()) {
            running = false;
            showThinking(false);
            updateTurnStyle(null);
            Optional<Player> winner = game.getWinner();
            events.add(winner
                    .map(player -> "¡Juego terminado! Ganador: " + player.getName())
                    .orElse("¡Juego terminado!"));
            turnStatusLabel.setText(String.join(" ", events));
            disableHumanControls(true);
            showGameOver(winner);
            return;
        }

        Player current = game.getCurrentPlayer();

        if (!current.hasPlayableCard(game.getTable())) {
            events.add(current.getName() + " no tiene jugadas válidas y queda eliminado.");
            game.eliminateCurrentPlayer();
            refreshUI();
            evaluateCurrentTurn(events);
            return;
        }

        if (current instanceof HumanPlayer) {
            waitingForDraw = false;
            showThinking(false);
            events.add("Tu turno: selecciona una carta");
            turnStatusLabel.setText(String.join(" ", events));
            updateTurnStyle("human");
            refreshUI();
            setHumanTurnControls(true);
            Platform.runLater(this::focusFirstPlayableCard);
        } else if (current instanceof MachinePlayer machine) {
            disableHumanControls(true);
            showThinking(true);
            events.add("Turno de " + machine.getName() + "…");
            turnStatusLabel.setText(String.join(" ", events));
            updateTurnStyle("machine");
            runMachineTurnThread(machine);
        }
    }

    /**
     * Handles the human player clicking (or pressing Enter on) a card in their hand.
     *
     * @param card the selected card from the human player's hand
     */
    private void onHumanCardClicked(Card card) {
        if (waitingForDraw || !(game.getCurrentPlayer() instanceof HumanPlayer human)) {
            return;
        }

        Integer chosenValue = resolveCardValue(card);
        if (chosenValue == null) {
            return;
        }

        try {
            game.playCard(human, card, chosenValue);
        } catch (InvalidMoveException e) {
            turnStatusLabel.setText("Jugada inválida: " + e.getMessage());
            return;
        }

        waitingForDraw = true;
        turnStatusLabel.setText("Carta jugada. Ahora roba una carta del mazo.");
        refreshUI();
        setHumanHandDisabled(true);
    }

    /**
     * Handles the human player clicking the deck to draw a replacement card (HU-4).
     */
    @FXML
    public void onDrawCardClicked() {
        if (!waitingForDraw || !(game.getCurrentPlayer() instanceof HumanPlayer human)) {
            return;
        }

        try {
            game.drawCard(human);
            waitingForDraw = false;
            game.nextTurn();
        } catch (InvalidMoveException | IllegalStateException e) {
            turnStatusLabel.setText("No se pudo robar: " + e.getMessage());
            return;
        }

        refreshUI();
        evaluateCurrentTurn();
    }

    /**
     * Executes a machine player's turn on a dedicated background thread (Thread #2),
     * waiting 2 to 4 seconds before playing a card and 2 to 4 seconds before drawing.
     * Every model mutation is executed on the JavaFX application thread.
     *
     * @param machine the active MachinePlayer
     */
    private void runMachineTurnThread(MachinePlayer machine) {
        Thread machineThread = new Thread(() -> {
            try {
                Thread.sleep(randomDelay());
                if (!running) {
                    return;
                }
                boolean played = runOnFxThread(() -> playMachineCard(machine));
                if (!played || !running) {
                    return;
                }

                Thread.sleep(randomDelay());
                if (!running) {
                    return;
                }
                runOnFxThread(() -> drawMachineCard(machine));

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (RuntimeException e) {
                reportFatalErrorAsync(e);
            }
        }, "MachineTurn-Thread");

        machineThread.setDaemon(true);
        machineThread.start();
    }

    /**
     * Plays the machine's chosen card. Must run on the JavaFX application thread.
     *
     * @return true if a card was played, false if the machine was eliminated or the turn stopped
     */
    private boolean playMachineCard(MachinePlayer machine) {
        if (!running || game.isGameOver()) {
            return false;
        }

        Optional<Move> chosenMove = machine.chooseMove(game.getTable());
        if (chosenMove.isEmpty()) {
            // evaluateCurrentTurn detects the stuck player, eliminates it and continues.
            evaluateCurrentTurn();
            return false;
        }

        Move move = chosenMove.get();
        try {
            game.playCard(machine, move.card(), move.value());
        } catch (InvalidMoveException e) {
            reportFatalError(e);
            return false;
        }

        turnStatusLabel.setText(machine.getName() + " jugó una carta. Robando…");
        refreshUI();
        return true;
    }

    /**
     * Draws the machine's replacement card and advances the turn.
     * Must run on the JavaFX application thread.
     *
     * @return true if the turn was completed
     */
    private boolean drawMachineCard(MachinePlayer machine) {
        if (!running || game.isGameOver()) {
            return false;
        }

        try {
            game.drawCard(machine);
            game.nextTurn();
        } catch (InvalidMoveException | IllegalStateException e) {
            reportFatalError(e);
            return false;
        }

        refreshUI();
        evaluateCurrentTurn();
        return true;
    }

    private int randomDelay() {
        return ThreadLocalRandom.current().nextInt(2000, 4001);
    }

    /**
     * Runs an action on the JavaFX application thread and waits for it to finish,
     * so the calling background thread can safely continue with the next step.
     */
    private boolean runOnFxThread(BooleanSupplier action) throws InterruptedException {
        if (Platform.isFxApplicationThread()) {
            return action.getAsBoolean();
        }

        AtomicBoolean result = new AtomicBoolean(false);
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                result.set(action.getAsBoolean());
            } finally {
                latch.countDown();
            }
        });
        if (!latch.await(FX_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            Platform.runLater(() -> reportFatalError(
                    new IllegalStateException("La interfaz no respondió a tiempo")));
            return false;
        }
        return result.get();
    }

    /**
     * Resolves the numeric value of a card played by the human, prompting a choice
     * only when more than one value is valid. Aces can be worth 1 or 10.
     *
     * @param card the card being played
     * @return the chosen numeric value, or null if the card cannot be played or the player cancelled
     */
    private Integer resolveCardValue(Card card) {
        List<Integer> validValues = card.getPossibleValues().stream()
                .filter(value -> game.getTable().canPlay(value))
                .toList();

        if (validValues.isEmpty()) {
            turnStatusLabel.setText("Esa carta no se puede jugar: la suma superaría 50.");
            return null;
        }
        if (validValues.size() == 1) {
            return validValues.get(0);
        }

        ChoiceDialog<Integer> dialog = new ChoiceDialog<>(validValues.get(0), validValues);
        dialog.setTitle("Valor del As");
        dialog.setHeaderText("Jugaste un As");
        dialog.setContentText("Elige el valor que deseas sumar:");
        initOwner(dialog);
        return dialog.showAndWait().orElse(null);
    }

    /**
     * Refreshes the table sum, top card, deck count, human hand and machine panels.
     */
    private void refreshUI() {
        if (game == null) {
            return;
        }

        int sum = game.getTable().getSum();
        tableSumLabel.setText(String.valueOf(sum));
        if (sumProgress != null) {
            sumProgress.setProgress(Math.min(1.0, Math.max(0.0, sum / (double) MAX_SUM)));
        }
        updateSumStyle(sum);

        if (deckCountLabel != null) {
            deckCountLabel.setText(String.valueOf(game.getDeckSize()));
        }
        if (deckHintLabel != null) {
            int deckSize = game.getDeckSize();
            deckHintLabel.setText(deckSize == 1 ? "Queda 1 carta" : "Quedan " + deckSize + " cartas");
        }

        Card topCard = game.getTable().getTopCard();
        if (topCard != null && topTableCardBox != null) {
            topTableCardBox.getChildren().setAll(
                    new CardView(topCard, true, CardView.TABLE_WIDTH, CardView.TABLE_HEIGHT));
        }

        List<Player> players = game.getPlayers();
        Player human = getHumanPlayer();
        if (human != null) {
            renderHand(humanHandBox, human, true,
                    CardView.HUMAN_WIDTH, CardView.HUMAN_HEIGHT);
        }
        updateMachinePanel(1, machine1Panel, machine1NameLabel, machine1CountLabel,
                machine1HandBox, players);
        updateMachinePanel(2, machine2Panel, machine2NameLabel, machine2CountLabel,
                machine2HandBox, players);
        updateMachinePanel(3, machine3Panel, machine3NameLabel, machine3CountLabel,
                machine3HandBox, players);

        updateHandHint();
        updateDeckButton();
    }

    private void updateSumStyle(int sum) {
        tableSumLabel.getStyleClass().removeAll("sum-warning", "sum-danger");
        if (sumProgress != null) {
            sumProgress.getStyleClass().removeAll("sum-progress-warning", "sum-progress-danger");
        }
        if (sum >= MAX_SUM) {
            tableSumLabel.getStyleClass().add("sum-danger");
            if (sumProgress != null) {
                sumProgress.getStyleClass().add("sum-progress-danger");
            }
        } else if (sum >= 40) {
            tableSumLabel.getStyleClass().add("sum-warning");
            if (sumProgress != null) {
                sumProgress.getStyleClass().add("sum-progress-warning");
            }
        }
    }

    private void updateMachinePanel(int playerIndex, VBox panel, Label nameLabel,
                                    Label countLabel, HBox handBox, List<Player> players) {
        boolean exists = playerIndex < players.size();
        if (panel != null) {
            panel.setVisible(exists);
            panel.setManaged(exists);
        }
        if (!exists) {
            if (handBox != null) {
                handBox.getChildren().clear();
            }
            return;
        }

        Player player = players.get(playerIndex);
        if (nameLabel != null) {
            nameLabel.setText(player.getName());
        }
        if (player.isEliminated()) {
            if (countLabel != null) {
                countLabel.setText("Eliminada");
            }
            if (panel != null) {
                panel.getStyleClass().remove("machine-eliminated");
                panel.getStyleClass().add("machine-eliminated");
            }
            if (handBox != null) {
                handBox.getChildren().clear();
            }
        } else {
            if (countLabel != null) {
                countLabel.setText(player.getHand().size() + " cartas");
            }
            if (panel != null) {
                panel.getStyleClass().remove("machine-eliminated");
            }
            renderHand(handBox, player, false,
                    CardView.MACHINE_WIDTH, CardView.MACHINE_HEIGHT);
        }
    }

    private void updateHandHint() {
        Player human = getHumanPlayer();
        if (human == null) {
            return;
        }
        if (handCountLabel != null) {
            int count = human.getHand().size();
            handCountLabel.setText(count + (count == 1 ? " carta" : " cartas"));
        }
        if (handHintLabel == null) {
            return;
        }
        if (game.isGameOver()) {
            handHintLabel.setText("Partida terminada");
        } else if (waitingForDraw) {
            handHintLabel.setText("Roba una carta del mazo para continuar");
        } else if (game.getCurrentPlayer() instanceof HumanPlayer) {
            handHintLabel.setText("Haz clic en una carta para jugarla");
        } else {
            handHintLabel.setText("Espera tu turno");
        }
    }

    /**
     * Renders a player's hand inside its target HBox container.
     *
     * @param container the target HBox
     * @param player    the player whose cards are rendered
     * @param faceUp    true to show card faces, false to show card backs
     * @param width     card width in pixels
     * @param height    card height in pixels
     */
    private void renderHand(HBox container, Player player, boolean faceUp,
                            double width, double height) {
        boolean interactive = faceUp && !waitingForDraw
                && game.getCurrentPlayer() instanceof HumanPlayer;
        HandView.render(container, player, faceUp, width, height, interactive,
                card -> card.getPossibleValues().stream()
                        .anyMatch(value -> game.getTable().canPlay(value)),
                this::onHumanCardClicked);
    }

    private void updateTurnStyle(String type) {
        if (turnStatusLabel != null) {
            turnStatusLabel.getStyleClass().removeAll("status-human", "status-machine");
        }
        if (turnDotLabel != null) {
            turnDotLabel.getStyleClass().removeAll("turn-dot-human", "turn-dot-machine");
        }
        if ("human".equals(type)) {
            if (turnStatusLabel != null) {
                turnStatusLabel.getStyleClass().add("status-human");
            }
            if (turnDotLabel != null) {
                turnDotLabel.getStyleClass().add("turn-dot-human");
            }
        } else if ("machine".equals(type)) {
            if (turnStatusLabel != null) {
                turnStatusLabel.getStyleClass().add("status-machine");
            }
            if (turnDotLabel != null) {
                turnDotLabel.getStyleClass().add("turn-dot-machine");
            }
        }
    }

    private void showThinking(boolean visible) {
        if (thinkingIndicator == null) {
            return;
        }
        thinkingIndicator.setVisible(visible);
        thinkingIndicator.setManaged(visible);
    }

    private void focusFirstPlayableCard() {
        if (humanHandBox == null || humanHandBox.isDisabled()) {
            return;
        }
        humanHandBox.getChildren().stream()
                .filter(node -> node.getStyleClass().contains("card-playable"))
                .findFirst()
                .ifPresent(Node::requestFocus);
    }

    private Player getHumanPlayer() {
        return game.getPlayers().stream()
                .filter(player -> player instanceof HumanPlayer)
                .findFirst()
                .orElse(null);
    }

    /**
     * Enables or disables human player interactions on the hand and deck.
     *
     * @param disable true to disable controls, false to enable
     */
    private void disableHumanControls(boolean disable) {
        setHumanHandDisabled(disable);
        if (disable) {
            if (deckButton != null) {
                deckButton.setDisable(true);
                deckButton.getStyleClass().remove("deck-ready");
            }
        } else {
            updateDeckButton();
        }
    }

    /**
     * Enables the human hand and keeps the deck disabled until a card has been played.
     */
    private void setHumanTurnControls(boolean enabled) {
        setHumanHandDisabled(!enabled);
        updateDeckButton();
    }

    private void setHumanHandDisabled(boolean disabled) {
        if (humanHandBox == null) {
            return;
        }
        humanHandBox.setDisable(disabled);
        humanHandBox.getStyleClass().remove("hand-locked");
        if (disabled) {
            humanHandBox.getStyleClass().add("hand-locked");
        }
    }

    private void updateDeckButton() {
        if (deckButton == null || game == null) {
            return;
        }
        boolean ready = running && !game.isGameOver() && waitingForDraw
                && game.getCurrentPlayer() instanceof HumanPlayer;
        deckButton.setDisable(!ready);
        deckButton.getStyleClass().remove("deck-ready");
        if (ready) {
            deckButton.getStyleClass().add("deck-ready");
        }
    }

    private void showGameOver(Optional<Player> winner) {
        if (gameOverOverlay == null) {
            return;
        }
        boolean humanWon = winner.map(player -> player instanceof HumanPlayer).orElse(false);
        if (gameOverTitle != null) {
            gameOverTitle.setText(winner
                    .map(player -> humanWon ? "¡Ganaste!" : "Ganó " + player.getName())
                    .orElse("Fin de la partida"));
        }
        if (gameOverMessage != null) {
            if (humanWon) {
                gameOverMessage.setText("Fuiste el último jugador en pie. ¡Bien jugado!");
            } else {
                gameOverMessage.setText("La partida terminó con una suma de "
                        + game.getTable().getSum() + " en la mesa.");
            }
        }
        gameOverOverlay.setVisible(true);
        gameOverOverlay.setManaged(true);
    }

    private void hideGameOver() {
        if (gameOverOverlay == null) {
            return;
        }
        gameOverOverlay.setVisible(false);
        gameOverOverlay.setManaged(false);
    }

    @FXML
    private void onPlayAgain() {
        if (game == null) {
            return;
        }
        String humanName = game.getPlayers().get(0).getName();
        int machineCount = game.getPlayers().size() - 1;
        initGame(new Game(humanName, machineCount));
    }

    @FXML
    private void onBackToMenu(ActionEvent event) {
        if (game != null && !game.isGameOver()
                && game.getCurrentPlayer() instanceof HumanPlayer
                && !waitingForDraw && !confirmExit()) {
            return;
        }

        running = false;
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        try {
            SceneNavigator.showMenu(stage);
        } catch (IOException e) {
            if (turnStatusLabel != null) {
                turnStatusLabel.setText("No se pudo volver al menú.");
            }
        }
    }

    private boolean confirmExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Salir de la partida");
        alert.setHeaderText("¿Volver al menú?");
        alert.setContentText("Se perderá el progreso de esta partida.");
        ButtonType exit = new ButtonType("Salir", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(exit, cancel);
        initOwner(alert);
        return alert.showAndWait().filter(exit::equals).isPresent();
    }

    private void initOwner(Alert alert) {
        Window owner = getWindow();
        if (owner != null) {
            alert.initOwner(owner);
        }
    }

    private void initOwner(ChoiceDialog<?> dialog) {
        Window owner = getWindow();
        if (owner != null) {
            dialog.initOwner(owner);
        }
    }

    private Window getWindow() {
        if (turnStatusLabel != null && turnStatusLabel.getScene() != null) {
            return turnStatusLabel.getScene().getWindow();
        }
        return null;
    }

    /**
     * Stops the match and reports an unexpected error instead of leaving the board frozen.
     */
    private void reportFatalError(Throwable error) {
        running = false;
        showThinking(false);
        disableHumanControls(true);
        if (turnStatusLabel != null) {
            turnStatusLabel.setText("La partida se detuvo por un error inesperado.");
        }
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("La partida se detuvo");
        alert.setContentText(error.getMessage() == null ? error.toString() : error.getMessage());
        initOwner(alert);
        alert.showAndWait();
    }

    private void reportFatalErrorAsync(Throwable error) {
        Platform.runLater(() -> reportFatalError(error));
    }
}
