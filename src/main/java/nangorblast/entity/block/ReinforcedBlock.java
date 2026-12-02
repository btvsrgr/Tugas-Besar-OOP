// Konstruktor (x, y) diganti jadi Position dan ditambah getSymbol() karena Block sekarang turunan Entity
package nangorblast.entity.block;

import nangorblast.core.Position;
import nangorblast.entity.bomb.BombType;
import nangorblast.entity.bomb.Explosion;
import nangorblast.engine.Game;

public class ReinforcedBlock extends Block {
    public ReinforcedBlock(Position position) {
        super(position);
    }

    @Override
    public char getSymbol() { return 'R'; }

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