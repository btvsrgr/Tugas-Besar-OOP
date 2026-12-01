package nangorblast.entity.block;

import nangorblast.entity.bomb.BombType;
import nangorblast.entity.bomb.Explosion;
import nangorblast.engine.Game;

public class ReinforcedBlock extends Block {
    public ReinforcedBlock(int x, int y) {
        super(x, y);
    }

    @Override
    public boolean blocksMovement() { return true; }

    @Override
    public boolean blocksExplosion() { return true; }

    @Override
    public boolean onExplosionHit(Explosion e, Game game) {
        if (!active) return false;
        if (e != null && e.getSource() == BombType.PUMPED) {
            active = false;
            return true;
        }
        return false;
    }
}