package nangorblast.map;

import nangorblast.core.Position;

/**
 * Tile lantai biasa yang dapat dilalui oleh Player, Enemy, dan Explosion (simbol '.').
 */
public class FloorTile extends Tile {

    public FloorTile(Position position) {
        super(position);
    }

    @Override
    public char getSymbol() {
        return '.';
    }
}