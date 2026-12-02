package nangorblast.map;

import nangorblast.engine.EntityManager;
import nangorblast.map.EnvironmentMechanism;
import nangorblast.map.LavaTile;

/**
 * Mekanisme map Red Mountain.
 * - Mengatur siklus berkala DORMANT -> WARNING -> ERUPTING untuk seluruh LavaTile.
 */
public class RedMountainMechanism implements EnvironmentMechanism {
    @Override
    public void update(double deltaTime, GameMap map, EntityManager entityManager) {
        for (LavaTile lava : map.getTilesOfType(LavaTile.class)) {
            lava.update(deltaTime, map, entityManager);
        }
    }

    @Override
    public void reset(GameMap map) {
        for (LavaTile lava : map.getTilesOfType(LavaTile.class)) {
            lava.reset();
        }
    }
}