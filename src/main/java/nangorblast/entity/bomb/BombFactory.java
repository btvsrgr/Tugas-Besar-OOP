// BombOwner diganti jadi Player sesuai class diagram
package nangorblast.entity.bomb;

import java.util.Objects;

import nangorblast.core.Position;
import nangorblast.entity.character.Player;
import nangorblast.exception.BombPlacementException;

// Pembuat bomb berdasarkan jenis yang dipilih player (Factory Method)
public final class BombFactory {
    private BombFactory() {
    }

    // Membuat bomb baru di posisi tertentu. Jangkauan diambil dari pemilik saat bomb dipasang.
    public static Bomb create(BombType type, Position position, Player owner)
            throws BombPlacementException {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(position, "position");
        Objects.requireNonNull(owner, "owner");

        int range = owner.getBlastRange();
        return switch (type) {
            case NORMAL -> new NormalBomb(position, owner, range);
            case PUMPED -> new PumpedBomb(position, owner, range);
            case REMOTE -> {
                if (!owner.isRemoteUnlocked()) {
                    throw new BombPlacementException("Remote Detonator belum dimiliki");
                }
                yield new RemoteBomb(position, owner, range);
            }
        };
    }
}
