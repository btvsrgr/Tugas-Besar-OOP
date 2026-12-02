// EntityManager diganti jadi Game sesuai class diagram
// Nama sebelumnya EnvironmentMechanism, diganti jadi EnvironmentMechanic sesuai class diagram
package nangorblast.map;

import nangorblast.engine.Game;

/**
 * Interface Strategy Pattern untuk mekanisme Lingkungan spesifik tiap map.
 */
public interface EnvironmentMechanic {
    void update(double deltaTime, GameMap map, Game game);
    // Memperbarui mekanisme pada setiap tick Bomb & Map Loop.

    default void onSwitchActivated(GameMap map, Game game) {
        // Secara default tidak ada switch di map ini.
    }
    // Dipanggil ketika Player menginjak SwitchTile.

    void reset(GameMap map);
    // Mengembalikan kondisi mekanisme lingkungan ke keadaan awal.
}