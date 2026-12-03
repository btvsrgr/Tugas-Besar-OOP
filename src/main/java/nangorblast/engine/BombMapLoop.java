// Ditambah bomb.explode(game) agar bomb yang sudah terpicu menghasilkan Explosion (F03)
package nangorblast.engine;

import nangorblast.entity.bomb.Bomb;
import nangorblast.entity.bomb.Explosion;
import nangorblast.map.EnvironmentMechanic;

/**
 * Loop pembaruan fuse Bomb, Explosion, dan mekanisme lingkungan Map (F09.3 #4).
 */
public class BombMapLoop extends GameLoopTask {

    public BombMapLoop(Game game) {
        super(game, 50);
    }

    @Override
    protected void tick(double dt) {
        if (game.getState() != GameState.PLAYING) {
            return;
        }

        // 1. Gerakkan bomb yang ditendang (B02), lalu update fuse bomb aktif
        for (Bomb bomb : game.getBombs().getActive()) {
            bomb.slide(dt, game);
            bomb.update(dt);
            if (bomb.isTriggered()) {
                bomb.explode(game);
            }
        }
        game.getBombs().removeInactive();

        // 2. Update durasi & efek ledakan aktif
        for (Explosion explosion : game.getExplosions().getActive()) {
            explosion.update(dt);
            if (explosion.isActive()) {
                game.handleExplosion(explosion);
            }
        }
        game.getExplosions().removeInactive();
        game.getBlocks().removeInactive();

        // 3. Update mekanisme lingkungan map
        if (game.getCurrentMap() != null) {
            for (EnvironmentMechanic mechanic : game.getCurrentMap().getMechanics()) {
                mechanic.update(dt);
            }
        }

        game.checkGameOver();
    }
}
