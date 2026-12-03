package co.edu.univalle.cincuentazo.model.exception;

/**
 * Checked exception thrown when a move breaks the rules of the game.
 */

public class InvalidMoveException extends Exception {

    /**
     * @param message description of the rule that was broken
     */

    public InvalidMoveException(String message) {
        super(message);
    }
}
