// Ditambah getSymbol() karena PowerUp sekarang turunan Entity
package nangorblast.entity.powerup;

import nangorblast.core.Position;
import nangorblast.entity.character.Player;

public class BombUpPowerUp extends PowerUp {
    public BombUpPowerUp(Position position) {
        super(PowerUpType.BOMB_UP, position);
    }

    @Override
    public void apply(Player p) {
        p.increaseBombCapacity();
    }

    @Override
    public char getSymbol() {
        return '+';
    }
}
