// EntityManager diganti jadi Game sesuai class diagram
// Ditambah getSpeedModifier() sesuai class diagram, menggantikan setSpeedModifier di Player
package nangorblast.map;

import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.entity.character.Player;

/**
 * Abstract class dasar untuk seluruh jenis tile pada grid map 14x10.
 * Menerapkan konsep Inheritance & Polymorphism.
 */
public abstract class Tile {
    protected final Position position;

    protected Tile(Position position) {
        this.position = position;
    }

    public Position getPosition() {
        return position;
    }

    public abstract boolean isWalkable();
    // Menentukan apakah tile ini dapat dilalui player/enemy.

    public abstract boolean blocksExplosion();
    // Menentukan apakah tile ini menghentikan Explosion.

    public abstract char getSymbol();
    // Simbol karakter CLI sesuai legenda.

    public double getSpeedModifier() {
        return 1.0;
    }
    // Pengali kecepatan Player saat berada di tile ini (1.0 = normal).

    public void onPlayerEnter(Player player, GameMap map, Game game) {
        // Secara default tidak ada efek
    }
    // Dipanggil ketika Player baru memasuki tile ini.

    public void onPlayerLeave(Player player, GameMap map) {
        // Secara default tidak ada efek
    }
    // Dipanggil ketika Player meninggalkan tile ini.

    public void update(double deltaTime, GameMap map, Game game) {
        // Secara default tile statis tidak diupdate.
    }
    // Update tile yang memiliki siklus, seperti lava, gate, dll.

    public void reset() {
        // Secara default tidak ada yang direset.
    }
    // Mengembalikan tile ke kondisi awal.
}