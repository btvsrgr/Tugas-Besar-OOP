package nangorblast.map;

import nangorblast.core.Position;

/**
 * Tile pintu keluar (X).
 * - Player menang (WIN) jika mencapai tile ini setelah seluruh Normal Enemy & Boss dikalahkan.
 */
public class ExitTile extends Tile {
    public ExitTile(Position position) {
        super(position);
    }

    @Override
    public boolean isWalkable() {
        return true;
    }

    @Override
    public boolean blocksExplosion() {
        return false;
    }

    @Override
    public char getSymbol() {
        return 'X';
    }
}