package nangorblast.exception;

// Dilempar ketika bomb gagal dipasang
public class BombPlacementException extends GameException {
    public BombPlacementException(String msg) {
        super(msg);
    }
}
