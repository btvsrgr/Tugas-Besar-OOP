// Konstruktor (x, y) diganti jadi Position dan ditambah getSymbol() karena Block sekarang turunan Entity
package nangorblast.entity.block;

import nangorblast.core.Position;
import nangorblast.entity.bomb.Explosion;
import nangorblast.engine.Game;

public class IndestructibleBlock extends Block {
    public IndestructibleBlock(Position position) {
        super(position);
    }

    @Override
    public char getSymbol() { return '#'; }

    @Override
    public boolean blocksMovement() { return true; }

    @Override
    public boolean blocksExplosion() { return true; }

    @Override
    public boolean onExplosionHit(Explosion e, Game game) {
        return false;
    }
}