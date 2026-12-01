package nangorblast.entity.block;

import nangorblast.entity.bomb.Explosion;
import nangorblast.engine.Game;

public class IndestructibleBlock extends Block {
    public IndestructibleBlock(int x, int y) {
        super(x, y);
    }

    @Override
    public boolean blocksMovement() { return true; }

    @Override
    public boolean blocksExplosion() { return true; }

    @Override
    public boolean onExplosionHit(Explosion e, Game game) {
        return false;
    }
}