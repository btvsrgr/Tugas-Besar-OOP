package nangorblast.entity.block;

import nangorblast.entity.bomb.Explosion;
import nangorblast.engine.Game;

public abstract class Block {
    protected int x;
    protected int y;
    protected boolean active = true;

    public Block(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public abstract boolean blocksMovement();
    public abstract boolean blocksExplosion();
    public abstract boolean onExplosionHit(Explosion e, Game game);

    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}