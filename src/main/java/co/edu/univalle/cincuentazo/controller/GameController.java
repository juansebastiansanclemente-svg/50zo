package co.edu.univalle.cincuentazo.controller;

import co.edu.univalle.cincuentazo.model.*;
import co.edu.univalle.cincuentazo.model.exception.InvalidMoveException;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Controller for the main Cincuentazo game board.
 * Coordinates user mouse events, machine AI background thread execution,
 * card rendering, and game state transitions.
 */
public class GameController {
    @FXML
    private Label tableSumLabel;
    @FXML
    private Label turnStatusLabel;

    @FXML
    private ImageView topTableCardImage;

    @FXML
    private Button deckButton;

    @FXML
    private HBox humanHandBox;
    @FXML
    private HBox machine1HandBox;
    @FXML
    private HBox machine2HandBox;
    @FXML
    private HBox machine3HandBox;

    private Game game;
    private boolean waitingForDraw;
    private volatile boolean running;

    /**
     * Injects the initialized Game model and starts the match flow.
     *
     * @param game the active Game instance
     */
    public void initGame(Game game) {
        this.game = game;
        this.waitingForDraw = false;
        this.running = true;

        if (deckButton != null) {
            deckButton.setOnAction(e -> onDrawCardClicked());
        }

        refreshUI();
        evaluateCurrentTurn();
    }

    /**
     * Evaluates whose turn it is, checks for automatic elimination if no valid moves exist,
     * and launches the background thread if a machine player is active.
     */

    private void evaluateCurrentTurn() {
        if (game.isGameOver()) {
            running = false;
            Player winner = game.getWinner();
            turnStatusLabel.setText("¡Juego terminado! Ganador: " + winner.getName());
            disableHumanControls(true);
            return;
        }

        Player current = game.getCurrentPlayer();

        if (!current.hasPlayableCard(game.getTable())) {
            turnStatusLabel.setText(current.getName() + " no tiene jugadas válidas y queda eliminado.");
            game.eliminateCurrentPlayer();
            refreshUI();
            evaluateCurrentTurn();
            return;
        }

        if (current instanceof HumanPlayer) {
            waitingForDraw = false;
            turnStatusLabel.setText("Tu turno; selecciona una carta para jugar");
            disableHumanControls(false);
        } else if (current instanceof MachinePlayer machine) {
            disableHumanControls(true);
            turnStatusLabel.setText("Turno de: " + machine.getName() + "...");
            runMachineTurnThread(machine);
        }
    }
    /**
     * Handles the human player clicking a card in their hand (HU-3).
     *
     * @param card the selected card from the human player's hand
     */
    private void onHumanCardClicked(Card card) {
        if (waitingForDraw || !(game.getCurrentPlayer() instanceof HumanPlayer human)) {
            return;
        }

        try {
            int chosenValue = resolveCardValue(card);
            game.playCard(human, card, chosenValue);
            waitingForDraw = true;
            turnStatusLabel.setText("Carta jugada. Ahora toma una carta del mazo.");
            refreshUI();
        } catch (InvalidMoveException e) {
            turnStatusLabel.setText("Jugada inválida: supera 50 (" + e.getMessage() + ")");
        }
    }
    /**
     * Handles the human player clicking the deck to draw a replacement card (HU-4).
     */
    @FXML
    public void onDrawCardClicked() {
        if (!waitingForDraw || !(game.getCurrentPlayer() instanceof HumanPlayer human)) {
            return;
        }

        game.drawCard(human);
        waitingForDraw = false;
        game.nextTurn();
        refreshUI();
        evaluateCurrentTurn();
    }

    /**
     * Executes a machine player's turn on a dedicated background thread (Thread #2),
     * waiting 2 to 4 seconds before playing a card and 2 to 4 seconds before drawing.
     *
     * @param machine the active MachinePlayer
     */
    private void runMachineTurnThread(MachinePlayer machine) {
        Thread machineThread = new Thread(() -> {
            try {
                // Wait 2-4 seconds to choose and play a card (HU-3)
                Thread.sleep(ThreadLocalRandom.current().nextInt(2000, 4001));
                if (!running) return;

                Optional<Move> chosenMove = machine.chooseMove(game.getTable());
                if (chosenMove.isEmpty()) {
                    Platform.runLater(() -> {
                        game.eliminateCurrentPlayer();
                        refreshUI();
                        evaluateCurrentTurn();
                    });
                    return;
                }

                Move move = chosenMove.get();
                game.playCard(machine, move.card(), move.value());

                Platform.runLater(() -> {
                    turnStatusLabel.setText(machine.getName() + " jugó una carta.");
                    refreshUI();
                });

                // Wait 2-4 seconds to draw a card from the deck (HU-4)
                Thread.sleep(ThreadLocalRandom.current().nextInt(2000, 4001));
                if (!running) return;

                game.drawCard(machine);
                game.nextTurn();

                Platform.runLater(() -> {
                    refreshUI();
                    evaluateCurrentTurn();
                });

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (InvalidMoveException e) {
                Platform.runLater(() -> turnStatusLabel.setText("Error en jugada de máquina: " + e.getMessage()));
            }
        }, "MachineTurn-Thread");

        machineThread.setDaemon(true);
        machineThread.start();
    }

    /**
     * Resolves the numeric value of a card played by the human, prompting a choice (1 or 10) for Aces.
     *
     * @param card the card being played
     * @return the chosen numeric value
     */
    private int resolveCardValue(Card card) {
        if (card.getRank() != Rank.ACE) {
            return card.getRank().getValue();
        }
        ChoiceDialog<Integer> dialog = new ChoiceDialog<>(1, List.of(1, 10));
        dialog.setTitle("Valor del As");
        dialog.setHeaderText("Jugaste un As");
        dialog.setContentText("Elige el valor que deseas sumar (1 o 10):");
        return dialog.showAndWait().orElse(1);
    }

    /**
     * Refreshes the table sum, top card image, human face-up hand, and machine face-down hands.
     */
    private void refreshUI() {
        tableSumLabel.setText("Suma en mesa: " + game.getTable().getSum());

        Card topCard = game.getTable().getTopCard();
        if (topCard != null && topTableCardImage != null) {
            topTableCardImage.setImage(loadCardImage(topCard, true));
        }

        List<Player> players = game.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            if (p instanceof HumanPlayer) {
                renderHand(humanHandBox, p, true);
            } else if (i == 1) {
                renderHand(machine1HandBox, p, false);
            } else if (i == 2) {
                renderHand(machine2HandBox, p, false);
            } else if (i == 3) {
                renderHand(machine3HandBox, p, false);
            }
        }
    }

    /**
     * Renders a player's hand inside its target HBox container.
     *
     * @param container the target HBox
     * @param player    the player whose cards are rendered
     * @param faceUp    true to show card faces, false to show card backs
     */
    private void renderHand(HBox container, Player player, boolean faceUp) {
        if (container == null) return;
        container.getChildren().clear();
        if (player.isEliminated()) return;

        for (Card card : player.getHand()) {
            ImageView cardView = new ImageView(loadCardImage(card, faceUp));
            cardView.setFitWidth(80);
            cardView.setFitHeight(115);
            cardView.setPreserveRatio(true);

            if (faceUp) {
                cardView.setOnMouseClicked(e -> onHumanCardClicked(card));
            }
            container.getChildren().add(cardView);
        }
    }

    /**
     * Loads a card image from resources/images/cards/.
     *
     * @param card   the card to load
     * @param faceUp true for the card face, false for the back image
     * @return the loaded JavaFX Image, or null if not found yet
     */
    private Image loadCardImage(Card card, boolean faceUp) {
        String path = faceUp
                ? "/images/cards/" + card.getRank() + "_" + card.getSuit() + ".png"
                : "/images/cards/BACK.png";
        InputStream stream = getClass().getResourceAsStream(path);
        return (stream != null) ? new Image(stream) : null;
    }

    /**
     * Enables or disables human player interactions on the hand and deck.
     *
     * @param disable true to disable controls, false to enable
     */
    private void disableHumanControls(boolean disable) {
        if (humanHandBox != null) humanHandBox.setDisable(disable);
        if (deckButton != null) deckButton.setDisable(disable);
    }
}
