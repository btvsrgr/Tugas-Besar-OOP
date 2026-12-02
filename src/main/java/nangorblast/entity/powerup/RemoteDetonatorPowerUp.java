// Ditambah getSymbol() karena PowerUp sekarang turunan Entity
package nangorblast.entity.powerup;

import nangorblast.core.Position;
import nangorblast.entity.character.Player;

public class RemoteDetonatorPowerUp extends PowerUp {
    public RemoteDetonatorPowerUp(Position position) {
        super(PowerUpType.REMOTE_DETONATOR, position);
    }

    @Override
    public void apply(Player p) {
        p.unlockRemote();
    }

    @Override
    public char getSymbol() {
        return 'r';
    }
}