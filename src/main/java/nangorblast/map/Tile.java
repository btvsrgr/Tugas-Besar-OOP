package nangorblast.map;

import nangorblast.core.Position;
import nangorblast.core.Renderable;
import nangorblast.engine.Game;
import nangorblast.entity.character.Player;

/**
 * Abstract class dasar untuk seluruh tile pada grid map 14x10 Green Garden (F07).
 * Mengimplementasikan interface Renderable sesuai Diagram Class.
 */
public abstract class Tile implements Renderable {
    protected Position position;

    public Tile(Position position) {
        this.position = position;
    }

    public Position getPosition() {
        return position;
    }

    /** Menentukan apakah tile ini secara intrinsik dapat dilalui player/enemy. */
    public boolean isWalkable() {
        return true;
    }

    /** Menentukan apakah tile ini menghentikan penyebaran Explosion (F03.2). */
    public boolean blocksExplosion() {
        return false;
    }

    /** Pengali kecepatan pergerakan player pada tile ini (default 1.0). */
    public double getSpeedModifier() {
        return 1.0;
    }

    /** Dipanggil ketika Player memasuki tile ini. */
    public void onEnter(Player p, Game game) {
        // Default: tidak ada efek khusus saat player memasuki tile
    }

    @Override
    public abstract char getSymbol();
}