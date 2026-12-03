// BombOwner diganti jadi Player sesuai class diagram
// FUSE_TIME diganti jadi FUSE dan canDestroyReinforced() dihapus (bawaan Bomb sudah false), mengikuti perapian Batavia
package nangorblast.entity.bomb;

import nangorblast.core.Position;
import nangorblast.entity.character.Player;

// Bomb dasar: meledak 3 detik setelah dipasang, jangkauan mengikuti blastRange player
public class NormalBomb extends Bomb {
    public static final double FUSE = 3.0;
    public static final int BOSS_DAMAGE = 1;

    public NormalBomb(Position position, Player owner, int blastRange) {
        super(position, BombType.NORMAL, owner, blastRange, FUSE);
    }

    @Override
    public char getSymbol() {
        return 'o';
    }

    @Override
    public int getBossDamage() {
        return BOSS_DAMAGE;
    }
}
