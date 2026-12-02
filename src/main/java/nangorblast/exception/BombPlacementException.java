package nangorblast.exception;

// Dilempar ketika bomb tidak dapat dipasang (kapasitas penuh, tile terisi, Remote belum terbuka, dll)
public class BombPlacementException extends GameException {
    private static final long serialVersionUID = 1L;

    public BombPlacementException(String message) {
        super(message);
    }
}
