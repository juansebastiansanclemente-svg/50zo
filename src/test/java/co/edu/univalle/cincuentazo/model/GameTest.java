package co.edu.univalle.cincuentazo.model;

import co.edu.univalle.cincuentazo.model.exception.InvalidMachineCountException;
import co.edu.univalle.cincuentazo.model.exception.InvalidMoveException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameTest {

    @Test
    void everyPlayerStartWithFourCards() {
        Game game = new Game("Test", 2);
        for (Player player : game.getPlayers()) {
            assertEquals(4, player.getHand().size());
        }
    }

    @Test
    void invalidMachineCountThrowsException() {
        assertThrows(InvalidMachineCountException.class, () -> new Game("Test", 5));
        assertThrows(InvalidMachineCountException.class, () -> new Game("Test", 0));
    }

    @Test
    void humanPlayerStartsTheMatch() {
        Game game = new Game("Test", 2);
        assertInstanceOf(HumanPlayer.class, game.getCurrentPlayer());
        assertFalse(game.isGameOver());
    }

    @Test
    void playingACardUpdatesTheHandAndTheTable() throws InvalidMoveException {
        Game game = new Game("Test", 1);
        Player human = game.getCurrentPlayer();
        Card card = human.getHand().get(0);
        int value = card.getPossibleValues().get(0);

        game.playCard(human, card, value);

        assertEquals(3, human.getHand().size());
        assertFalse(human.getHand().contains(card));
        assertEquals(card, game.getTable().getTopCard());
    }

    @Test
    void drawingRestoresTheHandToFourCards() throws InvalidMoveException {
        Game game = new Game("Test", 1);
        Player human = game.getCurrentPlayer();
        Card card = human.getHand().get(0);

        game.playCard(human, card, card.getPossibleValues().get(0));
        game.drawCard(human);

        assertEquals(4, human.getHand().size());
    }

    @Test
    void aPlayerCannotPlayOutOfTurn() {
        Game game = new Game("Test", 1);
        Player machine = game.getPlayers().get(1);
        Card card = machine.getHand().get(0);

        assertThrows(InvalidMoveException.class,
                () -> game.playCard(machine, card, card.getPossibleValues().get(0)));
    }

    @Test
    void aPlayerCannotDrawWithoutPlayingFirst() {
        Game game = new Game("Test", 1);
        Player human = game.getCurrentPlayer();

        assertThrows(InvalidMoveException.class, () -> game.drawCard(human));
    }

    @Test
    void aPlayerCannotDrawTwiceInTheSameTurn() throws InvalidMoveException {
        Game game = new Game("Test", 1);
        Player human = game.getCurrentPlayer();
        Card card = human.getHand().get(0);

        game.playCard(human, card, card.getPossibleValues().get(0));
        game.drawCard(human);

        assertThrows(InvalidMoveException.class, () -> game.drawCard(human));
    }

    @Test
    void aPlayerCannotPlayTwiceBeforeDrawing() throws InvalidMoveException {
        Game game = new Game("Test", 1);
        Player human = game.getCurrentPlayer();
        Card first = human.getHand().get(0);

        game.playCard(human, first, first.getPossibleValues().get(0));
        Card second = human.getHand().get(0);

        assertThrows(InvalidMoveException.class,
                () -> game.playCard(human, second, second.getPossibleValues().get(0)));
    }

    @Test
    void aPlayerCannotAdvanceTheTurnBeforeDrawing() throws InvalidMoveException {
        Game game = new Game("Test", 1);
        Player human = game.getCurrentPlayer();
        Card card = human.getHand().get(0);

        game.playCard(human, card, card.getPossibleValues().get(0));

        assertThrows(InvalidMoveException.class, game::nextTurn);
    }

    @Test
    void aPlayerCannotPlayACardThatIsNotInTheirHand() {
        Game game = new Game("Test", 1);
        Player human = game.getCurrentPlayer();
        Card foreignCard = new Card(Suit.SPADES, Rank.FIVE);

        assertThrows(InvalidMoveException.class, () -> game.playCard(human, foreignCard, 5));
    }

    @Test
    void aPlayerCannotPlayAnInvalidValueForTheCard() {
        Game game = new Game("Test", 1);
        Player human = game.getCurrentPlayer();
        Card card = human.getHand().get(0);

        int invalidValue = card.getRank() == Rank.ACE ? 1 : card.getRank().getValue() + 1;

        assertThrows(InvalidMoveException.class, () -> game.playCard(human, card, invalidValue));
    }

    @Test
    void eliminatingTheCurrentPlayerPassesTheTurn() {
        Game game = new Game("Test", 2);
        Player human = game.getCurrentPlayer();

        game.eliminateCurrentPlayer();

        assertTrue(human.isEliminated());
        assertEquals(0, human.getHand().size());
        assertInstanceOf(MachinePlayer.class, game.getCurrentPlayer());
    }

    @Test
    void gameIsOverWhenOnlyOnePlayerRemains() {
        Game game = new Game("Test", 1);

        game.eliminateCurrentPlayer();

        assertTrue(game.isGameOver());
        assertTrue(game.getWinner().isPresent());
        assertInstanceOf(MachinePlayer.class, game.getWinner().orElseThrow());
        assertFalse(game.getCurrentPlayer().isEliminated());
    }
}
