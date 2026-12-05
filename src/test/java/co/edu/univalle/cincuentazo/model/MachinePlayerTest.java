package co.edu.univalle.cincuentazo.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MachinePlayerTest {
    @Test
    void choosesTheHighestValueMove() {
        MachinePlayer machine = new MachinePlayer("Test");
        machine.addCard(new Card(Suit.CLUBS, Rank.KING));
        machine.addCard(new Card(Suit.HEARTS, Rank.SEVEN));
        machine.addCard(new Card(Suit.SPADES, Rank.ACE));
        Move move = machine.chooseMove(new Table()).orElseThrow();
        assertEquals(7, move.value());
        assertEquals(Rank.SEVEN, move.card().getRank());
    }

    @Test
    void returnsEmptyWhenNoMoveFits() {
        MachinePlayer machine = new MachinePlayer("Test");
        machine.addCard(new Card(Suit.HEARTS, Rank.SEVEN));
        Table table = new Table();
        table.place(new Card(Suit.CLUBS, Rank.TEN), 50);
        assertTrue(machine.chooseMove(table).isEmpty());
    }
}
