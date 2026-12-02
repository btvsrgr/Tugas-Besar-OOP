package nangorblast.entity.character;

import nangorblast.core.Direction;
import nangorblast.core.Entity;
import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.map.GameMap;

// Induk Player dan Enemy, merupakan entitas yang dapat bergerak
public abstract class Character extends Entity {
    protected double speed;
    protected Direction direction;
    protected double moveCooldown;

    public Character(Position position, double speed) {
        super(position);
        this.speed = speed;
        this.direction = Direction.DOWN;
        this.moveCooldown = 0;
    }

    // Melangkah satu tile ke arah d jika jeda langkah sudah habis dan tile tujuan dapat dimasuki
    // Jeda langkah berikutnya sebesar 1 / speed detik
    public boolean move(Direction d, Game game) {
        if (moveCooldown > 0) {
            return false;
        }
        Position target = position.translate(d);
        if (!canMoveTo(target, game)) {
            return false;
        }
        position = target;
        direction = d;
        moveCooldown = 1.0 / speed;
        return true;
    }

    // Tidak dapat menembus batas map, tile yang tidak dapat dilalui (termasuk Gate tertutup), block, atau bomb aktif
    public boolean canMoveTo(Position p, Game game) {
        GameMap map = game.getCurrentMap();
        return map.isInsideBounds(p)
                && map.getTile(p).isWalkable()
                && game.getBlocks().getAt(p).isEmpty()
                && game.getBombs().getAt(p).isEmpty();
    }

    public Direction getDirection() {
        return direction;
    }

    public double getSpeed() {
        return speed;
    }
}
