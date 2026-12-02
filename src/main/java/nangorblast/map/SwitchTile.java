// EntityManager diganti jadi Game sesuai class diagram
package nangorblast.map;

import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.entity.character.Player;

/**
 * Switch Tile (S) khusus map Blue Resort dan Black Fortress.
 * - Mendelegasikan efek aktivasi ke EnvironentMechanism milik map (Strategy Pattern).
 */
public class SwitchTile extends Tile {
    public SwitchTile(Position position) {
        super(position);
    }

    @Override
    public boolean isWalkable() {
        return true;
    }

    @Override
    public boolean blocksExplosion() {
        return false;
    }

    @Override
    public char getSymbol() {
        return 'S';
    }

    @Override
    public void onPlayerEnter(Player player, GameMap map, Game game) {
        map.getMechanism().onSwitchActivated(map, game);
    }
}