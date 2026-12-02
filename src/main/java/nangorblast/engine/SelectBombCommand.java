package nangorblast.engine;

import nangorblast.entity.bomb.BombType;

/**
 * Command untuk mengganti jenis bomb yang akan dipasang berikutnya (F02.3.2).
 */
public class SelectBombCommand implements Command {
    private final BombType type;

    public SelectBombCommand(BombType type) {
        this.type = type;
    }

    @Override
    public void execute(Game game) {
        game.getPlayer().selectBombType(type);
    }
}
