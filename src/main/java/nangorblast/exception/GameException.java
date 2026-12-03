package nangorblast.exception;

// Induk seluruh exception khusus permainan
// Abstrak sesuai class diagram, hanya subclass-nya yang dapat dibuat
public abstract class GameException extends Exception {
    private static final long serialVersionUID = 1L;

    public GameException(String msg) {
        super(msg);
    }

    public GameException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
