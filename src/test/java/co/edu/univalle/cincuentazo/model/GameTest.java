package co.edu.univalle.cincuentazo.model;

import co.edu.univalle.cincuentazo.model.exception.InvalidMachineCountException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
        assertThrows(InvalidMachineCountException.class, () -> new Game("Test", 5));    }
}
