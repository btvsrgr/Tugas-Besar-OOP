// Nama sebelumnya BlueResortMechanism, diganti jadi GateToggleMechanic sesuai class diagram
package nangorblast.map;

import nangorblast.engine.EntityManager;
import nangorblast.map.GateTile;

import java.util.List;

/**
 * Mekanisme map Blue Resort.
 * - Mengelola toggle seluruh Gate secara serentak ketika Player memasuki Switch.
 * - Kondisi Gate bertahan hingga Player kembali memasuki Switch.
 */
public class GateToggleMechanic implements EnvironmentMechanic {
    private boolean gatesCurrentlyOpen = false;

    @Override
    public void update(double deltaTime, GameMap map, EntityManager entityManager) {
        List<GateTile> gates = map.getTilesOfType(GateTile.class);
        for (GateTile gate : gates) {
            gate.update(deltaTime, map, entityManager);
        }
    }

    @Override
    public void onSwitchActivated(GameMap map, EntityManager entityManager) {
        gatesCurrentlyOpen = !gatesCurrentlyOpen;
        List<GateTile> gates = map.getTilesOfType(GateTile.class);
        for (GateTile gate : gates) {
            if (gatesCurrentlyOpen) {
                gate.open();
            } else {
                gate.requestClose(map, entityManager);
            }
        }
    }

    @Override
    public void reset(GameMap map) {
        gatesCurrentlyOpen = false;
        for (GateTile gate : map.getTilesOfType(GateTile.class)) {
            gate.reset();
        }
    }

    public boolean isGatesCurrentlyOpen() {
        return gatesCurrentlyOpen;
    }
}