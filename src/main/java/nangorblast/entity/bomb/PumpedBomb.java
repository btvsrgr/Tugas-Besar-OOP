// BombOwner diganti jadi Player sesuai class diagram
// FUSE_TIME diganti jadi FUSE sesuai class diagram, mengikuti perapian Batavia
package nangorblast.entity.bomb;

import nangorblast.core.Position;
import nangorblast.entity.character.Player;

// Bomb dengan daya ledak lebih besar: fuse 4,5 detik, jangkauan +2 (maks 7),
// dapat menghancurkan Reinforced Block, dan memberi 2 damage ke boss rentan
public class PumpedBomb extends Bomb {
    public static final double FUSE = 4.5;
    public static final int RANGE_BONUS = 2;
    public static final int MAX_RANGE = 7;
    public static final int BOSS_DAMAGE = 2;

    // playerRange adalah blastRange milik player; jangkauan akhir sudah termasuk bonus dan batas maksimum
    public PumpedBomb(Position position, Player owner, int playerRange) {
        super(position, BombType.PUMPED, owner, effectiveRange(playerRange), FUSE);
    }

    public static int effectiveRange(int playerRange) {
        return Math.min(playerRange + RANGE_BONUS, MAX_RANGE);
    }

    @Override
    public char getSymbol() {
        return 'O';
    }

    @Override
    public int getBossDamage() {
        return BOSS_DAMAGE;
    }

    @Override
    public boolean canDestroyReinforced() {
        return true;
    }
}
