package co.edu.univalle.cincuentazo.model;

/**
 * Rank of a playing card, together with the amount it adds to the table sum.
 *
 * <p>Number cards add their face value, the nine adds nothing, J, Q and K
 * subtract ten, and the Ace is stored as 1 (it can also count as 10).</p>
 */

public enum Rank {
    TWO(2), THREE(3), FOUR(4), FIVE(5), SIX(6), SEVEN(7), EIGHT(8), NINE(0), TEN(10), JACK(-10), QUEEN(-10), KING(-10), ACE(1);


    private final int value;

    Rank(int value) {
        this.value = value;
    }

    /**
     * @return the amount this rank adds to the table sum, negative if it subtracts
     */

    public int getValue() {
        return value;
    }
}
