package nangorblast.map;

import nangorblast.core.Updatable;
import nangorblast.engine.Game;

/**
 * Abstract class Strategy Pattern untuk mekanisme lingkungan map (F07.3).
 */
public abstract class EnvironmentMechanic implements Updatable {
    protected GameMap map;

    public EnvironmentMechanic(GameMap map) {
        this.map = map;
    }

    @Override
    public void update(double dt) {
        // Default: tidak ada aksi per tick
    }

    public void onSwitchActivated(Game game) {
        // Default: tidak ada switch pada Green Garden
    }

    public void reset() {
        // Default: tidak ada state yang perlu direset
    }
}