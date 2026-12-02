package nangorblast.exception;

// Induk semua exception pada Nangor Blast.
// Abstrak: hanya subkelasnya yang dapat dibuat.
// Bersifat checked agar kegagalan yang bisa dipulihkan (mis. gagal pasang bomb) wajib ditangani.
public abstract class GameException extends Exception {
    private static final long serialVersionUID = 1L;

    public GameException(String message) {
        super(message);
    }

    public GameException(String message, Throwable cause) {
        super(message, cause);
    }
}
