// EntityManager diganti jadi Game sesuai class diagram
// isSlidingOnIce dan setSlidingOnIce digabung jadi IceSlideMechanic
package nangorblast.map;

import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.entity.character.Player;

/**
 * Ice Tile (I) khusus map White Glacier.
 * - Player yang masuk ke tile ini akan terus meluncur mengikuti arah terakhirnya.
 * - Tidak menghalangi Explosion dan tidak memengaruhi Bomb.
 */
public class IceTile extends Tile {
    public IceTile(Position position) {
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
        return 'I';
    }

    @Override
    public void onPlayerEnter(Player player, GameMap map, Game game) {
        if (map.getMechanism() instanceof IceSlideMechanic iceSlide) {
            iceSlide.startSliding();
        }
    }
}