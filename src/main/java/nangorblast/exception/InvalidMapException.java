package nangorblast.exception;

// Dilempar ketika map tidak memenuhi aturan validasi (F00.3)
public class InvalidMapException extends GameException {
    public InvalidMapException(String msg) {
        super(msg);
    }
}
