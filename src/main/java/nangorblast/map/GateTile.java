// EntityManager diganti jadi Game sesuai class diagram
package nangorblast.map;

import nangorblast.core.Position;
import nangorblast.engine.Game;

/**
 * Gate Tile (G, g) khusus map Blue Resort dan Black Fortress.
 * - Dimulai dalam kondisi CLOSED (G).
 * - OPEN (g): dapat dilalui Player dan Enemy, tidak menghalangi Explosion.
 * - CLOSED (G): menghalangi Player, Enemy, dan Explosion.
 * - Jika diminta menutup saat masih ditempati Player/Enemy/Bomb, penutupan ditunda sampai kosong.
 */
public class GateTile extends Tile {
    private boolean open;
    private boolean pendingClose;

    public GateTile(Position position) {
        super(position);
        this.open = false;
        this.pendingClose = false;
    }

    public boolean isOpen() {
        return open;
    }

    public boolean isPendingClose() {
        return pendingClose;
    }

    public void open() {
        this.open = true;
        this.pendingClose = false;
    }

    public void requestClose(GameMap map, Game game) {
        if (!open) {
            return;
        }
        if (map.isTileOccupiedByDynamicEntity(position, game)) {
            this.pendingClose = true;
        } else {
            this.open = false;
            this.pendingClose = false;
        }
    }

    @Override
    public void update(double deltaTime, GameMap map, Game game) {
        if (open && pendingClose && !map.isTileOccupiedByDynamicEntity(position, game)) {
            this.open = false;
            this.pendingClose = false;
        }
    }

    @Override
    public boolean isWalkable() {
        return open;
    }

    @Override
    public boolean blocksExplosion() {
        return !open;
    }

    @Override
    public char getSymbol() {
        return open ? 'g' : 'G';
    }

    @Override
    public void reset() {
        this.open = false;
        this.pendingClose = false;
    }
}