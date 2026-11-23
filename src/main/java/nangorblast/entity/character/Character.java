package nangorblast.entity.character;

import nangorblast.core.Direction;
import nangorblast.core.Entity;
import nangorblast.core.Position;

// Induk Player dan Enemy, merupakan entitas yang dapat bergerak
// move() dan canMoveTo() menyusul setelah kelas Game tersedia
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

    public Direction getDirection() {
        return direction;
    }

    public double getSpeed() {
        return speed;
    }
}
