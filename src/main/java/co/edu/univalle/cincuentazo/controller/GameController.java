package co.edu.univalle.cincuentazo.controller;

import co.edu.univalle.cincuentazo.model.Card;
import co.edu.univalle.cincuentazo.model.Game;
import co.edu.univalle.cincuentazo.model.HumanPlayer;
import co.edu.univalle.cincuentazo.model.MachinePlayer;
import co.edu.univalle.cincuentazo.model.Move;
import co.edu.univalle.cincuentazo.model.Player;
import co.edu.univalle.cincuentazo.model.Rank;
import co.edu.univalle.cincuentazo.model.Suit;
import co.edu.univalle.cincuentazo.model.exception.InvalidMoveException;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;

/**
 * Controller for the main Cincuentazo game board.
 * Coordinates user mouse events, machine AI background thread execution,
 * card rendering, and game state transitions.
 */
public class GameController {
    private static final int HUMAN_CARD_WIDTH = 80;
    private static final int HUMAN_CARD_HEIGHT = 115;
    private static final int MACHINE_CARD_WIDTH = 55;
    private static final int MACHINE_CARD_HEIGHT = 80;
    private static final int TABLE_CARD_WIDTH = 90;
    private static final int TABLE_CARD_HEIGHT = 130;
    private static final long FX_TIMEOUT_SECONDS = 10;

    @FXML
    private Label tableSumLabel;
    @FXML
    private Label turnStatusLabel;

    @FXML
    private StackPane topTableCardBox;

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

    private final Map<String, Optional<Image>> imageCache = new HashMap<>();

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
        evaluateCurrentTurn(new ArrayList<>());
    }

    /**
     * @param events messages produced during this evaluation (for example, eliminations)
     *               that must stay visible together with the final turn message
     */
    private void evaluateCurrentTurn(List<String> events) {
        if (game.isGameOver()) {
            running = false;
            Optional<Player> winner = game.getWinner();
            events.add(winner
                    .map(player -> "¡Juego terminado! Ganador: " + player.getName())
                    .orElse("¡Juego terminado!"));
            turnStatusLabel.setText(String.join(" ", events));
            disableHumanControls(true);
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
            events.add("Tu turno; selecciona una carta para jugar");
            turnStatusLabel.setText(String.join(" ", events));
            setHumanTurnControls(true);
        } else if (current instanceof MachinePlayer machine) {
            disableHumanControls(true);
            events.add("Turno de: " + machine.getName() + "...");
            turnStatusLabel.setText(String.join(" ", events));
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
        turnStatusLabel.setText("Carta jugada. Ahora toma una carta del mazo.");
        refreshUI();
        setHumanHandDisabled(true);
        if (deckButton != null) {
            deckButton.setDisable(false);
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
                // Wait 2-4 seconds to choose and play a card (HU-3)
                Thread.sleep(randomDelay());
                if (!running) {
                    return;
                }
                boolean played = runOnFxThread(() -> playMachineCard(machine));
                if (!played || !running) {
                    return;
                }

                // Wait 2-4 seconds to draw a card from the deck (HU-4)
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

        turnStatusLabel.setText(machine.getName() + " jugó una carta.");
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
        return dialog.showAndWait().orElse(null);
    }

    /**
     * Refreshes the table sum, top card, human face-up hand, and machine face-down hands.
     */
    private void refreshUI() {
        if (game == null) {
            return;
        }

        tableSumLabel.setText("Suma en mesa: " + game.getTable().getSum());

        Card topCard = game.getTable().getTopCard();
        if (topCard != null && topTableCardBox != null) {
            topTableCardBox.getChildren().setAll(
                    createCardNode(topCard, true, TABLE_CARD_WIDTH, TABLE_CARD_HEIGHT));
        }

        List<Player> players = game.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            if (p instanceof HumanPlayer) {
                renderHand(humanHandBox, p, true, HUMAN_CARD_WIDTH, HUMAN_CARD_HEIGHT);
            } else if (i == 1) {
                renderHand(machine1HandBox, p, false, MACHINE_CARD_WIDTH, MACHINE_CARD_HEIGHT);
            } else if (i == 2) {
                renderHand(machine2HandBox, p, false, MACHINE_CARD_WIDTH, MACHINE_CARD_HEIGHT);
            } else if (i == 3) {
                renderHand(machine3HandBox, p, false, MACHINE_CARD_WIDTH, MACHINE_CARD_HEIGHT);
            }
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
    private void renderHand(HBox container, Player player, boolean faceUp, int width, int height) {
        if (container == null) {
            return;
        }
        container.getChildren().clear();
        if (player.isEliminated()) {
            return;
        }

        for (Card card : player.getHand()) {
            Node cardNode = createCardNode(card, faceUp, width, height);
            if (faceUp) {
                cardNode.setOnMouseClicked(e -> onHumanCardClicked(card));
            }
            container.getChildren().add(cardNode);
        }
    }

    /**
     * Builds the visual node for a card. Uses the PNG asset when available and falls
     * back to a text-based card so the game stays playable without images.
     */
    private Node createCardNode(Card card, boolean faceUp, int width, int height) {
        Image image = loadCardImage(card, faceUp);
        if (image != null) {
            ImageView cardView = new ImageView(image);
            cardView.setFitWidth(width);
            cardView.setFitHeight(height);
            cardView.setPreserveRatio(true);
            return cardView;
        }

        StackPane placeholder = new StackPane();
        placeholder.setPrefSize(width, height);
        placeholder.setMinSize(width, height);
        placeholder.setMaxSize(width, height);
        placeholder.getStyleClass().add("card-placeholder");

        if (!faceUp) {
            placeholder.getStyleClass().add("card-back");
            placeholder.getChildren().add(new Label("50ZO"));
            return placeholder;
        }

        placeholder.getStyleClass().add("card-face");
        boolean red = card.getSuit() == Suit.HEARTS || card.getSuit() == Suit.DIAMONDS;
        String colorClass = red ? "card-face-red" : "card-face-black";

        Label rankLabel = new Label(rankLabel(card.getRank()));
        rankLabel.getStyleClass().addAll("card-rank", colorClass);
        Label suitLabel = new Label(suitSymbol(card.getSuit()));
        suitLabel.getStyleClass().addAll("card-suit", colorClass);

        VBox content = new VBox(rankLabel, suitLabel);
        content.setAlignment(Pos.CENTER);
        placeholder.getChildren().add(content);
        return placeholder;
    }

    private String rankLabel(Rank rank) {
        return switch (rank) {
            case ACE -> "A";
            case JACK -> "J";
            case QUEEN -> "Q";
            case KING -> "K";
            case NINE -> "9";
            case TEN -> "10";
            default -> String.valueOf(rank.getValue());
        };
    }

    private String suitSymbol(Suit suit) {
        return switch (suit) {
            case HEARTS -> "♥";
            case DIAMONDS -> "♦";
            case CLUBS -> "♣";
            case SPADES -> "♠";
        };
    }

    /**
     * Loads a card image from resources/images/cards/, caching the result so a refresh
     * does not decode the same file again.
     *
     * @param card   the card to load
     * @param faceUp true for the card face, false for the back image
     * @return the loaded JavaFX Image, or null if not found
     */
    private Image loadCardImage(Card card, boolean faceUp) {
        String path = faceUp
                ? "/images/cards/" + card.getRank() + "_" + card.getSuit() + ".png"
                : "/images/cards/BACK.png";
        return imageCache.computeIfAbsent(path, this::readImage).orElse(null);
    }

    private Optional<Image> readImage(String path) {
        try (InputStream stream = getClass().getResourceAsStream(path)) {
            return stream == null ? Optional.empty() : Optional.of(new Image(stream));
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    /**
     * Enables or disables human player interactions on the hand and deck.
     *
     * @param disable true to disable controls, false to enable
     */
    private void disableHumanControls(boolean disable) {
        setHumanHandDisabled(disable);
        if (deckButton != null) {
            deckButton.setDisable(disable);
        }
    }

    /**
     * Enables the human hand and keeps the deck disabled until a card has been played.
     */
    private void setHumanTurnControls(boolean enabled) {
        setHumanHandDisabled(!enabled);
        if (deckButton != null) {
            deckButton.setDisable(!enabled || !waitingForDraw);
        }
    }

    private void setHumanHandDisabled(boolean disabled) {
        if (humanHandBox != null) {
            humanHandBox.setDisable(disabled);
        }
    }

    /**
     * Stops the match and reports an unexpected error instead of leaving the board frozen.
     */
    private void reportFatalError(Throwable error) {
        running = false;
        disableHumanControls(true);
        if (turnStatusLabel != null) {
            turnStatusLabel.setText("La partida se detuvo por un error inesperado.");
        }
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("La partida se detuvo");
        alert.setContentText(error.getMessage() == null ? error.toString() : error.getMessage());
        alert.showAndWait();
    }

    private void reportFatalErrorAsync(Throwable error) {
        Platform.runLater(() -> reportFatalError(error));
    }
}
