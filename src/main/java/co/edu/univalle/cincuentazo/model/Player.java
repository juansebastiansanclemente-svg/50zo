package co.edu.univalle.cincuentazo.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A participant of the match. It holds a name, a hand of cards and an elimination flag.
 * Concrete subclasses are {@link HumanPlayer} and {@link MachinePlayer}.
 */

public abstract class Player {
    private final String name;
    private final List<Card> hand = new ArrayList<>();
    private boolean eliminated;

    /**
     * Creates a player with an empty hand.
     *
     * @param name the name shown for this player
     */

    public Player(String name) {
        this.name = name;
    }

    /**
     * @return the name of this player
     */

    public String getName() {
        return name;
    }

    /**
     * @return {@code true} if this player has been eliminated from the match
     */

    public boolean isEliminated() {
        return eliminated;
    }

    /**
     * @return an unmodifiable copy of the cards in this player's hand
     */

    public List<Card> getHand(){
        return List.copyOf(hand);
    }

    /**
     * Adds a card to the hand.
     *
     * @param card the card to add
     */

    public void addCard(Card card) {
        hand.add(card);
    }

    /**
     * Removes a card from the hand, for example after playing it.
     *
     * @param card the card to remove
     */

    public void removeCard(Card card) {
        hand.remove(card);
    }

    /**
     * Marks this player as eliminated and empties the hand.
     *
     * @return the cards the player was holding, to be sent to the bottom of the deck
     */

    public List<Card> eliminate() {
        eliminated = true;
        List<Card> returned = new ArrayList<>(hand);
        hand.clear();
        return returned;
    }

    /**
     * Checks whether at least one card of the hand can be played on the given table.
     *
     * @param table the table whose sum limits the play
     * @return {@code true} if some card has a value that keeps the sum within the limit
     */

    public boolean hasPlayableCard(Table table) {
        for (Card card : hand) {
            for (int value : card.getPossibleValues()) {
                if (table.canPlay(value)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Lists every valid move for the current hand. An Ace that fits as 1 and as 10 appears twice.
     *
     * @param table the table whose sum limits the play
     * @return the valid moves, empty if the player has no possible play
     */

    public List<Move> getPlayableMoves(Table table) {
        List<Move> moves = new ArrayList<>();
        for (Card card : hand) {
            for(int value : card.getPossibleValues()) {
                if (table.canPlay(value)) {
                    moves.add(new Move(card, value));
            }
        }
    }
    return moves;
}
}
