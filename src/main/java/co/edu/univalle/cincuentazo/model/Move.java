package co.edu.univalle.cincuentazo.model;

/**
 * A play: a card together with the value it is played with.
 *
 * @param card  the card being played
 * @param value the amount it adds to the table sum (an Ace can be 1 or 10)
 */

public  record Move(Card card, int value) {
}

