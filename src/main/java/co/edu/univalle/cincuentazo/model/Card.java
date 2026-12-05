package co.edu.univalle.cincuentazo.model;

import java.util.List;

/**
 * A playing card, defined by its suit and its rank.
 */

public class Card {
    private final Suit suit;
    private final Rank rank;

    /**
     * Creates a card.
     *
     * @param suit the suit of the card
     * @param rank the rank of the card
     */

    public Card(Suit suit, Rank rank) {
        this.suit = suit;
        this.rank = rank;
    }

    /**
     * @return the suit of this card
     */

    public Suit getSuit() {
        return suit;
    }

    /**
     * @return the rank of this card
     */

    public Rank getRank() {
        return rank;
    }

    /**
     * Returns the amount this card adds to the table sum.
     *
     * @return a single-element list with the value of this card's rank
     */

    public List<Integer> getPossibleValues() {
        return List.of(rank.getValue());
    }
}
