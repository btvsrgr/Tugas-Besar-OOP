package nangorblast.entity.character;

import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.engine.ScoreManager;

// Normal Enemy dengan 1 health yang bergerak sesuai perilakunya, patrol atau chase (F05.2)
// Perilaku dipisah ke MovementBehavior (Strategy) agar dapat diganti tanpa mengubah kelas ini
public class NormalEnemy extends Enemy {
    // Spesifikasi tidak menentukan nilainya, setengah kecepatan awal player agar masih dapat dihindari
    public static final double SPEED = 2.0;

    private MovementBehavior behavior;

    public NormalEnemy(Position position, MovementBehavior behavior, Game game) {
        super(position, SPEED, 1, ScoreManager.NORMAL_ENEMY, game);
        this.behavior = behavior;
    }

    // Bergerak satu tile setiap jeda langkah habis, lalu melukai player jika berada di tile yang sama
    @Override
    public void update(double dt) {
        if (!isAlive()) {
            return;
        }
        moveCooldown = Math.max(moveCooldown - dt, 0);
        if (moveCooldown == 0) {
            Direction d = behavior.nextDirection(this, game);
            if (d != null) {
                move(d, game);
            }
        }
        Player player = game.getPlayer();
        if (player.getPosition().equals(position)) {
            player.takeDamage(1, this);
        }
    }

    // Selain aturan Character, enemy tidak menumpuk dengan enemy lain
    @Override
    public boolean canMoveTo(Position p, Game game) {
        return super.canMoveTo(p, game) && game.getEnemies().getAt(p).isEmpty();
    }

    public void setBehavior(MovementBehavior b) {
        this.behavior = b;
    }

    // Tidak ada di class diagram, dibaca GUI untuk membedakan gambar enemy patrol dan chase
    public MovementBehavior getBehavior() {
        return behavior;
    }

    @Override
    public char getSymbol() {
        return 'E';
    }
}
