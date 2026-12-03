// Konstruktor (x, y) diganti jadi Position dan ditambah getSymbol() karena Block sekarang turunan Entity
// dropPowerUp() sekarang menaruh Power-Up ke map (F06.3) dan mendahulukan Power-Up yang sudah disimpan
// (Remote Detonator yang dijamin, diatur MapLoader), selain itu tetap peluang 30%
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

    public DestructibleBlock(Position position) {
        super(position);
    }

    @Override
    public char getSymbol() { return 'D'; }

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
        if (hiddenPowerUp == null) {
            Optional<PowerUp> dropped = PowerUpFactory.rollDrop(position);
            hiddenPowerUp = dropped.orElse(null);
        }
        if (hiddenPowerUp != null) {
            game.getPowerUps().add(hiddenPowerUp);
        }
    }

    public PowerUp getHiddenPowerUp() { return hiddenPowerUp; }
    public void setHiddenPowerUp(PowerUp hiddenPowerUp) { this.hiddenPowerUp = hiddenPowerUp; }
}