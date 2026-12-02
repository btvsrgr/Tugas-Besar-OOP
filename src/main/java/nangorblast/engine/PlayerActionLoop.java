package nangorblast.engine;

import nangorblast.entity.character.Player;
import nangorblast.entity.powerup.PowerUp;

/**
 * Loop pemrosesan antrian aksi Player dan pembaruan status Player (F09.3 #2).
 */
public class PlayerActionLoop extends GameLoopTask {

    public PlayerActionLoop(Game game) {
        super(game, 50);
    }

    @Override
    protected void tick(double dt) {
        if (game.getState() != GameState.PLAYING) {
            return;
        }

        game.processCommands();

        Player player = game.getPlayer();
        if (player != null && player.isAlive()) {
            player.update(dt);

            // Cek pengambilan PowerUp pada posisi player (F06.3)
            for (PowerUp powerUp : game.getPowerUps().getAllAt(player.getPosition())) {
                if (powerUp.isActive()) {
                    powerUp.collect(player);
                }
            }
            game.getPowerUps().removeInactive();
        }

        game.checkGameOver();
    }
}