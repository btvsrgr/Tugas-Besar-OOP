// EntityManager diganti jadi Game sesuai class diagram
// takeDamage() diganti jadi takeDamage(1, this) sesuai class diagram
package nangorblast.map;

import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.entity.character.Player;

/**
 * Laser Trap Tile (L, !, .) khusus map Black Fortress.
 * - Dimulai dalam kondisi ACTIVE (L).
 * - Menjadi INACTIVE (.) saat Switch diaktifkan selama 5 detik, lalu WARNING (!) selama 1 detik.
 * - Player hanya menerima 1 damage dari setiap Laser Trap dalam 1 periode.
 */
public class LaserTrapTile extends Tile {
    public enum LaserState {
        ACTIVE,
        INACTIVE,
        WARNING
    }

    private LaserState state;
    private boolean damagedPlayerInCurrentPeriod;

    public LaserTrapTile(Position position) {
        super(position);
        reset();
    }

    public LaserState getState() {
        return state;
    }

    public boolean isActive() {
        return state == LaserState.ACTIVE;
    }

    public void setState(LaserState newState) {
        if (newState == LaserState.ACTIVE && this.state != LaserState.ACTIVE) {
            this.damagedPlayerInCurrentPeriod = false;
        }
        this.state = newState;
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
        return switch (state) {
            case ACTIVE -> 'L';
            case WARNING -> '!';
            case INACTIVE -> '.';
        };
    }

    @Override
    public void update(double deltaTime, GameMap map, Game game) {
        if (state != LaserState.ACTIVE || game == null || damagedPlayerInCurrentPeriod) {
            return;
        }
        Player player = game.getPlayer();
        if (player != null && player.isAlive() && position.equals(player.getPosition()) && !player.isInvulnerable()) {
            player.takeDamage(1, this);
            damagedPlayerInCurrentPeriod = true;
        }
    }

    @Override
    public void reset() {
        this.state = LaserState.ACTIVE;
        this.damagedPlayerInCurrentPeriod = false;
    }
}