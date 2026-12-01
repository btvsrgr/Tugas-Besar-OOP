package nangorblast.entity.powerup;

import nangorblast.core.Position;
import nangorblast.entity.character.Player;

public abstract class PowerUp {

    protected PowerUpType type;
    protected Position position;
    protected boolean active = true;

    public PowerUp(PowerUpType type, Position position) {
        this.type = type;
        this.position = position;
    }

    public abstract void apply(Player p);

    // Dipanggil pas Player jalan nginjek PowerUp
    public void collect(Player p) {
        if (!active) return;
        active = false;
        apply(p);
    }

    public PowerUpType getType() { return type; }
    public Position getPosition() { return position; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
