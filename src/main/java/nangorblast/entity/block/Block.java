// Block jadi turunan Entity sesuai class diagram, posisi x dan y diganti jadi Position
package nangorblast.entity.block;

import nangorblast.core.Entity;
import nangorblast.core.Position;
import nangorblast.entity.bomb.Explosion;
import nangorblast.engine.Game;

public abstract class Block extends Entity {

    public Block(Position position) {
        super(position);
    }

    public abstract boolean blocksMovement();
    public abstract boolean blocksExplosion();
    public abstract boolean onExplosionHit(Explosion e, Game game);

    public int getX() { return position.getX(); }
    public int getY() { return position.getY(); }
    public void setActive(boolean active) { this.active = active; }
}
