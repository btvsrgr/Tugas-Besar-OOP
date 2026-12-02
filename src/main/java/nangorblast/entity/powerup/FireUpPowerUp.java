// Ditambah getSymbol() karena PowerUp sekarang turunan Entity
package nangorblast.entity.powerup;

import nangorblast.core.Position;
import nangorblast.entity.character.Player;

public class FireUpPowerUp extends PowerUp {
    public FireUpPowerUp(Position position) {
        super(PowerUpType.FIRE_UP, position);
    }

    @Override
    public void apply(Player p) {
        p.increaseBlastRange();
    }

    @Override
    public char getSymbol() {
        return 'f';
    }
}
