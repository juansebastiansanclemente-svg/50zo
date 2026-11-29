package co.edu.univalle.cincuentazo.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CardTest {
    @Test
    void aceCanBeOneOrTen() {
        Card ace = new Card(Suit.SPADES, Rank.ACE);
        assertEquals(List.of(1, 10), ace.getPossibleValues());
    }

    @Test
    void kingSubtractsTen() {
        Card king = new Card(Suit.HEARTS, Rank.KING);
        assertEquals(List.of(-10), king.getPossibleValues());
    }

    @Test
    void nineNeitherAddsNorSubtracts() {
        Card nine = new Card(Suit.CLUBS, Rank.NINE);
        assertEquals(List.of(0), nine.getPossibleValues());
    }
}
