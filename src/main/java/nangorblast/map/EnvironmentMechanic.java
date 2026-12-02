// Nama sebelumnya EnvironmentMechanism, diganti jadi EnvironmentMechanic sesuai class diagram
package nangorblast.map;

import nangorblast.engine.EntityManager;

/**
 * Interface Strategy Pattern untuk mekanisme Lingkungan spesifik tiap map.
 */
public interface EnvironmentMechanic {
    void update(double deltaTime, GameMap map, EntityManager entityManager);
    // Memperbarui mekanisme pada setiap tick Bomb & Map Loop.

    default void onSwitchActivated(GameMap map, EntityManager entityManager) {
        // Secara default tidak ada switch di map ini.
    }
    // Dipanggil ketika Player menginjak SwitchTile.

    void reset(GameMap map);
    // Mengembalikan kondisi mekanisme lingkungan ke keadaan awal.
}