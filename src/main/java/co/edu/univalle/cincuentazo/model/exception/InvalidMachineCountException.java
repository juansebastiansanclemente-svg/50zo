package co.edu.univalle.cincuentazo.model.exception;

/**
 * Unchecked exception thrown when the number of machine players is not between 1 and 3.
 */

public class InvalidMachineCountException extends RuntimeException {

    /**
     * @param message description of the invalid number of machines
     */

    public InvalidMachineCountException(String message) {
        super(message);
    }
}
