package co.edu.univalle.cincuentazo.controller;

import co.edu.univalle.cincuentazo.model.*;
import co.edu.univalle.cincuentazo.model.exception.InvalidMoveException;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;

/**
 * Controller for the main Cincuentazo game board.
 * Coordinates user mouse events, machine AI background thread execution,
 * card rendering, and game state transitions.
 */
public class GameController {
    private static final int CARD_WIDTH = 80;
    private static final int CARD_HEIGHT = 115;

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
            Optional<Player> winner = game.getWinner();
            turnStatusLabel.setText(winner
                    .map(player -> "¡Juego terminado! Ganador: " + player.getName())
                    .orElse("¡Juego terminado!"));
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
            setHumanTurnControls(true);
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
        } catch (IllegalStateException e) {
            turnStatusLabel.setText("No se pudo robar: " + e.getMessage());
            return;
        }

        waitingForDraw = false;
        game.nextTurn();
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
                if (!played) {
                    return;
                }

                // Wait 2-4 seconds to draw a card from the deck (HU-4)
                Thread.sleep(randomDelay());
                if (!running) {
                    return;
                }
                runOnFxThread(() -> {
                    if (!running || game.isGameOver()) {
                        return true;
                    }
                    game.drawCard(machine);
                    game.nextTurn();
                    refreshUI();
                    evaluateCurrentTurn();
                    return true;
                });

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "MachineTurn-Thread");

        machineThread.setDaemon(true);
        machineThread.start();
    }

    /**
     * Plays the machine's chosen card. Must run on the JavaFX application thread.
     *
     * @return true if a card was played, false if the machine was eliminated or the move failed
     */
    private boolean playMachineCard(MachinePlayer machine) {
        if (!running || game.isGameOver()) {
            return false;
        }

        Optional<Move> chosenMove = machine.chooseMove(game.getTable());
        if (chosenMove.isEmpty()) {
            game.eliminateCurrentPlayer();
            refreshUI();
            evaluateCurrentTurn();
            return false;
        }

        Move move = chosenMove.get();
        try {
            game.playCard(machine, move.card(), move.value());
        } catch (InvalidMoveException e) {
            turnStatusLabel.setText("Error en jugada de máquina: " + e.getMessage());
            return false;
        }

        turnStatusLabel.setText(machine.getName() + " jugó una carta.");
        refreshUI();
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
        latch.await();
        return result.get();
    }

    /**
     * Resolves the numeric value of a card played by the human, prompting a choice (1 or 10) for Aces.
     *
     * @param card the card being played
     * @return the chosen numeric value, or null if the player cancelled the dialog
     */
    private Integer resolveCardValue(Card card) {
        if (card.getRank() != Rank.ACE) {
            return card.getRank().getValue();
        }
        ChoiceDialog<Integer> dialog = new ChoiceDialog<>(1, List.of(1, 10));
        dialog.setTitle("Valor del As");
        dialog.setHeaderText("Jugaste un As");
        dialog.setContentText("Elige el valor que deseas sumar (1 o 10):");
        return dialog.showAndWait().orElse(null);
    }

    /**
     * Refreshes the table sum, top card image, human face-up hand, and machine face-down hands.
     */
    private void refreshUI() {
        if (game == null) {
            return;
        }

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
        if (container == null) {
            return;
        }
        container.getChildren().clear();
        if (player.isEliminated()) {
            return;
        }

        for (Card card : player.getHand()) {
            Node cardNode = createCardNode(card, faceUp);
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
    private Node createCardNode(Card card, boolean faceUp) {
        Image image = loadCardImage(card, faceUp);
        if (image != null) {
            ImageView cardView = new ImageView(image);
            cardView.setFitWidth(CARD_WIDTH);
            cardView.setFitHeight(CARD_HEIGHT);
            cardView.setPreserveRatio(true);
            return cardView;
        }

        StackPane placeholder = new StackPane();
        placeholder.setPrefSize(CARD_WIDTH, CARD_HEIGHT);
        placeholder.setMinSize(CARD_WIDTH, CARD_HEIGHT);
        placeholder.setMaxSize(CARD_WIDTH, CARD_HEIGHT);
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
        if (humanHandBox != null) {
            humanHandBox.setDisable(disable);
        }
        if (deckButton != null) {
            deckButton.setDisable(disable);
        }
    }

    /**
     * Enables the human hand and keeps the deck disabled until a card has been played.
     */
    private void setHumanTurnControls(boolean enabled) {
        if (humanHandBox != null) {
            humanHandBox.setDisable(!enabled);
        }
        if (deckButton != null) {
            deckButton.setDisable(!enabled || !waitingForDraw);
        }
    }
}
