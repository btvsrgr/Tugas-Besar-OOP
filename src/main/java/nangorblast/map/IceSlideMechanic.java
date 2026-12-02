// EntityManager diganti jadi Game sesuai class diagram
// Nama sebelumnya WhiteGlacierMechanism, diganti jadi IceSlideMechanic sesuai class diagram
// isSlidingOnIce dan setSlidingOnIce di Player digabung jadi atribut sliding di IceSlideMechanic
// Position.move() diganti jadi Position.translate() sesuai class diagram
// Ditambah isSliding() agar Player tidak dapat mengubah arah saat meluncur (F07.3.4)
package nangorblast.map;

import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.entity.character.Player;

/**
 * Mekanisme map White Glacier.
 * - Menggerakkan player secara otomatis saat meluncur di atas IceTile sesuai arah gerak terakhir.
 * - Berhenti pada tile biasa yang dapat dilalui atau tepat sebelum penghalang (block/bomb/enemy/batas map).
 */
public class IceSlideMechanic implements EnvironmentMechanic {
    private static final double SLIDE_STEP_INTERVAL = 0.15;
    private double slideAccumulator = 0.0;
    private boolean sliding = false;

    // Dipanggil IceTile ketika Player baru memasuki tile es
    public void startSliding() {
        sliding = true;
    }

    public boolean isSliding() {
        return sliding;
    }

    @Override
    public void update(double deltaTime, GameMap map, Game game) {
        if (game == null) {
            return;
        }
        Player player = game.getPlayer();
        if (player == null || !player.isAlive() || !sliding) {
            slideAccumulator = 0.0;
            return;
        }

        // Pastikan player benar-benar berada di atas IceTile
        Tile currentTile = map.getTile(player.getPosition());
        if (!(currentTile instanceof IceTile)) {
            sliding = false;
            slideAccumulator = 0.0;
            return;
        }

        slideAccumulator += deltaTime;
        if (slideAccumulator < SLIDE_STEP_INTERVAL) {
            return;
        }
        slideAccumulator = 0.0;

        Direction dir = player.getDirection();
        Position nextPos = player.getPosition().translate(dir);

        if (!map.canPlayerMoveTo(nextPos, game)) {
            sliding = false;
            return;
        }

        currentTile.onPlayerLeave(player, map);
        player.setPosition(nextPos);

        Tile landedTile = map.getTile(nextPos);
        if (landedTile instanceof IceTile) {
            sliding = true;
        } else {
            sliding = false;
            landedTile.onPlayerEnter(player, map, game);
        }
    }

    @Override
    public void reset(GameMap map) {
        slideAccumulator = 0.0;
        sliding = false;
    }
}