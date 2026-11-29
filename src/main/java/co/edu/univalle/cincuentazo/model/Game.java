package co.edu.univalle.cincuentazo.model;

import co.edu.univalle.cincuentazo.model.exception.InvalidMachineCountException;
import co.edu.univalle.cincuentazo.model.exception.InvalidMoveException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Coordinates a Cincuentazo match: players, turns, plays, eliminations and the deck.
 */
public class Game {
    private static final int INITIAL_HAND_SIZE = 4;
    private static final int MIN_MACHINES = 1;
    private static final int MAX_MACHINES = 3;

    private final Deck deck = new Deck();
    private final Table table = new Table();
    private final List<Player> players = new ArrayList<>();
    private int currentIndex;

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
        // The opening card never leaves the table sum below zero.
        table.place(first, Math.max(0, first.getRank().getValue()));
    }

    public Player getCurrentPlayer() {
        return players.get(currentIndex);
    }

    public List<Player> getPlayers() {
        return List.copyOf(players);
    }

    public Table getTable() {
        return table;
    }

    /**
     * Plays a card from the given player's hand and adds its value to the table.
     *
     * @param player the player making the move
     * @param card   the card to play
     * @param value  the value chosen for the card (1 or 10 for an Ace)
     * @throws InvalidMoveException if it is not the player's turn, the card is not in
     *                              their hand, the value is not valid or the sum would exceed 50
     */
    public void playCard(Player player, Card card, int value) throws InvalidMoveException {
        requireCurrentPlayer(player);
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
    }

    /**
     * Gives the current player a replacement card, recycling played cards if the deck is empty.
     *
     * @param player the player drawing the card
     * @return the card added to the player's hand
     */
    public Card drawCard(Player player) {
        requireCurrentPlayer(player);
        Card card = drawFromDeck();
        player.addCard(card);
        return card;
    }

    /**
     * Moves the turn to the next player that is still in the match.
     */
    public void nextTurn() {
        advanceTurn();
    }

    /**
     * Eliminates the current player and returns their cards to the bottom of the deck.
     */
    public void eliminateCurrentPlayer() {
        Player player = getCurrentPlayer();
        if (player.isEliminated()) {
            return;
        }
        deck.addToBottom(player.eliminate());
        advanceTurn();
    }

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

    private void requireCurrentPlayer(Player player) {
        if (player == null || player != getCurrentPlayer()) {
            throw new IllegalStateException("No es el turno de " + (player == null ? "ese jugador" : player.getName()));
        }
        if (player.isEliminated()) {
            throw new IllegalStateException(player.getName() + " esta eliminado");
        }
    }
}
