package nangorblast.engine;

import nangorblast.exception.BombPlacementException;

/**
 * Command untuk memasang bomb jenis terpilih pada tile Player (F02.3.1).
 */
public class PlaceBombCommand implements Command {

    @Override
    public void execute(Game game) {
        try {
            game.getPlayer().placeBomb(game);
        } catch (BombPlacementException e) {
            // Kapasitas bomb penuh atau tile sudah ditempati bomb, bomb tidak dipasang
        }
    }
}
