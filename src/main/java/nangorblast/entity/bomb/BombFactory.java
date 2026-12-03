package nangorblast.entity.bomb;

import java.util.Objects;

import nangorblast.core.Position;
import nangorblast.entity.character.Player;

// Pembuat bomb berdasarkan jenis yang dipilih player (Factory Method).
// Validasi pemasangan (kapasitas, tile, Remote Detonator) dilakukan pemanggil, yaitu Player.placeBomb().
public final class BombFactory {
    private BombFactory() {
    }

    // Membuat bomb baru di posisi tertentu. Jangkauan diambil dari pemilik saat bomb dipasang.
    public static Bomb create(BombType type, Player owner, Position pos) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(pos, "pos");

        int range = owner.getBlastRange();
        return switch (type) {
            case NORMAL -> new NormalBomb(pos, owner, range);
            case PUMPED -> new PumpedBomb(pos, owner, range);
            case REMOTE -> new RemoteBomb(pos, owner, range);
        };
    }
}
