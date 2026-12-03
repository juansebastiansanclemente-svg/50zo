package co.edu.univalle.cincuentazo.model;

import co.edu.univalle.cincuentazo.model.exception.InvalidMachineCountException;
import co.edu.univalle.cincuentazo.model.exception.InvalidMoveException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Coordinates a Cincuentazo match: players, turns, plays, eliminations and the deck.
 *
 * <p>A turn is always "play one card, then draw one card". The {@code mustDraw}
 * flag enforces that order so callers cannot play twice, draw twice or skip the
 * draw before advancing the turn.</p>
 */
public class Game {
    private static final int INITIAL_HAND_SIZE = 4;
    private static final int MIN_MACHINES = 1;
    private static final int MAX_MACHINES = 3;

    private final Deck deck = new Deck();
    private final Table table = new Table();
    private final List<Player> players = new ArrayList<>();
    private int currentIndex;
    private boolean mustDraw;

    /**
     * Creates a match: one human player plus the requested machines, 4 cards for each
     * player and one random card from the deck as the opening card of the table.
     *
     * @param humanName    the name of the human player
     * @param machineCount how many machines play, from 1 to 3
     * @throws InvalidMachineCountException if the number of machines is not between 1 and 3
     */

    public Game(String humanName, int machineCount) {
        if (machineCount < MIN_MACHINES || machineCount > MAX_MACHINES) {
            throw new InvalidMachineCountException("El numero de maquinas debe estar entre 1 y 3");
        }
        players.add(new HumanPlayer(humanName));
        for (int i = 1; i <= machineCount; i++) {
            players.add(new MachinePlayer("Maquina " + i));
        }
        for (Player player : players) {
            for (int i = 0; i < INITIAL_HAND_SIZE; i++) {
                player.addCard(deck.draw());
            }
        }
        Card first = deck.draw();
        table.place(first, first.getRank().getValue());
    }

    /**
     * @return the player whose turn it is
     */

    public Player getCurrentPlayer() {
        return players.get(currentIndex);
    }

    /**
     * @return an unmodifiable copy of the list of players, the human one first
     */

    public List<Player> getPlayers() {
        return List.copyOf(players);
    }

    /**
     * @return the table of this match, with the played cards and the sum
     */

    public Table getTable() {
        return table;
    }

    /**
     * @return how many cards are still available in the deck
     */
    public int getDeckSize() {
        return deck.size();
    }

    /**
     * Plays a card from the given player's hand and adds its value to the table.
     *
     * @param player the player making the move
     * @param card   the card to play
     * @param value  the value chosen for the card (1 or 10 for an Ace)
     * @throws InvalidMoveException if it is not the player's turn, the player must
     *                              draw first, the card is not in their hand, the
     *                              value is not valid or the sum would exceed 50
     */
    public void playCard(Player player, Card card, int value) throws InvalidMoveException {
        requireCurrentPlayer(player);
        if (mustDraw) {
            throw new InvalidMoveException("Debes robar una carta antes de volver a jugar");
        }
        if (!player.getHand().contains(card)) {
            throw new InvalidMoveException("La carta no esta en la mano del jugador");
        }
        if (!card.getPossibleValues().contains(value)) {
            throw new InvalidMoveException("Valor invalido para la carta " + card.getRank());
        }
        if (!table.canPlay(value)) {
            throw new InvalidMoveException("La suma superaria el maximo de 50");
        }
        player.removeCard(card);
        table.place(card, value);
        mustDraw = true;
    }

    /**
     * Gives the current player a replacement card, recycling played cards if the deck is empty.
     *
     * @param player the player drawing the card
     * @return the card added to the player's hand
     * @throws InvalidMoveException if it is not the player's turn or they have not played yet
     */
    public Card drawCard(Player player) throws InvalidMoveException {
        requireCurrentPlayer(player);
        if (!mustDraw) {
            throw new InvalidMoveException("Solo puedes robar despues de jugar una carta");
        }
        Card card = drawFromDeck();
        player.addCard(card);
        mustDraw = false;
        return card;
    }

    /**
     * Moves the turn to the next player that is still in the match.
     *
     * @throws InvalidMoveException if the current player has not drawn their replacement card yet
     */
    public void nextTurn() throws InvalidMoveException {
        if (mustDraw) {
            throw new InvalidMoveException("El jugador actual debe robar una carta antes de terminar el turno");
        }
        advanceTurn();
    }

    /**
     * Eliminates the current player and returns their cards to the bottom of the deck.
     * The caller is responsible for checking that the player really has no valid move.
     */
    public void eliminateCurrentPlayer() {
        Player player = getCurrentPlayer();
        if (player.isEliminated()) {
            return;
        }
        mustDraw = false;
        deck.addToBottom(player.eliminate());
        advanceTurn();
    }

    /**
     * @return {@code true} when at most one player is still in the match
     */

    public boolean isGameOver() {
        return countActivePlayers() <= 1;
    }

    /**
     * @return the only player still in the match, or empty while the match continues
     */
    public Optional<Player> getWinner() {
        if (!isGameOver()) {
            return Optional.empty();
        }
        return players.stream().filter(player -> !player.isEliminated()).findFirst();
    }

    private Card drawFromDeck() {
        if (deck.isEmpty()) {
            deck.refill(table.takeCardsForRecycling());
        }
        if (deck.isEmpty()) {
            throw new IllegalStateException("No quedan cartas disponibles para robar");
        }
        return deck.draw();
    }

    private void advanceTurn() {
        if (countActivePlayers() <= 1) {
            // Leave the index on the last active player so getCurrentPlayer() stays meaningful.
            for (int i = 0; i < players.size(); i++) {
                if (!players.get(i).isEliminated()) {
                    currentIndex = i;
                    return;
                }
            }
            return;
        }
        int attempts = 0;
        do {
            currentIndex = (currentIndex + 1) % players.size();
            attempts++;
        } while (players.get(currentIndex).isEliminated() && attempts <= players.size());
    }

    private int countActivePlayers() {
        int active = 0;
        for (Player player : players) {
            if (!player.isEliminated()) {
                active++;
            }
        }
        return active;
    }

    private void requireCurrentPlayer(Player player) throws InvalidMoveException {
        if (player == null || player != getCurrentPlayer()) {
            throw new InvalidMoveException("No es el turno de " + (player == null ? "ese jugador" : player.getName()));
        }
        if (player.isEliminated()) {
            throw new InvalidMoveException(player.getName() + " esta eliminado");
        }
    }
}
