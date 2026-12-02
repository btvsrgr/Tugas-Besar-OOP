// EntityManager diganti jadi Game sesuai class diagram
// Nama sebelumnya RedMountainMechanism, diganti jadi LavaCycleMechanic sesuai class diagram
package nangorblast.map;

import nangorblast.engine.Game;
import nangorblast.map.EnvironmentMechanic;
import nangorblast.map.LavaTile;

/**
 * Mekanisme map Red Mountain.
 * - Mengatur siklus berkala DORMANT -> WARNING -> ERUPTING untuk seluruh LavaTile.
 */
public class LavaCycleMechanic implements EnvironmentMechanic {
    @Override
    public void update(double deltaTime, GameMap map, Game game) {
        for (LavaTile lava : map.getTilesOfType(LavaTile.class)) {
            lava.update(deltaTime, map, game);
        }
    }

    @Override
    public void reset(GameMap map) {
        for (LavaTile lava : map.getTilesOfType(LavaTile.class)) {
            lava.reset();
        }
    }
}