// PowerUp jadi turunan Entity sesuai class diagram, atribut position dan active diambil dari Entity
package nangorblast.entity.powerup;

import nangorblast.core.Entity;
import nangorblast.core.Position;
import nangorblast.entity.character.Player;

public abstract class PowerUp extends Entity {

    protected PowerUpType type;

    public PowerUp(PowerUpType type, Position position) {
        super(position);
        this.type = type;
    }

    public abstract void apply(Player p);

    // Dipanggil pas Player jalan nginjek PowerUp
    public void collect(Player p) {
        if (!active) return;
        active = false;
        apply(p);
    }

    public PowerUpType getType() { return type; }
    public void setActive(boolean active) { this.active = active; }
}
