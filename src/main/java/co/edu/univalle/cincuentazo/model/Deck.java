package co.edu.univalle.cincuentazo.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The draw pile of a match: a standard 52-card deck whose top card is the first of the list.
 */

public class Deck {
    private final List<Card> cards = new ArrayList<>();

    /**
     * Builds a full deck with one card for every suit and rank, and shuffles it.
     */

    public Deck() {
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.add(new Card(suit, rank));
            }
        }
        Collections.shuffle(cards);
    }

    /**
     * Removes and returns the top card of the deck.
     *
     * @return the card taken from the top
     */

    public Card draw() {
        return cards.remove(0);
    }

    /**
     * @return how many cards are left in the deck
     */

    public int size() {
        return cards.size();
    }

    /**
     * @return {@code true} if the deck has no cards left
     */

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    /**
     * Puts the given cards at the bottom of the deck, in the same order, without shuffling.
     * Used for the cards of an eliminated player.
     *
     * @param returned the cards to add at the bottom
     */

    public void addToBottom(List<Card> returned) {
        cards.addAll(returned);
    }

    /**
     * Shuffles the given cards and adds them to the bottom of the deck.
     * Used when the deck runs out and the table cards are recycled.
     *
     * @param recycled the cards to shuffle back into the deck
     */

    public void refill(List<Card> recycled) {
        List<Card> shuffled = new ArrayList<>(recycled);
        Collections.shuffle(shuffled);
        cards.addAll(shuffled);

    }
}

