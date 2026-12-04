package co.edu.univalle.cincuentazo.model;

import java.util.List;
import java.util.Optional;


/**
 * Machine-controlled Cincuentazo player.
 *
 * <p>It chooses the valid move with the highest value from its hand.</p>
 */

public class MachinePlayer extends Player {

    /**
     * Creates a machine player.
     *
     * @param name the name shown for this player
     */

    public MachinePlayer(String name) {
        super(name);
    }

    /**
     * Chooses the valid move with the highest value, so the table sum grows as fast as possible.
     *
     * @param table the table whose sum limits the play
     * @return the chosen move, or empty if no card fits and the player must be eliminated
     */

    public Optional<Move> chooseMove(Table table) {
        List<Move> moves = getPlayableMoves(table);
        if (moves.isEmpty()) {
            return Optional.empty();
        }
        Move best = moves.get(0);
        for (Move move : moves) {
            if (move.value() > best.value()) {
                best = move;
            }
        }
        return Optional.of(best);
    }
}
