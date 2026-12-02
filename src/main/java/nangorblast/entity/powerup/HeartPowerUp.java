// Ditambah getSymbol() karena PowerUp sekarang turunan Entity
package nangorblast.entity.powerup;

import nangorblast.core.Position;
import nangorblast.entity.character.Player;

public class HeartPowerUp extends PowerUp {
    public HeartPowerUp(Position position) {
        super(PowerUpType.HEART, position);
    }

    @Override
    public void apply(Player p) {
        p.addLife();
    }

    @Override
    public char getSymbol() {
        return 'h';
    }
}