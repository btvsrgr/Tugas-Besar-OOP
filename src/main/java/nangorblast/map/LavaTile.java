// takeDamage() diganti jadi takeDamage(1, this) sesuai class diagram
package nangorblast.map;

import nangorblast.core.Position;
import nangorblast.engine.EntityManager;
import nangorblast.entity.character.Player;

/**
 * Lava Tile (H, !) khusus map Red Mountain.
 * - Siklus: DORMANT (3s, 'H') -> WARNING (1s, '!') -> ERUPTING (1.5s) -> DORMANT.
 * - Player yang berada pada tile ini saat ERUPTING kehilangan maksimal 1 nyawa.
 */
public class LavaTile extends Tile {
    public enum LavaState {
        DORMANT,
        WARNING,
        ERUPTING
    }

    public static final double DORMANT_DURATION = 3.0;
    public static final double WARNING_DURATION = 1.0;
    public static final double ERUPTING_DURATION = 1.5;

    private LavaState state;
    private double stateTimer;
    private boolean damagedPlayerInCurrentEruption;

    public LavaTile(Position position) {
        super(position);
        reset();
    }

    public LavaState getState() {
        return state;
    }

    public boolean isWarning() {
        return state == LavaState.WARNING;
    }

    public boolean isErupting() {
        return state == LavaState.ERUPTING;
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
        return (state == LavaState.WARNING) ? '!' : 'H';
    }

    @Override
    public void update(double deltaTime, GameMap map, EntityManager entityManager) {
        stateTimer += deltaTime;

        switch (state) {
            case DORMANT -> {
                if (stateTimer >= DORMANT_DURATION) {
                    state = LavaState.WARNING;
                    stateTimer = 0.0;
                }
            }
            case WARNING -> {
                if (stateTimer >= WARNING_DURATION) {
                    state = LavaState.ERUPTING;
                    stateTimer = 0.0;
                    damagedPlayerInCurrentEruption = false;
                }
            }
            case ERUPTING -> {
                applyHazardDamageIfApplicable(entityManager);
                if (stateTimer >= ERUPTING_DURATION) {
                    state = LavaState.DORMANT;
                    stateTimer = 0.0;
                    damagedPlayerInCurrentEruption = false;
                }
            }
        }
    }

    private void applyHazardDamageIfApplicable(EntityManager entityManager) {
        if (entityManager == null || damagedPlayerInCurrentEruption) {
            return;
        }
        Player player = entityManager.getPlayer();
        if (player != null && player.isAlive() && position.equals(player.getPosition()) && !player.isInvulnerable()) {
            player.takeDamage(1, this);
            damagedPlayerInCurrentEruption = true;
        }
    }

    @Override
    public void reset() {
        this.state = LavaState.DORMANT;
        this.stateTimer = 0.0;
        this.damagedPlayerInCurrentEruption = false;
    }
}