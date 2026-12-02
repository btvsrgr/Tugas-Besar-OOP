package nangorblast.map;

import nangorblast.core.Position;
import nangorblast.engine.EntityManager;
import nangorblast.entity.character.Player;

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
    public void onPlayerEnter(Player player, GameMap map, EntityManager entityManager) {
        player.setSpeedModifier(SPEED_MULTIPLIER);
    }

    @Override
    public void onPlayerLeave(Player player, GameMap map) {
        Tile nextTile = map.getTile(player.getPosition());
        if (!(nextTile instanceof WaterTile)) {
            player.setSpeedModifier(1.0);
        }
    }
}