package nangorblast.map;

import nangorblast.core.Position;

/**
 * Tile lantai biasa (.)
 * - Dapat dilalui Player, Enemy, dan Explosion.
 */
public class WalkableTile extends Tile {
    public WalkableTile(Position position) {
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
        return '.';
    }
}