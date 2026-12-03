package nangorblast.entity.character;

import nangorblast.core.Damageable;
import nangorblast.core.Position;
import nangorblast.core.Updatable;
import nangorblast.engine.Game;

// Induk Normal Enemy dan Boss Enemy (F05.1)
// game tidak ada di class diagram, dibutuhkan karena update(dt) tidak menerima Game
// padahal enemy perlu membaca map dan player untuk bergerak dan menyerang
public abstract class Enemy extends Character implements Damageable, Updatable {
    protected int health;
    protected int scoreValue;
    protected final Game game;

    protected Enemy(Position position, double speed, int health, int scoreValue, Game game) {
        super(position, speed);
        this.health = health;
        this.scoreValue = scoreValue;
        this.game = game;
    }

    // Saat health habis, enemy hilang dari map dan skor diberikan tepat sekali (F08)
    @Override
    public synchronized void takeDamage(int amount, Object source) {
        if (!isAlive()) {
            return;
        }
        health -= amount;
        if (health <= 0) {
            health = 0;
            deactivate();
            game.getScoreManager().onEnemyDefeated(this);
        }
    }

    @Override
    public synchronized boolean isAlive() {
        return health > 0;
    }

    public int getScoreValue() {
        return scoreValue;
    }

    @Override
    public abstract void update(double dt);
}
