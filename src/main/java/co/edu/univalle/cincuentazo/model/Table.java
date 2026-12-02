package co.edu.univalle.cincuentazo.model;

import java.util.ArrayList;
import java.util.List;

/**
 * The table of a match: the pile of played cards (the last one is visible) and the running sum.
 */

public class Table {

    /** Maximum sum allowed on the table. */

    private static final int MAX_SUM = 50;
    private final List<Card> playedCards = new ArrayList<>();
    private int sum;

    /**
     * Places a card on top of the pile and adds its value to the sum.
     *
     * @param card  the card being played
     * @param value the amount it adds to the sum (an Ace can be 1 or 10)
     */

    public void place(Card card, int value) {
        playedCards.add(card);
        sum += value;
    }

    /**
     * @return the current sum of the table
     */

    public int getSum() {
        return sum;
    }

    /**
     * Checks whether a card with the given value can be played without passing the maximum sum.
     *
     * @param value the amount the card would add to the sum
     * @return {@code true} if the resulting sum does not exceed 50
     */

    public boolean canPlay(int value) {
        return sum + value <= MAX_SUM;
    }

    /**
     * @return the last card played, the one visible on the table
     */

    public Card getTopCard() {
        return playedCards.get(playedCards.size() - 1);
    }

    /**
     * Removes every card from the pile except the last one played and returns them.
     * The table sum is not modified.
     *
     * @return the removed cards, to be shuffled back into the deck
     */

    public List<Card> takeCardsForRecycling() {
        List<Card> recycled = new ArrayList<>(playedCards.subList(0, playedCards.size() - 1));
        Card top = getTopCard();
        playedCards.clear();
        playedCards.add(top);
        return recycled;
    }

}
