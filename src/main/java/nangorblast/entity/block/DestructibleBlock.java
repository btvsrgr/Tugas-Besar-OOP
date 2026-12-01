package nangorblast.entity.block;

import nangorblast.entity.bomb.Explosion;
import nangorblast.entity.powerup.PowerUp;
import nangorblast.entity.powerup.PowerUpFactory;
import nangorblast.core.Position;
import nangorblast.engine.Game;
import java.util.Optional;

public class DestructibleBlock extends Block {

    public static final double DROP_CHANCE = 0.3;
    private PowerUp hiddenPowerUp;

    public DestructibleBlock(int x, int y) {
        super(x, y);
    }

    @Override
    public boolean blocksMovement() { return true; }

    @Override
    public boolean blocksExplosion() { return true; }

    @Override
    public boolean onExplosionHit(Explosion e, Game game) {
        if (!active) return false;
        active = false;
        dropPowerUp(game);
        return true;
    }

    private void dropPowerUp(Game game) {
        Optional<PowerUp> dropped = PowerUpFactory.rollDrop(new Position(x, y));
        hiddenPowerUp = dropped.orElse(null);
    }

    public PowerUp getHiddenPowerUp() { return hiddenPowerUp; }
    public void setHiddenPowerUp(PowerUp hiddenPowerUp) { this.hiddenPowerUp = hiddenPowerUp; }
}