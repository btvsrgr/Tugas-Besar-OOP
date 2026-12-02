package nangorblast.exception;

/**
 * Exception yang dilempar ketika pengguna memasukkan input yang tidak valid.
 */
public class InvalidInputException extends GameException {
    public InvalidInputException(String message) {
        super(message);
    }

    public InvalidInputException(String message, Throwable cause) {
        super(message, cause);
    }
}