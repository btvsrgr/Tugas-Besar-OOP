// EntityManager diganti jadi Game sesuai class diagram
// EnvironmentMechanism diganti jadi EnvironmentMechanic sesuai class diagram
package nangorblast.map;

import nangorblast.engine.Game;
import nangorblast.map.EnvironmentMechanic;

/**
 * Mekanisme map Green Garden.
 * - Reinforced Block: Hanya hancur oleh Pumped Bomb, yang interaksi penghancurannya ditangani oleh Block (F04) dan Explosion (F03).
 */
public class GreenGardenMechanism implements EnvironmentMechanic {
    @Override
    public void update(double deltaTime, GameMap map, Game game) {
        // Tidak ada mekanisme berbasis timer pada map ini.
    }

    @Override
    public void reset(GameMap map) {
        // Tidak ada state khusus mekanisme lingkungan.
    }
}