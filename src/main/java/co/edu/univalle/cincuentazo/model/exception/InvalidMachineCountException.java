package co.edu.univalle.cincuentazo.model.exception;

/**
 * Raised when a match is created with an unsupported number of machine players.
 */
public class InvalidMachineCountException extends RuntimeException {

    public InvalidMachineCountException(String message) {
        super(message);
    }
}
