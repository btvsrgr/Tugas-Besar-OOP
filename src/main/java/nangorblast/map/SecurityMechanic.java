// Nama sebelumnya BlackFortressMechanism, diganti jadi SecurityMechanic sesuai class diagram
package nangorblast.map;

import nangorblast.engine.EntityManager;
import java.util.List;

/**
 * Mekanisme map Black Fortress.
 * - Seluruh Gate dimulai CLOSED, seluruh Laser Trap dimulai ACTIVE.
 * - Saat Player menginjak Switch: Gate OPEN & Laser Trap INACTIVE selama 6 detik.
 * - Setelah 5 detik (sisa 1 detik): sistem menampilkan WARNING ('!') selama 1 detik.
 * - Setelah 6 detik: Laser Trap kembali ACTIVE dan Gate memulai proses penutupan.
 * - Jika Switch diinjak ulang saat timer aktif, durasi 6 detik dihitung ulang dari awal.
 */
public class SecurityMechanic implements EnvironmentMechanic {
    public static final double DEACTIVATION_DURATION = 6.0;
    public static final double WARNING_THRESHOLD = 1.0;

    private boolean switchCycleActive = false;
    private double remainingDeactivationTime = 0.0;

    @Override
    public void onSwitchActivated(GameMap map, EntityManager entityManager) {
        switchCycleActive = true;
        remainingDeactivationTime = DEACTIVATION_DURATION;

        for (GateTile gate : map.getTilesOfType(GateTile.class)) {
            gate.open();
        }
        for (LaserTrapTile laser : map.getTilesOfType(LaserTrapTile.class)) {
            laser.setState(LaserTrapTile.LaserState.INACTIVE);
        }
    }

    @Override
    public void update(double deltaTime, GameMap map, EntityManager entityManager) {
        List<GateTile> gates = map.getTilesOfType(GateTile.class);
        List<LaserTrapTile> lasers = map.getTilesOfType(LaserTrapTile.class);

        if (switchCycleActive) {
            remainingDeactivationTime -= deltaTime;

            if (remainingDeactivationTime <= 0.0) {
                switchCycleActive = false;
                remainingDeactivationTime = 0.0;

                for (LaserTrapTile laser : lasers) {
                    laser.setState(LaserTrapTile.LaserState.ACTIVE);
                }
                for (GateTile gate : gates) {
                    gate.requestClose(map, entityManager);
                }
            } else if (remainingDeactivationTime <= WARNING_THRESHOLD) {
                for (LaserTrapTile laser : lasers) {
                    laser.setState(LaserTrapTile.LaserState.WARNING);
                }
            }
        }

        for (GateTile gate : gates) {
            gate.update(deltaTime, map, entityManager);
        }
        for (LaserTrapTile laser : lasers) {
            laser.update(deltaTime, map, entityManager);
        }
    }

    @Override
    public void reset(GameMap map) {
        switchCycleActive = false;
        remainingDeactivationTime = 0.0;
        for (GateTile gate : map.getTilesOfType(GateTile.class)) {
            gate.reset();
        }
        for (LaserTrapTile laser : map.getTilesOfType(LaserTrapTile.class)) {
            laser.reset();
        }
    }

    public boolean isSwitchCycleActive() {
        return switchCycleActive;
    }

    public double getRemainingDeactivationTime() {
        return remainingDeactivationTime;
    }
}