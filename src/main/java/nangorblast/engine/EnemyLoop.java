package nangorblast.engine;

import nangorblast.entity.character.Enemy;

/**
 * Loop pembaruan pergerakan Normal Enemy & serangan Boss Draco (F09.3 #3).
 */
public class EnemyLoop extends GameLoopTask {

    public EnemyLoop(Game game) {
        super(game, 100);
    }

    @Override
    protected void tick(double dt) {
        if (game.getState() != GameState.PLAYING) {
            return;
        }

        for (Enemy enemy : game.getEnemies().getActive()) {
            enemy.update(dt);
            if (!enemy.isAlive()) {
                game.getScoreManager().onEnemyDefeated(enemy);
            }
        }
        game.getEnemies().removeInactive();
        game.checkGameOver();
    }
}