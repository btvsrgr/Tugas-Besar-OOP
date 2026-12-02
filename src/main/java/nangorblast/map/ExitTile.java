package nangorblast.map;

import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.entity.character.Player;

/**
 * Tile pintu keluar (simbol 'X').
 * Memicu pengecekan kondisi WIN ketika Player menginjaknya (F09.4).
 */
public class ExitTile extends Tile {

    public ExitTile(Position position) {
        super(position);
    }

    @Override
    public void onEnter(Player p, Game game) {
        if (game != null) {
            game.checkGameOver();
        }
    }

    @Override
    public char getSymbol() {
        return 'X';
    }
}