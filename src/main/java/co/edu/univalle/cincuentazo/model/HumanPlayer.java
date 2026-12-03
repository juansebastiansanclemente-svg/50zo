package co.edu.univalle.cincuentazo.model;

/**
 * The human player. Its plays come from the user interface, so it adds nothing to {@link Player}.
 */

public class HumanPlayer extends Player {

    /**
     * Creates the human player.
     *
     * @param name the name shown for this player
     */

    public HumanPlayer(String name) {
        super(name);
    }

}
