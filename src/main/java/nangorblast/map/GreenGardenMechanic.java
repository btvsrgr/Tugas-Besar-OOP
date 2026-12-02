package nangorblast.map;

/**
 * Mekanisme lingkungan khusus Map Type A: Green Garden (F07.3.1).
 * Kawasan reruntuhan kuno memiliki Reinforced Block ('R') yang hanya dapat
 * dihancurkan oleh Pumped Bomb (penghancuran ditangani oleh ReinforcedBlock & Explosion).
 */
public class GreenGardenMechanic extends EnvironmentMechanic {

    public GreenGardenMechanic(GameMap map) {
        super(map);
    }

    @Override
    public void update(double dt) {
        // Green Garden tidak memiliki hazard lingkungan berbasis timer
    }

    @Override
    public void reset() {
        // State block di-reset oleh Game.initialize()
    }
}