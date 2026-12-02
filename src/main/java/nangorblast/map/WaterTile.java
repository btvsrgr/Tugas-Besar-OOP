// setSpeedModifier diganti jadi getSpeedModifier() sesuai class diagram, efek lambat diterapkan saat Player bergerak
package nangorblast.map;

import nangorblast.core.Position;

/**
 * Water Tile (W) khusus map Blue Resort.
 * - Dapat dilalui Player dan tidak menghalangi Explosion.
 * - Memperlambat kecepatan player sebesar 50%.
 */
public class WaterTile extends Tile {
    public static final double SPEED_MULTIPLIER = 0.5;

    public WaterTile(Position position) {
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
        return 'W';
    }

    @Override
    public double getSpeedModifier() {
        return SPEED_MULTIPLIER;
    }
}