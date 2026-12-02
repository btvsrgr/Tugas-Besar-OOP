// BombOwner diganti jadi Player sesuai class diagram
package nangorblast.entity.bomb;

import nangorblast.core.Position;
import nangorblast.entity.character.Player;

// Bomb tanpa fuse: hanya meledak ketika player memberi perintah DETONATE
public class RemoteBomb extends Bomb {
    public static final int BOSS_DAMAGE = 1;

    public RemoteBomb(Position position, Player owner, int blastRange) {
        super(position, BombType.REMOTE, owner, blastRange, NO_FUSE);
    }

    @Override
    public char getSymbol() {
        return '@';
    }

    @Override
    public int getBossDamage() {
        return BOSS_DAMAGE;
    }

    @Override
    public boolean canDestroyReinforced() {
        return false;
    }
}
