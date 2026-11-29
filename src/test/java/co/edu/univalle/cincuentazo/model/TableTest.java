package co.edu.univalle.cincuentazo.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TableTest {

    @Test
    void canPlayRespectsMaximumSum() {
        Table table = new Table();
        assertTrue(table.canPlay(50));
        assertFalse(table.canPlay(51));
    }

    @Test
    void negativeValuesAreAlwaysAllowed() {
        Table table = new Table();
        table.place(new Card(Suit.HEARTS, Rank.TEN), 10);
        table.place(new Card(Suit.CLUBS, Rank.TEN), 10);
        table.place(new Card(Suit.SPADES, Rank.TEN), 10);
        table.place(new Card(Suit.DIAMONDS, Rank.TEN), 10);
        table.place(new Card(Suit.HEARTS, Rank.EIGHT), 8);

        assertEquals(48, table.getSum());
        assertTrue(table.canPlay(-10));
        assertFalse(table.canPlay(3));
    }

    @Test
    void recyclingKeepsTheTopCard() {
        Table table = new Table();
        Card first = new Card(Suit.HEARTS, Rank.FIVE);
        Card top = new Card(Suit.SPADES, Rank.SEVEN);
        table.place(first, 5);
        table.place(top, 7);

        var recycled = table.takeCardsForRecycling();

        assertEquals(1, recycled.size());
        assertEquals(first, recycled.get(0));
        assertEquals(top, table.getTopCard());
    }
}
