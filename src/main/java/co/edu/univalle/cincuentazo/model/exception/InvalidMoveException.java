package co.edu.univalle.cincuentazo.model.exception;

/**
 * Raised when a player tries to make a move that the rules do not allow.
 */
public class InvalidMoveException extends Exception {

    public InvalidMoveException(String message) {
        super(message);
    }
}
