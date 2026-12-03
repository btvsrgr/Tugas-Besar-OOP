package nangorblast.exception;

// Dilempar ketika bomb gagal dipasang
public class BombPlacementException extends GameException {
    private static final long serialVersionUID = 1L;

    public BombPlacementException(String msg) {
        super(msg);
    }
}
