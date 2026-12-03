package co.edu.univalle.cincuentazo.model;

import java.util.List;
import java.util.Optional;


public class MachinePlayer extends Player {


    public MachinePlayer(String name) {
        super(name);
    }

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
