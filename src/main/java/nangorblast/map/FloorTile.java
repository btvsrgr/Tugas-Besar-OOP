// Nama sebelumnya WalkableTile, diganti jadi FloorTile sesuai class diagram
package nangorblast.map;

import nangorblast.core.Position;

/**
 * Tile lantai biasa (.)
 * - Dapat dilalui Player, Enemy, dan Explosion.
 */
public class FloorTile extends Tile {
    public FloorTile(Position position) {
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