package nangorblast.map;

import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.engine.EntityManager;
import nangorblast.entity.character.Player;

/**
 * Mekanisme map White Glacier.
 * - Menggerakkan player secara otomatis saat meluncur di atas IceTile sesuai arah gerak terakhir.
 * - Berhenti pada tile biasa yang dapat dilalui atau tepat sebelum penghalang (block/bomb/enemy/batas map).
 */
public class WhiteGlacierMechanism implements EnvironmentMechanism {
    private static final double SLIDE_STEP_INTERVAL = 0.15;
    private double slideAccumulator = 0.0;

    @Override
    public void update(double deltaTime, GameMap map, EntityManager entityManager) {
        if (entityManager == null) {
            return;
        }
        Player player = entityManager.getPlayer();
        if (player == null || !player.isAlive() || !player.isSlidingOnIce()) {
            slideAccumulator = 0.0;
            return;
        }

        // Pastikan player benar-benar berada di atas IceTile
        Tile currentTile = map.getTile(player.getPosition());
        if (!(currentTile instanceof IceTile)) {
            player.setSlidingOnIce(false);
            slideAccumulator = 0.0;
            return;
        }

        slideAccumulator += deltaTime;
        if (slideAccumulator < SLIDE_STEP_INTERVAL) {
            return;
        }
        slideAccumulator = 0.0;

        Direction dir = player.getDirection();
        Position nextPos = player.getPosition().move(dir);

        if (!map.canPlayerMoveTo(nextPos, entityManager)) {
            player.setSlidingOnIce(false);
            return;
        }

        currentTile.onPlayerLeave(player, map);
        player.setPosition(nextPos);

        Tile landedTile = map.getTile(nextPos);
        if (landedTile instanceof IceTile) {
            player.setSlidingOnIce(true);
        } else {
            player.setSlidingOnIce(false);
            landedTile.onPlayerEnter(player, map, entityManager);
        }
    }

    @Override
    public void reset(GameMap map) {
        slideAccumulator = 0.0;
    }
}