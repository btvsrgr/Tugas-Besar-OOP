// Ditambah getSymbol() karena PowerUp sekarang turunan Entity
package nangorblast.entity.powerup;

import nangorblast.core.Position;
import nangorblast.entity.character.Player;

public class SpeedUpPowerUp extends PowerUp {
    public SpeedUpPowerUp(Position position) {
        super(PowerUpType.SPEED_UP, position);
    }

    @Override
    public void apply(Player p) {
        p.increaseSpeed();
    }

    @Override
    public char getSymbol() {
        return 's';
    }
}