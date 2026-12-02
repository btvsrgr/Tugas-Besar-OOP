package nangorblast.map;

import nangorblast.engine.EntityManager;
import nangorblast.map.EnvironmentMechanism;

/**
 * Mekanisme map Green Garden.
 * - Reinforced Block: Hanya hancur oleh Pumped Bomb, yang interaksi penghancurannya ditangani oleh Block (F04) dan Explosion (F03).
 */
public class GreenGardenMechanism implements EnvironmentMechanism {
    @Override
    public void update(double deltaTime, GameMap map, EntityManager entityManager) {
        // Tidak ada mekanisme berbasis timer pada map ini.
    }

    @Override
    public void reset(GameMap map) {
        // Tidak ada state khusus mekanisme lingkungan.
    }
}